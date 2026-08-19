package com.example.todoapp.data.db.dao

import androidx.room.*
import com.example.todoapp.data.db.entities.DailyCompletionCountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyCompletionCountDao {
    @Query("SELECT * FROM daily_completion_counts WHERE date >= :startDate ORDER BY date ASC")
    fun observeRange(startDate: String): Flow<List<DailyCompletionCountEntity>>

    @Query("""
        INSERT INTO daily_completion_counts (date, count)
        VALUES (:date, 1)
        ON CONFLICT(date) DO UPDATE SET count = count + 1
    """)
    suspend fun upsertIncrement(date: String)
}
