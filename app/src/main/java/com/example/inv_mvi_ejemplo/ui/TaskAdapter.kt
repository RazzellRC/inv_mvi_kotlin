package com.example.inv_mvi_ejemplo.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.inv_mvi_ejemplo.R
import com.example.inv_mvi_ejemplo.model.EstadoTarea
import com.example.inv_mvi_ejemplo.model.Prioridad
import com.example.inv_mvi_ejemplo.model.Task
import java.text.SimpleDateFormat
import java.util.Locale

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onCompleteClick: (String) -> Unit,
    private val onRevertClick: (String) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textTitulo: TextView = itemView.findViewById(R.id.textTitulo)
        private val textDescripcion: TextView = itemView.findViewById(R.id.textDescripcion)
        private val textPrioridad: TextView = itemView.findViewById(R.id.textPrioridad)
        private val textFechaLimite: TextView = itemView.findViewById(R.id.textFechaLimite)
        private val checkBoxCompletada: CheckBox = itemView.findViewById(R.id.checkBoxCompletada)
        private val buttonDelete: ImageButton = itemView.findViewById(R.id.buttonDelete)

        fun bind(task: Task) {
            textTitulo.text = task.titulo
            textDescripcion.text = task.descripcion
            textDescripcion.visibility = if (task.descripcion.isBlank()) View.GONE else View.VISIBLE

            val prioridadText = when (task.prioridad) {
                Prioridad.ALTA -> itemView.context.getString(R.string.alta)
                Prioridad.MEDIA -> itemView.context.getString(R.string.media)
                Prioridad.BAJA -> itemView.context.getString(R.string.baja)
            }
            textPrioridad.text = prioridadText

            val prioridadColor = when (task.prioridad) {
                Prioridad.ALTA -> ContextCompat.getColor(itemView.context, R.color.red_high_priority)
                Prioridad.MEDIA -> ContextCompat.getColor(itemView.context, R.color.yellow_medium_priority)
                Prioridad.BAJA -> ContextCompat.getColor(itemView.context, R.color.green_low_priority)
            }
            textPrioridad.setTextColor(prioridadColor)

            task.fechaLimite?.let {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                textFechaLimite.text = dateFormat.format(it)
                textFechaLimite.visibility = View.VISIBLE
            } ?: run {
                textFechaLimite.visibility = View.GONE
            }

            val isCompleted = task.estado == EstadoTarea.COMPLETADA
            checkBoxCompletada.isChecked = isCompleted
            textTitulo.paintFlags = if (isCompleted) {
                textTitulo.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                textTitulo.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
            textTitulo.setTextColor(
                if (isCompleted) ContextCompat.getColor(itemView.context, R.color.green_completed)
                else ContextCompat.getColor(itemView.context, R.color.black)
            )

            itemView.setOnClickListener {
                onTaskClick(task)
            }

            checkBoxCompletada.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    onCompleteClick(task.id)
                } else {
                    onRevertClick(task.id)
                }
            }

            buttonDelete.setOnClickListener {
                onDeleteClick(task.id)
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}

