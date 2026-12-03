package com.auratv.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

data class TvAppInfo(
    val packageName: String,
    val label: String,
    val banner: ImageBitmap?,
    val icon: ImageBitmap?,
    val launchIntent: Intent
)

data class SystemShortcut(
    val id: String,
    val label: String,
    val subtitle: String,
    val action: String
)

object AppRepository {

    fun loadInstalledApps(context: Context): List<TvAppInfo> {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val discovered = linkedMapOf<String, TvAppInfo>()

        // 1. Prioritize Leanback Android TV apps
        val leanbackIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val leanbackApps = pm.queryIntentActivities(leanbackIntent, PackageManager.MATCH_ALL)

        for (ri in leanbackApps) {
            val pkg = ri.activityInfo.packageName
            if (pkg == selfPkg || discovered.containsKey(pkg)) continue
            val intent = pm.getLeanbackLaunchIntentForPackage(pkg) ?: pm.getLaunchIntentForPackage(pkg) ?: continue
            val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            val banner = ri.activityInfo.loadBanner(pm)?.toImageBitmap(320, 180)
                ?: ri.activityInfo.applicationInfo.loadBanner(pm)?.toImageBitmap(320, 180)
            val icon = ri.loadIcon(pm)?.toImageBitmap(128, 128)
            discovered[pkg] = TvAppInfo(pkg, label, banner, icon, intent)
        }

        // 2. Include standard sideloaded apps that don't declare a Leanback activity
        val standardIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val standardApps = pm.queryIntentActivities(standardIntent, PackageManager.MATCH_ALL)

        for (ri in standardApps) {
            val pkg = ri.activityInfo.packageName
            if (pkg == selfPkg || discovered.containsKey(pkg)) continue
            val intent = pm.getLaunchIntentForPackage(pkg) ?: continue
            val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            val icon = ri.loadIcon(pm)?.toImageBitmap(128, 128)
            discovered[pkg] = TvAppInfo(pkg, label, null, icon, intent)
        }

        return discovered.values.sortedBy { it.label.lowercase() }
    }

    fun systemShortcuts(): List<SystemShortcut> = listOf(
        SystemShortcut("settings", "TV Settings", "System & Device", Settings.ACTION_SETTINGS),
        SystemShortcut("wifi", "Network", "Wi-Fi & Ethernet", Settings.ACTION_WIFI_SETTINGS),
        SystemShortcut("apps", "Applications", "Manage Installed", Settings.ACTION_APPLICATION_SETTINGS),
        SystemShortcut("display", "Display", "Picture & Screen", Settings.ACTION_DISPLAY_SETTINGS),
        SystemShortcut("bluetooth", "Remotes", "Bluetooth Devices", Settings.ACTION_BLUETOOTH_SETTINGS)
    )

    private fun Drawable.toImageBitmap(maxWidth: Int, maxHeight: Int): ImageBitmap? {
        return try {
            if (this is BitmapDrawable && bitmap != null) {
                bitmap.asImageBitmap()
            } else {
                val w = intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(maxWidth) ?: maxWidth
                val h = intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(maxHeight) ?: maxHeight
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                setBounds(0, 0, canvas.width, canvas.height)
                draw(canvas)
                bmp.asImageBitmap()
            }
        } catch (_: Exception) {
            null
        }
    }
}
