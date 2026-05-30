package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_logs")
data class DiaryLog(
    @PrimaryKey val dateString: String, // format: "yyyy-MM-dd"
    val summary: String, // 3-sentence summary
    val winOfTheDay: String // single highlight win of the day
)
