package com.example.todoapp.domain.usecase

import com.example.todoapp.data.repository.CompletionRepository
import com.example.todoapp.data.repository.TaskRepository
import com.example.todoapp.domain.model.RecurrenceRule
import com.example.todoapp.data.db.entities.TaskEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

class CompleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val completionRepository: CompletionRepository
) {
    private val fmt = DateTimeFormatter.ISO_LOCAL_DATE

    suspend operator fun invoke(task: TaskEntity) {
        val now = System.currentTimeMillis()
        val today = LocalDate.now().format(fmt)

        taskRepository.updateCompletion(task.id, true, now)
        completionRepository.upsertIncrement(today)

        if (task.recurrenceRule != null) {
            val baseDue = task.dueDate?.let { LocalDate.parse(it, fmt) } ?: LocalDate.now()
            val nextDue = when (task.recurrenceRule) {
                RecurrenceRule.DAILY -> baseDue.plusDays(1)
                RecurrenceRule.WEEKLY -> baseDue.plusWeeks(1)
                RecurrenceRule.BIWEEKLY -> baseDue.plusWeeks(2)
                RecurrenceRule.MONTHLY -> baseDue.plusMonths(1)
                RecurrenceRule.YEARLY -> baseDue.plusYears(1)
            }
            val startOffset = task.startDate?.let {
                val s = LocalDate.parse(it, fmt)
                java.time.temporal.ChronoUnit.DAYS.between(s, baseDue)
            }
            val nextStart = startOffset?.let { nextDue.minusDays(it).format(fmt) }
            taskRepository.insert(
                task.copy(
                    id = UUID.randomUUID().toString(),
                    isCompleted = false,
                    completedAt = null,
                    dueDate = nextDue.format(fmt),
                    startDate = nextStart,
                    pushCount = 0,
                    lastTouchedAt = now,
                    scheduledDate = null,
                    scheduledTime = null
                )
            )
        }
    }
}
