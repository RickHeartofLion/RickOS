package mx.rickos.launcher

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.OnBackPressedCallback
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    private var nav by mutableStateOf(Navigation())
    private var apps by mutableStateOf<List<Entry>>(emptyList())
    private var recent by mutableStateOf<List<String>>(emptyList())
    private var lastAxis = 0
    private var covers by mutableStateOf<Map<String, Bitmap>>(emptyMap())
    private var pendingCoverId: String? = null
    private val coverPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val id = pendingCoverId
        pendingCoverId = null
        if (uri != null && id != null) importCover(id, uri)
    }
    private fun coverFile(id: String) = File(filesDir, "cover-$id.jpg")
    private fun chooseCover() {
        val entry = entries.getOrNull(nav.index) ?: return
        if (entry.platform == null) return
        pendingCoverId = entry.id
        coverPicker.launch(arrayOf("image/*"))
    }
    private fun importCover(id: String, uri: Uri) {
        if (Library.demos.none { it.id == id }) return
        Thread {
            val result = runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                require(bounds.outWidth > 0 && bounds.outHeight > 0)
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1200) sample *= 2
                val bitmap = contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                } ?: error("Imagen no compatible")
                val temporary = File(filesDir, "cover-$id.tmp")
                temporary.outputStream().use { require(bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it)) }
                require(temporary.renameTo(coverFile(id)))
                bitmap
            }
            runOnUiThread {
                if (!isDestroyed) result.onSuccess { covers = covers + (id to it) }.onFailure {
                    Toast.makeText(this, "No se pudo importar la portada", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("pendingCoverId", pendingCoverId)
        super.onSaveInstanceState(outState)
    }
    private val prefs by lazy { getSharedPreferences("rickos", MODE_PRIVATE) }
    private val entries get() = Library.entries(nav.section, apps, recent).map { item -> covers[item.id]?.let { item.copy(cover = it) } ?: item }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        recent = prefs.getString("recent", "").orEmpty().split('\n').filter { it.isNotBlank() }
        pendingCoverId = savedInstanceState?.getString("pendingCoverId")
        covers = Library.demos.mapNotNull { item ->
            BitmapFactory.decodeFile(coverFile(item.id).absolutePath)?.let { item.id to it }
        }.toMap()
        refresh()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { handle(Command.BACK) }
        })
        setContent {
            RickOSScreen(nav, entries, onTab = { nav = Navigation(it, Zone.TABS) }, onCard = { index ->
                val wasSelected = nav.zone == Zone.CARDS && nav.index == index
                nav = nav.copy(zone = Zone.CARDS, index = index)
                if (wasSelected) activate()
            }, onAction = { nav = nav.copy(zone = Zone.ACTION); activate() }, onCover = ::chooseCover)
        }
    }
    override fun onResume() { super.onResume(); refresh(); immersive() }
    override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) immersive() }
    private fun immersive() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
    private fun refresh() { apps = Library.apps(this); nav = nav.normalized(entries.size) }
    private fun handle(command: Command) {
        if (command == Command.CONFIRM && nav.zone != Zone.TABS) activate()
        else nav = nav.move(command, entries.size)
    }
    private fun activate() {
        val entry = entries.getOrNull(nav.index) ?: return
        try {
            when (val target = entry.target) {
                is Target.App -> {
                    startActivity(Intent(Intent.ACTION_MAIN).setComponent(target.component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    recent = (listOf(entry.id) + recent.filter { it != entry.id }).take(6)
                    prefs.edit().putString("recent", recent.joinToString("\n")).apply()
                }
                is Target.System -> startActivity(Intent(target.action))
                Target.Refresh -> { refresh(); Toast.makeText(this, "Biblioteca actualizada", Toast.LENGTH_SHORT).show() }
                Target.Demo -> Toast.makeText(this, if (entry.id == "about") "RickOS 0.1.1" else "Biblioteca de demostración · Integración futura", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) { Toast.makeText(this, "No se pudo abrir ${entry.title}", Toast.LENGTH_LONG).show() }
    }
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BUTTON_Y) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) chooseCover()
            return true
        }
        val command = when (event.keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> Command.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> Command.RIGHT
            KeyEvent.KEYCODE_DPAD_UP -> Command.UP
            KeyEvent.KEYCODE_DPAD_DOWN -> Command.DOWN
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_BUTTON_A -> Command.CONFIRM
            KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_ESCAPE -> Command.BACK
            KeyEvent.KEYCODE_BUTTON_L1 -> Command.PREVIOUS_TAB
            KeyEvent.KEYCODE_BUTTON_R1 -> Command.NEXT_TAB
            else -> null
        } ?: return super.dispatchKeyEvent(event)
        if (event.action == KeyEvent.ACTION_DOWN && (event.repeatCount == 0 || command in listOf(Command.LEFT, Command.RIGHT, Command.UP, Command.DOWN))) handle(command)
        return true
    }
    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_MOVE && event.isFromSource(InputDevice.SOURCE_JOYSTICK)) {
            val x = event.getAxisValue(MotionEvent.AXIS_HAT_X).takeIf { kotlin.math.abs(it) > .5f } ?: event.getAxisValue(MotionEvent.AXIS_X)
            val y = event.getAxisValue(MotionEvent.AXIS_HAT_Y).takeIf { kotlin.math.abs(it) > .5f } ?: event.getAxisValue(MotionEvent.AXIS_Y)
            val axis = if (kotlin.math.abs(x) > kotlin.math.abs(y)) { if (x > .65f) 1 else if (x < -.65f) 2 else 0 } else { if (y > .65f) 3 else if (y < -.65f) 4 else 0 }
            if (axis != 0 && axis != lastAxis) handle(listOf(Command.RIGHT, Command.LEFT, Command.DOWN, Command.UP)[axis - 1])
            lastAxis = axis
            return true
        }
        return super.onGenericMotionEvent(event)
    }
}
