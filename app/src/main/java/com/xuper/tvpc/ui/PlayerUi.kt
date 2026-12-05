package com.xuper.tvpc.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import com.xuper.tvpc.player.PlayerManager
import com.xuper.tvpc.portal.Channel

/** Player a pantalla completa: atrás, ∓10s, velocidad y controles nativos ExoPlayer. */
@Composable
fun PlayerScreen(ch: Channel, onBack: () -> Unit, onStreamError: () -> Unit = {}) {
  val ctx = LocalContext.current
  val mgr = remember(ch.url) { PlayerManager(ctx, onError = onStreamError).also { it.play(ch.url) } }
  val speeds = listOf(0.75f, 1f, 1.25f, 1.5f, 2f, 4f)
  val speed = remember { mutableFloatStateOf(1f) }
  val playing = remember { mutableStateOf(true) }
  BackHandler(onBack = { mgr.release(); onBack() })
  DisposableEffect(ch.url) { onDispose { mgr.release() } }

  Column(Modifier.fillMaxSize()) {
    Row(
      Modifier.fillMaxWidth().padding(4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = { mgr.release(); onBack() }) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
      }
      Text(ch.name, modifier = Modifier.weight(1f), maxLines = 1)
    }
    AndroidView(
      factory = { c ->
        PlayerView(c).apply {
          player = mgr.exo
          useController = true
          layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
          )
        }
      },
      modifier = Modifier.fillMaxWidth().weight(1f)
    )
    Row(
      Modifier.fillMaxWidth().padding(8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Button(onClick = { mgr.seekBy(-10_000) }) { Text("−10s") }
      Button(onClick = { playing.value = mgr.toggle(); }) {
        Text(if (playing.value) "Pausa" else "Play")
      }
      Button(onClick = { mgr.seekBy(10_000) }) { Text("+10s") }
      Button(onClick = {
        val i = (speeds.indexOf(speed.floatValue) + 1) % speeds.size
        speed.floatValue = speeds[i]; mgr.setSpeed(speeds[i])
      }) { Text("${speed.floatValue}x") }
    }
  }
}

/** Fuerza horizontal mientras se ve TV (opcional, se revierte al salir). */
@Composable
fun LockLandscape() {
  val ctx = LocalContext.current
  DisposableEffect(Unit) {
    val a = ctx as? Activity
    val prev = a?.requestedOrientation
    a?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    onDispose { if (prev != null) a?.requestedOrientation = prev }
  }
}
