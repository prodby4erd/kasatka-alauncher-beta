package com.kasatka.alauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.AppRepository
import com.kasatka.alauncher.data.HomeRepository
import com.kasatka.alauncher.model.HomeItem

@Composable
fun HomeGrid(
	appRepository: AppRepository,
	homeRepository: HomeRepository,
	gridColumns: Int,
	wallpaperPath: String?,
	textColor: Color,
	showGrid: Boolean,
	onAppClick: (String) -> Unit
) {
	val layout = remember { mutableStateListOf<HomeItem>() }
	LaunchedEffect(Unit) { layout.addAll(homeRepository.getHomeLayout()) }

	val statusBarsPadding = WindowInsets.statusBars.asPaddingValues()

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(
				top = statusBarsPadding.calculateTopPadding() + 16.dp,
				start = 16.dp,
				end = 16.dp,
				bottom = 100.dp
			)
	) {
		repeat(6) { row ->
			Row(
				modifier = Modifier.weight(1f).fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceEvenly
			) {
				repeat(gridColumns) { col ->
					val item = layout.find { it.row == row && it.col == col }
					Box(
						modifier = Modifier
							.weight(1f)
							.padding(4.dp)
							.clickable { item?.let { onAppClick(it.packageName) } },
						contentAlignment = Alignment.Center
					) {
						if (item != null) {
							val bmp = appRepository.getIcon(item.packageName)
							if (bmp != null) {
								androidx.compose.foundation.Image(
									bitmap = bmp.asImageBitmap(),
									contentDescription = null,
									modifier = Modifier.size(48.dp)
								)
							}
						} else if (showGrid) {
							// Пустая ячейка сетки
							Box(
								Modifier
									.size(48.dp)
									.background(
										textColor.copy(alpha = 0.1f),
										CircleShape
									)
							)
						}
					}
				}
			}
		}
	}
}