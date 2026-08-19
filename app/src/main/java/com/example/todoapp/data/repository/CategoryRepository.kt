package com.example.todoapp.data.repository

import com.example.todoapp.data.db.entities.CategoryEntity
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeByWorld(worldId: String): Flow<List<CategoryEntity>>
    fun observeAll(): Flow<List<CategoryEntity>>
    suspend fun insert(category: CategoryEntity)
    suspend fun update(category: CategoryEntity)
    suspend fun delete(id: String)
}
