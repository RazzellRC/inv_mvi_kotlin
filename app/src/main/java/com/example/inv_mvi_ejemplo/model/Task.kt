package com.example.inv_mvi_ejemplo.model

import java.util.Date

data class Task(
    val id: String,
    val titulo: String,
    val descripcion: String = "",
    val prioridad: Prioridad,
    val estado: EstadoTarea,
    val fechaLimite: Date? = null
)

enum class Prioridad {
    ALTA, MEDIA, BAJA
}

enum class EstadoTarea {
    PENDIENTE, COMPLETADA
}

