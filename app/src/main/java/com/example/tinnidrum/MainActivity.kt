package com.example.tinnidrum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.tinnidrum.ui.TinniDrumScreen
import com.example.tinnidrum.ui.TinniDrumViewModel
import com.example.tinnidrum.ui.theme.TinniDrumTheme

class MainActivity : ComponentActivity() {

    private val viewModel: TinniDrumViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.initPreferences(this)
        setContent {
            TinniDrumTheme {
                TinniDrumScreen(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // Note: AudioEngine can continue or pause on activity pause as desired.
        // Pausing on activity destruction is handled by ViewModel.onCleared.
    }
}
