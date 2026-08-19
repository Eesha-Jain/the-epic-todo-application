package com.example.todoapp.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring

/**
 * Three spring presets used throughout the app.
 *
 * Smooth  — authoritative, no bounce. Navigation, keyboard, sheet open/close.
 * Snappy  — quick, slight overshoot. Task appear/disappear, button feedback.
 * Bouncy  — joyful, noticeable overshoot. Progress ring, drag-drop settle, peak moment.
 */
object Motion {
    fun <T> smooth() = spring<T>(
        dampingRatio = 1.0f,
        stiffness    = Spring.StiffnessMedium
    )

    fun <T> snappy() = spring<T>(
        dampingRatio = 0.82f,
        stiffness    = 550f
    )

    fun <T> bouncy() = spring<T>(
        dampingRatio = 0.55f,
        stiffness    = 280f
    )
}
