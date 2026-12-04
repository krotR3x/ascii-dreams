package com.asciidreams.engine.core

import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.AnimationDirection
import com.asciidreams.engine.model.AnimationMetadata
import kotlin.math.min

data class RenderContext(
    val cellAspect: Float = 1.85f,
    val parallaxX: Float = 0f,
    val currentTimeMillis: Long = System.currentTimeMillis()
)

interface AsciiAnimation {
    val metadata: AnimationMetadata
    fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext)
}

/**
 * Computes effective animation time respecting speed and direction.
 */
fun effectiveTime(timeSeconds: Float, config: AnimationConfig): Float {
    val scaled = timeSeconds * config.animationSpeed
    return when (config.direction) {
        AnimationDirection.FORWARD -> scaled
        AnimationDirection.REVERSE -> -scaled
        AnimationDirection.PING_PONG -> MathUtils.triangleWave(scaled, 12f)
    }
}

/**
 * Computes effective rotation angle respecting animation speed, rotation speed, and direction.
 */
fun effectiveRotation(timeSeconds: Float, config: AnimationConfig, baseRate: Float = 1f): Float {
    val t = effectiveTime(timeSeconds, config)
    return t * config.rotationSpeed * baseRate
}

/**
 * Returns center X and center Y in grid cell coordinates with user offset and parallax applied.
 */
fun gridCenter(grid: AsciiGrid, config: AnimationConfig, context: RenderContext): Pair<Float, Float> {
    val cx = grid.cols * (0.5f + config.offsetX) + context.parallaxX * grid.cols * 0.08f
    val cy = grid.rows * (0.5f + config.offsetY)
    return cx to cy
}

/**
 * Returns a base visual radius in cell-width units scaled cleanly for portrait & landscape screens.
 */
fun baseVisualRadius(grid: AsciiGrid, config: AnimationConfig, context: RenderContext): Float {
    val widthUnits = grid.cols.toFloat()
    val heightUnits = grid.rows.toFloat() * context.cellAspect
    return min(widthUnits, heightUnits) * 0.42f * config.objectSize
}
