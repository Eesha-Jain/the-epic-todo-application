package com.example.todoapp.data.db.converters

import androidx.room.TypeConverter
import com.example.todoapp.domain.model.Priority
import com.example.todoapp.domain.model.RecurrenceRule

class Converters {
    @TypeConverter fun priorityToString(v: Priority): String = v.name
    @TypeConverter fun stringToPriority(v: String): Priority = Priority.valueOf(v)

    @TypeConverter fun recurrenceToString(v: RecurrenceRule?): String? = v?.name
    @TypeConverter fun stringToRecurrence(v: String?): RecurrenceRule? =
        v?.let { RecurrenceRule.valueOf(it) }
}
