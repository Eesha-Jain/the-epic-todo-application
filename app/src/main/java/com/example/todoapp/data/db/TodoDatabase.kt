package com.example.todoapp.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.todoapp.data.db.converters.Converters
import com.example.todoapp.data.db.dao.*
import com.example.todoapp.data.db.entities.*
import java.util.UUID

@Database(
    entities = [
        TaskEntity::class,
        WorldEntity::class,
        CategoryEntity::class,
        DailyCompletionCountEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TodoDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun worldDao(): WorldDao
    abstract fun categoryDao(): CategoryDao
    abstract fun dailyCompletionCountDao(): DailyCompletionCountDao

    companion object {
        fun buildCallback() = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL("INSERT INTO worlds (id,name,isDefault,sortOrder) VALUES ('${UUID.randomUUID()}','School',1,0)")
                db.execSQL("INSERT INTO worlds (id,name,isDefault,sortOrder) VALUES ('${UUID.randomUUID()}','Personal',1,1)")
                db.execSQL("INSERT INTO worlds (id,name,isDefault,sortOrder) VALUES ('${UUID.randomUUID()}','Work',1,2)")
            }
        }
    }
}
