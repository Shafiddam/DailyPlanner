package com.example.dailyplanner.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.dailyplanner.R
import com.example.dailyplanner.data.database.TaskDatabase
import com.example.dailyplanner.data.repository.TaskRepository
import com.example.dailyplanner.ui.edit.EditTaskFragment
import java.text.SimpleDateFormat
import java.util.*

class TaskDetailFragment : Fragment() {

    private lateinit var viewModel: TaskDetailViewModel
    private var taskId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        taskId = arguments?.getLong("task_id", -1) ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_task_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvName = view.findViewById<TextView>(R.id.tvDetailName)
        val tvDateTime = view.findViewById<TextView>(R.id.tvDetailDateTime)
        val tvDescription = view.findViewById<TextView>(R.id.tvDetailDescription)
        val btnDelete = view.findViewById<android.widget.Button>(R.id.btnDeleteTask)

        val database = TaskDatabase.getInstance(requireContext())
        val repository = TaskRepository(database.taskDao())
        viewModel = TaskDetailViewModel(repository)

        viewModel.task.observe(viewLifecycleOwner) { task ->
            if (task != null) {
                tvName.text = task.name
                val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                tvDateTime.text = "${dateFormat.format(Date(task.dateStart))} - ${dateFormat.format(Date(task.dateFinish))}"
                tvDescription.text = task.description.ifEmpty { "Нет описания" }
            }
        }

        viewModel.loadTask(taskId)

        val btnEdit = view.findViewById<Button>(R.id.btnEditTask)
        btnEdit.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_container, EditTaskFragment.newInstance(taskId))
                .addToBackStack(null)
                .commit()
        }

        btnDelete.setOnClickListener {
            viewModel.deleteTask()
            Toast.makeText(requireContext(), "Задача удалена", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    companion object {
        fun newInstance(taskId: Long): TaskDetailFragment {
            val fragment = TaskDetailFragment()
            val args = Bundle()
            args.putLong("task_id", taskId)
            fragment.arguments = args
            return fragment
        }
    }
}