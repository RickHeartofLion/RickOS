package mx.rickos.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.provider.Settings
import androidx.core.graphics.drawable.toBitmap

sealed interface Target {
    data class App(val component: ComponentName) : Target
    data class System(val action: String) : Target
    data object Refresh : Target
    data object Demo : Target
}
data class Entry(val id: String, val title: String, val category: String, val description: String, val mark: String, val accent: Long, val target: Target, val icon: Bitmap? = null, val platform: GamePlatform? = null, val cover: Bitmap? = null)

object Library {
    private val colors = listOf(0xFF3276C7, 0xFF8858BB, 0xFF167F85, 0xFFAA5947, 0xFF4A8067)
    // Peanuts Native is a launch backend, not a physical case format.
    val demos = listOf(
        Entry("demo-fc", "EA Sports FC 27", "SWITCH · PEANUTS NATIVE · DEMO", "Ejemplo de juego compilado. La ejecución individual llega en 0.2.", "FC", colors[0], Target.Demo, platform = GamePlatform.SWITCH),
        Entry("demo-mario", "Super Mario Odyssey", "NINTENDO SWITCH · DEMO", "Caja Switch translúcida con distintivo rojo. Puedes importar una portada local.", "SM", colors[1], Target.Demo, platform = GamePlatform.SWITCH),
        Entry("demo-ps2", "Gran Turismo 4", "PLAYSTATION 2 · DEMO", "Estuche DVD azul con cabecera negra. No representa un juego instalado.", "GT", 0xFF4269B5, Target.Demo, platform = GamePlatform.PS2),
        Entry("demo-psp", "God of War: Chains of Olympus", "PSP · DEMO", "Estuche UMD estrecho con cabecera oscura.", "GOW", 0xFF9A4A36, Target.Demo, platform = GamePlatform.PSP),
        Entry("demo-ds", "Mario Kart DS", "NINTENDO DS · DEMO", "Estuche compacto con franja lateral clara.", "MK", 0xFF457F81, Target.Demo, platform = GamePlatform.DS),
        Entry("demo-3ds", "The Legend of Zelda: Ocarina of Time 3D", "NINTENDO 3DS · DEMO", "Estuche blanco con franja derecha y distintivo 3DS.", "Z", 0xFF9D8240, Target.Demo, platform = GamePlatform.THREE_DS)
    )
    val settings = listOf(
        Entry("home-settings", "Launcher principal", "SISTEMA", "Abre la configuración de Android para elegir RickOS o volver a tu launcher anterior.", "HOME", colors[0], Target.System(Settings.ACTION_HOME_SETTINGS)),
        Entry("android-settings", "Ajustes de Android", "SISTEMA", "Accede a Wi-Fi, Bluetooth, pantalla y demás opciones del dispositivo.", "SYS", colors[2], Target.System(Settings.ACTION_SETTINGS)),
        Entry("refresh", "Actualizar biblioteca", "RICKOS", "Vuelve a detectar las aplicaciones instaladas.", "SYNC", colors[1], Target.Refresh),
        Entry("about", "Acerca de RickOS", "VERSIÓN 0.1.1", "Game Case Edition. Importa portadas locales de prueba; no incluye juegos ni emuladores.", "R", colors[4], Target.Demo)
    )
    val empty = Entry("empty", "Sin aplicaciones", "BIBLIOTECA", "No se encontraron aplicaciones visibles. Actualiza la biblioteca desde Ajustes.", "—", colors[0], Target.Refresh)
    fun apps(context: Context): List<Entry> {
        val pm = context.packageManager
        val categories = listOf(Intent.CATEGORY_LAUNCHER, Intent.CATEGORY_LEANBACK_LAUNCHER)
        @Suppress("DEPRECATION")
        val activities = categories.flatMap { category -> pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(category), 0) }
        return activities.filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName + "/" + it.activityInfo.name }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
            .mapIndexed { index, info ->
                val component = ComponentName(info.activityInfo.packageName, info.activityInfo.name)
                val title = info.loadLabel(pm).toString()
                val bitmap = runCatching { info.loadIcon(pm).toBitmap(112, 112) }.getOrNull()
                Entry(component.flattenToString(), title, "ANDROID · APLICACIÓN", "Abre $title en tu Retroid. Pulsa Home para regresar a RickOS si es tu launcher principal.", title.take(2).uppercase(), colors[index % colors.size], Target.App(component), bitmap)
            }
    }
    fun entries(section: Section, apps: List<Entry>, recent: List<String>): List<Entry> = when(section) {
        Section.HOME -> recent.mapNotNull { id -> apps.firstOrNull { it.id == id } } + demos
        Section.GAMES -> demos
        Section.APPS -> apps.ifEmpty { listOf(empty) }
        Section.SETTINGS -> settings
    }
}
