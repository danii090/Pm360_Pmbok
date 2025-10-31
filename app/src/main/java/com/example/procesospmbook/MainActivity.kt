package com.example.procesospmbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.procesospmbook.game.GameScreen
import com.example.procesospmbook.ui.theme.ProcesosPmbookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProcesosPmbookTheme {
                GameScreen() // Aquí llamamos a la pantalla del juego
            }
        }
    }
}
