package com.yeidckon.practica15_notificaciones

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavegacion(
    deepLink: DeepLinkData?,
    onDeepLinkConsumido: () -> Unit
) {
    val navController = rememberNavController()

    // Cada vez que llega un deep link, navegamos automáticamente
    LaunchedEffect(deepLink) {
        deepLink?.let {
            navController.navigate(
                "${it.destino}?titulo=${Uri.encode(it.titulo)}&mensaje=${Uri.encode(it.mensaje)}"
            ) { launchSingleTop = true }
            onDeepLinkConsumido()
        }
    }

    val args = listOf(
        navArgument("titulo") { type = NavType.StringType; defaultValue = "Sin título" },
        navArgument("mensaje") { type = NavType.StringType; defaultValue = "Sin mensaje" }
    )

    NavHost(navController = navController, startDestination = "inicio") {
        composable("inicio") { NotificacionScreen() }

        composable("detalle?titulo={titulo}&mensaje={mensaje}", arguments = args) { entry ->
            DestinoScreen(
                esOfertas = false,
                titulo = entry.arguments?.getString("titulo").orEmpty(),
                mensaje = entry.arguments?.getString("mensaje").orEmpty(),
                onVolver = { navController.popBackStack() }
            )
        }

        composable("ofertas?titulo={titulo}&mensaje={mensaje}", arguments = args) { entry ->
            DestinoScreen(
                esOfertas = true,
                titulo = entry.arguments?.getString("titulo").orEmpty(),
                mensaje = entry.arguments?.getString("mensaje").orEmpty(),
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
