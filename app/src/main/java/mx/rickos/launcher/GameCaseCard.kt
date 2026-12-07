package mx.rickos.launcher

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameCaseCard(item: Entry, selected: Boolean, focused: Boolean, height: Dp, onClick: () -> Unit) {
    val style = PlatformCaseStyle.forPlatform(requireNotNull(item.platform))
    val width = height * style.ratio
    val shape = RoundedCornerShape(5.dp)
    val tilt by animateFloatAsState(if (selected) -4f else 0f, label = "caseTilt")
    val scale by animateFloatAsState(if (selected) 1f else .94f, label = "caseScale")
    val shell = Color(style.shell)
    val edge = Color(style.edge)
    val inset = (height * .023f).coerceIn(2.dp, 5.dp)
    Column(Modifier.width(width + 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(width + 8.dp, height + 8.dp)
            .border(if (focused) 2.dp else 1.dp, if (focused) Color.White else if (selected) Color(0xFF78B9FF) else Color.Transparent, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick).padding(4.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxSize().graphicsLayer { rotationY = tilt; scaleX = scale; scaleY = scale; cameraDistance = 12 * density }
                .shadow(6.dp, shape).clip(shape).background(Brush.horizontalGradient(listOf(edge, shell, edge)))
                .border(1.dp, shell.copy(alpha = .8f), shape).padding(start = inset * 2, end = inset, top = inset, bottom = inset)) {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(2.dp)).background(Color(0xFF141922))) {
                    // Imported artwork is a front cover, not a ROM; the physical shell is separate.
                    // Full covers already carry their platform branding. Never overlay it twice.
                    if (item.cover != null) {
                        Image(item.cover.asImageBitmap(), contentDescription = "Portada de ${item.title}", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                    } else {
                        val accent = Color(item.accent)
                        Canvas(Modifier.fillMaxSize()) {
                            drawRect(Brush.linearGradient(listOf(accent, Color(0xFF101522), Color.Black)))
                            for (i in 1..6) {
                                drawLine(accent.copy(alpha = .35f), Offset(size.width * i / 6, 0f), Offset(0f, size.height * i / 6), strokeWidth = size.width * .012f)
                            }
                            drawCircle(accent.copy(alpha = .23f), size.minDimension * .33f, Offset(size.width * .72f, size.height * .53f))
                        }
                        Column(Modifier.fillMaxSize().padding(horizontal = 5.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(item.mark, fontSize = (height.value * .19f).sp, color = Color.White, fontWeight = FontWeight.Black, maxLines = 1)
                            Text(item.title, fontSize = (height.value * .065f).coerceIn(8f, 12f).sp, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                        when (style.branding) {
                            Branding.CORNER -> Box(Modifier.align(Alignment.TopStart).width(width * .47f).height(height * .22f).background(Color(style.band)), contentAlignment = Alignment.Center) {
                                Text(style.label, fontSize = (height.value * .053f).coerceIn(6f, 10f).sp, lineHeight = (height.value * .057f).sp, fontWeight = FontWeight.Bold, color = Color(style.ink), textAlign = TextAlign.Center)
                            }
                            Branding.TOP -> Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(height * .125f).background(Color(style.band)), contentAlignment = Alignment.Center) {
                                Text(style.label, color = Color(style.ink), fontWeight = FontWeight.Bold, fontSize = (height.value * .069f).coerceIn(8f, 13f).sp, maxLines = 1)
                            }
                            Branding.LEFT, Branding.RIGHT -> Box(Modifier.align(if (style.branding == Branding.LEFT) Alignment.CenterStart else Alignment.CenterEnd).fillMaxHeight().width(width * .17f).background(Color(style.band)), contentAlignment = Alignment.Center) {
                                // Two-letter/number mark stays legible on a compact handheld screen.
                                Text(if (style.branding == Branding.LEFT) "DS" else "3DS", color = Color(style.ink), fontWeight = FontWeight.Black, fontSize = (height.value * .062f).coerceIn(8f, 12f).sp, modifier = Modifier.graphicsLayer { rotationZ = -90f })
                            }
                        }
                        Text("DEMO", modifier = Modifier.align(Alignment.BottomCenter).padding(3.dp), color = Color.White.copy(alpha = .8f), fontSize = 8.sp, letterSpacing = 1.sp)
                    }
                    Box(Modifier.matchParentSize().background(Brush.horizontalGradient(listOf(Color.White.copy(alpha = .18f), Color.Transparent, Color.Transparent, Color.White.copy(alpha = .09f)))))
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(item.title, fontSize = 10.sp, color = if (selected) Color.White else Color(0xFF9FA8B7), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
