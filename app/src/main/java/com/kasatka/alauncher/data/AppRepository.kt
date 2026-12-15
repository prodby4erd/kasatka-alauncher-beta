package com.kasatka.alauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.kasatka.alauncher.model.AppInfo

class AppRepository(private val context: Context) {
    
    fun getInstalledApps(): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        
        val apps = pm.queryIntentActivities(intent, 0)
        return apps.map {
            AppInfo(
                appName = it.loadLabel(pm).toString(),
                packageName = it.activityInfo.packageName,
                icon = it.activityInfo.loadIcon(pm)
            )
        }.sortedBy { it.appName.lowercase() }
    }
    
    fun launchApp(packageName: String) {
        val intent = pm.getLaunchIntentForPackage(packageName)
        intent?.let {
            context.startActivity(it)
        }
    }
    
    private val pm: PackageManager = context.packageManager
}