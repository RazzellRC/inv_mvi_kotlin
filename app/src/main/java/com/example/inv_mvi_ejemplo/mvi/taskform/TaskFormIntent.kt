package com.example.inv_mvi_ejemplo.mvi.taskform

import com.example.inv_mvi_ejemplo.model.Prioridad
import java.util.Date

sealed class TaskFormIntent {
    object AbrirNuevaTarea : TaskFormIntent()
    data class AbrirTareaExistente(val taskId: String) : TaskFormIntent()
    data class CambiarTitulo(val titulo: String) : TaskFormIntent()
    data class CambiarDescripcion(val descripcion: String) : TaskFormIntent()
    data class CambiarPrioridad(val prioridad: Prioridad) : TaskFormIntent()
    data class CambiarFechaLimite(val fecha: Date?) : TaskFormIntent()
    object GuardarTareaClick : TaskFormIntent()
}

