package com.yeidckon.practica15_notificaciones

import android.content.Intent

data class DeepLinkData(val destino: String, val titulo: String, val mensaje: String)

private val DESTINOS_VALIDOS = setOf("detalle", "ofertas")

/**
 * Lee el destino desde:
 *  - Extras del Intent (notificación local, o push en segundo plano con Custom data)
 *  - URI practica15://app/detalle?titulo=...&mensaje=...
 */
fun extraerDeepLink(intent: Intent?): DeepLinkData? {
    if (intent == null) return null
    val uri = intent.data

    val destino = intent.getStringExtra(EXTRA_DESTINO)
        ?: uri?.pathSegments?.firstOrNull()
        ?: return null
    if (destino !in DESTINOS_VALIDOS) return null

    val titulo = intent.getStringExtra(EXTRA_TITULO)
        ?: uri?.getQueryParameter("titulo") ?: "Sin título"
    val mensaje = intent.getStringExtra(EXTRA_MENSAJE)
        ?: uri?.getQueryParameter("mensaje") ?: "Sin mensaje"

    return DeepLinkData(destino, titulo, mensaje)
}
