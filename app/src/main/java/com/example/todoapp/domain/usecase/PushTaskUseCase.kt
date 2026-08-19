package com.example.todoapp.domain.usecase

import com.example.todoapp.data.db.entities.TaskEntity
import com.example.todoapp.data.repository.TaskRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class PushTaskUseCase @Inject constructor(private val taskRepository: TaskRepository) {
    private val fmt = DateTimeFormatter.ISO_LOCAL_DATE

    suspend operator fun invoke(task: TaskEntity) {
        val base = task.startDate?.let { LocalDate.parse(it, fmt) } ?: LocalDate.now()
        val newStart = base.plusDays(1).format(fmt)
        taskRepository.updatePush(
            id = task.id,
            startDate = newStart,
            pushCount = task.pushCount + 1,
            touchedAt = System.currentTimeMillis()
        )
    }
}
