package com.example.todoapp.data.repository

import kotlinx.coroutines.flow.Flow

interface ScratchPadRepository {
    fun observeText(): Flow<String>
    fun observeLastModified(): Flow<Long>
    suspend fun saveText(text: String)
    suspend fun clear()
}
