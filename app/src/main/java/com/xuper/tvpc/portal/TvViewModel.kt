package com.xuper.tvpc.portal

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

val Context.dataStore by preferencesDataStore("xupegrr")
private val KEY_CUSTOM = stringPreferencesKey("custom_m3u")
private val KEY_FAVS = stringSetPreferencesKey("favs")

const val MX_URL = "https://iptv-org.github.io/iptv/countries/mx.m3u"
const val AR_URL = "https://iptv-org.github.io/iptv/countries/ar.m3u"
private data class PackDef(val asset: String, val label: String, val hostingerUrl: String, val upstreamUrl: String)

private val PACKS = listOf(
  PackDef("mx.m3u", "México", "https://tv.elnoti.top/canales_mx.m3u", MX_URL),
  PackDef("ar.m3u", "Argentina", "https://tv.elnoti.top/canales_ar.m3u", AR_URL),
  PackDef("es.m3u", "España", "https://tv.elnoti.top/canales_es.m3u", "https://iptv-org.github.io/iptv/countries/es.m3u"),
  PackDef("co.m3u", "Colombia", "https://tv.elnoti.top/canales_co.m3u", "https://iptv-org.github.io/iptv/countries/co.m3u"),
  PackDef("cl.m3u", "Chile", "https://tv.elnoti.top/canales_cl.m3u", "https://iptv-org.github.io/iptv/countries/cl.m3u"),
  PackDef("tdt.m3u", "TDT", "https://tv.elnoti.top/canales_tdt.m3u", "https://www.tdtchannels.com/lists/tv.m3u8"),
  PackDef("spa.m3u", "Español", "https://tv.elnoti.top/canales_spa.m3u", "https://iptv-org.github.io/iptv/languages/spa.m3u")
)

data class UiState(
  val channels: List<Channel> = emptyList(),
  val loading: Boolean = true,
  val error: String? = null,
  val updatedAt: Long = 0L
)

fun catOf(c: Channel): String = "${c.source} · ${c.group}"

/** Repositorio multi-lista: MX + AR empaquetadas, refresco iptv-org y M3U personalizada. */
class TvViewModel(app: Application) : AndroidViewModel(app) {
  private val _state = MutableStateFlow(UiState())
  val state: StateFlow<UiState> = _state

  val favs: StateFlow<Set<String>> = app.dataStore.data
    .map { it[KEY_FAVS] ?: emptySet() }
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

  val customUrl: StateFlow<String> = app.dataStore.data
    .map { it[KEY_CUSTOM].orEmpty() }
    .stateIn(viewModelScope, SharingStarted.Eagerly, "")

  private var lastErrorRefreshMs = 0L

  init {
    viewModelScope.launch(Dispatchers.IO) {
      // Nivel 1: carga local instantánea (caché o assets empaquetados), 0 peticiones de red al abrir
      _state.value = UiState(channels = bundled(), loading = false)
    }
  }

  fun refreshOnError() {
    val now = System.currentTimeMillis()
    if (now - lastErrorRefreshMs < 6L * 3600_000L) return
    lastErrorRefreshMs = now
    refresh()
  }

  private fun cacheFile(name: String): java.io.File =
    java.io.File(getApplication<Application>().filesDir, "cache_$name")

  private fun bundled(): List<Channel> {
    val am = getApplication<Application>().assets
    val out = ArrayList<Channel>()
    for (p in PACKS) {
      try {
        val cf = cacheFile(p.asset)
        val txt = if (cf.exists() && cf.length() > 32) cf.readText() else am.open(p.asset).bufferedReader().readText()
        out += M3uParser.parse(txt, p.label)
      } catch (_: Exception) {}
    }
    return merge(out)
  }

  private fun fetch(url: String): String {
    val c = (URL(url).openConnection() as HttpURLConnection).apply {
      connectTimeout = 15000; readTimeout = 20000
      setRequestProperty("User-Agent", "Mozilla/5.0 (Xupegrr-Android)")
      instanceFollowRedirects = true
    }
    return c.inputStream.bufferedReader().readText().also { c.disconnect() }
  }

  fun refresh() {
    viewModelScope.launch(Dispatchers.IO) {
      _state.value = _state.value.copy(loading = true, error = null)
      try {
        val all = ArrayList<Channel>()
        val base = bundled()
        for (p in PACKS) {
          // Nivel 2: Hostinger (tv.elnoti.top actualizado por OCI) -> Nivel 3: Upstream directo
          val txt = try {
            fetch(p.hostingerUrl)
          } catch (_: Exception) {
            try { fetch(p.upstreamUrl) } catch (_: Exception) { null }
          }
          if (!txt.isNullOrBlank()) {
            try { cacheFile(p.asset).writeText(txt) } catch (_: Exception) {}
            all += M3uParser.parse(txt, p.label)
          } else {
            all += base.filter { it.source == p.label }
          }
        }
        val custom = customUrl.value.trim()
        if (custom.isNotEmpty()) {
          try {
            all += M3uParser.parse(fetch(custom), "Mi lista")
          } catch (e: Exception) {
            _state.value = _state.value.copy(error = "No se pudo cargar tu M3U: ${e.message}")
          }
        }
        val merged = merge(all.ifEmpty { bundled() })
        _state.value = UiState(channels = merged, loading = false, updatedAt = System.currentTimeMillis())
      } catch (e: Exception) {
        _state.value = _state.value.copy(loading = false, error = e.message ?: "Error de red")
      }
    }
  }

  private fun merge(list: List<Channel>): List<Channel> {
    val seen = LinkedHashMap<String, Channel>()
    for (c in list) seen.putIfAbsent(c.url, c)
    return seen.values.sortedWith(compareBy({ it.source }, { it.group }, { it.name }))
  }

  fun toggleFav(url: String) {
    viewModelScope.launch {
      getApplication<Application>().dataStore.edit {
        val cur = (it[KEY_FAVS] ?: emptySet()).toMutableSet()
        if (!cur.add(url)) cur.remove(url)
        it[KEY_FAVS] = cur
      }
    }
  }

  fun setCustomUrl(url: String) {
    viewModelScope.launch {
      withContext(Dispatchers.IO) {
        getApplication<Application>().dataStore.edit { it[KEY_CUSTOM] = url.trim() }
      }
      refresh()
    }
  }

  fun clearCustom() {
    viewModelScope.launch {
      withContext(Dispatchers.IO) {
        getApplication<Application>().dataStore.edit { it.remove(KEY_CUSTOM) }
      }
      refresh()
    }
  }
}
