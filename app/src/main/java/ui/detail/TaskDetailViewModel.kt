package com.example.dailyplanner.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyplanner.data.database.TaskEntity
import com.example.dailyplanner.data.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskDetailViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _task = MutableLiveData<TaskEntity?>()
    val task: LiveData<TaskEntity?> = _task
    private var currentTaskId: Long = -1

    fun loadTask(id: Long) {
        currentTaskId = id
        viewModelScope.launch {
            _task.value = repository.getTaskById(id)
        }
    }

    fun deleteTask() {
        viewModelScope.launch {
            currentTaskId.let { repository.deleteTask(it) }
        }
    }
}