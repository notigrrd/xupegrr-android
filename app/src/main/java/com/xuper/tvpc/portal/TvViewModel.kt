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
private val PACKS = listOf(
  Triple("mx.m3u", "México", MX_URL),
  Triple("ar.m3u", "Argentina", AR_URL),
  Triple("es.m3u", "España", "https://iptv-org.github.io/iptv/countries/es.m3u"),
  Triple("co.m3u", "Colombia", "https://iptv-org.github.io/iptv/countries/co.m3u"),
  Triple("cl.m3u", "Chile", "https://iptv-org.github.io/iptv/countries/cl.m3u"),
  Triple("tdt.m3u", "TDT", "https://www.tdtchannels.com/lists/tv.m3u8"),
  Triple("spa.m3u", "Español", "https://iptv-org.github.io/iptv/languages/spa.m3u")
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

  init {
    viewModelScope.launch(Dispatchers.IO) {
      _state.value = UiState(channels = bundled(), loading = true)
      refresh()
    }
  }

  private fun bundled(): List<Channel> {
    val am = getApplication<Application>().assets
    val out = ArrayList<Channel>()
    for ((file, label, _) in PACKS) {
      try {
        out += M3uParser.parse(am.open(file).bufferedReader().readText(), label)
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
        for ((_, label, url) in PACKS) {
          try {
            all += M3uParser.parse(fetch(url), label)
          } catch (_: Exception) {
            all += base.filter { it.source == label }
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
