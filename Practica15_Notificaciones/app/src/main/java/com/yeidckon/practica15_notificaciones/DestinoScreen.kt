package com.yeidckon.practica15_notificaciones

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinoScreen(
    esOfertas: Boolean,
    titulo: String,
    mensaje: String,
    onVolver: () -> Unit
) {
    val contenedor = if (esOfertas) MaterialTheme.colorScheme.secondaryContainer
    else MaterialTheme.colorScheme.primaryContainer
    val sobreContenedor = if (esOfertas) MaterialTheme.colorScheme.onSecondaryContainer
    else MaterialTheme.colorScheme.onPrimaryContainer

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esOfertas) "Pantalla: Ofertas" else "Pantalla: Detalle") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("← Volver") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = contenedor)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = contenedor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(24.dp)) {
                    Text(
                        "Llegaste por Deep Link",
                        style = MaterialTheme.typography.labelLarge,
                        color = sobreContenedor
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(titulo, style = MaterialTheme.typography.headlineSmall, color = sobreContenedor)
                    Spacer(Modifier.height(8.dp))
                    Text(mensaje, style = MaterialTheme.typography.bodyLarge, color = sobreContenedor)
                }
            }
        }
    }
}
