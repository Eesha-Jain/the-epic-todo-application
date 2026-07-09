package com.example.todoapp.data

import java.util.UUID
import java.util.HashMap

data class Category(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: Long,                              // Hex colour value
    val icon: String? = null,                     // Optional emoji, e.g. "💼"
    val metadata: Map<String, String> = HashMap<String, String>()
)
