package com.kasatka.alauncher.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.AppRepository
import com.kasatka.alauncher.data.HomeRepository
import com.kasatka.alauncher.model.HomeItem
import kotlinx.coroutines.delay

@Composable
fun HomeGrid(
	appRepository: AppRepository,
	homeRepository: HomeRepository,
	gridColumns: Int,
	rows: Int = 6,
	wallpaperUri: String?,
	textColor: Color,
	onAddItem: (HomeItem) -> Unit
) {
	val layout = remember { mutableStateListOf<HomeItem>() }
	LaunchedEffect(Unit) { layout.addAll(homeRepository.getHomeLayout()) }

	var showGridOverlay by remember { mutableStateOf(false) }
	var overlayAlpha by remember { mutableFloatStateOf(0f) }
	LaunchedEffect(gridColumns) {
		showGridOverlay = true
		overlayAlpha = 1f
		delay(500)
		overlayAlpha = 0f
		delay(500)
		showGridOverlay = false
	}
	val animAlpha by animateFloatAsState(
		targetValue = overlayAlpha,
		animationSpec = tween(500),
		label = "grid"
	)

	Box(modifier = Modifier.fillMaxSize()) {
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(horizontal = 16.dp, vertical = 32.dp)
		) {
			repeat(rows) { row ->
				Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
					repeat(gridColumns) { col ->
						val item = layout.find { it.row == row && it.col == col }
						Box(
							modifier = Modifier
								.weight(1f)
								.padding(4.dp),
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
							}
						}
					}
				}
			}
		}

		if (showGridOverlay) {
			Column(
				modifier = Modifier
					.fillMaxSize()
					.alpha(animAlpha)
					.padding(horizontal = 16.dp, vertical = 32.dp)
			) {
				repeat(rows) {
					Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
						repeat(gridColumns) {
							Box(
								Modifier
									.weight(1f)
									.padding(4.dp)
									.background(Color.White.copy(alpha = 0.15f), CircleShape)
							)
						}
					}
				}
			}
		}
	}
}