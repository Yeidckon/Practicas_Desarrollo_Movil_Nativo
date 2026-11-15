# Practica13_SENSORES

Nivel de burbuja con acelerometro. Kotlin + Jetpack Compose. minSdk 24.
Paquete: `com.yeidckon.practica13_sensores`.

## Funcionalidad
- Burbuja que se mueve segun los ejes X e Y del acelerometro (`SensorManager`, `DisposableEffect`).
- Lectura en pantalla de los ejes X, Y y Z.
- Deteccion de sacudida: `sqrt(x² + y² + z²) > 15 m/s²` (reposo = 9.8 m/s²).
- Al sacudir: fondo rojo y texto "¡Sacudida!" durante 1 segundo.

## Ajuste del umbral
Constante `UMBRAL_SACUDIDA` al inicio de `BurbujaScreen.kt`.

## Probar en emulador
1. Run en un AVD.
2. `...` (Extended Controls) > Virtual sensors > Additional sensors.
3. Mover los sliders del acelerometro. Para superar 15 m/s² subir un eje a ~16.
4. Pestana Move: arrastrar el telefono para ver la burbuja.

## Archivos
- `MainActivity.kt`: obtiene `SensorManager` y llama `BurbujaScreen`.
- `BurbujaScreen.kt`: sensor, burbuja, ejes y sacudida.
