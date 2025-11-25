package com.example.inv_mvi_ejemplo.mvi.tasklist

import com.example.inv_mvi_ejemplo.model.Task

sealed class TaskListIntent {
    object CargarTareas : TaskListIntent()
    object RefrescarTareas : TaskListIntent()
    data class FiltroCambiado(val filtro: FiltroTarea) : TaskListIntent()
    data class CompletarTareaClick(val taskId: String) : TaskListIntent()
    data class RevertirTareaClick(val taskId: String) : TaskListIntent()
    data class EliminarTareaClick(val taskId: String) : TaskListIntent()
    object NuevaTareaClick : TaskListIntent()
    data class EditarTareaClick(val task: Task) : TaskListIntent()
}

enum class FiltroTarea {
    TODAS, PENDIENTES, COMPLETADAS
}

