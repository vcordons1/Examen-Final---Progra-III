package com.v1k70r.examenfinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.lifecycle.viewmodel.compose.viewModel
import com.v1k70r.examenfinal.presentation.screens.AlquileresScreen
import com.v1k70r.examenfinal.presentation.viewmodel.HabitacionesViewModel
import com.v1k70r.examenfinal.ui.theme.ExamenFinalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExamenFinalTheme {
                val viewModel: HabitacionesViewModel = viewModel()
                AlquileresScreen(viewModel = viewModel)
            }
        }
    }
}
