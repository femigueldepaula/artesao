package com.artesao.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.artesao.app.ui.navigation.ArtesaoApp
import com.artesao.app.ui.theme.ArtesaoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val themePreferences = (application as ArtesaoApplication).container.themePreferences
        setContent {
            val temaAtual by themePreferences.temaAtual.collectAsStateWithLifecycle()
            ArtesaoTheme(layoutTheme = temaAtual) {
                ArtesaoApp()
            }
        }
    }
}
