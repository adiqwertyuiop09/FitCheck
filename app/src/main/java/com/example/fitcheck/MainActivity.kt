package com.example.fitcheck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.fitcheck.navigation.AppNavGraph
import com.example.fitcheck.ui.theme.FitCheckTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as FitCheckApp).container
        lifecycleScope.launch {
            appContainer.seedDebugDataIfNeeded()
        }

        setContent {
            FitCheckTheme {
                AppNavGraph(appContainer = appContainer)
            }
        }
    }
}
