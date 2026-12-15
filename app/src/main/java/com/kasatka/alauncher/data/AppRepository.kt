package com.kasatka.alauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.runtime.mutableStateMapOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(context: Context) {

    private val pm: PackageManager = context.packageManager
    private val appCache = mutableListOf<AppInfo>()
    private var isLoaded = false

    // Потокобезопасный снапшот-кэш: запись из фона -> авто-рекомпозиция
    val iconCache = mutableStateMapOf<String, Bitmap>()

    fun getInstalledApps(): List<AppInfo> {
        if (isLoaded && appCache.isNotEmpty()) return appCache
        appCache.clear()
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        appCache.addAll(
            pm.queryIntentActivities(intent, 0).map {
                AppInfo(
                    appName = it.loadLabel(pm).toString(),
                    packageName = it.activityInfo.packageName,
                    icon = it.activityInfo.loadIcon(pm)
                )
            }.sortedBy { it.appName.lowercase() }
        )
        isLoaded = true
        return appCache
    }

    // Масштабирование до 96px -> экономия памяти и скорости
    private fun drawableToSmallBitmap(drawable: android.graphics.drawable.Drawable): Bitmap? {
        return try {
            val size = 96
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
            bmp
        } catch (e: Exception) { null }
    }

    suspend fun buildIconCache() = withContext(Dispatchers.Default) {
        for (app in getInstalledApps()) {
            if (!iconCache.containsKey(app.packageName)) {
                drawableToSmallBitmap(app.icon)?.let { iconCache[app.packageName] = it }
            }
        }
    }

    fun launchApp(packageName: String, context: Context) {
        pm.getLaunchIntentForPackage(packageName)?.let { context.startActivity(it) }
    }
}