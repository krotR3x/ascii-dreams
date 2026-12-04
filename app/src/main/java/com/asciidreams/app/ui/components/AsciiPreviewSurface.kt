package com.asciidreams.app.ui.components

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.asciidreams.engine.core.AsciiAnimation
import com.asciidreams.engine.core.AsciiRenderer
import com.asciidreams.engine.model.AnimationConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Live Compose Canvas surface that renders any [AsciiAnimation] using the exact same
 * [AsciiRenderer] engine used by the Android Live Wallpaper service.
 */
@Composable
fun AsciiPreviewSurface(
    animation: AsciiAnimation,
    config: AnimationConfig,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    targetFpsOverride: Int? = null,
    fontSizeMultiplier: Float = 1.0f,
    maxGridDim: Int = 140
) {
    val renderer = remember { AsciiRenderer() }
    val scaledDensity = LocalDensity.current.fontScale * LocalDensity.current.density
    var timeSeconds by remember { mutableFloatStateOf(1.25f) }

    val effectiveFps = (targetFpsOverride ?: config.fpsLimit).coerceIn(4, 60)
    val effectiveConfig = remember(config, fontSizeMultiplier) {
        if (fontSizeMultiplier == 1.0f) {
            config
        } else {
            config.copy(fontSizeSp = (config.fontSizeSp * fontSizeMultiplier).coerceIn(6f, 28f))
        }
    }

    LaunchedEffect(animation.metadata.id, animate, effectiveFps) {
        if (!animate) return@LaunchedEffect
        val startMs = SystemClock.elapsedRealtime() - (timeSeconds * 1000f).toLong()
        val intervalMs = (1000L / effectiveFps).coerceAtLeast(16L)
        while (isActive) {
            timeSeconds = (SystemClock.elapsedRealtime() - startMs) / 1000f
            delay(intervalMs)
        }
    }

    Box(
        modifier = modifier.background(Color(effectiveConfig.backgroundColor)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width.toInt()
            val h = size.height.toInt()
            if (w > 0 && h > 0) {
                // Trigger redraw whenever timeSeconds advances
                val t = timeSeconds
                drawIntoCanvas { canvas ->
                    renderer.renderFrame(
                        canvas = canvas.nativeCanvas,
                        widthPx = w,
                        heightPx = h,
                        scaledDensity = scaledDensity,
                        animation = animation,
                        config = effectiveConfig,
                        timeSeconds = t,
                        parallaxX = 0f,
                        currentTimeMillis = System.currentTimeMillis(),
                        maxGridDim = maxGridDim
                    )
                }
            }
        }
        if (!animate) {
            Text(
                text = "PAUSED",
                color = Color(effectiveConfig.characterColor).copy(alpha = 0.25f),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}
