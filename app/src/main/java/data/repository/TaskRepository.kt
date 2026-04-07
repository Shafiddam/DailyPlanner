package com.example.dailyplanner.data.repository

import com.example.dailyplanner.data.database.TaskDao
import com.example.dailyplanner.data.database.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    fun getTasksForDay(startOfDay: Long, endOfDay: Long): Flow<List<TaskEntity>> =
        taskDao.getTasksForDay(startOfDay, endOfDay)

    suspend fun addTask(task: TaskEntity) = taskDao.insert(task)

    suspend fun getTaskById(id: Long): TaskEntity? = taskDao.getTaskById(id)

    suspend fun deleteTask(id: Long) = taskDao.deleteTask(id)

    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)

    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()
}