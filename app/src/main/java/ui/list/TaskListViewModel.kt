package com.example.dailyplanner.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyplanner.data.database.TaskEntity
import com.example.dailyplanner.data.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskListViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _tasks = MutableLiveData<List<TaskEntity>>()
    val tasks: LiveData<List<TaskEntity>> = _tasks

    fun loadTasksForDay(startOfDay: Long, endOfDay: Long) {
        viewModelScope.launch {
            repository.getTasksForDay(startOfDay, endOfDay).collect { taskList ->
                _tasks.postValue(taskList)
            }
        }
    }

    private val _allTasks = MutableLiveData<List<TaskEntity>>()
    val allTasks: LiveData<List<TaskEntity>> = _allTasks

    fun loadAllTasks() {
        viewModelScope.launch {
            repository.getAllTasks().collect { taskList ->
                _allTasks.postValue(taskList)
            }
        }
    }


}