package com.example.todoapp.domain.usecase

import com.example.todoapp.data.db.entities.TaskEntity
import com.example.todoapp.data.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class GetVisibleTasksUseCase @Inject constructor(private val taskRepository: TaskRepository) {
    private val fmt = DateTimeFormatter.ISO_LOCAL_DATE

    operator fun invoke(date: LocalDate = LocalDate.now()): Flow<List<TaskEntity>> =
        taskRepository.observeVisibleTasks(date.format(fmt))
}
