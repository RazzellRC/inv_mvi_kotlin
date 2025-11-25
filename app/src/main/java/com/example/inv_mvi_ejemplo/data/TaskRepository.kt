package com.example.inv_mvi_ejemplo.data

import com.example.inv_mvi_ejemplo.model.EstadoTarea
import com.example.inv_mvi_ejemplo.model.Prioridad
import com.example.inv_mvi_ejemplo.model.Task
import java.util.Date
import java.util.UUID

interface ITaskRepository {
    fun getAllTasks(): List<Task>
    fun getTaskById(id: String): Task?
    fun addTask(task: Task)
    fun updateTask(task: Task)
    fun deleteTask(id: String)
}

class TaskRepository : ITaskRepository {
    private val tasks = mutableListOf<Task>()

    init {
        tasks.addAll(listOf(
            Task(
                id = UUID.randomUUID().toString(),
                titulo = "Tarea de ejemplo 1",
                descripcion = "Esta es una tarea de ejemplo",
                prioridad = Prioridad.ALTA,
                estado = EstadoTarea.PENDIENTE,
                fechaLimite = Date(System.currentTimeMillis() + 86400000)
            ),
            Task(
                id = UUID.randomUUID().toString(),
                titulo = "Tarea de ejemplo 2",
                descripcion = "Otra tarea de ejemplo",
                prioridad = Prioridad.MEDIA,
                estado = EstadoTarea.COMPLETADA
            )
        ))
    }

    override fun getAllTasks(): List<Task> = tasks.toList()

    override fun getTaskById(id: String): Task? = tasks.find { it.id == id }

    override fun addTask(task: Task) {
        tasks.add(task)
    }

    override fun updateTask(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            tasks[index] = task
        }
    }

    override fun deleteTask(id: String) {
        tasks.removeAll { it.id == id }
    }
}

