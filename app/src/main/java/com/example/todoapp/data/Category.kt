package com.example.todoapp.data

import java.util.UUID
import java.util.HashMap

data class Category(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: Long, // Hex color value
    val metadata: Map<String, String> = HashMap<String, String>()
)
