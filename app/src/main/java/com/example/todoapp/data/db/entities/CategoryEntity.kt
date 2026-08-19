package com.example.todoapp.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = WorldEntity::class,
            parentColumns = ["id"],
            childColumns = ["worldId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["worldId"])]
)
data class CategoryEntity(
    @PrimaryKey val id: String,
    val worldId: String,
    val name: String,
    val colorSwatch: Int = 0,   // 0-11 index into fixed palette
    val sortOrder: Int = 0
)
