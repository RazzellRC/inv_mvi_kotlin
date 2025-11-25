package com.example.inv_mvi_ejemplo.mvi.taskform

import com.example.inv_mvi_ejemplo.model.Prioridad
import java.util.Date

data class TaskFormState(
    val taskId: String? = null,
    val titulo: String = "",
    val descripcion: String = "",
    val prioridad: Prioridad = Prioridad.MEDIA,
    val fechaLimite: Date? = null,
    val isSaving: Boolean = false,
    val errorValidacion: String? = null,
    val guardadoExitoso: Boolean = false
)

