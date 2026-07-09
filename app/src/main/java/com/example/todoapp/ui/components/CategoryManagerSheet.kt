package com.example.todoapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.Category

private val CATEGORY_ICON_OPTIONS = listOf(
    "💼", "🏡", "🛒", "🏃", "📚", "🎯", "🎨", "✈️",
    "💡", "🔧", "🍳", "🎵", "🌿", "💪", "⭐", "🎉", null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagerSheet(
    categories: List<Category>,
    onAddCategory: (Category) -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }
    var selectedColor   by remember { mutableLongStateOf(0xFFBBDEFB) }
    var selectedIcon    by remember { mutableStateOf<String?>(null) }

    val organicColors = listOf(
        0xFFBBDEFB, 0xFFF8BBD0, 0xFFFFF9C4, 0xFFC8E6C9,
        0xFFE1BEE7, 0xFFFFE0B2, 0xFFD7CCC8, 0xFFF5F5F5
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text("Manage Categories", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))

        // Name field
        OutlinedTextField(
            value         = newCategoryName,
            onValueChange = { newCategoryName = it },
            label         = { Text("Category Name") },
            modifier      = Modifier.fillMaxWidth(),
            shape         = RoundedCornerShape(14.dp),
            singleLine    = true
        )

        Spacer(Modifier.height(12.dp))

        // Colour picker
        Text("Colour", style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(organicColors) { colorHex ->
                val isSelected = selectedColor == colorHex
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(colorHex), CircleShape)
                        .clickable { selectedColor = colorHex },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Surface(
                            modifier = Modifier.size(14.dp),
                            shape    = CircleShape,
                            color    = Color.Black.copy(alpha = 0.35f)
                        ) {}
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Icon picker
        Text("Icon  (optional)", style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CATEGORY_ICON_OPTIONS.size) { idx ->
                val emoji      = CATEGORY_ICON_OPTIONS[idx]
                val isSelected = selectedIcon == emoji
                Surface(
                    onClick  = { selectedIcon = emoji },
                    shape    = CircleShape,
                    color    = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                               else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(emoji ?: "–", fontSize = if (emoji != null) 18.sp else 14.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Add button
        Button(
            onClick  = {
                if (newCategoryName.isNotBlank()) {
                    onAddCategory(Category(
                        name  = newCategoryName.trim(),
                        color = selectedColor,
                        icon  = selectedIcon
                    ))
                    newCategoryName = ""
                    selectedIcon    = null
                }
            },
            enabled  = newCategoryName.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape    = RoundedCornerShape(50)
        ) {
            Icon(Icons.Default.Add, null, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Add Category", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(20.dp))

        // Existing categories list
        if (categories.isNotEmpty()) {
            Text("Current Categories", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                items(categories) { category ->
                    ListItem(
                        headlineContent  = {
                            val label = buildString {
                                category.icon?.let { append(it); append("  ") }
                                append(category.name)
                            }
                            Text(label)
                        },
                        leadingContent   = {
                            Box(Modifier.size(16.dp).background(Color(category.color), CircleShape))
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
