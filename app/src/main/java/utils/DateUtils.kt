package com.example.dailyplanner.utils

import java.util.Calendar

fun Long.toStartEndOfDay(): Pair<Long, Long> {
    val calendar = Calendar.getInstance().apply { timeInMillis = this@toStartEndOfDay }
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val start = calendar.timeInMillis
    calendar.add(Calendar.DAY_OF_MONTH, 1)
    val end = calendar.timeInMillis - 1
    return Pair(start, end)
}