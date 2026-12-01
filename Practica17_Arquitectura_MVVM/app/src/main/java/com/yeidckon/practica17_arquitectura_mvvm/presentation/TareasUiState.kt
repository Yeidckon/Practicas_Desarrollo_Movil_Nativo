package com.yeidckon.practica17_arquitectura_mvvm.presentation

import com.yeidckon.practica17_arquitectura_mvvm.data.Tarea

enum class FiltroTarea(val etiqueta: String) {
    TODAS("Todas"),
    PENDIENTES("Pendientes"),
    COMPLETADAS("Completadas")
}

sealed interface EstadoCarga {
    data object Cargando : EstadoCarga
    data object Exito : EstadoCarga
    data class Error(val mensaje: String) : EstadoCarga
}

data class TareasUiState(
    val estadoCarga: EstadoCarga = EstadoCarga.Cargando,
    val tareas: List<Tarea> = emptyList(),
    val filtroActivo: FiltroTarea = FiltroTarea.TODAS,
    val textoNuevaTarea: String = ""
) {
    // Estados
    val tareasFiltradas: List<Tarea>
        get() = when (filtroActivo) {
            FiltroTarea.TODAS -> tareas
            FiltroTarea.PENDIENTES -> tareas.filter { !it.completada }
            FiltroTarea.COMPLETADAS -> tareas.filter { it.completada }
        }

    // CAMBIO: estadísticas derivadas del reto (no se calculan en el Composable)
    val totalTareas: Int
        get() = tareas.size
    val totalPendientes: Int
        get() = tareas.count { !it.completada }
    val totalCompletadas: Int
        get() = tareas.count { it.completada }
}
