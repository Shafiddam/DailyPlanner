package com.example.dailyplanner.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CalendarView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.dailyplanner.R
import com.example.dailyplanner.data.database.TaskDatabase
import com.example.dailyplanner.data.repository.TaskRepository
import com.example.dailyplanner.ui.add.AddTaskFragment
import com.example.dailyplanner.ui.detail.TaskDetailFragment
import com.example.dailyplanner.utils.toStartEndOfDay
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.*

class TaskListFragment : Fragment() {

    private lateinit var viewModel: TaskListViewModel
    private lateinit var adapter: TaskAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var calendarView: CalendarView
    private lateinit var btnToday: Button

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
        btnToday = view.findViewById(R.id.btnToday)

        val database = TaskDatabase.getInstance(requireContext())
        val repository = TaskRepository(database.taskDao())
        viewModel = TaskListViewModel(repository)

        adapter = TaskAdapter { taskId ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TaskDetailFragment.newInstance(taskId))
                .addToBackStack(null)
                .commit()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Кнопка "Сегодня"
        btnToday.setOnClickListener {
            val today = Calendar.getInstance()
            calendarView.date = today.timeInMillis
            val (start, end) = today.timeInMillis.toStartEndOfDay()
            viewModel.loadTasksForDay(start, end)
        }

        // Обработка выбора даты
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance().apply {
                set(year, month, dayOfMonth, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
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

        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            adapter.submitList(tasks)
        }

        // FAB для добавления задачи
        val fabAddTask = view.findViewById<FloatingActionButton>(R.id.fabAddTask)
        fabAddTask.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddTaskFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}