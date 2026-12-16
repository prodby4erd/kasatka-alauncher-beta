package com.kasatka.alauncher.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import com.kasatka.alauncher.model.AppInfo

class AppRepository(context: Context) {
    private val pm = context.packageManager
    private val iconCache = HashMap<String, Bitmap>()
    private var apps: List<AppInfo> = emptyList()
    private var loaded = false

    fun getInstalledApps(): List<AppInfo> {
        if (loaded) return apps
        val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        apps = pm.queryIntentActivities(intent, 0)
            .map {
                AppInfo(
                    it.loadLabel(pm).toString(),
                    it.activityInfo.packageName,
                    it.activityInfo.loadIcon(pm)
                )
            }
            .distinctBy { it.packageName }   // убираем дубли
            .sortedBy { it.appName.lowercase() }
        loaded = true
        return apps
    }

    fun preloadIcons() {
        if (iconCache.isNotEmpty()) return
        for (app in getInstalledApps()) {
            try {
                val size = 96
                val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val c = Canvas(bmp)
                app.icon.setBounds(0, 0, size, size)
                app.icon.draw(c)
                iconCache[app.packageName] = bmp
            } catch (_: Exception) {}
        }
    }

    fun getIcon(packageName: String): Bitmap? = iconCache[packageName]

    fun launchApp(packageName: String, context: Context) {
        pm.getLaunchIntentForPackage(packageName)?.let { context.startActivity(it) }
    }
}