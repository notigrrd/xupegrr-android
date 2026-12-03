package com.xuper.tvpc.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.exoplayer.ExoPlayer

/**
 * Equivalente a desktop-media.js + desktop-video-intercept.js
 * ExoPlayer ya maneja HLS/TS/MP4 sin ffmpeg-relay.
 * Atajos PC -> Android TV:
 *   F11 -> fullscreen, +/-10s, 0.75x-4x, CC subtítulos
 */
class PlayerManager(ctx: Context) {
  val exo = ExoPlayer.Builder(ctx).build()

  fun play(url: String, startMs: Long = 0) {
    exo.setMediaItem(MediaItem.fromUri(url))
    exo.prepare()
    if (startMs > 0) exo.seekTo(startMs)
    exo.play()
  }

  fun seekBy(deltaMs: Long) {
    exo.seekTo((exo.currentPosition + deltaMs).coerceAtLeast(0))
  }

  fun setSpeed(speed: Float) {
    exo.playbackParameters = PlaybackParameters(speed)
  }

  fun release() { exo.release() }
}
