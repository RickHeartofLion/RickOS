package mx.rickos.launcher

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ice = Color(0xFF78B9FF)
private val muted = Color(0xFF9FA8B7)
private val night = Color(0xFF0C1018)

@Composable
fun RickOSScreen(nav: Navigation, entries: List<Entry>, onTab: (Section) -> Unit, onCard: (Int) -> Unit, onAction: () -> Unit, onCover: () -> Unit) {
    val selected = entries.getOrNull(nav.index) ?: entries.firstOrNull() ?: Library.empty
    val accent by animateColorAsState(Color(selected.accent), label = "accent")
    val listState = rememberLazyListState()
    var time by remember { mutableStateOf(clock()) }
    LaunchedEffect(Unit) { while (true) { time = clock(); delay(15000) } }
    LaunchedEffect(nav.section, nav.index, entries.size) {
        if (entries.isNotEmpty()) {
            val index = nav.index.coerceIn(entries.indices)
            val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == index && it.offset >= listState.layoutInfo.viewportStartOffset && it.offset + it.size <= listState.layoutInfo.viewportEndOffset }
            if (!visible) listState.scrollToItem(index)
        }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = ice, background = Color.Black, surface = night, onBackground = Color.White)) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
            val compact = maxHeight < 420.dp
            val pad = if (compact) 22.dp else 34.dp
            val cardSize = (maxHeight * .40f).coerceIn(94.dp, 190.dp)
            Canvas(Modifier.fillMaxSize()) {
                drawRect(brush = Brush.radialGradient(listOf(accent.copy(alpha = .27f), Color.Black), center = Offset(size.width * .80f, size.height * .58f), radius = size.width * .56f))
                for (i in 0..8) {
                    val x = size.width * (.55f + i * .085f)
                    drawLine(accent.copy(alpha = .065f), Offset(x, 0f), Offset(x - size.width * .30f, size.height), strokeWidth = 1.5f)
                }
            }
            Column(Modifier.fillMaxSize().padding(horizontal = pad, vertical = if(compact) 10.dp else 18.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("RICK", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = 1.sp)
                    Text("OS", fontSize = 23.sp, fontWeight = FontWeight.Light, color = ice)
                    Spacer(Modifier.width(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                        Section.entries.forEach { tab ->
                            val active = tab == nav.section
                            Column(Modifier.clip(RoundedCornerShape(6.dp)).background(if (active && nav.zone == Zone.TABS) Color.White.copy(alpha = .13f) else Color.Transparent).clickable { onTab(tab) }.padding(horizontal = 5.dp, vertical = 4.dp)) {
                                Text(tab.label, color = if (active) Color.White else muted, fontSize = if(compact) 13.sp else 15.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
                                Spacer(Modifier.height(4.dp))
                                Box(Modifier.width(if(active) 22.dp else 0.dp).height(2.dp).background(ice))
                            }
                        }
                    }
                    Text(time, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(if(compact) 10.dp else 19.dp))
                Text(when(nav.section) { Section.HOME -> "TU CENTRO DE JUEGO"; Section.GAMES -> "COLECCIÓN · DEMOSTRACIÓN"; Section.APPS -> "APLICACIONES INSTALADAS"; Section.SETTINGS -> "CONFIGURACIÓN" }, color = muted, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom, contentPadding = PaddingValues(end = 6.dp, top = 3.dp, bottom = 3.dp)) {
                    itemsIndexed(entries, key = { _, item -> item.id }) { index, item ->
                        if (item.platform != null) GameCaseCard(item, selected = index == nav.index, focused = index == nav.index && nav.zone == Zone.CARDS, height = cardSize, onClick = { onCard(index) })
                        else Tile(item, selected = index == nav.index, focused = index == nav.index && nav.zone == Zone.CARDS, size = cardSize * .73f, onClick = { onCard(index) })
                    }
                }
                Spacer(Modifier.height(if(compact) 8.dp else 14.dp))
                Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(selected.category, color = ice, fontSize = 10.sp, letterSpacing = 1.7.sp, maxLines = 1)
                        Text(selected.title, color = Color.White, fontSize = if(compact) 25.sp else 36.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        Text(selected.description, color = muted, fontSize = if(compact) 12.sp else 14.sp, maxLines = if(compact) 2 else 3, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(8.dp))
                        val label = when(selected.target) { is Target.App -> "Abrir aplicación"; is Target.System -> "Abrir ajustes"; Target.Refresh -> "Actualizar"; Target.Demo -> "Ver información" }
                        val shape = RoundedCornerShape(24.dp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.clip(shape).background(if(nav.zone == Zone.ACTION) Color.White else Color(0xFF242B36)).border(1.dp, if(nav.zone == Zone.ACTION) ice else Color(0xFF46505E), shape).clickable(onClick = onAction).padding(horizontal = 22.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = if(nav.zone == Zone.ACTION) Color.Black else Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        if (selected.platform != null) {
                            Text("Y · Portada", color = ice, fontSize = 12.sp, maxLines = 1, modifier = Modifier.clip(shape).border(1.dp, ice.copy(alpha = .5f), shape).clickable(onClick = onCover).padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                        }
                    }
                    Spacer(Modifier.width(24.dp))
                    Column(Modifier.widthIn(min = 105.dp, max = 180.dp), horizontalAlignment = Alignment.End) {
                        Text(selected.mark, color = Color.White.copy(alpha = .24f), fontSize = if(compact) 38.sp else 58.sp, fontWeight = FontWeight.Black, maxLines = 1)
                        Text("${nav.index + 1} / ${entries.size}", color = muted, fontSize = 12.sp)
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = .13f))
                Row(Modifier.fillMaxWidth().padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("L1 / R1  Secciones     ✚  Navegar     A  Seleccionar     B  Volver", color = muted, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("RICKOS  /  0.1.1", color = ice, fontSize = 10.sp, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable
private fun Tile(item: Entry, selected: Boolean, focused: Boolean, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val color = Color(item.accent)
    Column(Modifier.width(size), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(size).clip(shape).background(Brush.linearGradient(listOf(color.copy(alpha = if(selected) .75f else .35f), night, Color.Black))).border(if(focused) 3.dp else 1.dp, if(focused) Color.White else if(selected) ice else Color.White.copy(alpha = .16f), shape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
            if(item.icon != null) Image(item.icon.asImageBitmap(), contentDescription = item.title, modifier = Modifier.size(size * .62f))
            else Text(item.mark, fontSize = (size.value * .26f).sp, fontWeight = FontWeight.Black, color = Color.White)
            if(item.id.startsWith("demo-")) Text("DEMO", color = Color.White.copy(alpha = .8f), fontSize = 9.sp, letterSpacing = 1.sp, modifier = Modifier.align(Alignment.BottomStart).padding(8.dp))
        }
        Spacer(Modifier.height(5.dp))
        Text(item.title, fontSize = 11.sp, color = if(selected) Color.White else muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
private fun clock(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
