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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.AppRepository
import com.kasatka.alauncher.model.AppInfo
import kotlin.math.roundToInt

@Composable
fun LauncherHome(
    onAppClick: (String) -> Unit
) {
    val context = LocalContext.current
    val appRepository = remember { AppRepository(context) }
    
    var drawerOpen by remember { mutableStateOf(false) }
    var settingsMenuOpen by remember { mutableStateOf(false) }
    var gridColumns by remember { mutableIntStateOf(4) }
    var isDarkTheme by remember { mutableStateOf(true) }
    
    val backgroundColor = if (isDarkTheme) Color(0xFF0f0f1a) else Color(0xFFf5f5f5)
    val textColor = if (isDarkTheme) Color.White else Color.Black
    
    Box(modifier = Modifier.fillMaxSize().background(backgroundColor)) {
        // Рабочий стол
        HomeScreenContent(
            backgroundColor = backgroundColor,
            textColor = textColor,
            onOpenDrawer = { drawerOpen = true },
            onSettingsClick = { settingsMenuOpen = !settingsMenuOpen }
        )
        
        // Dropdown меню — привязан к правому верхнему углу
        DropdownMenu(
            expanded = settingsMenuOpen,
            onDismissRequest = { settingsMenuOpen = false },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 16.dp)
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
        
        // App Drawer
        if (drawerOpen) {
            AppDrawer(
                appRepository = appRepository,
                gridColumns = gridColumns,
                onAppClick = { packageName ->
                    appRepository.launchApp(packageName, context)
                    drawerOpen = false
                },
                onClose = { drawerOpen = false }
            )
        }
    }
}

@Composable
fun HomeScreenContent(
    backgroundColor: Color,
    textColor: Color,
    onOpenDrawer: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Только кнопка настроек, без заголовка
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onSettingsClick) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "Настройки",
                    tint = textColor
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Кнопка открытия drawer внизу
        Button(
            onClick = onOpenDrawer,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Приложения")
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}