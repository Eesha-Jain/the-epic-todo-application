package com.example.todoapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagerSheet(
    categories: List<Category>,
    onAddCategory: (Category) -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableLongStateOf(0xFFBBDEFB) } // Default blue

    val organicColors = listOf(
        0xFFBBDEFB, 0xFFF8BBD0, 0xFFFFF9C4, 0xFFC8E6C9,
        0xFFE1BEE7, 0xFFFFE0B2, 0xFFD7CCC8, 0xFFF5F5F5
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text("Manage Categories", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newCategoryName,
                onValueChange = { newCategoryName = it },
                label = { Text("Category Name") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (newCategoryName.isNotBlank()) {
                        onAddCategory(Category(name = newCategoryName, color = selectedColor))
                        newCategoryName = ""
                    }
                },
                enabled = newCategoryName.isNotBlank()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(modifier = Modifier.padding(vertical = 8.dp)) {
            items(organicColors) { colorHex ->
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .padding(4.dp)
                        .background(Color(colorHex), CircleShape)
                        .clickable { selectedColor = colorHex }
                        .padding(if (selectedColor == colorHex) 2.dp else 0.dp)
                ) {
                    if (selectedColor == colorHex) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.2f)
                        ) {}
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Current Categories", style = MaterialTheme.typography.titleMedium)
        
        LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
            items(categories) { category ->
                ListItem(
                    headlineContent = { Text(category.name) },
                    leadingContent = {
                        Box(modifier = Modifier.size(16.dp).background(Color(category.color), CircleShape))
                    }
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
