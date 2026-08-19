package com.example.todoapp.data.repository.impl

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.todoapp.data.datastore.DataStoreKeys
import com.example.todoapp.data.repository.ScratchPadRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScratchPadRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : ScratchPadRepository {
    override fun observeText() =
        dataStore.data.map { it[DataStoreKeys.SCRATCH_PAD_TEXT] ?: "" }

    override fun observeLastModified() =
        dataStore.data.map { it[DataStoreKeys.SCRATCH_PAD_LAST_MODIFIED] ?: 0L }

    override suspend fun saveText(text: String) {
        dataStore.edit {
            it[DataStoreKeys.SCRATCH_PAD_TEXT] = text
            it[DataStoreKeys.SCRATCH_PAD_LAST_MODIFIED] = System.currentTimeMillis()
        }
    }

    override suspend fun clear() {
        dataStore.edit {
            it[DataStoreKeys.SCRATCH_PAD_TEXT] = ""
            it[DataStoreKeys.SCRATCH_PAD_LAST_MODIFIED] = 0L
        }
    }
}
