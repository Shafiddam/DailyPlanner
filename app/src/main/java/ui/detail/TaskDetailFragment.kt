package com.example.dailyplanner.ui.detail

import android.app.Dialog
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
import com.example.dailyplanner.data.repository.TaskRepository
import com.example.dailyplanner.ui.edit.EditTaskFragment
import com.google.android.material.button.MaterialButton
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
        val btnDelete = view.findViewById<Button>(R.id.btnDeleteTask)

        // 🔥 НАХОДИМ КНОПКУ РЕДАКТИРОВАНИЯ
        val btnEdit = view.findViewById<Button>(R.id.btnEditTask)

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

        // 🔥 КНОПКА РЕДАКТИРОВАНИЯ
        btnEdit.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, EditTaskFragment.newInstance(taskId))
                .addToBackStack(null)
                .commit()
        }

        // 🔥 КНОПКА УДАЛЕНИЯ (с диалогом)
        btnDelete.setOnClickListener {
            showCustomDeleteDialog()
        }
    }

    private fun showCustomDeleteDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_delete_confirm)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val tvMessage = dialog.findViewById<TextView>(R.id.tvDeleteMessage)
        val btnYes = dialog.findViewById<MaterialButton>(R.id.btnDialogYes)
        val btnNo = dialog.findViewById<MaterialButton>(R.id.btnDialogNo)

        tvMessage.text = "«${viewModel.task.value?.name}» будет удалена безвозвратно"

        btnYes.setOnClickListener {
            viewModel.deleteTask()
            Toast.makeText(requireContext(), "Задача удалена", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
            dialog.dismiss()
        }

        btnNo.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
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