package app.tocata

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Tarjeta blanca con sombra suave, como en la referencia. */
fun Modifier.softCard(pal: Pal, radius: Dp = 20.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .shadow(
            if (pal.dark) 0.dp else 6.dp, shape,
            ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.10f)
        )
        .clip(shape)
        .background(pal.surface)
}

/** Carga la carátula de una canción (con caché). */
@Composable
fun rememberArt(song: Song?, px: Int): State<android.graphics.Bitmap?> {
    val ctx = LocalContext.current
    return produceState<android.graphics.Bitmap?>(ArtLoader.cached(song, px), song?.key, px) {
        value = ArtLoader.cached(song, px)
            ?: if (song == null) null else withContext(Dispatchers.IO) { ArtLoader.load(ctx, song, px) }
    }
}

/** Carátula cuadrada con esquinas redondeadas; sin imagen muestra un disco sencillo. */
@Composable
fun Cover(song: Song?, modifier: Modifier = Modifier, px: Int = 200, corner: Dp = 12.dp) {
    val pal = LocalPal.current
    val bmp by rememberArt(song, px)
    Box(
        modifier.clip(RoundedCornerShape(corner)).background(pal.tile),
        contentAlignment = Alignment.Center
    ) {
        val b = bmp
        if (b != null) {
            val img: ImageBitmap = remember(b) { b.asImageBitmap() }
            Image(img, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            val ring = pal.muted.copy(alpha = 0.5f)
            val dot = pal.accent
            Canvas(Modifier.fillMaxSize(0.56f)) {
                val r = size.minDimension / 2f
                drawCircle(ring, r, style = Stroke(width = r * 0.07f))
                drawCircle(ring, r * 0.55f, style = Stroke(width = r * 0.05f))
                drawCircle(dot, r * 0.2f)
            }
        }
    }
}

@Composable
fun RoundIcon(icon: ImageVector, desc: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    Box(
        modifier.size(42.dp).clip(CircleShape).background(pal.tile).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, desc, tint = pal.ink, modifier = Modifier.size(22.dp)) }
}

/** Botón principal (relleno con tinta) o secundario (gris suave). */
@Composable
fun Btn(
    text: String,
    icon: ImageVector? = null,
    filled: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val pal = LocalPal.current
    val fg = if (filled) pal.onInk else pal.ink
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (filled) pal.ink else pal.tile)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = Ty.btn, color = fg)
    }
}

@Composable
fun TBtn(text: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = LocalPal.current.ink)
    ) { Text(text, style = Ty.btn) }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = Ty.label, color = LocalPal.current.muted, modifier = modifier)
}

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    val pal = LocalPal.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoundIcon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", onBack)
        Spacer(Modifier.width(14.dp))
        if (title.isNotEmpty()) {
            Text(
                title, style = Ty.title, color = pal.ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        } else Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}

/** Fila de canción: carátula, título, artista · duración y menú. */
@Composable
fun SongRow(
    song: Song,
    current: Boolean,
    onClick: () -> Unit,
    menu: @Composable (dismiss: () -> Unit) -> Unit
) {
    val pal = LocalPal.current
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 1.dp)
            .clip(RoundedCornerShape(16.dp))
            .then(if (current) Modifier.background(pal.surface) else Modifier)
            .clickable(onClick = onClick)
            .padding(start = 8.dp, end = 0.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.width(3.dp).height(30.dp).clip(RoundedCornerShape(2.dp))
                .background(if (current) pal.accent else Color.Transparent)
        )
        Spacer(Modifier.width(10.dp))
        Cover(song, Modifier.size(48.dp), px = 120, corner = 12.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, style = Ty.row, color = pal.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${song.artist} • ${formatTime(song.durationMs)}",
                style = Ty.sub, color = pal.muted, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Box {
            IconButton(onClick = { open = true }) {
                Icon(Icons.Outlined.MoreHoriz, "Más opciones", tint = pal.muted)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                menu { open = false }
            }
        }
    }
}

@Composable
fun MenuItem(text: String, onClick: () -> Unit) {
    DropdownMenuItem(text = { Text(text, style = Ty.body, color = LocalPal.current.ink) }, onClick = onClick)
}

/**
 * Barra de progreso con forma de onda (decorativa, generada a partir de la canción).
 * La parte reproducida va en tinta; arrastra o toca para buscar.
 */
@Composable
fun WaveSeek(progress: Float, seed: Int, onSeek: (Float) -> Unit, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    var drag by remember { mutableStateOf<Float?>(null) }
    val seek by rememberUpdatedState(onSeek)
    val shown = (drag ?: progress).coerceIn(0f, 1f)
    val s = (seed and 0xFFFF) / 1000f
    Canvas(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .pointerInput(Unit) {
                detectTapGestures { off -> seek((off.x / size.width).coerceIn(0f, 1f)) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { off -> drag = (off.x / size.width).coerceIn(0f, 1f) },
                    onDragEnd = {
                        drag?.let { seek(it) }
                        drag = null
                    },
                    onDragCancel = { drag = null },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        drag = (change.position.x / size.width).coerceIn(0f, 1f)
                    }
                )
            }
    ) {
        val step = 5.dp.toPx()
        val bw = 2.5.dp.toPx()
        val n = (size.width / step).toInt().coerceAtLeast(1)
        val cy = size.height / 2f
        for (i in 0 until n) {
            val x = i * step + bw / 2f
            val a = abs(sin(i * 0.55f + s) * cos(i * 0.21f + s * 0.7f)) + 0.35f * abs(sin(i * 1.7f + s))
            val env = 0.22f + 0.78f * sin((PI * (i + 0.5f) / n).toFloat())
            val hh = size.height * (0.10f + 0.90f * a.coerceIn(0f, 1f)) * env
            val played = (i.toFloat() / n) < shown
            drawLine(
                if (played) pal.ink else pal.muted.copy(alpha = 0.35f),
                Offset(x, cy - hh / 2f), Offset(x, cy + hh / 2f), bw, StrokeCap.Round
            )
        }
    }
}
