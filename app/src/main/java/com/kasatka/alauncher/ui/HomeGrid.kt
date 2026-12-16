package com.kasatka.alauncher.ui

import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.AppRepository
import com.kasatka.alauncher.data.HomeRepository
import com.kasatka.alauncher.model.HomeItem
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlinx.coroutines.withContext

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

    // Визуализация сетки при смене gridColumns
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
    val animAlpha by animateFloatAsState(targetValue = overlayAlpha, animationSpec = tween(500), label = "grid")

    Box(modifier = Modifier.fillMaxSize()) {
        // Сетка ячеек
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 32.dp)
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

        // Overlay визуализации сетки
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