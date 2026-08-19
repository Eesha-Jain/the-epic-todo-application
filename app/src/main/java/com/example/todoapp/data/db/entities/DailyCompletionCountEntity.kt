package com.example.todoapp.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_completion_counts")
data class DailyCompletionCountEntity(
    @PrimaryKey val date: String,   // "yyyy-MM-dd"
    val count: Int = 1
)
