package com.kasatka.alauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.AppRepository
import com.kasatka.alauncher.data.HomeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically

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

	val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

	val wallpaperBitmap = remember(wallpaperPath) {
		if (wallpaperPath != null) {
			runCatching { android.graphics.BitmapFactory.decodeFile(wallpaperPath) }.getOrNull()
		} else null
	}

	BackHandler(enabled = drawerOpen || menuOpen || aboutOpen) {
		when {
			aboutOpen -> aboutOpen = false
			drawerOpen -> drawerOpen = false
			menuOpen -> menuOpen = false
		}
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(backgroundColor)
	) {
		// Меню с анимацией выпадения
		AnimatedVisibility(
			visible = menuOpen,
			enter = slideInVertically(
				initialOffsetY = { -it },
				animationSpec = tween(300)
			) + fadeIn(animationSpec = tween(300)),
			exit = slideOutVertically(
				targetOffsetY = { -it },
				animationSpec = tween(200)
			) + fadeOut(animationSpec = tween(200))
		) {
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

		// Рабочий стол
		Box(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
		) {
			// Обои на весь экран без затемнения
			if (wallpaperBitmap != null) {
				Image(
					bitmap = wallpaperBitmap.asImageBitmap(),
					contentDescription = null,
					modifier = Modifier.fillMaxSize(),
					contentScale = ContentScale.Crop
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

			// Кнопка меню (скрывается при открытии)
			AnimatedVisibility(
				visible = !menuOpen,
				enter = fadeIn(animationSpec = tween(200)),
				exit = fadeOut(animationSpec = tween(100))
			) {
				IconButton(
					onClick = { menuOpen = true },
					modifier = Modifier
						.align(Alignment.TopEnd)
						.padding(top = statusBarPadding, end = 16.dp)
				) {
					Icon(Icons.Default.MoreVert, "Меню", tint = textColor)
				}
			}
		}

		// Кнопка приложений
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

	// Экран "О лаунчере"
	if (aboutOpen) {
		AboutScreen(
			isDarkTheme = isDarkTheme,
			onClose = { aboutOpen = false }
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
			.padding(top = statusBarPadding)
	) {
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
	AnimatedVisibility(
		visible = visible,
		enter = fadeIn(animationSpec = tween(250, delayMillis = index * 60)) +
				slideInVertically(
					initialOffsetY = { -10 },
					animationSpec = tween(250, delayMillis = index * 60)
				),
		exit = fadeOut(animationSpec = tween(150))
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