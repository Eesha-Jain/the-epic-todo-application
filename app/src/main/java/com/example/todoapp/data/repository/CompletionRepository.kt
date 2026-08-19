package com.example.todoapp.data.repository

import com.example.todoapp.data.db.entities.DailyCompletionCountEntity
import kotlinx.coroutines.flow.Flow

interface CompletionRepository {
    fun observeRange(startDate: String): Flow<List<DailyCompletionCountEntity>>
    suspend fun upsertIncrement(date: String)
}
