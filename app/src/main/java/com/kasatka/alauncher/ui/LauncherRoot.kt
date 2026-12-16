package com.kasatka.alauncher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.AppRepository
import com.kasatka.alauncher.data.HomeRepository
import com.kasatka.alauncher.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val MenuEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

@Composable
fun LauncherRoot() {
	val context = LocalContext.current
	val appRepository = remember { AppRepository(context) }
	val homeRepository = remember { HomeRepository(context) }

	var onboardingDone by remember { mutableStateOf(homeRepository.isOnboardingDone()) }
	var wallpaperUri by remember { mutableStateOf(homeRepository.getWallpaperUri()) }

	if (!onboardingDone) {
		OnboardingScreen {
			onboardingDone = true
			wallpaperUri = homeRepository.getWallpaperUri()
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

	val backgroundColor = if (isDarkTheme) Color(0xFF0f0f1a) else Color(0xFFf5f5f5)
	val textColor = if (isDarkTheme) Color.White else Color.Black
	val menuBg = if (isDarkTheme) Color(0xFF1c1c2e) else Color(0xFFffffff)

	var draggingApp by remember { mutableStateOf<AppInfo?>(null) }
	var dragOffset by remember { mutableStateOf(IntOffset.Zero) }

	val wallpaperBitmap = remember(wallpaperUri) {
		if (wallpaperUri != null) {
			runCatching {
				android.provider.MediaStore.Images.Media.getBitmap(
					context.contentResolver,
					android.net.Uri.parse(wallpaperUri)
				)
			}.getOrNull()
		} else null
	}

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(backgroundColor)
	) {
		if (wallpaperBitmap != null) {
			Image(
				bitmap = wallpaperBitmap.asImageBitmap(),
				contentDescription = null,
				modifier = Modifier.fillMaxSize().alpha(0.4f)
			)
		}

		HomeGrid(
			appRepository = appRepository,
			homeRepository = homeRepository,
			gridColumns = gridColumns,
			wallpaperUri = wallpaperUri,
			textColor = textColor,
			onAddItem = { }
		)

		IconButton(
			onClick = { menuOpen = !menuOpen },
			modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
		) {
			Icon(Icons.Default.MoreVert, "Меню", tint = textColor)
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
					gridColumns = when (gridColumns) {
						3 -> 4
						4 -> 5
						5 -> 3
						else -> 4
					}
				},
				onToggleTheme = { isDarkTheme = !isDarkTheme },
				onAbout = { aboutOpen = true }
			)
		}

		Button(
			onClick = { drawerOpen = true },
			modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp)
		) {
			Text("Приложения")
		}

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
				onClose = { drawerOpen = false },
				onDragStart = { app -> draggingApp = app },
				onDragEnd = { offset ->
					dragOffset = offset
					draggingApp = null
				}
			)
		}

		draggingApp?.let { app ->
			val bmp = appRepository.getIcon(app.packageName)
			if (bmp != null) {
				Image(
					bitmap = bmp.asImageBitmap(),
					contentDescription = null,
					modifier = Modifier
						.size(64.dp)
						.offset { dragOffset }
						.alpha(0.8f)
				)
			}
		}
	}

	if (aboutOpen) {
		AlertDialog(
			onDismissRequest = { aboutOpen = false },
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
	textColor: Color,
	menuBg: Color,
	onCycleGrid: () -> Unit,
	onToggleTheme: () -> Unit,
	onAbout: () -> Unit
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.background(menuBg)
			.padding(vertical = 8.dp)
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
			Text(
				if (isDarkTheme) "Светлая тема" else "Тёмная тема",
				color = textColor
			)
		}
		MenuItem(2, menuOpen, textColor, onClick = onAbout) {
			Text("О лаунчере", color = textColor)
		}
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
	val alpha by animateFloatAsState(
		targetValue = if (visible) 1f else 0.6f,
		animationSpec = tween(
			350,
			delayMillis = if (visible) index * 70 else 0,
			easing = MenuEasing
		),
		label = "fade"
	)
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable { onClick() }
			.padding(horizontal = 20.dp, vertical = 14.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		Box(modifier = Modifier.alpha(alpha)) { content() }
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