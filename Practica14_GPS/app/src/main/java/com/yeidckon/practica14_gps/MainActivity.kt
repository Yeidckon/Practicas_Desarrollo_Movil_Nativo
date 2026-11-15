package com.yeidckon.practica14_gps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ctx = applicationContext
        org.osmdroid.config.Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osmdroid", 0))
        // Firma única para el servidor de mapas
        org.osmdroid.config.Configuration.getInstance().userAgentValue = "Practica14_Yeidckon_UAS/1.0"
        setContent {
            MapaOSMScreen()
        }
    }
}
