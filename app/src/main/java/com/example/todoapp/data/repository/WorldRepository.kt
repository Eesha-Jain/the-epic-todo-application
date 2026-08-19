package com.example.todoapp.data.repository

import com.example.todoapp.data.db.entities.WorldEntity
import kotlinx.coroutines.flow.Flow

interface WorldRepository {
    fun observeAll(): Flow<List<WorldEntity>>
    suspend fun getAll(): List<WorldEntity>
    suspend fun insert(world: WorldEntity)
    suspend fun update(world: WorldEntity)
    suspend fun delete(id: String)
}
