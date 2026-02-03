package com.example.myapplication.data

import java.util.UUID

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var timesPerDay: Int = 1,
    // yyyy-MM-dd -> completed count
    var history: MutableMap<String, Int> = mutableMapOf()
)

data class MoodEntry(
    val timestamp: Long = System.currentTimeMillis(),
    val emoji: String,
    val note: String = ""
)
