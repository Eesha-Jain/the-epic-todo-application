package com.example.todoapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.repository.ScratchPadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScratchPadViewModel @Inject constructor(
    private val repo: ScratchPadRepository
) : ViewModel() {

    val text: StateFlow<String> = repo.observeText()
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    private val _localText = MutableStateFlow("")
    val localText: StateFlow<String> = _localText.asStateFlow()

    init {
        viewModelScope.launch {
            repo.observeText().first().let { _localText.value = it }
        }
        // Debounced auto-save: persist 300ms after the last keystroke
        @OptIn(FlowPreview::class)
        viewModelScope.launch {
            _localText
                .debounce(300)
                .collect { repo.saveText(it) }
        }
    }

    fun onTextChange(newText: String) {
        _localText.value = newText
    }

    fun save() {
        viewModelScope.launch { repo.saveText(_localText.value) }
    }

    fun clear() {
        _localText.value = ""
        viewModelScope.launch { repo.clear() }
    }
}
