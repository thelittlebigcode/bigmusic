package app.tocata

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player

/** Reproductor completo: un disco LP con la carátula en el centro, girando mientras suena. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlaying(vm: PlayerViewModel, ui: Ui, onClose: () -> Unit) {
    val pal = LocalPal.current
    val s = vm.current
    var showQueue by remember { mutableStateOf(false) }
    var showSpeed by remember { mutableStateOf(false) }
    var showTimer by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val frac = if (vm.durationMs > 0) (vm.positionMs.toFloat() / vm.durationMs).coerceIn(0f, 1f) else 0f
    val timerActive = vm.sleepEnd > System.currentTimeMillis()

    Column(
        Modifier
            .fillMaxSize()
            .background(pal.bg)
            .pointerInput(Unit) {}
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(Icons.Outlined.KeyboardArrowDown, "Cerrar", onClose)
            Text(
                "Reproduciendo", style = Ty.title, color = pal.ink, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            RoundIcon(Icons.AutoMirrored.Outlined.QueueMusic, "Cola", { showQueue = true })
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val d = maxOf(120.dp, minOf(maxWidth, maxHeight - 24.dp))
            VinylView(s, vm.isPlaying, Modifier.size(d), artPx = 600)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            val fav = s != null && vm.isFav(s.key)
            IconButton(onClick = { s?.let { vm.toggleFav(it.key) } }) {
                Icon(
                    if (fav) Icons.Filled.Favorite else Icons.Outlined.Favorite, "Favorito",
                    tint = if (fav) pal.accent else pal.muted
                )
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    s?.title ?: "Nada en reproducción", style = Ty.h2, color = pal.ink,
                    textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    s?.artist ?: "", style = Ty.body, color = pal.muted, textAlign = TextAlign.Center,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreHoriz, "Más opciones", tint = pal.muted) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    MenuItem("Añadir a una lista") { menu = false; s?.let { ui.addToList(listOf(it)) } }
                    MenuItem("Velocidad") { menu = false; showSpeed = true }
                    MenuItem(if (timerActive) "Temporizador (activo)" else "Temporizador") {
                        menu = false
                        vm.refreshState()
                        showTimer = true
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        WaveSeek(frac, seed = s?.key.hashCode(), onSeek = { vm.seekTo(it) })
        Row(Modifier.fillMaxWidth()) {
            Text(formatTime(vm.positionMs), style = Ty.counter, color = pal.ink)
            Spacer(Modifier.weight(1f))
            Text(formatTime(vm.durationMs), style = Ty.counter, color = pal.muted)
        }

        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { vm.toggleShuffle() }) {
                Icon(Icons.Outlined.Shuffle, "Aleatorio", tint = if (vm.shuffle) pal.ink else pal.muted.copy(alpha = 0.6f))
            }
            IconButton(onClick = { vm.previous() }, modifier = Modifier.size(54.dp)) {
                Icon(Icons.Filled.SkipPrevious, "Anterior", tint = pal.ink, modifier = Modifier.size(34.dp))
            }
            Box(
                Modifier
                    .size(74.dp)
                    .shadow(
                        12.dp, CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.15f), spotColor = Color.Black.copy(alpha = 0.30f)
                    )
                    .clip(CircleShape)
                    .background(pal.ink)
                    .clickable { vm.togglePlay() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (vm.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    if (vm.isPlaying) "Pausar" else "Reproducir",
                    tint = pal.onInk, modifier = Modifier.size(38.dp)
                )
            }
            IconButton(onClick = { vm.next() }, modifier = Modifier.size(54.dp)) {
                Icon(Icons.Filled.SkipNext, "Siguiente", tint = pal.ink, modifier = Modifier.size(34.dp))
            }
            IconButton(onClick = { vm.cycleRepeat() }) {
                Icon(
                    if (vm.repeat == Player.REPEAT_MODE_ONE) Icons.Outlined.RepeatOne else Icons.Outlined.Repeat,
                    "Repetir",
                    tint = if (vm.repeat == Player.REPEAT_MODE_OFF) pal.muted.copy(alpha = 0.6f) else pal.ink
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    if (showQueue) {
        ModalBottomSheet(
            onDismissRequest = { showQueue = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = pal.surface,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Text(
                "Cola de reproducción", style = Ty.h2, color = pal.ink,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
            )
            val state = rememberLazyListState(initialFirstVisibleItemIndex = (vm.queueIndex - 2).coerceAtLeast(0))
            LazyColumn(state = state, modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp)) {
                itemsIndexed(vm.queue) { i, q ->
                    val cur = i == vm.queueIndex
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.jumpTo(i) }
                            .padding(start = 22.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Cover(q, Modifier.size(44.dp), px = 100, corner = 12.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                q.title,
                                style = Ty.row.copy(fontWeight = if (cur) FontWeight.ExtraBold else FontWeight.SemiBold),
                                color = pal.ink, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(q.artist, style = Ty.sub, color = pal.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { vm.removeFromQueue(i) }) {
                            Icon(Icons.Outlined.Close, "Quitar de la cola", tint = pal.muted)
                        }
                    }
                }
            }
            Spacer(Modifier.navigationBarsPadding().height(8.dp))
        }
    }

    if (showSpeed) {
        AlertDialog(
            onDismissRequest = { showSpeed = false },
            title = { Text("Velocidad", style = Ty.h2) },
            text = {
                Column {
                    listOf(0.75f, 1f, 1.25f, 1.5f, 2f).forEach { v ->
                        val sel = vm.speed == v
                        TextButton(onClick = { vm.setSpeed(v); showSpeed = false }) {
                            Text(
                                (if (sel) "• " else "") + "${trimSpeed(v)}x",
                                style = Ty.body.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal),
                                color = pal.ink
                            )
                        }
                    }
                }
            },
            confirmButton = { TBtn("Cerrar") { showSpeed = false } },
            containerColor = pal.surface, shape = RoundedCornerShape(22.dp)
        )
    }

    if (showTimer) {
        AlertDialog(
            onDismissRequest = { showTimer = false },
            title = { Text("Apagar en…", style = Ty.h2) },
            text = {
                Column {
                    if (timerActive) {
                        val min = ((vm.sleepEnd - System.currentTimeMillis()) / 60000L) + 1
                        Text("Se detendrá en $min min.", style = Ty.sub, color = pal.muted)
                    }
                    listOf(15, 30, 45, 60, 90).forEach { m ->
                        TBtn("$m minutos") { vm.setSleepTimer(m); showTimer = false }
                    }
                    if (timerActive) TBtn("Desactivar") { vm.setSleepTimer(0); showTimer = false }
                }
            },
            confirmButton = { TBtn("Cerrar") { showTimer = false } },
            containerColor = pal.surface, shape = RoundedCornerShape(22.dp)
        )
    }
}

private fun trimSpeed(v: Float): String = if (v == v.toInt().toFloat()) "${v.toInt()}.0" else "$v"
