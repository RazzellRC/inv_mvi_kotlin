package com.example.inv_mvi_ejemplo.mvi.tasklist

import com.example.inv_mvi_ejemplo.model.Task

data class TaskListState(
    val tareas: List<Task> = emptyList(),
    val filtroSeleccionado: FiltroTarea = FiltroTarea.TODAS,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val pendientesCount: Int = 0,
    val completadasCount: Int = 0
)

