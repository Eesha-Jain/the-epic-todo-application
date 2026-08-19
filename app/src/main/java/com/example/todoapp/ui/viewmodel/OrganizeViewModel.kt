package com.example.todoapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.db.entities.CategoryEntity
import com.example.todoapp.data.db.entities.WorldEntity
import com.example.todoapp.data.repository.CategoryRepository
import com.example.todoapp.data.repository.WorldRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class WorldWithCategories(
    val world: WorldEntity,
    val categories: List<CategoryEntity>
)

data class OrganizeUiState(
    val worldsWithCategories: List<WorldWithCategories> = emptyList(),
    // Which world's "add category" field is open (worldId or null)
    val addingCategoryForWorldId: String? = null,
    val newCategoryName: String = "",
)

@HiltViewModel
class OrganizeViewModel @Inject constructor(
    private val worldRepo: WorldRepository,
    private val categoryRepo: CategoryRepository,
) : ViewModel() {

    private val _addingFor = MutableStateFlow<String?>(null)
    private val _newCategoryName = MutableStateFlow("")

    val uiState: StateFlow<OrganizeUiState> = combine(
        worldRepo.observeAll(),
        categoryRepo.observeAll(),
        _addingFor,
        _newCategoryName,
    ) { worlds, categories, addingFor, newName ->
        val grouped = worlds.map { world ->
            WorldWithCategories(
                world = world,
                categories = categories.filter { it.worldId == world.id }
            )
        }
        OrganizeUiState(
            worldsWithCategories = grouped,
            addingCategoryForWorldId = addingFor,
            newCategoryName = newName,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrganizeUiState())

    // ── Category inline add ──────────────────────────────────────────────────

    fun startAddingCategory(worldId: String) {
        _addingFor.value = worldId
        _newCategoryName.value = ""
    }

    fun updateNewCategoryName(name: String) {
        _newCategoryName.value = name
    }

    fun confirmAddCategory(worldId: String) {
        val name = _newCategoryName.value.trim()
        if (name.isBlank()) { cancelAddCategory(); return }
        viewModelScope.launch {
            val existing = uiState.value.worldsWithCategories
                .find { it.world.id == worldId }?.categories ?: emptyList()
            categoryRepo.insert(
                CategoryEntity(
                    id = UUID.randomUUID().toString(),
                    worldId = worldId,
                    name = name,
                    colorSwatch = 0,
                    sortOrder = existing.size,
                )
            )
            _addingFor.value = null
            _newCategoryName.value = ""
        }
    }

    fun cancelAddCategory() {
        _addingFor.value = null
        _newCategoryName.value = ""
    }

    // ── Delete ───────────────────────────────────────────────────────────────

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch { categoryRepo.delete(categoryId) }
    }

    fun deleteWorld(worldId: String) {
        viewModelScope.launch { worldRepo.delete(worldId) }
    }

    // ── Add world ────────────────────────────────────────────────────────────

    fun addWorld(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val existing = worldRepo.getAll()
            worldRepo.insert(
                WorldEntity(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    isDefault = false,
                    sortOrder = existing.size,
                )
            )
        }
    }
}
