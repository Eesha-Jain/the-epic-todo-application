package com.example.todoapp.data.repository.impl

import com.example.todoapp.data.db.dao.CategoryDao
import com.example.todoapp.data.db.entities.CategoryEntity
import com.example.todoapp.data.repository.CategoryRepository
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(private val dao: CategoryDao) : CategoryRepository {
    override fun observeByWorld(worldId: String) = dao.observeByWorld(worldId)
    override fun observeAll() = dao.observeAll()
    override suspend fun insert(category: CategoryEntity) = dao.insert(category)
    override suspend fun update(category: CategoryEntity) = dao.update(category)
    override suspend fun delete(id: String) = dao.delete(id)
}
