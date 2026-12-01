# Practica16 - Tareas en segundo plano con WorkManager

Simulador de "Respaldo en la Nube" hecho con Jetpack Compose y WorkManager.

## Qué hace

- `RespaldoWorker` (`CoroutineWorker`) simula un respaldo de 5 segundos y reporta progreso (20% a 100%).
- Al terminar lanza una notificación "Respaldo Completado" y devuelve un mensaje como Output Data.
- La pantalla observa el `WorkInfo` con `getWorkInfoByIdFlow`, así que el estado y la barra se actualizan solos.
- Restricciones configurables desde la interfaz:
  - Red: `NetworkType.CONNECTED` (opcional).
  - Carga: `setRequiresCharging` (opcional).
  - Batería: `setRequiresBatteryNotLow(true)` (siempre).
- Tareas: `OneTimeWorkRequest` (respaldo único), `PeriodicWorkRequest` de 15 minutos con `enqueueUniquePeriodicWork` y cancelación de todas las tareas.

## Configuración

| Dato | Valor |
|---|---|
| `minSdk` | 24 |
| `targetSdk` | 37 |
| `compileSdk` | 37 |
| Package | `com.yeidckon.practica16_segundo_plano` |
| WorkManager | `androidx.work:work-runtime-ktx:2.9.1` |
| Permiso | `android.permission.POST_NOTIFICATIONS` |

La dependencia se declara en `gradle/libs.versions.toml` (`work = "2.9.1"`) y se usa en `app/build.gradle.kts` como `implementation(libs.androidx.work.runtime.ktx)`.

## Cómo ejecutar

1. Abre el proyecto en Android Studio.
2. Espera el Gradle Sync.
3. Ejecuta en un emulador o dispositivo Android 13 o superior.
4. Acepta el permiso de notificaciones al abrir la app.

## Cómo probar

1. **Tarea única:** con ambos interruptores apagados, toca "Iniciar Respaldo Único (OneTime)". La tarjeta pasa de EN EJECUCIÓN a COMPLETADO CON ÉXITO, la barra avanza 20/40/60/80/100 % y aparece la notificación final.
2. **Segundo plano:** inicia un respaldo y cierra la app desde las apps recientes (sin `force-stop`). La notificación debe llegar igual.
3. **Restricción de red:** activa "Requerir conexión a Internet", pon Modo Avión y lanza el respaldo: queda EN ESPERA. Al quitar el Modo Avión arranca solo.
4. **Restricción de carga:** activa "Solo mientras está cargando" y desconecta el cargador (`adb shell dumpsys battery unplug`): queda EN ESPERA. Al conectar corriente (`adb shell dumpsys battery set ac 1` y `set status 2`) arranca y termina. Restaura con `adb shell dumpsys battery reset`.
5. **Periódica y cancelación:** programa el respaldo periódico dos veces (no se duplica) y usa "Cancelar Todas las Tareas".
6. **Logs:** filtra Logcat por la etiqueta `WORK_MANAGER` (o `adb logcat -s WORK_MANAGER`).
