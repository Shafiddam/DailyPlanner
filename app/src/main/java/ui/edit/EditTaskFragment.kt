package com.example.dailyplanner.ui.edit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.dailyplanner.R
import com.example.dailyplanner.data.database.TaskDatabase
import com.example.dailyplanner.data.database.TaskEntity
import com.example.dailyplanner.data.repository.TaskRepository
import com.google.android.material.textfield.TextInputEditText
import java.util.*

class EditTaskFragment : Fragment() {

    private lateinit var etName: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var btnSelectDateTime: Button
    private lateinit var tvSelectedDateTime: TextView
    private lateinit var btnSave: Button

    private lateinit var viewModel: EditTaskViewModel
    private var taskId: Long = -1
    private var originalTask: TaskEntity? = null
    private var selectedStartTime: Long = 0
    private var selectedEndTime: Long = 0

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

        etName = view.findViewById(R.id.etTaskName)
        etDescription = view.findViewById(R.id.etTaskDescription)
        btnSelectDateTime = view.findViewById(R.id.btnSelectDateTime)
        tvSelectedDateTime = view.findViewById(R.id.tvSelectedDateTime)
        btnSave = view.findViewById(R.id.btnSaveTask)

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
                selectedEndTime = task.dateFinish

                val calendar = Calendar.getInstance().apply { timeInMillis = task.dateStart }
                tvSelectedDateTime.text = String.format(
                    "Выбрано: %02d.%02d.%04d %02d:%02d",
                    calendar.get(Calendar.DAY_OF_MONTH),
                    calendar.get(Calendar.MONTH) + 1,
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE)
                )
            }
        }

        btnSelectDateTime.setOnClickListener {
            showDateTimePicker()
        }

        btnSave.setOnClickListener {
            saveTask()
        }
    }

    private fun showDateTimePicker() {
        val calendar = Calendar.getInstance()
        if (selectedStartTime != 0L) {
            calendar.timeInMillis = selectedStartTime
        }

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
                        selectedStartTime = startCalendar.timeInMillis
                        selectedEndTime = selectedStartTime + (60 * 60 * 1000)

                        tvSelectedDateTime.text = String.format(
                            "Выбрано: %02d.%02d.%04d %02d:%02d",
                            dayOfMonth, month + 1, year, hourOfDay, minute
                        )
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

    private fun saveTask() {
        val name = etName.text?.toString()?.trim()
        val description = etDescription.text?.toString()?.trim()

        if (name.isNullOrEmpty()) {
            etName.error = "Введите название"
            return
        }

        if (selectedStartTime == 0L) {
            android.widget.Toast.makeText(requireContext(), "Выберите дату и время", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        val updatedTask = TaskEntity(
            id = taskId,
            name = name,
            description = description ?: "",
            dateStart = selectedStartTime,
            dateFinish = selectedEndTime
        )

        viewModel.updateTask(updatedTask)
        android.widget.Toast.makeText(requireContext(), "Задача обновлена!", android.widget.Toast.LENGTH_SHORT).show()
        parentFragmentManager.popBackStack()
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