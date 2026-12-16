package com.kasatka.alauncher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.AppRepository
import com.kasatka.alauncher.model.AppInfo
import kotlinx.coroutines.coroutineScope
import kotlin.math.roundToInt

@Composable
fun AppDrawer(
    appRepository: AppRepository,
    gridColumns: Int,
    isDarkTheme: Boolean,
    textColor: Color,
    onAppClick: (String) -> Unit,
    onClose: () -> Unit,
    onDragStart: (AppInfo) -> Unit,
    onDragEnd: (IntOffset) -> Unit
) {
    val allApps = remember { appRepository.getInstalledApps() }
    var searchQuery by remember { mutableStateOf("") }
    val filteredApps = if (searchQuery.isEmpty()) allApps
        else allApps.filter { it.appName.contains(searchQuery, ignoreCase = true) }

    val bg = if (isDarkTheme) Color(0xFF0f0f1a) else Color(0xFFf5f5f5)

    Column(modifier = Modifier.fillMaxSize().background(bg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, "Назад", tint = textColor) }
            Spacer(Modifier.width(8.dp))
            Text("Приложения", style = MaterialTheme.typography.headlineSmall, color = textColor)
        }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = searchQuery, onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск...", color = textColor.copy(alpha = 0.5f)) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = textColor) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor, unfocusedTextColor = textColor
            )
        )
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                DraggableAppItem(app, appRepository, textColor,
                    onAppClick = { onAppClick(app.packageName) },
                    onDragStart = { onDragStart(app) },
                    onDragEnd = onDragEnd
                )
            }
        }
    }
}

@Composable
private fun DraggableAppItem(
    app: AppInfo,
    repo: AppRepository,
    textColor: Color,
    onAppClick: () -> Unit,
    onDragStart: () -> Unit,
    onDragEnd: (IntOffset) -> Unit
) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .pointerInput(app.packageName) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { onDragStart() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                    },
                    onDragEnd = { onDragEnd(IntOffset.Zero) },
                    onDragCancel = {}
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val bmp = repo.getIcon(app.packageName)
        if (bmp != null) {
            Image(bitmap = bmp.asImageBitmap(), contentDescription = app.appName, modifier = Modifier.size(56.dp))
        } else {
            Box(
                modifier = Modifier.size(56.dp).background(textColor.copy(alpha = 0.15f), androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center
            ) { Text(app.appName.take(1), color = textColor) }
        }
        Spacer(Modifier.height(4.dp))
        Text(app.appName, style = MaterialTheme.typography.bodySmall, maxLines = 2, color = textColor)
    }
}