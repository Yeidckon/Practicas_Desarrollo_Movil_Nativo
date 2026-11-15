# Practica14_GPS

GPS y mapas con OpenStreetMap (OSMdroid). Kotlin + Jetpack Compose.
Paquete: `com.yeidckon.practica14_gps`.

## Funcionalidad
- Permisos de ubicacion en tiempo de ejecucion. Si se deniegan: mensaje con botones "Reintentar" y "Abrir ajustes".
- Latitud y longitud con `FusedLocationProviderClient` (actualizaciones cada 3 s, liberadas al salir).
- Mapa interactivo (OSMdroid) con marcador en la ubicacion obtenida y camara centrada.
- Icono de ubicacion propio en rojo (Vector Asset convertido a Bitmap) con `setPersonIcon` y `setDirectionArrow`.

## Reto
- Room: `MarcadorEntity`, `MarcadorDao` (suspend + `Flow`) y `AppDatabase` (Singleton).
- Toque prolongado en el mapa: guarda el punto en Room y dibuja un marcador.
- Los marcadores persisten al cerrar la app.

## Probar en emulador
1. AVD con Google Play Services.
2. `...` > Location: buscar un lugar y pulsar "Set location".
3. Aceptar el permiso al abrir la app.
4. Mantener presionado sobre el mapa para guardar un marcador.

## Archivos
- `MainActivity.kt`: configuracion de OSMdroid y pantalla.
- `MapaOSMScreen.kt`: permisos, Fused, mapa y marcadores.
- `MarcadorEntity.kt`, `MarcadorDao.kt`, `AppDatabase.kt`: persistencia.
- `res/drawable/ic_ubicacion_roja.xml`, `ic_flecha_roja.xml`: iconos.
