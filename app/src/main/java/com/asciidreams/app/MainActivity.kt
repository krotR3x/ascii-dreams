package com.asciidreams.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.asciidreams.app.ui.navigation.AsciiDreamsAppRoot
import com.asciidreams.app.ui.theme.AsciiDreamsTheme
import com.asciidreams.app.wallpaper.WallpaperHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as AsciiDreamsApplication).repository

        setContent {
            val settings by repository.settingsFlow.collectAsStateWithLifecycle()
            var isWallpaperActive by remember {
                mutableStateOf(WallpaperHelper.isAsciiDreamsActive(this))
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        isWallpaperActive = WallpaperHelper.isAsciiDreamsActive(this@MainActivity)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            AsciiDreamsTheme(accent = settings.uiAccent) {
                AsciiDreamsAppRoot(
                    repository = repository,
                    isWallpaperActive = isWallpaperActive
                )
            }
        }
    }
}
