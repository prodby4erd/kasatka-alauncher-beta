package com.kasatka.alauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import com.kasatka.alauncher.model.AppInfo

class AppRepository(context: Context) {
    
    private val pm: PackageManager = context.packageManager
    private val appCache = mutableListOf<AppInfo>()
    private val iconCache = mutableMapOf<String, Bitmap>()
    private var isLoaded = false
    
    fun getInstalledApps(): List<AppInfo> {
        if (isLoaded && appCache.isNotEmpty()) {
            return appCache
        }
        
        appCache.clear()
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        
        val apps = pm.queryIntentActivities(intent, 0)
        appCache.addAll(
            apps.map {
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
    
    fun getIconBitmap(packageName: String, drawable: android.graphics.drawable.Drawable): Bitmap? {
        iconCache[packageName]?.let { return it }
        
        val bitmap = try {
            Bitmap.createBitmap(
                drawable.intrinsicWidth.coerceAtLeast(1),
                drawable.intrinsicHeight.coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            ).also { bmp ->
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
            }
        } catch (e: Exception) {
            null
        }
        
        bitmap?.let { iconCache[packageName] = it }
        return bitmap
    }
    
    fun launchApp(packageName: String, context: Context) {
        val intent = pm.getLaunchIntentForPackage(packageName)
        intent?.let { context.startActivity(it) }
    }
}