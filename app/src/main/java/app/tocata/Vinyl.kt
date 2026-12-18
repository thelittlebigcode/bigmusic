package app.tocata

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

/**
 * Disco LP. En el centro (la etiqueta) va la carátula de la canción, que gira con el disco
 * mientras suena. Los surcos y el brillo quedan fijos, como la luz sobre un vinilo real.
 */
@Composable
fun VinylView(
    song: Song?,
    playing: Boolean,
    modifier: Modifier = Modifier,
    shadow: Boolean = true,
    artPx: Int = 480
) {
    val pal = LocalPal.current
    var angle by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(playing) {
        if (playing) {
            var last = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                angle = (angle + (now - last) / 1_000_000_000f * 90f) % 360f
                last = now
            }
        }
    }

    val bmp by rememberArt(song, artPx)
    val vinylBlack = Color(0xFF16120F)

    Box(
        modifier
            .aspectRatio(1f)
            .then(
                if (shadow && !pal.dark) Modifier.shadow(
                    18.dp, CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.18f), spotColor = Color.Black.copy(alpha = 0.28f)
                ) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = center
            drawCircle(vinylBlack, r, c)

            // surcos
            var g = r * 0.44f
            while (g < r * 0.97f) {
                drawCircle(Color.White.copy(alpha = 0.05f), g, c, style = Stroke(width = 0.7.dp.toPx()))
                g += r * 0.03f
            }
            // separaciones entre pistas
            drawCircle(Color.White.copy(alpha = 0.10f), r * 0.66f, c, style = Stroke(width = 1.2.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.10f), r * 0.83f, c, style = Stroke(width = 1.2.dp.toPx()))

            // brillo fijo
            val sheen = Brush.sweepGradient(
                0f to Color.Transparent,
                0.07f to Color.White.copy(alpha = 0.16f),
                0.15f to Color.Transparent,
                0.50f to Color.Transparent,
                0.57f to Color.White.copy(alpha = 0.12f),
                0.65f to Color.Transparent,
                1f to Color.Transparent,
                center = c
            )
            drawCircle(sheen, r * 0.97f, c)

            // borde y anillo de la etiqueta (acento)
            drawCircle(Color.White.copy(alpha = 0.10f), r, c, style = Stroke(width = 1.dp.toPx()))
            drawCircle(pal.accent, r * 0.405f, c, style = Stroke(width = 2.dp.toPx()))
        }

        // etiqueta giratoria con la carátula
        Box(
            Modifier
                .fillMaxSize(0.38f)
                .graphicsLayer { rotationZ = angle }
                .clip(CircleShape)
                .background(pal.accent),
            contentAlignment = Alignment.Center
        ) {
            val b = bmp
            if (b != null) {
                val img = remember(b) { b.asImageBitmap() }
                Image(img, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                val mark = pal.onAccent.copy(alpha = 0.75f)
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(mark, size.minDimension * 0.07f, Offset(size.width * 0.5f, size.height * 0.22f))
                }
            }
        }

        // eje central
        Box(Modifier.fillMaxSize(0.05f).background(vinylBlack, CircleShape))
    }
}
