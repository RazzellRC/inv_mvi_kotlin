package com.example.inv_mvi_ejemplo.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.inv_mvi_ejemplo.databinding.ActivityTaskFormBinding
import com.example.inv_mvi_ejemplo.model.Prioridad
import com.example.inv_mvi_ejemplo.mvi.taskform.TaskFormIntent
import com.example.inv_mvi_ejemplo.viewmodel.TaskFormViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TaskFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTaskFormBinding
    private lateinit var viewModel: TaskFormViewModel
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupViewModel()
        setupSpinner()
        setupListeners()
        observeState()

        val taskId = intent.getStringExtra("TASK_ID")
        if (taskId != null) {
            viewModel.processIntent(TaskFormIntent.AbrirTareaExistente(taskId))
        } else {
            viewModel.processIntent(TaskFormIntent.AbrirNuevaTarea)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[TaskFormViewModel::class.java]
    }

    private fun setupSpinner() {
        val prioridades = listOf(
            Prioridad.ALTA,
            Prioridad.MEDIA,
            Prioridad.BAJA
        )
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            prioridades.map { getPrioridadString(it) }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPrioridad.adapter = adapter
    }

    private fun getPrioridadString(prioridad: Prioridad): String {
        return when (prioridad) {
            Prioridad.ALTA -> getString(com.example.inv_mvi_ejemplo.R.string.alta)
            Prioridad.MEDIA -> getString(com.example.inv_mvi_ejemplo.R.string.media)
            Prioridad.BAJA -> getString(com.example.inv_mvi_ejemplo.R.string.baja)
        }
    }

    private fun setupListeners() {
        binding.editTextTitulo.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.processIntent(
                    TaskFormIntent.CambiarTitulo(binding.editTextTitulo.text.toString())
                )
            }
        }

        binding.editTextTitulo.setOnEditorActionListener { _, _, _ ->
            viewModel.processIntent(
                TaskFormIntent.CambiarTitulo(binding.editTextTitulo.text.toString())
            )
            false
        }

        binding.editTextDescripcion.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.processIntent(
                    TaskFormIntent.CambiarDescripcion(binding.editTextDescripcion.text.toString())
                )
            }
        }

        binding.spinnerPrioridad.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val prioridad = when (position) {
                    0 -> Prioridad.ALTA
                    1 -> Prioridad.MEDIA
                    else -> Prioridad.BAJA
                }
                viewModel.processIntent(TaskFormIntent.CambiarPrioridad(prioridad))
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })

        binding.buttonFechaLimite.setOnClickListener {
            showDatePicker()
        }

        binding.buttonGuardar.setOnClickListener {
            viewModel.processIntent(
                TaskFormIntent.CambiarTitulo(binding.editTextTitulo.text.toString())
            )
            viewModel.processIntent(
                TaskFormIntent.CambiarDescripcion(binding.editTextDescripcion.text.toString())
            )
            viewModel.processIntent(TaskFormIntent.GuardarTareaClick)
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val currentState = viewModel.state.value
        currentState?.fechaLimite?.let {
            calendar.time = it
        }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }.time
                viewModel.processIntent(TaskFormIntent.CambiarFechaLimite(selectedDate))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun observeState() {
        viewModel.state.observe(this) { state ->
            updateUI(state)
        }
    }

    private fun updateUI(state: com.example.inv_mvi_ejemplo.mvi.taskform.TaskFormState) {
        if (binding.editTextTitulo.text.toString() != state.titulo) {
            binding.editTextTitulo.setText(state.titulo)
        }

        if (binding.editTextDescripcion.text.toString() != state.descripcion) {
            binding.editTextDescripcion.setText(state.descripcion)
        }

        val prioridadIndex = when (state.prioridad) {
            Prioridad.ALTA -> 0
            Prioridad.MEDIA -> 1
            Prioridad.BAJA -> 2
        }
        if (binding.spinnerPrioridad.selectedItemPosition != prioridadIndex) {
            binding.spinnerPrioridad.setSelection(prioridadIndex)
        }

        state.fechaLimite?.let {
            binding.buttonFechaLimite.text = dateFormat.format(it)
        } ?: run {
            binding.buttonFechaLimite.text = getString(com.example.inv_mvi_ejemplo.R.string.fecha_limite)
        }

        if (state.errorValidacion != null) {
            binding.textErrorValidacion.visibility = android.view.View.VISIBLE
            binding.textErrorValidacion.text = state.errorValidacion
        } else {
            binding.textErrorValidacion.visibility = android.view.View.GONE
        }

        binding.buttonGuardar.isEnabled = !state.isSaving
        binding.buttonGuardar.text = if (state.isSaving) {
            getString(com.example.inv_mvi_ejemplo.R.string.guardando)
        } else {
            getString(com.example.inv_mvi_ejemplo.R.string.guardar_tarea)
        }

        if (state.guardadoExitoso) {
            finish()
        }

        supportActionBar?.title = if (state.taskId != null) {
            getString(com.example.inv_mvi_ejemplo.R.string.editar_tarea)
        } else {
            getString(com.example.inv_mvi_ejemplo.R.string.nueva_tarea)
        }
    }
}

