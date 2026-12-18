package app.tocata

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Inicio: carrusel con lo último que sonó y botones grandes a cada sección. */
@Composable
fun HomeScreen(ui: Ui, onSection: (Int) -> Unit, onSettings: () -> Unit, onSearch: () -> Unit) {
    val vm = ui.vm
    val pal = LocalPal.current
    val recent = remember(vm.recents, vm.songs) { vm.recentSongs().take(5) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Tocata", style = Ty.h1, color = pal.ink)
                Text("Tu música, en vinilo", style = Ty.sub, color = pal.muted)
            }
            RoundIcon(Icons.Outlined.Search, "Buscar", onSearch)
            Spacer(Modifier.width(10.dp))
            RoundIcon(Icons.Outlined.Settings, "Configuración", onSettings)
        }

        Spacer(Modifier.height(26.dp))
        Text("Últimas reproducidas", style = Ty.title, color = pal.ink, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(14.dp))

        if (recent.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VinylView(null, false, Modifier.fillMaxWidth(0.5f))
                Spacer(Modifier.height(18.dp))
                Text("Lo último que escuches aparecerá aquí.", style = Ty.sub, color = pal.muted)
            }
        } else {
            val pager = rememberPagerState { recent.size }
            HorizontalPager(
                state = pager,
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),
                pageSize = PageSize.Fixed(220.dp),
                pageSpacing = 16.dp
            ) { i ->
                RecentCard(recent[i]) { ui.play(recent, i) }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Biblioteca", style = Ty.title, color = pal.ink, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(14.dp))

        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                BigButton("Recientes", "${vm.recents.size}", Icons.Outlined.History, Modifier.weight(1f)) { onSection(0) }
                BigButton("Canciones", "${vm.songs.size}", Icons.Outlined.LibraryMusic, Modifier.weight(1f)) { onSection(1) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                BigButton("Álbumes", "${vm.albums.size}", Icons.Outlined.Album, Modifier.weight(1f)) { onSection(2) }
                BigButton("Carpetas", "${vm.folders.size}", Icons.Outlined.Folder, Modifier.weight(1f)) { onSection(3) }
            }
            BigButton(
                "Listas", "${vm.playlists.size + 1}", Icons.AutoMirrored.Outlined.QueueMusic,
                Modifier.fillMaxWidth(), wide = true
            ) { onSection(4) }
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun RecentCard(song: Song, onClick: () -> Unit) {
    val pal = LocalPal.current
    Column(
        Modifier
            .fillMaxWidth()
            .softCard(pal, 22.dp)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Cover(song, Modifier.fillMaxWidth().aspectRatio(1f), px = 420, corner = 16.dp)
        Spacer(Modifier.height(12.dp))
        Text(song.title, style = Ty.row, color = pal.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(song.artist, style = Ty.sub, color = pal.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun BigButton(
    label: String,
    count: String,
    icon: ImageVector,
    modifier: Modifier,
    wide: Boolean = false,
    onClick: () -> Unit
) {
    val pal = LocalPal.current
    val iconBox: @Composable () -> Unit = {
        Box(
            Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(pal.tile),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = pal.ink, modifier = Modifier.size(26.dp)) }
    }
    val texts: @Composable () -> Unit = {
        Column {
            Text(label, style = Ty.title, color = pal.ink)
            Text(count, style = Ty.counter, color = pal.muted)
        }
    }
    val base = modifier.softCard(pal, 20.dp).clickable(onClick = onClick).padding(16.dp)
    if (wide) {
        Row(base, verticalAlignment = Alignment.CenterVertically) {
            iconBox()
            Spacer(Modifier.width(16.dp))
            texts()
        }
    } else {
        Column(base) {
            iconBox()
            Spacer(Modifier.height(16.dp))
            texts()
        }
    }
}
