package com.xuper.tvpc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
          Column {
            Text("XuperTV Android — conecta tu backend en PortalClient.kt")
            HomeScreen()
          }
        }
      }
    }
  }
}

@Composable
fun HomeScreen() {
  // TODO: grid 7 pestañas como ui/ (TV, Destacados, Película, Series, Kids, Anime, Explorar)
  // D-pad: usa focusable() + onKeyEvent como en desktop-controls.js
  Text("Home 7 tabs (TODO: Retrofit home->Title list)")
}
