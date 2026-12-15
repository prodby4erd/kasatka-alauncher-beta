package com.kasatka.alauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.kasatka.alauncher.data.AppRepository
import com.kasatka.alauncher.model.AppInfo

@Composable
fun AppDrawer(
    appRepository: AppRepository,
    gridColumns: Int,
    isDarkTheme: Boolean,
    onAppClick: (String) -> Unit,
    onClose: () -> Unit
) {
    val allApps = remember { appRepository.getInstalledApps() }
    var searchQuery by remember { mutableStateOf("") }
    
    val filteredApps = if (searchQuery.isEmpty()) {
        allApps
    } else {
        allApps.filter { it.appName.contains(searchQuery, ignoreCase = true) }
    }
    
    val backgroundColor = if (isDarkTheme) Color(0xFF0f0f1a) else Color(0xFFf5f5f5)
    val textColor = if (isDarkTheme) Color.White else Color.Black
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = textColor
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Приложения",
                style = MaterialTheme.typography.headlineSmall,
                color = textColor
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                AppItem(
                    app = app,
                    onClick = { onAppClick(app.packageName) }
                )
            }
        }
    }
}

@Composable
fun AppItem(
    app: AppInfo,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Coil загружает иконку асинхронно с кэшем
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(app.icon)
                .crossfade(true)
                .build(),
            contentDescription = app.appName,
            modifier = Modifier.size(56.dp)
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = app.appName,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2
        )
    }
}