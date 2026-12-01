package com.example
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.game.RiftGame
import com.example.ui.screens.RiftScreen
import com.example.ui.theme.EternalRiftTheme
class MainActivity: ComponentActivity() {
 private lateinit var game: RiftGame
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  game=RiftGame(getSharedPreferences("rift_save", MODE_PRIVATE))
  setContent { EternalRiftTheme { RiftScreen(game) } }
 }
 override fun onPause(){ if(::game.isInitialized) game.save(); super.onPause() }
}