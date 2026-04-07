package com.example.dailyplanner.ui.add

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.dailyplanner.data.database.TaskDatabase
import com.example.dailyplanner.data.database.TaskEntity
import com.example.dailyplanner.data.repository.TaskRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.*

class AddTaskFragment : Fragment() {

    private lateinit var viewModel: AddTaskViewModel
    private lateinit var etName: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var tvSelectedDateTime: TextView
    private var selectedStartTime: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // СОЗДАЁМ ВСЕ КОМПОНЕНТЫ КОДОМ (без XML!)

        val scrollView = ScrollView(requireContext())
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        // Поле для названия (с Material дизайном)
        val nameInputLayout = TextInputLayout(requireContext()).apply {
            hint = "Название дела"
            setPadding(0, 0, 0, 16)
        }
        etName = TextInputEditText(requireContext()).apply {
            textSize = 16f
        }
        nameInputLayout.addView(etName)

        // Поле для описания
        val descInputLayout = TextInputLayout(requireContext()).apply {
            hint = "Описание (необязательно)"
            setPadding(0, 0, 0, 16)
        }
        etDescription = TextInputEditText(requireContext()).apply {
            textSize = 16f
            minLines = 3
        }
        descInputLayout.addView(etDescription)

        // Кнопка выбора даты/времени (MaterialButton)
        val btnSelectDateTime = MaterialButton(requireContext()).apply {
            text = "📅 Выбрать дату и время"
            textSize = 14f
            setPadding(32, 16, 32, 16)
            cornerRadius = 30
            backgroundTintList = android.content.res.ColorStateList.valueOf(0xFF2196F3.toInt())
            setTextColor(android.graphics.Color.WHITE)
        }

        // Текст выбранной даты
        tvSelectedDateTime = TextView(requireContext()).apply {
            text = "Дата и время не выбраны"
            textSize = 14f
            setPadding(32, 16, 32, 16)
            gravity = android.view.Gravity.CENTER
            setTextColor(android.graphics.Color.GRAY)
        }

        // Кнопка сохранения (MaterialButton)
        val btnSave = MaterialButton(requireContext()).apply {
            text = "💾 Сохранить задачу"
            textSize = 14f
            setPadding(32, 20, 32, 20)
            cornerRadius = 30
            backgroundTintList = android.content.res.ColorStateList.valueOf(0xFF4CAF50.toInt())
            setTextColor(android.graphics.Color.WHITE)
        }

        // Добавляем всё в layout
        layout.addView(nameInputLayout)
        layout.addView(descInputLayout)
        layout.addView(btnSelectDateTime)
        layout.addView(tvSelectedDateTime)
        layout.addView(btnSave)

        scrollView.addView(layout)

        // Инициализация ViewModel
        val database = TaskDatabase.getInstance(requireContext())
        val repository = TaskRepository(database.taskDao())
        viewModel = AddTaskViewModel(repository)

        // Обработчики нажатий
        btnSelectDateTime.setOnClickListener {
            showDateTimePicker()
        }

        btnSave.setOnClickListener {
            saveTask()
        }

        return scrollView
    }

    private fun showDateTimePicker() {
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
                        selectedStartTime = startCalendar.timeInMillis

                        tvSelectedDateTime.text = String.format(
                            "✅ Выбрано: %02d.%02d.%04d %02d:%02d",
                            dayOfMonth, month + 1, year, hourOfDay, minute
                        )
                        tvSelectedDateTime.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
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
        val name = etName.text.toString().trim()
        val description = etDescription.text.toString().trim()

        if (name.isEmpty()) {
            etName.error = "Введите название"
            return
        }

        if (selectedStartTime == 0L) {
            Toast.makeText(requireContext(), "Выберите дату и время", Toast.LENGTH_SHORT).show()
            return
        }

        val task = TaskEntity(
            name = name,
            description = description,
            dateStart = selectedStartTime,
            dateFinish = selectedStartTime + (60 * 60 * 1000)
        )

        viewModel.addTask(task)
        Toast.makeText(requireContext(), "✅ Задача добавлена!", Toast.LENGTH_SHORT).show()
        parentFragmentManager.popBackStack()
    }
}