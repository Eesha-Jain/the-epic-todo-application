package com.example.todoapp.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "worlds")
data class WorldEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isDefault: Boolean = false,
    val sortOrder: Int = 0
)
