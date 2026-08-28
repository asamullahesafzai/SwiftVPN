package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppListProvider(private val context: Context) {

    suspend fun getInstalledApps(selectedPackages: Set<String>): List<InstalledApp> = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                mainIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            packageManager.queryIntentActivities(mainIntent, 0)
        }

        val apps = mutableListOf<InstalledApp>()
        val seenPackages = mutableSetOf<String>()

        for (resolveInfo in resolveInfos) {
            val packageName = resolveInfo.activityInfo.packageName
            if (packageName == context.packageName) continue // Skip our own app
            if (seenPackages.contains(packageName)) continue
            seenPackages.add(packageName)

            val appName = resolveInfo.loadLabel(packageManager).toString()
            val icon = resolveInfo.loadIcon(packageManager)
            val isSystem = try {
                val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    packageManager.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0L))
                } else {
                    packageManager.getApplicationInfo(packageName, 0)
                }
                (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            } catch (e: Exception) {
                false
            }

            apps.add(
                InstalledApp(
                    packageName = packageName,
                    appName = appName,
                    icon = icon,
                    isSystemApp = isSystem,
                    isSelected = selectedPackages.contains(packageName)
                )
            )
        }

        // If very few apps returned (e.g. in basic emulator environment), provide common app placeholders
        if (apps.isEmpty()) {
            val defaultApps = listOf(
                InstalledApp("com.google.android.youtube", "YouTube", null, false, selectedPackages.contains("com.google.android.youtube")),
                InstalledApp("com.android.chrome", "Chrome Browser", null, false, selectedPackages.contains("com.android.chrome")),
                InstalledApp("com.spotify.music", "Spotify", null, false, selectedPackages.contains("com.spotify.music")),
                InstalledApp("com.netflix.mediaclient", "Netflix", null, false, selectedPackages.contains("com.netflix.mediaclient")),
                InstalledApp("com.whatsapp", "WhatsApp", null, false, selectedPackages.contains("com.whatsapp")),
                InstalledApp("com.instagram.android", "Instagram", null, false, selectedPackages.contains("com.instagram.android")),
                InstalledApp("org.telegram.messenger", "Telegram", null, false, selectedPackages.contains("org.telegram.messenger")),
                InstalledApp("com.twitter.android", "X / Twitter", null, false, selectedPackages.contains("com.twitter.android"))
            )
            apps.addAll(defaultApps)
        }

        apps.sortedWith(
            compareByDescending<InstalledApp> { it.isSelected }
                .thenBy { it.appName.lowercase() }
        )
    }
}
