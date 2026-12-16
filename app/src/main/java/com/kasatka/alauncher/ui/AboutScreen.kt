package com.kasatka.alauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AboutScreen(
	isDarkTheme: Boolean,
	onClose: () -> Unit
) {
	val backgroundColor = if (isDarkTheme) Color(0xFF0f0f1a) else Color(0xFFf5f5f5)
	val textColor = if (isDarkTheme) Color.White else Color.Black
	val cardBg = if (isDarkTheme) Color(0xFF1c1c2e) else Color(0xFFffffff)

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(backgroundColor)
			.verticalScroll(rememberScrollState())
	) {
		// Шапка
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(16.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			IconButton(onClick = onClose) {
				Icon(Icons.Default.ArrowBack, "Назад", tint = textColor)
			}
			Spacer(Modifier.width(8.dp))
			Text(
				"О лаунчере",
				style = MaterialTheme.typography.headlineSmall,
				color = textColor
			)
		}

		Spacer(Modifier.height(16.dp))

		// Версия
		Card(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 16.dp),
			colors = CardDefaults.cardColors(containerColor = cardBg)
		) {
			Column(modifier = Modifier.padding(20.dp)) {
				Text(
					"Kasatka Launcher",
					style = MaterialTheme.typography.titleLarge,
					color = textColor
				)
				Spacer(Modifier.height(8.dp))
				Text(
					"Версия 1.1.0-beta",
					style = MaterialTheme.typography.bodyMedium,
					color = textColor.copy(alpha = 0.7f)
				)
				Spacer(Modifier.height(4.dp))
				Text(
					"Собрано: 16 декабря 2026",
					style = MaterialTheme.typography.bodySmall,
					color = textColor.copy(alpha = 0.5f)
				)
			}
		}

		Spacer(Modifier.height(16.dp))

		// Changelog
		Card(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 16.dp),
			colors = CardDefaults.cardColors(containerColor = cardBg)
		) {
			Column(modifier = Modifier.padding(20.dp)) {
				Text(
					"История изменений",
					style = MaterialTheme.typography.titleMedium,
					color = textColor
				)
				Spacer(Modifier.height(12.dp))

				Text(
					"1.1.0-beta (16.12.2026)",
					style = MaterialTheme.typography.titleSmall,
					color = textColor
				)
				Spacer(Modifier.height(4.dp))
				Text("• Обои на весь экран без полос", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.8f))
				Text("• Убрано затемнение обоев", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.8f))
				Text("• Убран заголовок из меню", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.8f))
				Text("• Кнопка меню скрывается при открытии", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.8f))
				Text("• Анимация выпадения меню", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.8f))
				Text("• Каскадная анимация пунктов", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.8f))
				Text("• Экран «О лаунчере» с changelog", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.8f))

				Spacer(Modifier.height(16.dp))

				Text(
					"1.0.0-beta (15.12.2026)",
					style = MaterialTheme.typography.titleSmall,
					color = textColor.copy(alpha = 0.6f)
				)
				Spacer(Modifier.height(4.dp))
				Text("• Базовый лаунчер", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.6f))
				Text("• Список приложений с поиском", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.6f))
				Text("• Настройки (сетка, тема)", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.6f))
				Text("• Onboarding с обоями", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.6f))
			}
		}

		Spacer(Modifier.height(32.dp))
	}
}