package com.kasatka.alauncher.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsMenu(
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        IconButton(
            onClick = { expanded = true }
        ) {
            Icon(Icons.Default.MoreVert, contentDescription = "Настройки")
        }
        
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Тема") },
                onClick = { /* TODO */ }
            )
            DropdownMenuItem(
                text = { Text("Сетка иконок") },
                onClick = { /* TODO */ }
            )
            DropdownMenuItem(
                text = { Text("О лаунчере") },
                onClick = { /* TODO */ }
            )
        }
    }
}