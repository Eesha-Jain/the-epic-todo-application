package com.example.todoapp.data.datastore

import androidx.datastore.preferences.core.*

object DataStoreKeys {
    // Scratch pad
    val SCRATCH_PAD_TEXT = stringPreferencesKey("scratch_pad_text")
    val SCRATCH_PAD_LAST_MODIFIED = longPreferencesKey("scratch_pad_last_modified")

    // Onboarding
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val ONBOARDING_USE_CASE = stringPreferencesKey("onboarding_use_case")   // "school"|"work"|"personal"
    val ONBOARDING_VISIBILITY_DAYS = intPreferencesKey("onboarding_visibility_days")

    // Smart filter
    val FILTER_VISIBILITY_WINDOW_SMALL = intPreferencesKey("filter_visibility_window_small")
    val FILTER_VISIBILITY_WINDOW_LARGE = intPreferencesKey("filter_visibility_window_large")
    val FILTER_ACTIVE_WORLD_ID = stringPreferencesKey("filter_active_world_id")
    val DENSITY_STRIP_EXPANDED = booleanPreferencesKey("density_strip_expanded")

    // Theme
    val THEME_PRIMARY_COLOR_INDEX = intPreferencesKey("theme_primary_color_index")
    val THEME_SECONDARY_COLOR_INDEX = intPreferencesKey("theme_secondary_color_index")
    val THEME_USE_DYNAMIC_COLOR = booleanPreferencesKey("theme_use_dynamic_color")

    // Review / stale state
    val LAST_STALE_CHECK_DATE = stringPreferencesKey("last_stale_check_date")
    val DAILY_RESET_LAST_DATE = stringPreferencesKey("daily_reset_last_date")
}
