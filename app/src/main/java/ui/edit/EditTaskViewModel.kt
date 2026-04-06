package com.example.dailyplanner.ui.edit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyplanner.data.database.TaskEntity
import com.example.dailyplanner.data.repository.TaskRepository
import kotlinx.coroutines.launch

class EditTaskViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _task = MutableLiveData<TaskEntity?>()
    val task: LiveData<TaskEntity?> = _task

    fun loadTask(id: Long) {
        viewModelScope.launch {
            _task.value = repository.getTaskById(id)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }
}