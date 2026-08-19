package com.example.todoapp.data.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeOnboardingCompleted(): Flow<Boolean>
    fun observeUseDynamicColor(): Flow<Boolean>
    fun observePrimaryColorIndex(): Flow<Int>
    fun observeSecondaryColorIndex(): Flow<Int>
    fun observeFilterActiveWorldId(): Flow<String>
    fun observeDensityStripExpanded(): Flow<Boolean>
    fun observeDailyResetLastDate(): Flow<String>
    suspend fun setOnboardingCompleted(value: Boolean)
    suspend fun setOnboardingUseCase(value: String)
    suspend fun setUseDynamicColor(value: Boolean)
    suspend fun setPrimaryColorIndex(value: Int)
    suspend fun setSecondaryColorIndex(value: Int)
    suspend fun setFilterActiveWorldId(value: String)
    suspend fun setDensityStripExpanded(value: Boolean)
    suspend fun setDailyResetLastDate(value: String)
    suspend fun setLastStaleCheckDate(value: String)
    suspend fun getLastStaleCheckDate(): String
}
