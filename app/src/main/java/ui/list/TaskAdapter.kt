package com.example.dailyplanner.ui.list

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.dailyplanner.R
import com.example.dailyplanner.data.database.TaskEntity
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(private val onItemClick: (Long) -> Unit) :
    RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private var tasks = listOf<TaskEntity>()

    fun submitList(list: List<TaskEntity>) {
        tasks = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount() = tasks.size

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val taskTime: TextView = itemView.findViewById(R.id.taskTime)
        private val taskName: TextView = itemView.findViewById(R.id.taskName)

        fun bind(task: TaskEntity) {
            val startTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(task.dateStart))
            val endTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(task.dateFinish))
            taskTime.text = "$startTime - $endTime"
            taskName.text = task.name
            itemView.setOnClickListener { onItemClick(task.id) }
        }
    }
}