package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routine_tasks")
data class RoutineTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateString: String, // format: "yyyy-MM-dd"
    val startHour: Int, // 0-23
    val startMinute: Int, // 0-59
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false
)
