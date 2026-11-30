package com.sidhant.sikka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.sidhant.sikka.ui.MainScreen
import com.sidhant.sikka.ui.SikkaViewModel
import com.sidhant.sikka.ui.theme.SikkaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SikkaViewModel by viewModels {
        SikkaViewModel.Factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SikkaTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
