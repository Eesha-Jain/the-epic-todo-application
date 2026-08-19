package com.example.todoapp.data.repository.impl

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.todoapp.data.datastore.DataStoreKeys
import com.example.todoapp.data.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override fun observeOnboardingCompleted(): Flow<Boolean> =
        dataStore.data.map { it[DataStoreKeys.ONBOARDING_COMPLETED] ?: false }

    override fun observeUseDynamicColor(): Flow<Boolean> =
        dataStore.data.map { it[DataStoreKeys.THEME_USE_DYNAMIC_COLOR] ?: true }

    override fun observePrimaryColorIndex(): Flow<Int> =
        dataStore.data.map { it[DataStoreKeys.THEME_PRIMARY_COLOR_INDEX] ?: -1 }

    override fun observeSecondaryColorIndex(): Flow<Int> =
        dataStore.data.map { it[DataStoreKeys.THEME_SECONDARY_COLOR_INDEX] ?: -1 }

    override fun observeFilterActiveWorldId(): Flow<String> =
        dataStore.data.map { it[DataStoreKeys.FILTER_ACTIVE_WORLD_ID] ?: "" }

    override fun observeDensityStripExpanded(): Flow<Boolean> =
        dataStore.data.map { it[DataStoreKeys.DENSITY_STRIP_EXPANDED] ?: false }

    override fun observeDailyResetLastDate(): Flow<String> =
        dataStore.data.map { it[DataStoreKeys.DAILY_RESET_LAST_DATE] ?: "" }

    override suspend fun setOnboardingCompleted(value: Boolean) { dataStore.edit { it[DataStoreKeys.ONBOARDING_COMPLETED] = value } }
    override suspend fun setOnboardingUseCase(value: String) { dataStore.edit { it[DataStoreKeys.ONBOARDING_USE_CASE] = value } }
    override suspend fun setUseDynamicColor(value: Boolean) { dataStore.edit { it[DataStoreKeys.THEME_USE_DYNAMIC_COLOR] = value } }
    override suspend fun setPrimaryColorIndex(value: Int) { dataStore.edit { it[DataStoreKeys.THEME_PRIMARY_COLOR_INDEX] = value } }
    override suspend fun setSecondaryColorIndex(value: Int) { dataStore.edit { it[DataStoreKeys.THEME_SECONDARY_COLOR_INDEX] = value } }
    override suspend fun setFilterActiveWorldId(value: String) { dataStore.edit { it[DataStoreKeys.FILTER_ACTIVE_WORLD_ID] = value } }
    override suspend fun setDensityStripExpanded(value: Boolean) { dataStore.edit { it[DataStoreKeys.DENSITY_STRIP_EXPANDED] = value } }
    override suspend fun setDailyResetLastDate(value: String) { dataStore.edit { it[DataStoreKeys.DAILY_RESET_LAST_DATE] = value } }
    override suspend fun setLastStaleCheckDate(value: String) { dataStore.edit { it[DataStoreKeys.LAST_STALE_CHECK_DATE] = value } }

    override suspend fun getLastStaleCheckDate(): String =
        dataStore.data.map { it[DataStoreKeys.LAST_STALE_CHECK_DATE] ?: "" }.first()
}
