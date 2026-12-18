package app.tocata

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Colores de la interfaz en un modo. Siguen la regla 60/30/10:
 * 60 % fondo y tarjetas (dominante), 30 % tinta: texto, botones y barras (secundario), 10 % acento.
 */
class Pal(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val ink: Color,
    val onInk: Color,
    val muted: Color,
    val line: Color,
    val accent: Color,
    val onAccent: Color
)

/** Tono suave para fichas y botones secundarios (como el gris claro de la referencia). */
val Pal.tile: Color get() = lerp(bg, ink, 0.07f)

private fun onColor(c: Color): Color = if (c.luminance() > 0.4f) Color(0xFF1B1511) else Color(0xFFFAF6EE)

/** Una paleta de 3 colores: dominante (60), secundario (30) y acento (10). */
class PaletteDef(
    val name: String,
    val note: String,
    val dominant: Color,
    val secondary: Color,
    val accent: Color
) {
    val light: Pal = Pal(
        dark = false,
        bg = dominant,
        surface = lerp(dominant, Color.White, 0.6f),
        ink = secondary,
        onInk = lerp(dominant, Color.White, 0.6f),
        muted = lerp(secondary, dominant, 0.3f),
        line = lerp(dominant, secondary, 0.14f),
        accent = accent,
        onAccent = onColor(accent)
    )
    val dark: Pal = run {
        val bg = lerp(secondary, Color.Black, 0.6f)
        val surface = lerp(secondary, Color.Black, 0.35f)
        Pal(
            dark = true,
            bg = bg,
            surface = surface,
            ink = dominant,
            onInk = bg,
            muted = lerp(dominant, bg, 0.35f),
            line = lerp(surface, dominant, 0.14f),
            accent = accent,
            onAccent = onColor(accent)
        )
    }
}

private fun c(hex: Long) = Color(0xFF000000 or hex)

val Palettes: List<PaletteDef> = listOf(
    PaletteDef("Crema y mostaza", "Papel antiguo, chocolate y mostaza", c(0xF1E7D3), c(0x3A2B22), c(0xD39A2B)),
    PaletteDef("Menta y coral", "Verde menta, azul petróleo y coral", c(0xE4EBE5), c(0x1F4B4D), c(0xE3704A)),
    PaletteDef("Rosa y burdeos", "Rosa empolvado, burdeos y salvia", c(0xF0E3DB), c(0x5A2434), c(0x7F9D77))
)

val LocalPal = staticCompositionLocalOf { Palettes[0].light }

object Ty {
    val h1 = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
    val h2 = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp)
    val title = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    val label = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp)
    val row = TextStyle(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
    val body = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal)
    val sub = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal)
    val btn = TextStyle(fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
    val counter = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum")
    val counterSmall = TextStyle(fontSize = 12.sp, fontFeatureSettings = "tnum")
}

@Composable
fun isDarkMode(mode: Int): Boolean = when (mode) {
    1 -> false
    2 -> true
    else -> isSystemInDarkTheme()
}

@Composable
fun TocataTheme(paletteIndex: Int, mode: Int, content: @Composable () -> Unit) {
    val dark = isDarkMode(mode)
    val def = Palettes[paletteIndex.coerceIn(0, Palettes.lastIndex)]
    val pal = if (dark) def.dark else def.light
    val scheme = if (dark) {
        darkColorScheme(
            primary = pal.ink, onPrimary = pal.onInk, background = pal.bg, onBackground = pal.ink,
            surface = pal.surface, onSurface = pal.ink, surfaceVariant = pal.line, onSurfaceVariant = pal.muted,
            outline = pal.line, surfaceContainer = pal.surface, surfaceContainerHigh = pal.surface,
            surfaceContainerHighest = pal.surface, surfaceContainerLow = pal.surface,
            surfaceContainerLowest = pal.surface
        )
    } else {
        lightColorScheme(
            primary = pal.ink, onPrimary = pal.onInk, background = pal.bg, onBackground = pal.ink,
            surface = pal.surface, onSurface = pal.ink, surfaceVariant = pal.line, onSurfaceVariant = pal.muted,
            outline = pal.line, surfaceContainer = pal.surface, surfaceContainerHigh = pal.surface,
            surfaceContainerHighest = pal.surface, surfaceContainerLow = pal.surface,
            surfaceContainerLowest = pal.surface
        )
    }
    CompositionLocalProvider(LocalPal provides pal) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
