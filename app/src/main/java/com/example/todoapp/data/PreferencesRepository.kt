package com.example.todoapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.todoapp.ui.GroupingOrder
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException

// Single DataStore instance per process — private prevents access from other files.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "todo_prefs")

class PreferencesRepository(context: Context) {

    // Capture the DataStore instance once from applicationContext.
    // Storing DataStore directly (rather than Context) avoids holding an Activity
    // reference and removes any ambiguity accessing the private file-level extension
    // from within class members.
    private val dataStore: DataStore<Preferences> = context.applicationContext.dataStore

    private object Keys {
        val SORT_CRITERIA    = stringPreferencesKey("sort_criteria")
        val GROUPING_ORDER   = stringPreferencesKey("grouping_order")
        val FILTER_COMPLETED = booleanPreferencesKey("filter_completed")
    }

    // ── Reads (one-shot, called once at ViewModel init) ──────────────────────

    suspend fun getSortCriteria(): List<SortCriterion> {
        val raw = dataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .first()[Keys.SORT_CRITERIA]
            ?: return listOf(SortCriterion(SortOrder.START_DATE))
        return raw.split(",")
            .mapNotNull { token ->
                val parts = token.split(":")
                val order = SortOrder.entries.find { it.name == parts.getOrNull(0) }
                    ?: return@mapNotNull null
                val ascending = parts.getOrNull(1) != "DESC"
                SortCriterion(order, ascending)
            }
            .ifEmpty { listOf(SortCriterion(SortOrder.START_DATE)) }
    }

    suspend fun getGroupingOrder(): GroupingOrder {
        val raw = dataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .first()[Keys.GROUPING_ORDER]
            ?: return GroupingOrder.END_DATE
        return GroupingOrder.entries.find { it.name == raw } ?: GroupingOrder.END_DATE
    }

    suspend fun getFilterCompleted(): Boolean {
        return dataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .first()[Keys.FILTER_COMPLETED]
            ?: false
    }

    // ── Writes ────────────────────────────────────────────────────────────────

    suspend fun saveSortCriteria(criteria: List<SortCriterion>) {
        dataStore.edit { prefs ->
            prefs[Keys.SORT_CRITERIA] = criteria.joinToString(",") { c ->
                "${c.order.name}:${if (c.ascending) "ASC" else "DESC"}"
            }
        }
    }

    suspend fun saveGroupingOrder(order: GroupingOrder) {
        dataStore.edit { prefs ->
            prefs[Keys.GROUPING_ORDER] = order.name
        }
    }

    suspend fun saveFilterCompleted(value: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.FILTER_COMPLETED] = value
        }
    }
}
