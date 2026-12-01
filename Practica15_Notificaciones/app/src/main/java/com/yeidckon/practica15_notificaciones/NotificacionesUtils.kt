package com.yeidckon.practica15_notificaciones

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

const val ID_CANAL = "canal_practica_15"

// Claves del Data Payload / Intent
const val EXTRA_DESTINO = "destino"
const val EXTRA_TITULO = "titulo"
const val EXTRA_MENSAJE = "mensaje"

fun crearCanalNotificacion(context: Context, idCanal: String = ID_CANAL) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val canal = NotificationChannel(
            idCanal,
            "Canal Practica 15",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Canal de notificaciones locales y remotas"
        }
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(canal)
    }
}

fun mostrarNotificacion(
    context: Context,
    idCanal: String,
    titulo: String,
    mensaje: String,
    destino: String = "detalle"
) {
    // Sin permiso en Android 13+ no se puede notificar
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) return

    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(EXTRA_DESTINO, destino)
        putExtra(EXTRA_TITULO, titulo)
        putExtra(EXTRA_MENSAJE, mensaje)
    }

    // ID único: evita que Android reutilice los extras de una notificación anterior
    val id = System.currentTimeMillis().toInt()

    val pendingIntent = PendingIntent.getActivity(
        context, id, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notificacion = NotificationCompat.Builder(context, idCanal)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(titulo)
        .setContentText(mensaje)
        .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setColor(0xFF4F8FB8.toInt())
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(id, notificacion)
}
