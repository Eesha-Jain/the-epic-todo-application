package com.example.todoapp.data.db.dao

import androidx.room.*
import com.example.todoapp.data.db.entities.WorldEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorldDao {
    @Query("SELECT * FROM worlds ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<WorldEntity>>

    @Query("SELECT * FROM worlds ORDER BY sortOrder ASC")
    suspend fun getAll(): List<WorldEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(world: WorldEntity)

    @Update
    suspend fun update(world: WorldEntity)

    @Query("DELETE FROM worlds WHERE id = :id AND isDefault = 0")
    suspend fun delete(id: String)
}
