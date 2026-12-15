package com.kasatka.alauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.model.AppInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherHome(
    onAppClick: (String) -> Unit
) {
    var drawerOpen by remember { mutableStateOf(false) }
    var settingsMenuOpen by remember { mutableStateOf(false) }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Рабочий стол (фон)
        HomeScreenContent(
            onOpenDrawer = { drawerOpen = true },
            onSettingsClick = { settingsMenuOpen = true }
        )
        
        // Dropdown меню настроек
        DropdownMenu(
            expanded = settingsMenuOpen,
            onDismissRequest = { settingsMenuOpen = false },
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            DropdownMenuItem(
                text = { Text("Тема") },
                onClick = { settingsMenuOpen = false }
            )
            DropdownMenuItem(
                text = { Text("Сетка иконок") },
                onClick = { settingsMenuOpen = false }
            )
            DropdownMenuItem(
                text = { Text("О лаунчере") },
                onClick = { settingsMenuOpen = false }
            )
        }
        
        // App Drawer (выезжает справа)
        if (drawerOpen) {
            AppDrawer(
                onAppClick = { packageName ->
                    onAppClick(packageName)
                    drawerOpen = false
                },
                onClose = { drawerOpen = false }
            )
        }
    }
}

@Composable
fun HomeScreenContent(
    onOpenDrawer: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1a1a2e))
            .padding(16.dp)
    ) {
        // Верхняя панель
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kasatka",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            IconButton(onClick = onSettingsClick) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "Настройки",
                    tint = Color.White
                )
            }
        }
        
        // Пустой рабочий стол (пока без иконок)
        Spacer(modifier = Modifier.weight(1f))
        
        // Кнопка открытия drawer
        Button(
            onClick = onOpenDrawer,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Открыть приложения")
        }
    }
}