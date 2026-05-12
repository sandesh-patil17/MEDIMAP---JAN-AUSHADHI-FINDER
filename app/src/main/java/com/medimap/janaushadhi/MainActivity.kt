package com.medimap.janaushadhi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.medimap.janaushadhi.ui.navigation.AppNavHost
import com.medimap.janaushadhi.ui.theme.JanAushadhiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JanAushadhiTheme {
                AppNavHost()
            }
        }
    }
}
