package com.example.todoapp.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.db.entities.TaskEntity
import com.example.todoapp.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.UUID
import javax.inject.Inject

// ── State machine ─────────────────────────────────────────────────────────────

sealed class ImportSource {
    object NotionCsv : ImportSource()
    object PlainText : ImportSource()
}

data class ParsedTask(
    val title: String,
    val dueDate: String? = null,      // ISO yyyy-MM-dd or null
    val description: String? = null,
)

sealed class ImportStep {
    object SourceSelect : ImportStep()
    data class DataEntry(val source: ImportSource) : ImportStep()
    data class Preview(
        val source: ImportSource,
        val tasks: List<ParsedTask>,
        val filename: String? = null,
    ) : ImportStep()
    data class Complete(val importedCount: Int) : ImportStep()
}

data class ImportUiState(
    val step: ImportStep = ImportStep.SourceSelect,
    val pasteText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class ImportViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val taskRepo: TaskRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    // ── Navigation through steps ──────────────────────────────────────────────

    fun selectSource(source: ImportSource) {
        _uiState.value = _uiState.value.copy(
            step = ImportStep.DataEntry(source),
            pasteText = "",
            errorMessage = null,
        )
    }

    fun updatePasteText(text: String) {
        _uiState.value = _uiState.value.copy(pasteText = text, errorMessage = null)
    }

    fun back() {
        _uiState.value = when (val step = _uiState.value.step) {
            is ImportStep.DataEntry -> _uiState.value.copy(step = ImportStep.SourceSelect)
            is ImportStep.Preview -> _uiState.value.copy(step = ImportStep.DataEntry(step.source))
            else -> _uiState.value.copy(step = ImportStep.SourceSelect)
        }
    }

    // ── Parse ─────────────────────────────────────────────────────────────────

    fun parsePlainText() {
        val text = _uiState.value.pasteText.trim()
        if (text.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Paste some text first.")
            return
        }
        val tasks = text.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { ParsedTask(title = it) }

        _uiState.value = _uiState.value.copy(
            step = ImportStep.Preview(
                source = ImportSource.PlainText,
                tasks = tasks,
            ),
            errorMessage = null,
        )
    }

    fun parseCsvFromUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val content = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.readText() ?: ""
                val filename = uri.lastPathSegment

                val tasks = parseCsv(content)
                if (tasks.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "No tasks found in this file. Make sure it's a CSV with a Name/Title/Task column.",
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        step = ImportStep.Preview(
                            source = ImportSource.NotionCsv,
                            tasks = tasks,
                            filename = filename,
                        ),
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Couldn't read that file. Try exporting as CSV.",
                )
            }
        }
    }

    // ── Import ────────────────────────────────────────────────────────────────

    fun confirmImport() {
        val preview = _uiState.value.step as? ImportStep.Preview ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val today = LocalDate.now().toString()
            val entities = preview.tasks.map { parsed ->
                TaskEntity(
                    id = UUID.randomUUID().toString(),
                    title = parsed.title,
                    description = parsed.description,
                    dueDate = parsed.dueDate,
                    startDate = today,
                    isCompleted = false,
                    lastTouchedAt = System.currentTimeMillis(),
                )
            }
            entities.forEach { taskRepo.insert(it) }
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                step = ImportStep.Complete(importedCount = entities.size),
            )
        }
    }

    // ── CSV parsing (CDR-306: best-guess column mapping) ──────────────────────

    private fun parseCsv(content: String): List<ParsedTask> {
        val lines = content.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return emptyList()

        val headers = splitCsvLine(lines[0]).map { it.trim().lowercase() }

        // Find column indices using CDR-306 best-guess names
        val titleIdx = headers.indexOfFirst { it in setOf("name", "task", "title") }
        if (titleIdx < 0) return emptyList()

        val dueDateIdx = headers.indexOfFirst { it in setOf("due", "due date", "deadline") }
        val descIdx = headers.indexOfFirst { it in setOf("notes", "description", "details") }
        val statusIdx = headers.indexOfFirst { it in setOf("status", "done", "completed") }

        return lines.drop(1).mapNotNull { line ->
            val cols = splitCsvLine(line)
            val title = cols.getOrNull(titleIdx)?.trim() ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null

            // Skip already-completed tasks (CDR-306 default)
            if (statusIdx >= 0) {
                val status = cols.getOrNull(statusIdx)?.trim()?.lowercase() ?: ""
                if (status in setOf("done", "completed", "true", "yes", "1")) return@mapNotNull null
            }

            ParsedTask(
                title = title,
                dueDate = dueDateIdx.takeIf { it >= 0 }
                    ?.let { parseDate(cols.getOrNull(it)?.trim()) },
                description = descIdx.takeIf { it >= 0 }
                    ?.let { cols.getOrNull(it)?.trim()?.takeIf { d -> d.isNotBlank() } },
            )
        }
    }

    // Simple CSV line split (handles quoted fields)
    private fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> { result.add(current.toString()); current.clear() }
                else -> current.append(ch)
            }
        }
        result.add(current.toString())
        return result
    }

    // Attempt several date formats (CDR-306: "various formats attempted")
    private val dateFormats = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE,           // 2024-03-15
        DateTimeFormatter.ofPattern("M/d/yyyy"),    // 3/15/2024
        DateTimeFormatter.ofPattern("MM/dd/yyyy"),  // 03/15/2024
        DateTimeFormatter.ofPattern("d MMM yyyy"),  // 15 Mar 2024
        DateTimeFormatter.ofPattern("MMM d, yyyy"), // Mar 15, 2024
    )

    private fun parseDate(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        for (fmt in dateFormats) {
            try {
                return LocalDate.parse(raw.trim(), fmt).toString()
            } catch (_: DateTimeParseException) {}
        }
        return null
    }
}
