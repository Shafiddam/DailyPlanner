package com.example.dailyplanner.ui.edit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.dailyplanner.R
import com.example.dailyplanner.data.database.TaskDatabase
import com.example.dailyplanner.data.database.TaskEntity
import com.example.dailyplanner.data.repository.TaskRepository
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class EditTaskFragment : Fragment() {

    private lateinit var viewModel: EditTaskViewModel
    private var taskId: Long = -1
    private var originalTask: TaskEntity? = null
    private var selectedStartTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        taskId = arguments?.getLong("task_id", -1) ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_edit_task, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etName = view.findViewById<TextInputEditText>(R.id.etEditTaskName)
        val etDescription = view.findViewById<TextInputEditText>(R.id.etEditTaskDescription)
        val btnSelectDateTime = view.findViewById<Button>(R.id.btnEditSelectDateTime)
        val tvSelectedDateTime = view.findViewById<TextView>(R.id.tvEditSelectedDateTime)
        val btnCancel = view.findViewById<Button>(R.id.btnEditCancel)
        val btnSave = view.findViewById<Button>(R.id.btnEditSave)

        val database = TaskDatabase.getInstance(requireContext())
        val repository = TaskRepository(database.taskDao())
        viewModel = EditTaskViewModel(repository)

        // Загружаем задачу
        viewModel.loadTask(taskId)
        viewModel.task.observe(viewLifecycleOwner) { task ->
            if (task != null) {
                originalTask = task
                etName.setText(task.name)
                etDescription.setText(task.description)
                selectedStartTime = task.dateStart
                val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                tvSelectedDateTime.text = "Текущее: ${dateFormat.format(Date(task.dateStart))} - ${dateFormat.format(Date(task.dateFinish))}"
            }
        }

        btnSelectDateTime.setOnClickListener {
            showDateTimePicker { startTime ->
                selectedStartTime = startTime
                val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                tvSelectedDateTime.text = "Новое: ${dateFormat.format(Date(startTime))} - ${dateFormat.format(Date(startTime + 3600000))}"
            }
        }

        btnCancel.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Введите название"
                return@setOnClickListener
            }

            val updatedTask = TaskEntity(
                id = taskId,
                name = name,
                description = description,
                dateStart = selectedStartTime,
                dateFinish = selectedStartTime + 3600000
            )

            viewModel.updateTask(updatedTask)
            Toast.makeText(requireContext(), "Задача обновлена", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    private fun showDateTimePicker(onDateTimeSelected: (Long) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    requireContext(),
                    { _, hourOfDay, minute ->
                        val startCalendar = Calendar.getInstance().apply {
                            set(year, month, dayOfMonth, hourOfDay, minute, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        onDateTimeSelected(startCalendar.timeInMillis)
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    companion object {
        fun newInstance(taskId: Long): EditTaskFragment {
            val fragment = EditTaskFragment()
            val args = Bundle()
            args.putLong("task_id", taskId)
            fragment.arguments = args
            return fragment
        }
    }
}