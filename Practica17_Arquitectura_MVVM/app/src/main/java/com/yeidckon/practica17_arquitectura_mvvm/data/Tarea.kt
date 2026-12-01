package com.yeidckon.practica17_arquitectura_mvvm.data

data class Tarea(
    val id: Int,
    val titulo: String,
    val completada: Boolean = false
)
