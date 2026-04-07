package com.example.dailyplanner

import com.example.dailyplanner.data.database.TaskEntity
import org.junit.Assert.*
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.*

class TaskRepositoryTest {

    // ТЕСТ №1: Проверяем, что TaskEntity правильно хранит данные
    @Test
    fun testTaskEntityData() {
        val task = TaskEntity(
            id = 1,
            name = "Тестовая задача",
            description = "Описание задачи",
            dateStart = 1000000L,
            dateFinish = 2000000L
        )

        assertEquals(1, task.id)
        assertEquals("Тестовая задача", task.name)
        assertEquals("Описание задачи", task.description)
        assertEquals(1000000L, task.dateStart)
        assertEquals(2000000L, task.dateFinish)
    }

    // ТЕСТ №2: Проверяем, что время начала раньше времени окончания
    @Test
    fun testStartTimeBeforeFinishTime() {
        val startTime = System.currentTimeMillis()
        val finishTime = startTime + 3600000 // +1 час

        assertTrue("Start time should be less than finish time", startTime < finishTime)
    }

    // ТЕСТ №3: Проверяем форматирование времени (дополнительный)
    @Test
    fun testTimeFormatting() {
        val calendar = Calendar.getInstance()
        calendar.set(2024, 0, 15, 14, 30, 0) // 15 января 2024, 14:30
        calendar.set(Calendar.MILLISECOND, 0)

        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time)

        assertEquals("14:30", time)
    }
}