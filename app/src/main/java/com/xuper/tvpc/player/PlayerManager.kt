package com.xuper.tvpc.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/**
 * Equivale a desktop-media.js de la versión PC.
 * ExoPlayer maneja HLS/TS/MP4 directo, sin relay FFmpeg.
 * Atajos: ±10s, velocidad 0.75x–4x (igual que el player de PC).
 */
class PlayerManager(ctx: Context, onError: (() -> Unit)? = null) {
  val exo: ExoPlayer = ExoPlayer.Builder(ctx).build().apply {
    if (onError != null) {
      addListener(object : Player.Listener {
        override fun onPlayerError(error: PlaybackException) {
          onError()
        }
      })
    }
  }

  fun play(url: String, startMs: Long = 0L) {
    exo.setMediaItem(MediaItem.fromUri(url))
    exo.prepare()
    if (startMs > 0) exo.seekTo(startMs)
    exo.play()
  }

  fun seekBy(deltaMs: Long) {
    exo.seekTo((exo.currentPosition + deltaMs).coerceAtLeast(0L))
  }

  fun setSpeed(speed: Float) {
    exo.playbackParameters = PlaybackParameters(speed)
  }

  fun toggle(): Boolean {
    return if (exo.isPlaying) { exo.pause(); false } else { exo.play(); true }
  }

  fun release() { exo.release() }
}
