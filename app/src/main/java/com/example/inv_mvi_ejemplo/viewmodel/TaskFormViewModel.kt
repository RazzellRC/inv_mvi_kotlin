package com.example.inv_mvi_ejemplo.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.inv_mvi_ejemplo.data.ITaskRepository
import com.example.inv_mvi_ejemplo.data.TaskRepository
import com.example.inv_mvi_ejemplo.model.EstadoTarea
import com.example.inv_mvi_ejemplo.model.Prioridad
import com.example.inv_mvi_ejemplo.mvi.taskform.TaskFormIntent
import com.example.inv_mvi_ejemplo.mvi.taskform.TaskFormState
import java.util.Date
import java.util.UUID

class TaskFormViewModel : ViewModel() {
    private val repository: ITaskRepository = TaskRepository()
    private val _state = MutableLiveData<TaskFormState>()
    val state: LiveData<TaskFormState> = _state

    fun processIntent(intent: TaskFormIntent) {
        when (intent) {
            is TaskFormIntent.AbrirNuevaTarea -> abrirNuevaTarea()
            is TaskFormIntent.AbrirTareaExistente -> abrirTareaExistente(intent.taskId)
            is TaskFormIntent.CambiarTitulo -> cambiarTitulo(intent.titulo)
            is TaskFormIntent.CambiarDescripcion -> cambiarDescripcion(intent.descripcion)
            is TaskFormIntent.CambiarPrioridad -> cambiarPrioridad(intent.prioridad)
            is TaskFormIntent.CambiarFechaLimite -> cambiarFechaLimite(intent.fecha)
            is TaskFormIntent.GuardarTareaClick -> guardarTarea()
        }
    }

    private fun abrirNuevaTarea() {
        _state.value = TaskFormState(
            taskId = null,
            titulo = "",
            descripcion = "",
            prioridad = Prioridad.MEDIA,
            fechaLimite = null,
            isSaving = false,
            errorValidacion = null,
            guardadoExitoso = false
        )
    }

    private fun abrirTareaExistente(taskId: String) {
        val task = repository.getTaskById(taskId)
        task?.let {
            _state.value = TaskFormState(
                taskId = it.id,
                titulo = it.titulo,
                descripcion = it.descripcion,
                prioridad = it.prioridad,
                fechaLimite = it.fechaLimite,
                isSaving = false,
                errorValidacion = null,
                guardadoExitoso = false
            )
        }
    }

    private fun cambiarTitulo(titulo: String) {
        _state.value = _state.value?.copy(titulo = titulo, errorValidacion = null) ?: TaskFormState(titulo = titulo)
    }

    private fun cambiarDescripcion(descripcion: String) {
        _state.value = _state.value?.copy(descripcion = descripcion) ?: TaskFormState(descripcion = descripcion)
    }

    private fun cambiarPrioridad(prioridad: Prioridad) {
        _state.value = _state.value?.copy(prioridad = prioridad) ?: TaskFormState(prioridad = prioridad)
    }

    private fun cambiarFechaLimite(fecha: Date?) {
        _state.value = _state.value?.copy(fechaLimite = fecha) ?: TaskFormState(fechaLimite = fecha)
    }

    private fun guardarTarea() {
        val currentState = _state.value ?: return
        
        if (currentState.titulo.isBlank()) {
            _state.value = currentState.copy(
                errorValidacion = "El título es obligatorio",
                isSaving = false
            )
            return
        }

        _state.value = currentState.copy(isSaving = true, errorValidacion = null)

        val task = com.example.inv_mvi_ejemplo.model.Task(
            id = currentState.taskId ?: UUID.randomUUID().toString(),
            titulo = currentState.titulo.trim(),
            descripcion = currentState.descripcion.trim(),
            prioridad = currentState.prioridad,
            estado = if (currentState.taskId != null) {
                repository.getTaskById(currentState.taskId)?.estado ?: EstadoTarea.PENDIENTE
            } else {
                EstadoTarea.PENDIENTE
            },
            fechaLimite = currentState.fechaLimite
        )

        if (currentState.taskId != null) {
            repository.updateTask(task)
        } else {
            repository.addTask(task)
        }

        _state.value = currentState.copy(
            isSaving = false,
            guardadoExitoso = true
        )
    }
}

