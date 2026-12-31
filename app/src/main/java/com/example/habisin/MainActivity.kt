package com.example.habisin

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.habisin.data.api.ApiClient
import com.example.habisin.navigation.HabisinNavHost
import com.example.habisin.ui.theme.HabisinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Desain hanya varian terang: ikon status bar selalu gelap agar terbaca.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        ApiClient.init(applicationContext)
        setContent { HabisinTheme { HabisinNavHost() } }
    }
}
