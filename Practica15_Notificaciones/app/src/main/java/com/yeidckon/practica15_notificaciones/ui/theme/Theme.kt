package com.yeidckon.practica15_notificaciones.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = AzulPastel, onPrimary = Color.White,
    primaryContainer = AzulContenedor, onPrimaryContainer = AzulSobreContenedor,
    secondary = VerdePastel, onSecondary = Color.White,
    secondaryContainer = VerdeContenedor, onSecondaryContainer = VerdeSobreContenedor,
    tertiary = CieloPastel, tertiaryContainer = CieloContenedor,
    background = FondoClaro, onBackground = TextoClaro,
    surface = FondoClaro, onSurface = TextoClaro,
    surfaceVariant = SuperficieVarClaro, onSurfaceVariant = TextoVarClaro,
    outline = BordeClaro
)

private val EsquemaOscuro = darkColorScheme(
    primary = AzulOscuro, onPrimary = AzulSobreOscuro,
    primaryContainer = AzulContenedorOscuro, onPrimaryContainer = AzulContenedor,
    secondary = VerdeOscuro, onSecondary = VerdeSobreOscuro,
    secondaryContainer = VerdeContenedorOscuro, onSecondaryContainer = VerdeContenedor,
    tertiary = CieloOscuro,
    background = FondoOscuro, onBackground = TextoOscuro,
    surface = FondoOscuro, onSurface = TextoOscuro,
    surfaceVariant = SuperficieVarOscuro, onSurfaceVariant = TextoVarOscuro,
    outline = BordeOscuro
)

@Composable
fun Practica15_NotificacionesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        content = content
    )
}
