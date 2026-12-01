package com.yeidckon.practica15_notificaciones

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionScreen() {
    val context = LocalContext.current
    var fcmToken by remember { mutableStateOf("Obteniendo token...") }

    LaunchedEffect(Unit) {
        crearCanalNotificacion(context)

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                fcmToken = task.result
                Log.d("FCM_TOKEN", "Tu token es: $fcmToken")
            } else {
                fcmToken = "No se pudo obtener el token. Revisa google-services.json e Internet."
                Log.e("FCM_TOKEN", "Error al obtener token", task.exception)
            }
        }
    }

    var permisoConcedido by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }
    var destinoPendiente by remember { mutableStateOf<String?>(null) }

    val lanzarLocal: (String) -> Unit = { destino ->
        if (destino == "ofertas") {
            mostrarNotificacion(
                context, ID_CANAL, "Fase A · Ofertas",
                "¡Tienes ofertas nuevas! Toca para verlas.", "ofertas"
            )
        } else {
            mostrarNotificacion(
                context, ID_CANAL, "Fase A · Detalle",
                "¡Notificación local exitosa! Toca para abrir el detalle.", "detalle"
            )
        }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            permisoConcedido = granted
            if (granted) destinoPendiente?.let { lanzarLocal(it) }
            else Toast.makeText(context, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
            destinoPendiente = null
        }
    )

    val pedirYLanzar: (String) -> Unit = { destino ->
        if (permisoConcedido) {
            lanzarLocal(destino)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            destinoPendiente = destino
            permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notificaciones y Push FCM") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Fase B: Token
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Fase B · Tu Token de Firebase",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        fcmToken,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("FCM Token", fcmToken))
                        Toast.makeText(context, "Token copiado", Toast.LENGTH_SHORT).show()
                    }) { Text("Copiar token") }
                }
            }

            // Fase A: botones locales
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Fase A · Notificaciones locales",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Button(onClick = { pedirYLanzar("detalle") }) {
                        Text("Lanzar notificación → Detalle")
                    }
                    FilledTonalButton(onClick = { pedirYLanzar("ofertas") }) {
                        Text("Lanzar notificación → Ofertas")
                    }
                }
            }
                    }
    }
}
