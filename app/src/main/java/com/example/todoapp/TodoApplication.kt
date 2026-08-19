package com.example.todoapp

import android.app.Application
import androidx.room.Room
import com.example.todoapp.data.db.TodoDatabase
import com.example.todoapp.data.db.entities.WorldEntity
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltAndroidApp
class TodoApplication : Application()
