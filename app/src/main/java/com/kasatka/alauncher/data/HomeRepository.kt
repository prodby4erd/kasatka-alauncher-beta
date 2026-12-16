package com.kasatka.alauncher.data

import android.content.Context
import android.net.Uri
import com.kasatka.alauncher.model.HomeItem

class HomeRepository(context: Context) {
    private val prefs = context.getSharedPreferences("kasatka", Context.MODE_PRIVATE)

    fun isOnboardingDone(): Boolean = prefs.getBoolean("onboarding_done", false)
    fun setOnboardingDone() { prefs.edit().putBoolean("onboarding_done", true).apply() }

    fun getWallpaperUri(): String? = prefs.getString("wallpaper_uri", null)
    fun setWallpaperUri(uri: String) { prefs.edit().putString("wallpaper_uri", uri).apply() }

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