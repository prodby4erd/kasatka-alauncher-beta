package com.kasatka.alauncher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val MenuEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

@Composable
fun LauncherHome() {
    val context = LocalContext.current
    val appRepository = remember { AppRepository(context) }

    var drawerOpen by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var aboutOpen by remember { mutableStateOf(false) }
    var gridColumns by remember { mutableIntStateOf(4) }
    var isDarkTheme by remember { mutableStateOf(true) }

    val backgroundColor = if (isDarkTheme) Color(0xFF0f0f1a) else Color(0xFFf5f5f5)
    val textColor = if (isDarkTheme) Color.White else Color.Black
    val menuBg = if (isDarkTheme) Color(0xFF1c1c2e) else Color(0xFFffffff)

    // Прогрев кэша иконок в фоне при старте -> drawer открывается мгновенно
    LaunchedEffect(Unit) { withContext(Dispatchers.Default) { appRepository.buildIconCache() } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = { menuOpen = !menuOpen }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Меню", tint = textColor)
            }
        }

        AnimatedVisibility(
            visible = menuOpen,
            enter = expandVertically(animationSpec = tween(280, easing = MenuEasing)),
            exit = shrinkVertically(animationSpec = tween(220, easing = MenuEasing))
        ) {
            MenuContent(
                menuOpen = menuOpen,
                gridColumns = gridColumns,
                isDarkTheme = isDarkTheme,
                textColor = textColor,
                menuBg = menuBg,
                onCycleGrid = {
                    gridColumns = when (gridColumns) { 3 -> 4; 4 -> 5; 5 -> 3; else -> 4 }
                },
                onToggleTheme = { isDarkTheme = !isDarkTheme },
                onAbout = { aboutOpen = true }
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Button(
                onClick = { drawerOpen = true },
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp)
            ) { Text("Приложения") }

            if (drawerOpen) {
                AppDrawer(
                    appRepository = appRepository,
                    gridColumns = gridColumns,
                    isDarkTheme = isDarkTheme,
                    textColor = textColor,
                    onAppClick = { pkg -> appRepository.launchApp(pkg, context); drawerOpen = false },
                    onClose = { drawerOpen = false }
                )
            }
        }
    }

    if (aboutOpen) {
        AlertDialog(
            onDismissRequest = { aboutOpen = false },
            title = { Text("Kasatka Launcher") },
            text = { Text("Beta v1.0\nСобрано на Kotlin + Jetpack Compose.\nМодульный лаунчер для слабых устройств.") },
            confirmButton = { TextButton(onClick = { aboutOpen = false }) { Text("Закрыть") } }
        )
    }
}

@Composable
private fun MenuContent(
    menuOpen: Boolean,
    gridColumns: Int,
    isDarkTheme: Boolean,
    textColor: Color,
    menuBg: Color,
    onCycleGrid: () -> Unit,
    onToggleTheme: () -> Unit,
    onAbout: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().background(menuBg).padding(vertical = 8.dp)
    ) {
        MenuItem(0, menuOpen, textColor, onClick = onCycleGrid) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Сетка:", color = textColor)
                Spacer(Modifier.width(12.dp))
                GridPreview(gridColumns, textColor)
                Spacer(Modifier.width(8.dp))
                Text("$gridColumns", color = textColor)
            }
        }
        MenuItem(1, menuOpen, textColor, onClick = onToggleTheme) {
            Text(if (isDarkTheme) "Светлая тема" else "Тёмная тема", color = textColor)
        }
        MenuItem(2, menuOpen, textColor, onClick = onAbout) {
            Text("О лаунчере", color = textColor)
        }
    }
}

// Fade-in с кривой, старт с 0.6, 0.35с, стаггер по индексу
@Composable
private fun MenuItem(index: Int, visible: Boolean, textColor: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    val alpha = animateFloatAsState(
        targetValue = if (visible) 1f else 0.6f,
        animationSpec = tween(350, delayMillis = if (visible) index * 70 else 0, easing = MenuEasing),
        label = "fade"
    )
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.alpha(alpha.value)) { content() }
    }
}

@Composable
private fun GridPreview(columns: Int, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(columns) {
            Box(Modifier.size(8.dp).background(color, CircleShape))
        }
    }
}