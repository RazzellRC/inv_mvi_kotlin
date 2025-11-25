package com.example.inv_mvi_ejemplo.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.inv_mvi_ejemplo.databinding.ActivityTaskListBinding
import com.example.inv_mvi_ejemplo.mvi.tasklist.FiltroTarea
import com.example.inv_mvi_ejemplo.mvi.tasklist.TaskListIntent
import com.example.inv_mvi_ejemplo.viewmodel.TaskListViewModel

class TaskListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTaskListBinding
    private lateinit var viewModel: TaskListViewModel
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupViewModel()
        setupRecyclerView()
        setupListeners()
        observeState()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(com.example.inv_mvi_ejemplo.R.string.mis_tareas)
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[TaskListViewModel::class.java]
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            onTaskClick = { task ->
                viewModel.processIntent(TaskListIntent.EditarTareaClick(task))
                val intent = Intent(this, TaskFormActivity::class.java)
                intent.putExtra("TASK_ID", task.id)
                startActivity(intent)
            },
            onCompleteClick = { taskId ->
                viewModel.processIntent(TaskListIntent.CompletarTareaClick(taskId))
            },
            onRevertClick = { taskId ->
                viewModel.processIntent(TaskListIntent.RevertirTareaClick(taskId))
            },
            onDeleteClick = { taskId ->
                viewModel.processIntent(TaskListIntent.EliminarTareaClick(taskId))
            }
        )
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewTasks.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabNuevaTarea.setOnClickListener {
            viewModel.processIntent(TaskListIntent.NuevaTareaClick)
            val intent = Intent(this, TaskFormActivity::class.java)
            startActivity(intent)
        }

        binding.chipTodas.setOnClickListener {
            viewModel.processIntent(TaskListIntent.FiltroCambiado(FiltroTarea.TODAS))
        }

        binding.chipPendientes.setOnClickListener {
            viewModel.processIntent(TaskListIntent.FiltroCambiado(FiltroTarea.PENDIENTES))
        }

        binding.chipCompletadas.setOnClickListener {
            viewModel.processIntent(TaskListIntent.FiltroCambiado(FiltroTarea.COMPLETADAS))
        }

        binding.buttonReintentar.setOnClickListener {
            viewModel.processIntent(TaskListIntent.RefrescarTareas)
        }
    }

    private fun observeState() {
        viewModel.state.observe(this) { state ->
            updateUI(state)
        }
    }

    private fun updateUI(state: com.example.inv_mvi_ejemplo.mvi.tasklist.TaskListState) {
        binding.textResumen.text = "${getString(com.example.inv_mvi_ejemplo.R.string.pendientes)}: ${state.pendientesCount} | ${getString(com.example.inv_mvi_ejemplo.R.string.completadas)}: ${state.completadasCount}"

        when {
            state.isLoading -> {
                binding.progressBar.visibility = View.VISIBLE
                binding.recyclerViewTasks.visibility = View.GONE
                binding.textEmptyState.visibility = View.GONE
                binding.layoutError.visibility = View.GONE
            }
            state.errorMessage != null -> {
                binding.progressBar.visibility = View.GONE
                binding.recyclerViewTasks.visibility = View.GONE
                binding.textEmptyState.visibility = View.GONE
                binding.layoutError.visibility = View.VISIBLE
                binding.textError.text = state.errorMessage
            }
            state.tareas.isEmpty() -> {
                binding.progressBar.visibility = View.GONE
                binding.recyclerViewTasks.visibility = View.GONE
                binding.textEmptyState.visibility = View.VISIBLE
                binding.layoutError.visibility = View.GONE
            }
            else -> {
                binding.progressBar.visibility = View.GONE
                binding.recyclerViewTasks.visibility = View.VISIBLE
                binding.textEmptyState.visibility = View.GONE
                binding.layoutError.visibility = View.GONE
                adapter.submitList(state.tareas)
            }
        }

        binding.chipTodas.isChecked = state.filtroSeleccionado == FiltroTarea.TODAS
        binding.chipPendientes.isChecked = state.filtroSeleccionado == FiltroTarea.PENDIENTES
        binding.chipCompletadas.isChecked = state.filtroSeleccionado == FiltroTarea.COMPLETADAS
    }

    override fun onResume() {
        super.onResume()
        viewModel.processIntent(TaskListIntent.RefrescarTareas)
    }
}

