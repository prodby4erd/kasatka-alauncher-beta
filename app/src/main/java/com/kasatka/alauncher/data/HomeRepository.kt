package com.kasatka.alauncher.data

import android.content.Context
import android.net.Uri
import com.kasatka.alauncher.model.HomeItem
import java.io.File

class HomeRepository(context: Context) {
	private val prefs = context.getSharedPreferences("kasatka", Context.MODE_PRIVATE)
	private val wallpaperDir = File(context.filesDir, "wallpapers")

	init {
		if (!wallpaperDir.exists()) wallpaperDir.mkdirs()
	}

	fun isOnboardingDone(): Boolean = prefs.getBoolean("onboarding_done", false)
	fun setOnboardingDone() { prefs.edit().putBoolean("onboarding_done", true).apply() }

	// Возвращает абсолютный путь к файлу (постоянный)
	fun getWallpaperPath(): String? = prefs.getString("wallpaper_path", null)

	// Копирует URI во внутреннее хранилище и сохраняет путь
	fun setWallpaperFromUri(context: Context, uri: Uri): String? {
		return try {
			val inputStream = context.contentResolver.openInputStream(uri) ?: return null
			val file = File(wallpaperDir, "wallpaper_${System.currentTimeMillis()}.jpg")
			inputStream.use { input ->
				file.outputStream().use { output ->
					input.copyTo(output)
				}
			}
			val path = file.absolutePath
			prefs.edit().putString("wallpaper_path", path).apply()
			path
		} catch (e: Exception) {
			null
		}
	}

	fun getHomeLayout(): List<HomeItem> {
		val raw = prefs.getString("home_layout", "") ?: return emptyList()
		return raw.split(";").filter { it.isNotBlank() }.mapNotNull { entry ->
			val parts = entry.split(",")
			if (parts.size == 3) HomeItem(parts[0], parts[1].toInt(), parts[2].toInt()) else null
		}
	}

	fun saveHomeLayout(items: List<HomeItem>) {
		val raw = items.joinToString(";") { "${it.packageName},${it.row},${it.col}" }
		prefs.edit().putString("home_layout", raw).apply()
	}
}