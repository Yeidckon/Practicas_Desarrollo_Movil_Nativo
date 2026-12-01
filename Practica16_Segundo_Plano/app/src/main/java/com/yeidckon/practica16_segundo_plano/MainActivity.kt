package com.yeidckon.practica16_segundo_plano

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yeidckon.practica16_segundo_plano.ui.theme.Practica16_Segundo_PlanoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // CAMBIO: se envuelve en el tema pastel (azules y verdes)
            Practica16_Segundo_PlanoTheme {
                WorkManagerScreen()
            }
        }
    }
}
