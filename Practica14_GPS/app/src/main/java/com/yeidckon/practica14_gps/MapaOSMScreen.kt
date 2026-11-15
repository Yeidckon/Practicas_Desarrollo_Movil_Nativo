package com.yeidckon.practica14_gps

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun MapaOSMScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AppDatabase.get(context).marcadorDao() }
    val marcadores by remember { dao.todos() }.collectAsState(initial = emptyList())
    val marcadoresActuales by rememberUpdatedState(marcadores)

    var permissionGranted by remember { mutableStateOf(false) }
    var denegado by remember { mutableStateOf(false) }
    var ubicacion by remember { mutableStateOf<GeoPoint?>(null) }
    val centrado = remember { booleanArrayOf(false) }

    val permisos = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    // Solicitar permiso de GPS
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        permissionGranted = resultado.values.any { it }
        denegado = !permissionGranted
    }

    // Verificar el permiso al iniciar la aplicación
    LaunchedEffect(Unit) {
        if (permisos.any {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        ) {
            permissionGranted = true
        } else {
            permissionLauncher.launch(permisos)
        }
    }

    // FusedLocationProviderClient: se registra con el permiso y se libera al salir
    DisposableEffect(permissionGranted) {
        if (!permissionGranted) return@DisposableEffect onDispose { }
        val fused = LocationServices.getFusedLocationProviderClient(context)
        val callback = object : LocationCallback() {
            override fun onLocationResult(resultado: LocationResult) {
                resultado.lastLocation?.let { ubicacion = GeoPoint(it.latitude, it.longitude) }
            }
        }
        val peticion = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L).build()
        try {
            fused.requestLocationUpdates(peticion, callback, Looper.getMainLooper())
        } catch (e: SecurityException) {
            denegado = true
        }
        onDispose { fused.removeLocationUpdates(callback) }
    }

    if (denegado) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Permiso de ubicación denegado. El mapa necesita tu ubicación.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { permissionLauncher.launch(permisos) }) { Text("Reintentar") }
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                )
            }) { Text("Abrir ajustes") }
        }
        return
    }

    // Iconos rojos (vector -> Bitmap)
    val iconoPersona = remember { ContextCompat.getDrawable(context, R.drawable.ic_ubicacion_roja)!!.toBitmap(96, 96) }
    val iconoFlecha = remember { ContextCompat.getDrawable(context, R.drawable.ic_flecha_roja)!!.toBitmap(96, 96) }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.OpenTopo)
                tileProvider.clearTileCache()
                setMultiTouchControls(true)
                controller.setZoom(17.0)
                controller.setCenter(GeoPoint(25.7905, -108.9875))

                // Toque prolongado: guarda el punto en Room
                overlays.add(0, MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint?) = false
                    override fun longPressHelper(p: GeoPoint?): Boolean {
                        if (p == null) return false
                        scope.launch {
                            dao.insertar(
                                MarcadorEntity(
                                    latitud = p.latitude,
                                    longitud = p.longitude,
                                    titulo = "Punto ${marcadoresActuales.size + 1}"
                                )
                            )
                        }
                        return true
                    }
                }))
            }
        },
        update = { mapView ->
            if (permissionGranted && mapView.overlays.none { it is MyLocationNewOverlay }) {
                val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
                locationOverlay.setPersonIcon(iconoPersona)
                locationOverlay.setDirectionArrow(iconoPersona, iconoFlecha)
                locationOverlay.enableMyLocation()
                locationOverlay.enableFollowLocation()

                // Obliga a la cámara a viajar a la ubicación en el primer impacto de señal
                locationOverlay.runOnFirstFix {
                    mapView.post {
                        val currentLocation = locationOverlay.myLocation
                        if (currentLocation != null) {
                            mapView.controller.setZoom(17.0)
                            mapView.controller.setCenter(currentLocation)
                        }
                    }
                }
                mapView.overlays.add(locationOverlay)
            }

            // Marcadores: se redibujan desde Room y desde Fused
            mapView.overlays.removeAll { it is Marker }
            marcadores.forEach { m ->
                mapView.overlays.add(Marker(mapView).apply {
                    position = GeoPoint(m.latitud, m.longitud)
                    title = m.titulo
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                })
            }
            ubicacion?.let { u ->
                mapView.overlays.add(Marker(mapView).apply {
                    position = u
                    title = "Tu ubicación: %.5f, %.5f".format(u.latitude, u.longitude)
                    icon = ContextCompat.getDrawable(context, R.drawable.ic_ubicacion_roja)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                })
                if (!centrado[0]) {
                    centrado[0] = true
                    mapView.controller.setZoom(17.0)
                    mapView.controller.animateTo(u)
                }
            }
            mapView.invalidate()
        },
        onRelease = { it.onDetach() }
    )
}
