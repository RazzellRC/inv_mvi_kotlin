package com.example.inv_mvi_ejemplo.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.inv_mvi_ejemplo.data.ITaskRepository
import com.example.inv_mvi_ejemplo.data.TaskRepository
import com.example.inv_mvi_ejemplo.model.EstadoTarea
import com.example.inv_mvi_ejemplo.model.Task
import com.example.inv_mvi_ejemplo.mvi.tasklist.FiltroTarea
import com.example.inv_mvi_ejemplo.mvi.tasklist.TaskListIntent
import com.example.inv_mvi_ejemplo.mvi.tasklist.TaskListState

class TaskListViewModel : ViewModel() {
    private val repository: ITaskRepository = TaskRepository()
    private val _state = MutableLiveData<TaskListState>()
    val state: LiveData<TaskListState> = _state

    init {
        processIntent(TaskListIntent.CargarTareas)
    }

    fun processIntent(intent: TaskListIntent) {
        when (intent) {
            is TaskListIntent.CargarTareas -> cargarTareas()
            is TaskListIntent.RefrescarTareas -> cargarTareas()
            is TaskListIntent.FiltroCambiado -> aplicarFiltro(intent.filtro)
            is TaskListIntent.CompletarTareaClick -> completarTarea(intent.taskId)
            is TaskListIntent.RevertirTareaClick -> revertirTarea(intent.taskId)
            is TaskListIntent.EliminarTareaClick -> eliminarTarea(intent.taskId)
            is TaskListIntent.NuevaTareaClick -> {}
            is TaskListIntent.EditarTareaClick -> {}
        }
    }

    private fun cargarTareas() {
        _state.value = _state.value?.copy(isLoading = true, errorMessage = null) ?: TaskListState(isLoading = true)
        
        val todasLasTareas = repository.getAllTasks()
        val pendientes = todasLasTareas.count { it.estado == EstadoTarea.PENDIENTE }
        val completadas = todasLasTareas.count { it.estado == EstadoTarea.COMPLETADA }
        
        val tareasFiltradas = aplicarFiltroInterno(todasLasTareas, _state.value?.filtroSeleccionado ?: FiltroTarea.TODAS)
        
        _state.value = TaskListState(
            tareas = tareasFiltradas,
            filtroSeleccionado = _state.value?.filtroSeleccionado ?: FiltroTarea.TODAS,
            isLoading = false,
            errorMessage = null,
            pendientesCount = pendientes,
            completadasCount = completadas
        )
    }

    private fun aplicarFiltro(filtro: FiltroTarea) {
        val todasLasTareas = repository.getAllTasks()
        val tareasFiltradas = aplicarFiltroInterno(todasLasTareas, filtro)
        val pendientes = todasLasTareas.count { it.estado == EstadoTarea.PENDIENTE }
        val completadas = todasLasTareas.count { it.estado == EstadoTarea.COMPLETADA }
        
        _state.value = _state.value?.copy(
            tareas = tareasFiltradas,
            filtroSeleccionado = filtro,
            pendientesCount = pendientes,
            completadasCount = completadas
        ) ?: TaskListState(
            tareas = tareasFiltradas,
            filtroSeleccionado = filtro,
            pendientesCount = pendientes,
            completadasCount = completadas
        )
    }

    private fun aplicarFiltroInterno(tareas: List<Task>, filtro: FiltroTarea): List<Task> {
        return when (filtro) {
            FiltroTarea.TODAS -> tareas
            FiltroTarea.PENDIENTES -> tareas.filter { it.estado == EstadoTarea.PENDIENTE }
            FiltroTarea.COMPLETADAS -> tareas.filter { it.estado == EstadoTarea.COMPLETADA }
        }
    }

    private fun completarTarea(taskId: String) {
        val task = repository.getTaskById(taskId)
        task?.let {
            val taskActualizada = it.copy(estado = EstadoTarea.COMPLETADA)
            repository.updateTask(taskActualizada)
            cargarTareas()
        }
    }

    private fun revertirTarea(taskId: String) {
        val task = repository.getTaskById(taskId)
        task?.let {
            val taskActualizada = it.copy(estado = EstadoTarea.PENDIENTE)
            repository.updateTask(taskActualizada)
            cargarTareas()
        }
    }

    private fun eliminarTarea(taskId: String) {
        repository.deleteTask(taskId)
        cargarTareas()
    }
}

