package com.example.android.popularmovies2

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.android.popularmovies2.core.designsystem.theme.PopularMoviesTheme
import com.example.android.popularmovies2.ui.PopularMoviesApp
import dagger.hilt.android.AndroidEntryPoint

/** Single Activity: hosts the Compose UI. Navigation lives in [PopularMoviesApp]. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // The app is always dark, so force light status-bar icons; Scaffold insets do the rest.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        setContent {
            PopularMoviesTheme {
                PopularMoviesApp()
            }
        }
    }
}
