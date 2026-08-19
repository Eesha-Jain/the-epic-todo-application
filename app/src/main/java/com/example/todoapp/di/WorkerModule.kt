package com.example.todoapp.di

import androidx.work.WorkerFactory
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Workers and their bindings added in the NTF beat (TODO-409).
// This module is a placeholder so the DI graph is complete.
@Module
@InstallIn(SingletonComponent::class)
object WorkerModule
