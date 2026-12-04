package com.asciidreams.app.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

object WallpaperHelper {
    fun isAsciiDreamsActive(context: Context): Boolean {
        return try {
            val wm = WallpaperManager.getInstance(context)
            val info = wm.wallpaperInfo ?: return false
            val target = ComponentName(context, AsciiWallpaperService::class.java)
            info.component == target
        } catch (_: Throwable) {
            false
        }
    }

    fun isLiveWallpaperSupported(context: Context): Boolean {
        return try {
            val wm = WallpaperManager.getInstance(context)
            wm.isWallpaperSupported
        } catch (_: Throwable) {
            true
        }
    }

    fun launchLiveWallpaperPicker(context: Context): Boolean {
        val component = ComponentName(context, AsciiWallpaperService::class.java)
        val directIntent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(directIntent)
            true
        } catch (_: Throwable) {
            val fallbackIntent = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(fallbackIntent)
                true
            } catch (_: Throwable) {
                false
            }
        }
    }
}
