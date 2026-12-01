# Práctica 17 - Gestor de Tareas Reactivo con MVVM

Aplicación Android nativa desarrollada con **Kotlin** y **Jetpack Compose** (Material 3) que implementa un gestor de tareas reactivo usando la arquitectura **MVVM** y el patrón de **flujo de datos unidireccional (UDF, Unidirectional Data Flow)**.

El objetivo de la práctica es demostrar cómo modelar la interfaz con un único estado inmutable, exponerlo mediante `StateFlow`, observar los cambios respetando el ciclo de vida de la Activity y separar la UI con estado (`Stateful`) de la UI sin estado (`Stateless`).

## Arquitectura

El proyecto se divide en dos capas:

```
com.yeidckon.practica17_arquitectura_mvvm/
  data/
    Tarea.kt                 -> modelo de dominio (id, titulo, completada)
    TareaRepository.kt       -> fuente de datos simulada (delay + posible error)
  presentation/
    TareasUiState.kt         -> estado de la pantalla + estado de carga
    TareasViewModel.kt       -> lógica de negocio y estado mutable interno
    TareasScreen.kt          -> TareasScreen (Stateful) + TareasContenido (Stateless)
  ui/theme/                  -> tema pastel claro/oscuro
  MainActivity.kt            -> punto de entrada, aplica el tema y monta la pantalla
```

### Flujo unidireccional

```
                         eventos (funciones del ViewModel)
      +------------------------------------------------------------+
      |                                                            v
+-----------+   observa StateFlow    +----------------+   actualiza +-----------+
|    UI     | <--------------------- |  ViewModel     | ---------> |  UiState  |
| Compose   |  collectAsStateWith    | (StateFlow)    |   (copy)   | inmutable |
+-----------+    Lifecycle()         +----------------+            +-----------+
                                           |
                                           v
                                   +----------------+
                                   |  Repository    |
                                   |  (data layer)  |
                                   +----------------+
```

- El **estado baja** del `ViewModel` a la UI: la pantalla observa `uiState` con `collectAsStateWithLifecycle()`.
- Los **eventos suben** de la UI al `ViewModel`: la UI solo invoca funciones (`onAgregarTarea`, `onEliminarTarea`, etc.), nunca modifica el estado directamente.
- El `ViewModel` es la única fuente de verdad; produce un nuevo `TareasUiState` inmutable con `copy()` y lo emite por el `StateFlow`.

## Modelado del estado

### `TareasUiState`

Es una `data class` inmutable que contiene todo lo que la pantalla necesita para dibujarse:

| Campo             | Tipo             | Descripción                                   |
|-------------------|------------------|-----------------------------------------------|
| `estadoCarga`     | `EstadoCarga`    | Cargando, Éxito o Error                        |
| `tareas`          | `List<Tarea>`    | Lista completa de tareas                       |
| `filtroActivo`    | `FiltroTarea`    | Todas, Pendientes o Completadas                |
| `textoNuevaTarea` | `String`         | Texto en edición del campo "Nueva tarea"       |

Además incluye propiedades calculadas: `tareasFiltradas`, `totalTareas`, `totalPendientes` y `totalCompletadas`.

### `EstadoCarga`

```kotlin
sealed interface EstadoCarga {
    data object Cargando : EstadoCarga
    data object Exito : EstadoCarga
    data class Error(val mensaje: String) : EstadoCarga
}
```

Se usa una `sealed interface` porque:

- El conjunto de estados posibles está **cerrado y controlado por el compilador**.
- El `when` sobre `estadoCarga` es **exhaustivo**: si se agrega un estado nuevo, el compilador obliga a manejarlo.
- Cada estado puede llevar **datos propios** (por ejemplo, `Error` transporta el mensaje), algo que un simple `enum` no permite.
- Evita estados imposibles (por ejemplo, tener error y éxito al mismo tiempo).

## Estado interno mutable vs estado público

```kotlin
// Estado interno mutable: solo el ViewModel puede escribir
private val _uiState = MutableStateFlow(TareasUiState())

// Estado público: la UI solo puede leer y observar
val uiState: StateFlow<TareasUiState> = _uiState.asStateFlow()
```

- `_uiState` es privado para que nadie fuera del `ViewModel` pueda emitir valores.
- `asStateFlow()` devuelve una vista de **solo lectura** del flujo.
- Las actualizaciones se hacen siempre con `_uiState.update { it.copy(...) }`, generando un nuevo objeto inmutable.
- `collectAsStateWithLifecycle()` convierte el `StateFlow` en estado de Compose y **detiene la recolección** cuando la UI pasa a segundo plano, evitando fugas y trabajo innecesario.

## Elevación de estado (Stateful / Stateless)

- **`TareasScreen` (Stateful):** conoce el `ViewModel`, obtiene el estado y conecta los callbacks. Es el punto donde vive el estado.
- **`TareasContenido` (Stateless):** recibe `uiState` y lambdas por parámetro. No conoce al `ViewModel` ni modifica estado; solo dibuja y notifica eventos. Esto la hace reutilizable, testeable y predecible.
- **`TareaItem`** también es stateless: recibe la tarea y los callbacks de alternar/eliminar.

## Ciclo de vida

El estado sobrevive a la recreación de la Activity (rotación de pantalla, cambio de configuración) porque vive en el `ViewModel`, no en los Composables. Así, el texto a medio escribir y las tareas agregadas se conservan al rotar el dispositivo.

## Reto implementado

1. **Tarjeta de estadísticas derivadas:** se agregaron las propiedades calculadas `totalTareas`, `totalPendientes` y `totalCompletadas` dentro de `TareasUiState`. No se calculan en el Composable: la UI solo las muestra.
2. **Botón "Limpiar completadas":** `TareasViewModel.limpiarCompletadas()` filtra la lista eliminando todas las tareas completadas en una sola operación. La lambda `onLimpiarCompletadas` se eleva desde `TareasScreen` hasta `TareasContenido` y se conecta al `OutlinedButton`.

Además, el tema se cambió a una paleta pastel personalizada (azules y verdes) con variantes clara y oscura, sin colores dinámicos, para que la apariencia sea consistente en todos los dispositivos.

## Configuración del proyecto

- **Package:** `com.yeidckon.practica17_arquitectura_mvvm`
- **minSdk:** 24
- **compileSdk / targetSdk:** 37
- **Kotlin:** 2.2.10
- **Compose BOM:** 2026.02.01
- **Dependencias relevantes:**
  - `androidx.compose.material3`
  - `androidx.compose.material:material-icons-extended` (íconos Add, Delete, Refresh, Warning)
  - `androidx.lifecycle:lifecycle-viewmodel-compose` 2.11.1
  - `androidx.lifecycle:lifecycle-runtime-compose` 2.11.1 (provee `collectAsStateWithLifecycle`)

> Nota: la práctica pedía lifecycle 2.8.7, pero el proyecto ya usaba `lifecycle-runtime-ktx` 2.11.1. Se conservó la versión más nueva para evitar mezclar versiones de la misma familia.

## Cómo ejecutar

1. Abrir el proyecto en Android Studio.
2. Esperar la sincronización de Gradle.
3. Seleccionar un emulador o dispositivo con Android 7.0 (API 24) o superior.
4. Ejecutar `Run 'app'`.

Desde la terminal:

```powershell
# Windows
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Cómo probar (resumen para el video)

1. **UI State (Cargando -> Éxito):** al abrir la app se ve "Cargando tareas..." durante 1.5 s y luego la lista de 3 tareas con la tarjeta `Total: 3 | Pendientes: 2 | Completadas: 1`. El ícono de recarga repite la transición.
2. **Estado de Error y reintento:** el ícono de advertencia simula un fallo del repositorio; se muestra la pantalla de error con el mensaje "No se pudo conectar con el servidor de tareas." y el botón "Reintentar" vuelve a cargar.
3. **Flujo unidireccional:** agregar tareas, marcarlas como completadas, filtrar por Todas/Pendientes/Completadas, eliminar con el ícono de papelera y usar "Limpiar completadas". Las estadísticas se actualizan al instante.
4. **Ciclo de vida:** escribir en el campo sin enviar y rotar el dispositivo; el texto y las tareas se conservan porque el estado vive en el `ViewModel`.

## Entregables

- Código fuente en el repositorio.
- `README.md` con la documentación de la arquitectura.
- Historial de commits separado por avance (dependencias, capa `data`, `UiState` y `ViewModel`, pantalla, reto, tema, README).
