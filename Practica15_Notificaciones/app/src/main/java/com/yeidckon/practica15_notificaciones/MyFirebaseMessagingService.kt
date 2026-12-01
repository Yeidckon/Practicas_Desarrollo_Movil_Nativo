package com.yeidckon.practica15_notificaciones

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "Nuevo token generado: $token")
    }

    // Se ejecuta con la app en primer plano (notification + data),
    // y también en segundo plano si el mensaje es solo data.
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        crearCanalNotificacion(this)

        val data = remoteMessage.data
        val notif = remoteMessage.notification

        if (notif == null && data.isEmpty()) return

        val titulo = notif?.title ?: data[EXTRA_TITULO] ?: "Alerta"
        val mensaje = notif?.body ?: data[EXTRA_MENSAJE] ?: "Tienes datos nuevos"
        val destino = data[EXTRA_DESTINO] ?: "detalle"

        Log.d("FCM_MENSAJE", "titulo=$titulo mensaje=$mensaje destino=$destino")
        mostrarNotificacion(this, ID_CANAL, titulo, mensaje, destino)
    }
}
