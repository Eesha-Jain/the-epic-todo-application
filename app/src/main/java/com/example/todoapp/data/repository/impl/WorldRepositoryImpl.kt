package com.example.todoapp.data.repository.impl

import com.example.todoapp.data.db.dao.WorldDao
import com.example.todoapp.data.db.entities.WorldEntity
import com.example.todoapp.data.repository.WorldRepository
import javax.inject.Inject

class WorldRepositoryImpl @Inject constructor(private val dao: WorldDao) : WorldRepository {
    override fun observeAll() = dao.observeAll()
    override suspend fun getAll() = dao.getAll()
    override suspend fun insert(world: WorldEntity) = dao.insert(world)
    override suspend fun update(world: WorldEntity) = dao.update(world)
    override suspend fun delete(id: String) = dao.delete(id)
}
