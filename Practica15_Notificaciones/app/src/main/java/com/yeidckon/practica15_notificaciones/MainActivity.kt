package com.yeidckon.practica15_notificaciones

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.yeidckon.practica15_notificaciones.ui.theme.Practica15_NotificacionesTheme

class MainActivity : ComponentActivity() {

    private var deepLink by mutableStateOf<DeepLinkData?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        crearCanalNotificacion(this)

        // Solo en el primer arranque (evita re-navegar al rotar la pantalla)
        if (savedInstanceState == null) deepLink = extraerDeepLink(intent)

        setContent {
            Practica15_NotificacionesTheme {
                AppNavegacion(
                    deepLink = deepLink,
                    onDeepLinkConsumido = { deepLink = null }
                )
            }
        }
    }

    // La app ya estaba abierta y el usuario tocó una notificación
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLink = extraerDeepLink(intent)
    }
}
