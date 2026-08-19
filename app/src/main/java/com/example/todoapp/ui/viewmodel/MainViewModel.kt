package com.example.todoapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.todoapp.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(settings: SettingsRepository) : ViewModel() {
    val useDynamicColor     = settings.observeUseDynamicColor()
    val primaryColorIndex   = settings.observePrimaryColorIndex()
    val secondaryColorIndex = settings.observeSecondaryColorIndex()
    val onboardingCompleted = settings.observeOnboardingCompleted()
}
