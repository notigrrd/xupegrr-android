package com.xuper.tvpc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuper.tvpc.portal.Channel
import com.xuper.tvpc.portal.TvViewModel
import com.xuper.tvpc.portal.catOf
import kotlin.math.abs

private val Tabs = listOf("TV", "Favoritos", "Buscar", "Ajustes")

@Composable
fun AppRoot(vm: TvViewModel, onOpen: (Channel) -> Unit) {
  var tab by remember { mutableStateOf(0) }
  val state by vm.state.collectAsState()
  Scaffold(
    bottomBar = {
      NavigationBar {
        val icons = listOf(Icons.Default.Tv, Icons.Default.Star, Icons.Default.Search, Icons.Default.Settings)
        Tabs.forEachIndexed { i, t ->
          NavigationBarItem(
            selected = tab == i,
            onClick = { tab = i },
            icon = { Icon(icons[i], contentDescription = t) },
            label = { Text(t) }
          )
        }
      }
    }
  ) { pad ->
    Box(Modifier.fillMaxSize().padding(pad)) {
      when (tab) {
        0 -> TvTab(vm, state.channels, state.loading, state.error, onOpen)
        1 -> FavTab(vm, state.channels, onOpen)
        2 -> SearchTab(state.channels, onOpen)
        else -> SettingsTab(vm, state.channels.size)
      }
    }
  }
}

@Composable
private fun TvTab(
  vm: TvViewModel,
  channels: List<Channel>,
  loading: Boolean,
  error: String?,
  onOpen: (Channel) -> Unit
) {
  var cat by remember { mutableStateOf("Todos") }
  val favs by vm.favs.collectAsState()
  val cats = remember(channels) { listOf("Todos") + channels.map(::catOf).distinct().sorted() }
  val list = remember(channels, cat) {
    if (cat == "Todos") channels else channels.filter { catOf(it) == cat }
  }
  Column(Modifier.fillMaxSize()) {
    Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
      Text("XUPEGRR", fontWeight = FontWeight.Black, fontSize = 20.sp)
      Spacer(Modifier.width(8.dp))
      Text("${channels.size} señales", color = Color.Gray, fontSize = 12.sp)
      Spacer(Modifier.weight(1f))
      IconButton(onClick = { vm.refresh() }) { Icon(Icons.Default.Refresh, contentDescription = "Actualizar") }
    }
    LazyRow(Modifier.padding(horizontal = 8.dp)) {
      items(cats) {
        AssistChip(
          onClick = { cat = it },
          label = { Text(it, fontSize = 12.sp) },
          modifier = Modifier.padding(end = 6.dp)
        )
      }
    }
    if (loading && channels.isEmpty()) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
      if (error != null) Text(error, color = Color.Red, modifier = Modifier.padding(8.dp))
      LazyColumn {
        items(list, key = { it.url }) { ch ->
          ChannelRow(ch, isFav = ch.url in favs, onFav = { vm.toggleFav(ch.url) }, onOpen = { onOpen(ch) })
        }
      }
    }
  }
}

@Composable
private fun FavTab(vm: TvViewModel, channels: List<Channel>, onOpen: (Channel) -> Unit) {
  val favs by vm.favs.collectAsState()
  val list = remember(channels, favs) { channels.filter { it.url in favs } }
  Column(Modifier.fillMaxSize().padding(8.dp)) {
    Text("Favoritos (${list.size})", fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Spacer(Modifier.height(8.dp))
    if (list.isEmpty()) Text("Toca la estrella de un canal para fijarlo aquí.", color = Color.Gray)
    LazyColumn {
      items(list, key = { it.url }) { ch ->
        ChannelRow(ch, isFav = true, onFav = { vm.toggleFav(ch.url) }, onOpen = { onOpen(ch) })
      }
    }
  }
}

@Composable
private fun SearchTab(channels: List<Channel>, onOpen: (Channel) -> Unit) {
  var q by remember { mutableStateOf("") }
  val list = remember(channels, q) {
    val s = q.trim().lowercase()
    if (s.isEmpty()) emptyList()
    else channels.filter { it.name.lowercase().contains(s) }.take(100)
  }
  Column(Modifier.fillMaxSize().padding(8.dp)) {
    OutlinedTextField(
      value = q, onValueChange = { q = it },
      label = { Text("Buscar canal (ej. azteca, noticias, sports)") },
      modifier = Modifier.fillMaxWidth(), singleLine = true
    )
    Spacer(Modifier.height(8.dp))
    LazyColumn {
      items(list, key = { it.url }) { ch ->
        ChannelRow(ch, isFav = false, onFav = null, onOpen = { onOpen(ch) })
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTab(vm: TvViewModel, total: Int) {
  val custom by vm.customUrl.collectAsState()
  var draft by remember(custom) { mutableStateOf(custom) }
  Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text("Ajustes Xupegrr", fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Text("$total señales cargadas (México + Argentina + tu lista).", color = Color.Gray)
    OutlinedTextField(
      value = draft, onValueChange = { draft = it },
      label = { Text("Tu M3U personal (URL https)") },
      modifier = Modifier.fillMaxWidth(), singleLine = true
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(onClick = { vm.setCustomUrl(draft) }) { Text("Guardar y cargar") }
      OutlinedButton(onClick = { draft = ""; vm.clearCustom() }) { Text("Quitar") }
    }
    OutlinedButton(onClick = { vm.refresh() }) { Text("Actualizar listas iptv-org") }
    Text("v3.1.100-noupdate · sin bloqueo OTA · listas libres", color = Color.Gray, fontSize = 12.sp)
  }
}

@Composable
fun ChannelRow(ch: Channel, isFav: Boolean, onFav: (() -> Unit)?, onOpen: () -> Unit) {
  Row(
    Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Badge(ch.name)
    Spacer(Modifier.width(10.dp))
    Column(Modifier.weight(1f)) {
      Text(ch.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
      Text(catOf(ch), color = Color.Gray, fontSize = 12.sp, maxLines = 1)
    }
    if (onFav != null) {
      IconButton(onClick = onFav) {
        Icon(
          Icons.Default.Star, contentDescription = "Favorito",
          tint = if (isFav) Color(0xFFFFC107) else Color.Gray
        )
      }
    }
  }
}

@Composable
fun Badge(name: String) {
  val clean = name.uppercase().replace(Regex("[^A-Z0-9Ñ ]"), " ").trim()
  val words = clean.split(Regex("\\s+")).filter { it.isNotEmpty() }
  val init = ((words.getOrNull(0)?.take(1) ?: "T") + (words.getOrNull(1)?.take(1) ?: "")).ifEmpty { "TV" }
  val palettes = listOf(0xFF2563EB, 0xFF0891B2, 0xFF059669, 0xFFD97706, 0xFF9333EA, 0xFFE11D48)
  val bg = palettes[abs(name.hashCode()) % palettes.size]
  Box(
    Modifier.size(46.dp).background(Color(bg), MaterialTheme.shapes.medium),
    contentAlignment = Alignment.Center
  ) { Text(init, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp) }
}
