package com.parashar.controlinternet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.parashar.controlinternet.ui.screens.HomeScreen
import com.parashar.controlinternet.ui.theme.ControlInternetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Default dark mode theme as requested, with user toggle capability
            var isDarkTheme by remember { mutableStateOf(true) }

            ControlInternetTheme(darkTheme = isDarkTheme) {
                HomeScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}
