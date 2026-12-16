package com.kasatka.alauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.kasatka.alauncher.data.AppRepository
import com.kasatka.alauncher.data.HomeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LauncherRoot() {
	val context = LocalContext.current
	val appRepository = remember { AppRepository(context) }
	val homeRepository = remember { HomeRepository(context) }

	var onboardingDone by remember { mutableStateOf(homeRepository.isOnboardingDone()) }
	var wallpaperPath by remember { mutableStateOf(homeRepository.getWallpaperPath()) }

	if (!onboardingDone) {
		OnboardingScreen {
			onboardingDone = true
			wallpaperPath = homeRepository.getWallpaperPath()
		}
		return
	}

	LaunchedEffect(Unit) {
		withContext(Dispatchers.Default) { appRepository.preloadIcons() }
	}

	var drawerOpen by remember { mutableStateOf(false) }
	var menuOpen by remember { mutableStateOf(false) }
	var aboutOpen by remember { mutableStateOf(false) }
	var gridColumns by remember { mutableIntStateOf(4) }
	var isDarkTheme by remember { mutableStateOf(true) }
	var showGrid by remember { mutableStateOf(true) }

	val backgroundColor = if (isDarkTheme) Color(0xFF0f0f1a) else Color(0xFFf5f5f5)
	val textColor = if (isDarkTheme) Color.White else Color.Black
	val menuBg = if (isDarkTheme) Color(0xFF1c1c2e) else Color(0xFFffffff)

	// Отступ статусбара
	val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

	val wallpaperBitmap = remember(wallpaperPath) {
		if (wallpaperPath != null) {
			runCatching { android.graphics.BitmapFactory.decodeFile(wallpaperPath) }.getOrNull()
		} else null
	}

	// Обработка кнопки "Назад"
	BackHandler(enabled = drawerOpen || menuOpen) {
		if (drawerOpen) drawerOpen = false
		else if (menuOpen) menuOpen = false
	}

	// Корневой Column, чтобы меню сдвигало контент вниз
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(backgroundColor)
	) {
		// --- ВЕРХНЯЯ ЧАСТЬ: МЕНЮ ---
		if (menuOpen) {
			MenuContent(
				menuOpen = menuOpen,
				gridColumns = gridColumns,
				isDarkTheme = isDarkTheme,
				showGrid = showGrid,
				textColor = textColor,
				menuBg = menuBg,
				statusBarPadding = statusBarPadding,
				onClose = { menuOpen = false },
				onCycleGrid = {
					gridColumns = when (gridColumns) { 3 -> 4; 4 -> 5; 5 -> 3; else -> 4 }
				},
				onToggleTheme = { isDarkTheme = !isDarkTheme },
				onToggleGrid = { showGrid = !showGrid },
				onAbout = { aboutOpen = true }
			)
		}

		// --- СРЕДНЯЯ ЧАСТЬ: РАБОЧИЙ СТОЛ ---
		Box(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
		) {
			// Обои
			if (wallpaperBitmap != null) {
				Image(
					bitmap = wallpaperBitmap.asImageBitmap(),
					contentDescription = null,
					modifier = Modifier
						.fillMaxSize()
						.alpha(0.4f)
				)
			}

			HomeGrid(
				appRepository = appRepository,
				homeRepository = homeRepository,
				gridColumns = gridColumns,
				textColor = textColor,
				showGrid = showGrid,
				statusBarPadding = statusBarPadding,
				onAppClick = { pkg -> appRepository.launchApp(pkg, context) }
			)

			// Кнопка открытия меню (с отступом статусбара)
			IconButton(
				onClick = { menuOpen = !menuOpen },
				modifier = Modifier
					.align(Alignment.TopEnd)
					.padding(top = statusBarPadding, end = 16.dp)
			) {
				Icon(Icons.Default.MoreVert, "Меню", tint = textColor)
			}
		}

		// --- НИЖНЯЯ ЧАСТЬ: КНОПКА ПРИЛОЖЕНИЙ ---
		Button(
			onClick = { drawerOpen = true },
			modifier = Modifier
				.align(Alignment.CenterHorizontally)
				.padding(bottom = 32.dp)
		) {
			Text("Приложения")
		}
	}

	// Шторка приложений
	if (drawerOpen) {
		AppDrawer(
			appRepository = appRepository,
			gridColumns = gridColumns,
			isDarkTheme = isDarkTheme,
			textColor = textColor,
			onAppClick = { pkg ->
				appRepository.launchApp(pkg, context)
				drawerOpen = false
			},
			onClose = { drawerOpen = false }
		)
	}

	// Диалог "О лаунчере"
	if (aboutOpen) {
		AlertDialog(
			onDismissRequest = { aboutOpen = false },
			properties = DialogProperties(usePlatformDefaultWidth = false),
			modifier = Modifier.padding(32.dp),
			title = { Text("Kasatka Launcher") },
			text = { Text("Beta v1.0\nKotlin + Jetpack Compose") },
			confirmButton = {
				TextButton(onClick = { aboutOpen = false }) { Text("Закрыть") }
			}
		)
	}
}

@Composable
private fun MenuContent(
	menuOpen: Boolean,
	gridColumns: Int,
	isDarkTheme: Boolean,
	showGrid: Boolean,
	textColor: Color,
	menuBg: Color,
	statusBarPadding: androidx.compose.ui.unit.Dp,
	onClose: () -> Unit,
	onCycleGrid: () -> Unit,
	onToggleTheme: () -> Unit,
	onToggleGrid: () -> Unit,
	onAbout: () -> Unit
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.background(menuBg)
			.padding(top = statusBarPadding) // Отступ под статусбар
	) {
		// Шапка меню с кнопкой закрытия
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 16.dp, vertical = 12.dp),
			horizontalArrangement = Arrangement.SpaceBetween,
			verticalAlignment = Alignment.CenterVertically
		) {
			Text("Настройки", style = MaterialTheme.typography.titleMedium, color = textColor)
			IconButton(onClick = onClose) {
				Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = textColor)
			}
		}

		// Пункты меню с каскадной анимацией
		MenuItem(0, menuOpen, textColor, onClick = onCycleGrid) {
			Text("Сетка: $gridColumns колонок", color = textColor)
		}
		MenuItem(1, menuOpen, textColor, onClick = onToggleGrid) {
			Text(if (showGrid) "Скрыть сетку" else "Показать сетку", color = textColor)
		}
		MenuItem(2, menuOpen, textColor, onClick = onToggleTheme) {
			Text(if (isDarkTheme) "Светлая тема" else "Тёмная тема", color = textColor)
		}
		MenuItem(3, menuOpen, textColor, onClick = onAbout) {
			Text("О лаунчере", color = textColor)
		}
		
		Spacer(Modifier.height(16.dp))
	}
}

@Composable
private fun MenuItem(
	index: Int,
	visible: Boolean,
	textColor: Color,
	onClick: () -> Unit,
	content: @Composable () -> Unit
) {
	// Каскадное появление: каждый следующий пункт появляется с задержкой
	AnimatedVisibility(
		visible = visible,
		enter = fadeIn(animationSpec = tween(300, delayMillis = index * 60)) +
				slideInVertically(
					initialOffsetY = { -20 },
					animationSpec = tween(300, delayMillis = index * 60)
				)
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.clickable { onClick() }
				.padding(horizontal = 20.dp, vertical = 14.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			content()
		}
	}
}