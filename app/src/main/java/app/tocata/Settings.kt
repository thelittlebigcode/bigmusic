package app.tocata

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(vm: PlayerViewModel, onBack: () -> Unit) {
    val pal = LocalPal.current
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Configuración", onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Paleta de colores", style = Ty.title, color = pal.ink)
            Text(
                "Cada paleta usa 3 colores con la regla 60 / 30 / 10: dominante, secundario y acento.",
                style = Ty.sub, color = pal.muted
            )
            Palettes.forEachIndexed { i, def ->
                PaletteCard(def, selected = i == vm.paletteIndex) { vm.setPalette(i) }
            }

            Spacer(Modifier.height(10.dp))
            Text("Apariencia", style = Ty.title, color = pal.ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Btn("Auto", Icons.Outlined.BrightnessAuto, filled = vm.themeMode == 0, modifier = Modifier.weight(1f)) { vm.setThemeMode(0) }
                Btn("Claro", Icons.Outlined.LightMode, filled = vm.themeMode == 1, modifier = Modifier.weight(1f)) { vm.setThemeMode(1) }
                Btn("Oscuro", Icons.Outlined.DarkMode, filled = vm.themeMode == 2, modifier = Modifier.weight(1f)) { vm.setThemeMode(2) }
            }

            Spacer(Modifier.height(10.dp))
            Text("Biblioteca", style = Ty.title, color = pal.ink)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Incluir videos mp4", style = Ty.row, color = pal.ink)
                    Text("Reproduce el audio de tus videos", style = Ty.sub, color = pal.muted)
                }
                Switch(
                    checked = vm.includeVideo,
                    onCheckedChange = { vm.setIncludeVideo(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = pal.onInk, checkedTrackColor = pal.ink, checkedBorderColor = pal.ink,
                        uncheckedThumbColor = pal.muted, uncheckedTrackColor = pal.tile, uncheckedBorderColor = pal.line
                    )
                )
            }
            Btn("Actualizar biblioteca", Icons.Outlined.Refresh, modifier = Modifier.fillMaxWidth()) { vm.reload() }

            Spacer(Modifier.height(16.dp))
            Text("Tocata 1.0", style = Ty.counterSmall, color = pal.muted)
        }
    }
}

@Composable
private fun PaletteCard(def: PaletteDef, selected: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .softCard(pal, 18.dp)
            .then(if (selected) Modifier.border(2.dp, pal.ink, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(def.name, style = Ty.row, color = pal.ink)
                Text(def.note, style = Ty.sub, color = pal.muted)
            }
            if (selected) Icon(Icons.Outlined.Check, "Seleccionada", tint = pal.ink)
        }
        Spacer(Modifier.height(12.dp))
        // la proporción 60 / 30 / 10 hecha barra
        Row(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp))) {
            Row(Modifier.weight(60f).fillMaxSize().background(def.dominant)) {}
            Row(Modifier.weight(30f).fillMaxSize().background(def.secondary)) {}
            Row(Modifier.weight(10f).fillMaxSize().background(def.accent)) {}
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            Text("60 %", style = Ty.counterSmall, color = pal.muted, modifier = Modifier.weight(60f))
            Text("30 %", style = Ty.counterSmall, color = pal.muted, modifier = Modifier.weight(30f))
            Text("10 %", style = Ty.counterSmall, color = pal.muted, modifier = Modifier.weight(10f))
        }
    }
}
