package com.asciidreams.engine.animations

import com.asciidreams.engine.core.AsciiAnimation
import com.asciidreams.engine.core.AsciiGrid
import com.asciidreams.engine.core.MathUtils
import com.asciidreams.engine.core.RenderContext
import com.asciidreams.engine.core.effectiveTime
import com.asciidreams.engine.core.gridCenter
import com.asciidreams.engine.model.AnimationCategory
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.AnimationMetadata
import com.asciidreams.engine.model.CustomAnimation
import com.asciidreams.engine.model.CustomMotionMode
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Renders user-created static or multi-frame ASCII art with optional procedural motion overlays.
 */
class CustomAsciiAnimation(
    private val custom: CustomAnimation
) : AsciiAnimation {

    override val metadata: AnimationMetadata = AnimationMetadata(
        id = "custom:${custom.id}",
        name = custom.name,
        description = custom.description.ifBlank { "Custom ASCII creation" },
        category = AnimationCategory.CUSTOM,
        tags = listOf("custom", "${custom.frames.size} frames")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val frames = custom.frames.ifEmpty { listOf("(empty)") }
        val t = effectiveTime(timeSeconds, config)
        val durationSec = (custom.frameDurationMs.coerceIn(40, 5000) / 1000f)
        val frameIndex = (((floor(abs(t) / durationSec).toInt()) % frames.size) + frames.size) % frames.size
        val lines = frames[frameIndex].split('\n')

        val maxLen = lines.maxOfOrNull { it.length } ?: 1
        val (cx, cy) = gridCenter(grid, config, context)

        val motionOffsetX = when (custom.motionMode) {
            CustomMotionMode.FLOAT -> sin(t * 1.4f) * 2.5f
            else -> 0f
        }
        val motionOffsetY = when (custom.motionMode) {
            CustomMotionMode.FLOAT -> sin(t * 2.3f) * 1.4f
            else -> 0f
        }

        val startX = (cx - maxLen / 2f + motionOffsetX).roundToInt()
        val startY = (cy - lines.size / 2f + motionOffsetY).roundToInt()

        for (r in lines.indices) {
            val line = lines[r]
            val waveShift = if (custom.motionMode == CustomMotionMode.WAVE) {
                (sin(t * 3f + r * 0.6f) * 1.6f * config.intensity).roundToInt()
            } else 0
            val y = startY + r
            if (y !in 0 until grid.rows) continue

            for (c in line.indices) {
                val ch = line[c]
                if (ch == ' ') continue
                val x = startX + c + waveShift
                if (x !in 0 until grid.cols) continue

                val intensity = when (custom.motionMode) {
                    CustomMotionMode.PULSE -> (0.55f + 0.45f * sin(t * 3.5f + r * 0.2f)).coerceIn(0.25f, 1f)
                    CustomMotionMode.SHIMMER -> {
                        val h = MathUtils.hash2D(c + floor(t * 6f).toInt(), r, 13)
                        (0.55f + 0.45f * h).coerceIn(0.3f, 1f)
                    }
                    else -> 0.95f
                }
                val accent = if (custom.motionMode == CustomMotionMode.SHIMMER) {
                    MathUtils.hash2D(c, r + floor(t * 4f).toInt(), 5)
                } else {
                    (r.toFloat() / max(1, lines.size))
                }
                grid.setCell(x, y, ch, intensity, accent)
            }
        }
    }
}
