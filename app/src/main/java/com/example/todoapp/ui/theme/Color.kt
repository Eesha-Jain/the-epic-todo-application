package com.example.todoapp.ui.theme

import androidx.compose.ui.graphics.Color

// 12-swatch fixed palette (index 0 = "no override").
// Index stored in DataStore; UI maps index → Color at render time.
val ColorPalette = listOf(
    Color.Unspecified,          // 0 — no override (use dynamic color)
    Color(0xFF5C6BC0),          // 1 — Indigo
    Color(0xFF26A69A),          // 2 — Teal
    Color(0xFF66BB6A),          // 3 — Sage
    Color(0xFFFFA726),          // 4 — Amber
    Color(0xFFEF5350),          // 5 — Coral
    Color(0xFFEC407A),          // 6 — Rose
    Color(0xFFAB47BC),          // 7 — Lavender
    Color(0xFF29B6F6),          // 8 — Sky
    Color(0xFF26C6DA),          // 9 — Mint
    Color(0xFFBCAAA4),          // 10 — Sand
    Color(0xFF546E7A),          // 11 — Charcoal
)

// Semantic aliases used in the app — kept in one place for easy future change.
val SwipeCompleteGreen = Color(0xFF4CAF50)
val SwipePushOrange = Color(0xFFFF9800)
