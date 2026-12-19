package com.artesao.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.artesao.app.ui.navigation.ArtesaoApp
import com.artesao.app.ui.theme.ArtesaoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArtesaoTheme {
                ArtesaoApp()
            }
        }
    }
}
