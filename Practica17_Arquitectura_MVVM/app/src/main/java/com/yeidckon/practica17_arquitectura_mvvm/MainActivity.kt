package com.yeidckon.practica17_arquitectura_mvvm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yeidckon.practica17_arquitectura_mvvm.presentation.TareasScreen
import com.yeidckon.practica17_arquitectura_mvvm.ui.theme.Practica17_Arquitectura_MVVMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // CAMBIO: en lugar de MaterialTheme pelado, se usa el tema pastel del proyecto
            Practica17_Arquitectura_MVVMTheme {
                TareasScreen()
            }
        }
    }
}
