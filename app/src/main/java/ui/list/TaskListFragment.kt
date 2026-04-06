package com.example.dailyplanner.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CalendarView
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.dailyplanner.R
import com.example.dailyplanner.data.database.TaskDatabase
import com.example.dailyplanner.data.repository.TaskRepository
import com.example.dailyplanner.ui.add.AddTaskFragment
import com.example.dailyplanner.utils.toStartEndOfDay
import java.util.*
import com.example.dailyplanner.ui.detail.TaskDetailFragment

class TaskListFragment : Fragment() {

    private lateinit var viewModel: TaskListViewModel
    private lateinit var adapter: TaskAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var calendarView: CalendarView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_task_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewTasks)
        calendarView = view.findViewById(R.id.calendarView)

        // Инициализация Room и ViewModel
        val database = TaskDatabase.getInstance(requireContext())
        val repository = TaskRepository(database.taskDao())
        viewModel = TaskListViewModel(repository)

        adapter = TaskAdapter { taskId ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_container, TaskDetailFragment.newInstance(taskId))
                .addToBackStack(null)
                .commit()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Кнопка добавления задачи
        val fabAddTask = view.findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAddTask)
        fabAddTask.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_container, AddTaskFragment())
                .addToBackStack(null)
                .commit()
        }

        // Кнопка "Сегодня"
        val btnToday = view.findViewById<Button>(R.id.btnToday)
        btnToday.setOnClickListener {
            val today = Calendar.getInstance()
            // Устанавливаем дату в календаре
            calendarView.date = today.timeInMillis
            // Загружаем задачи на сегодня
            val (start, end) = today.timeInMillis.toStartEndOfDay()
            viewModel.loadTasksForDay(start, end)
        }

        // Выбор даты в календаре
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance().apply {
                set(year, month, dayOfMonth, 0, 0, 0)
            }
            val (start, end) = calendar.timeInMillis.toStartEndOfDay()
            viewModel.loadTasksForDay(start, end)
        }

        // Загрузить задачи на сегодня
        val today = Calendar.getInstance().run {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            this.timeInMillis.toStartEndOfDay()
        }
        viewModel.loadTasksForDay(today.first, today.second)

        // Наблюдатель за списком задач
        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            adapter.submitList(tasks)
        }
    }
}