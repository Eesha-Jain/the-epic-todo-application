package com.example.todoapp.data.repository.impl

import com.example.todoapp.data.db.dao.DailyCompletionCountDao
import com.example.todoapp.data.repository.CompletionRepository
import javax.inject.Inject

class CompletionRepositoryImpl @Inject constructor(
    private val dao: DailyCompletionCountDao
) : CompletionRepository {
    override fun observeRange(startDate: String) = dao.observeRange(startDate)
    override suspend fun upsertIncrement(date: String) = dao.upsertIncrement(date)
}
