package com.kasatka.alauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.AppRepository

@Composable
fun LauncherHome() {
    val context = LocalContext.current
    val appRepository = remember { AppRepository(context) }
    
    var drawerOpen by remember { mutableStateOf(false) }
    var settingsMenuOpen by remember { mutableStateOf(false) }
    var gridColumns by remember { mutableIntStateOf(4) }
    var isDarkTheme by remember { mutableStateOf(true) }
    
    val backgroundColor = if (isDarkTheme) Color(0xFF0f0f1a) else Color(0xFFf5f5f5)
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Кнопка настроек в правом верхнем углу
        IconButton(
            onClick = { settingsMenuOpen = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                Icons.Default.MoreVert,
                contentDescription = "Настройки",
                tint = if (isDarkTheme) Color.White else Color.Black
            )
        }
        
        // Dropdown меню — появляется под кнопкой
        DropdownMenu(
            expanded = settingsMenuOpen,
            onDismissRequest = { settingsMenuOpen = false },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 64.dp, end = 16.dp)
        ) {
            DropdownMenuItem(
                text = { Text("Сетка: $gridColumns колонок") },
                onClick = {
                    gridColumns = when (gridColumns) {
                        3 -> 4
                        4 -> 5
                        5 -> 3
                        else -> 4
                    }
                }
            )
            DropdownMenuItem(
                text = { Text(if (isDarkTheme) "Светлая тема" else "Тёмная тема") },
                onClick = { isDarkTheme = !isDarkTheme }
            )
            DropdownMenuItem(
                text = { Text("О лаунчере") },
                onClick = { settingsMenuOpen = false }
            )
        }
        
        // Кнопка открытия drawer внизу
        Button(
            onClick = { drawerOpen = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            Text("Приложения")
        }
        
        // App Drawer
        if (drawerOpen) {
            AppDrawer(
                appRepository = appRepository,
                gridColumns = gridColumns,
                isDarkTheme = isDarkTheme,
                onAppClick = { packageName ->
                    appRepository.launchApp(packageName, context)
                    drawerOpen = false
                },
                onClose = { drawerOpen = false }
            )
        }
    }
}