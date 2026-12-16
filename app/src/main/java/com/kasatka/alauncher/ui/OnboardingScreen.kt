package com.kasatka.alauncher.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.HomeRepository

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
	val context = LocalContext.current
	val repo = remember { HomeRepository(context) }
	var wallpaperPath by remember { mutableStateOf<String?>(null) }
	var wallpaperBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

	val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
		if (uri != null) {
			val path = repo.setWallpaperFromUri(context, uri)
			if (path != null) {
				wallpaperPath = path
				wallpaperBitmap = runCatching {
					android.graphics.BitmapFactory.decodeFile(path)
				}.getOrNull()
			}
		}
	}

	Box(
		modifier = Modifier.fillMaxSize().background(Color(0xFF0f0f1a)),
		contentAlignment = Alignment.Center
	) {
		Column(
			horizontalAlignment = Alignment.CenterHorizontally,
			modifier = Modifier.padding(32.dp)
		) {
			Text("Kasatka Launcher", color = Color.White, style = MaterialTheme.typography.headlineMedium)
			Spacer(Modifier.height(8.dp))
			Text("Настройте лаунчер", color = Color.White.copy(alpha = 0.7f))
			Spacer(Modifier.height(32.dp))

			// Мокап экрана с пропорциями смартфона (9:19.5)
			Box(
				modifier = Modifier
					.width(180.dp)
					.aspectRatio(9f / 19.5f)
					.clip(RoundedCornerShape(24.dp))
					.background(Color.Black),
				contentAlignment = Alignment.Center
			) {
				if (wallpaperBitmap != null) {
					Image(
						bitmap = wallpaperBitmap!!.asImageBitmap(),
						contentDescription = null,
						modifier = Modifier.fillMaxSize(),
						contentScale = ContentScale.Crop // Растягивает обои на весь экран мокапа
					)
				} else {
					Box(
						modifier = Modifier.fillMaxSize().background(Color(0xFF1a1a2e)),
						contentAlignment = Alignment.Center
					) {
						Text("Выберите обои", color = Color.White.copy(alpha = 0.5f))
					}
				}

				// Mock-up статусбара
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = 12.dp, vertical = 8.dp),
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.Top
				) {
					Text("9:41", color = Color.White, style = MaterialTheme.typography.labelSmall)
					Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
						Box(Modifier.size(6.dp).background(Color.White, CircleShape))
						Box(Modifier.size(6.dp).background(Color.White, CircleShape))
						Box(Modifier.size(6.dp).background(Color.White, CircleShape))
					}
				}

				// Mock-up иконок
				Column(
					modifier = Modifier
						.fillMaxSize()
						.padding(16.dp),
					verticalArrangement = Arrangement.SpaceBetween
				) {
					Spacer(Modifier.height(40.dp))
					Row(
						modifier = Modifier.fillMaxWidth(),
						horizontalArrangement = Arrangement.SpaceEvenly
					) {
						repeat(4) {
							Box(Modifier.size(32.dp).background(Color.White.copy(alpha = 0.3f), CircleShape))
						}
					}
					Row(
						modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
						horizontalArrangement = Arrangement.SpaceEvenly
					) {
						repeat(4) {
							Box(Modifier.size(32.dp).background(Color.White.copy(alpha = 0.3f), CircleShape))
						}
					}
				}
			}

			Spacer(Modifier.height(32.dp))

			OutlinedButton(onClick = { picker.launch("image/*") }) {
				Text(if (wallpaperPath != null) "Обои выбраны ✓" else "Выбрать обои")
			}

			Spacer(Modifier.height(16.dp))

			Button(onClick = {
				repo.setOnboardingDone()
				onFinish()
			}) {
				Text("Начать")
			}
		}
	}
}