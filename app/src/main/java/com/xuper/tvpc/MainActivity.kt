package com.xuper.tvpc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.xuper.tvpc.portal.Channel
import com.xuper.tvpc.portal.TvViewModel
import com.xuper.tvpc.ui.AppRoot
import com.xuper.tvpc.ui.PlayerScreen

class MainActivity : ComponentActivity() {
  private val vm: TvViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      MaterialTheme {
        Surface {
          var current by remember { mutableStateOf<Channel?>(null) }
          val ch = current
          if (ch == null) AppRoot(vm, onOpen = { current = it })
          else PlayerScreen(ch, onBack = { current = null }, onStreamError = { vm.refreshOnError() })
        }
      }
    }
  }
}
