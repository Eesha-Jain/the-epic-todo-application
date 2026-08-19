package com.example.todoapp.di

import android.content.Context
import androidx.room.Room
import com.example.todoapp.data.db.TodoDatabase
import com.example.todoapp.data.db.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): TodoDatabase =
        Room.databaseBuilder(ctx, TodoDatabase::class.java, "todo_db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .addCallback(TodoDatabase.buildCallback())
            .build()

    @Provides fun provideTaskDao(db: TodoDatabase): TaskDao = db.taskDao()
    @Provides fun provideWorldDao(db: TodoDatabase): WorldDao = db.worldDao()
    @Provides fun provideCategoryDao(db: TodoDatabase): CategoryDao = db.categoryDao()
    @Provides fun provideDailyDao(db: TodoDatabase): DailyCompletionCountDao = db.dailyCompletionCountDao()
}
