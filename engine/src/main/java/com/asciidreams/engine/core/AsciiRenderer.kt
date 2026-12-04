package com.asciidreams.engine.core

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.asciidreams.engine.model.AnimationConfig
import kotlin.math.roundToInt

/**
 * High-performance Android Canvas renderer for [AsciiGrid].
 * Uses pre-allocated Paint shade/color buckets and run-length batched drawText calls
 * with zero per-frame String allocations.
 */
class AsciiRenderer {
    private val grid = AsciiGrid()
    private val measurePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.MONOSPACE
    }

    private val shadeLevels = 10
    private val accentLevels = 3
    private val paints: Array<Array<Paint>> = Array(accentLevels) {
        Array(shadeLevels) {
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
            }
        }
    }

    private var cachedBgColor: Int = 0
    private var cachedFgColor: Int = 0
    private var cachedAccentColor: Int = 0
    private var cachedFontPx: Float = -1f
    private var cachedBrightness: Float = -1f
    private var cachedUseGradient: Boolean = false

    private var cellWidth: Float = 12f
    private var cellHeight: Float = 20f
    private var ascent: Float = -16f

    fun renderFrame(
        canvas: Canvas,
        widthPx: Int,
        heightPx: Int,
        scaledDensity: Float,
        animation: AsciiAnimation,
        config: AnimationConfig,
        timeSeconds: Float,
        parallaxX: Float = 0f,
        currentTimeMillis: Long = System.currentTimeMillis(),
        maxGridDim: Int = 180
    ) {
        if (widthPx <= 0 || heightPx <= 0) return
        val safeConfig = config.sanitized()
        val effectiveFontPx = ((safeConfig.fontSizeSp * scaledDensity) /
            (0.45f + 0.55f * safeConfig.density)).coerceIn(8f, 96f)

        ensurePaintsAndMetrics(safeConfig, effectiveFontPx)

        val cols = (widthPx / cellWidth).toInt().coerceIn(8, maxGridDim)
        val rows = (heightPx / cellHeight).toInt().coerceIn(8, maxGridDim)
        grid.resize(cols, rows)
        grid.clear()

        val cellAspect = (cellHeight / cellWidth).coerceIn(1.1f, 3.0f)
        val context = RenderContext(
            cellAspect = cellAspect,
            parallaxX = parallaxX,
            currentTimeMillis = currentTimeMillis
        )

        animation.render(grid, timeSeconds, safeConfig, context)

        canvas.drawColor(safeConfig.backgroundColor)

        val originX = (widthPx - cols * cellWidth) * 0.5f
        val originY = (heightPx - rows * cellHeight) * 0.5f - ascent

        val chars = grid.chars
        val intensities = grid.intensities
        val accents = grid.accents
        val useGradient = safeConfig.useAccentGradient
        val brightness = safeConfig.brightness

        for (row in 0 until rows) {
            val rowOffset = row * cols
            val y = originY + row * cellHeight
            var col = 0
            while (col < cols) {
                val idx = rowOffset + col
                val ch = chars[idx]
                val rawIntensity = intensities[idx]
                if (ch == ' ' || rawIntensity <= 0.02f) {
                    col++
                    continue
                }

                val shadeBucket = computeShadeBucket(rawIntensity, brightness)
                val accentBucket = computeAccentBucket(accents[idx], useGradient, col, row, cols, rows)

                // Draw non-ASCII glyphs individually so system font fallback width never shifts neighbors
                if (ch.code > 0x7E || ch.code < 0x20) {
                    canvas.drawText(
                        chars,
                        idx,
                        1,
                        originX + col * cellWidth,
                        y,
                        paints[accentBucket][shadeBucket]
                    )
                    col++
                    continue
                }

                val runStart = col
                col++
                while (col < cols) {
                    val nextIdx = rowOffset + col
                    val nextCh = chars[nextIdx]
                    val nextIntensity = intensities[nextIdx]
                    if (nextCh == ' ' || nextIntensity <= 0.02f || nextCh.code > 0x7E || nextCh.code < 0x20) {
                        break
                    }
                    val nextShade = computeShadeBucket(nextIntensity, brightness)
                    val nextAccent = computeAccentBucket(accents[nextIdx], useGradient, col, row, cols, rows)
                    if (nextShade != shadeBucket || nextAccent != accentBucket) {
                        break
                    }
                    col++
                }

                val runLength = col - runStart
                canvas.drawText(
                    chars,
                    rowOffset + runStart,
                    runLength,
                    originX + runStart * cellWidth,
                    y,
                    paints[accentBucket][shadeBucket]
                )
            }
        }
    }

    private fun computeShadeBucket(intensity: Float, brightness: Float): Int {
        val scaled = (intensity * brightness).coerceIn(0f, 1f)
        return (scaled * (shadeLevels - 1)).roundToInt().coerceIn(0, shadeLevels - 1)
    }

    private fun computeAccentBucket(
        cellAccent: Float,
        useGradient: Boolean,
        col: Int,
        row: Int,
        cols: Int,
        rows: Int
    ): Int {
        val blend = if (useGradient) {
            val grad = ((col.toFloat() / cols.coerceAtLeast(1)) * 0.55f +
                (row.toFloat() / rows.coerceAtLeast(1)) * 0.45f)
            (cellAccent * 0.6f + grad * 0.7f).coerceIn(0f, 1f)
        } else {
            cellAccent.coerceIn(0f, 1f)
        }
        return when {
            blend < 0.25f -> 0
            blend < 0.70f -> 1
            else -> 2
        }
    }

    private fun ensurePaintsAndMetrics(config: AnimationConfig, effectiveFontPx: Float) {
        val fontChanged = kotlin.math.abs(effectiveFontPx - cachedFontPx) > 0.25f
        val colorChanged = config.backgroundColor != cachedBgColor ||
            config.characterColor != cachedFgColor ||
            config.accentColor != cachedAccentColor ||
            config.useAccentGradient != cachedUseGradient ||
            kotlin.math.abs(config.brightness - cachedBrightness) > 0.01f

        if (fontChanged) {
            cachedFontPx = effectiveFontPx
            measurePaint.textSize = effectiveFontPx
            cellWidth = measurePaint.measureText("M").coerceAtLeast(4f)
            val fm = measurePaint.fontMetrics
            ascent = fm.ascent
            cellHeight = (fm.descent - fm.ascent + fm.leading * 0.5f).coerceAtLeast(cellWidth * 1.25f)
            for (a in 0 until accentLevels) {
                for (s in 0 until shadeLevels) {
                    paints[a][s].textSize = effectiveFontPx
                }
            }
        }

        if (colorChanged || fontChanged) {
            cachedBgColor = config.backgroundColor
            cachedFgColor = config.characterColor
            cachedAccentColor = config.accentColor
            cachedUseGradient = config.useAccentGradient
            cachedBrightness = config.brightness

            for (a in 0 until accentLevels) {
                val blendT = a / (accentLevels - 1).toFloat()
                val baseColor = lerpColor(config.characterColor, config.accentColor, blendT)
                for (s in 0 until shadeLevels) {
                    val alphaFactor = 0.14f + 0.86f * (s / (shadeLevels - 1).toFloat())
                    val alpha = (Color.alpha(baseColor) * alphaFactor).roundToInt().coerceIn(20, 255)
                    paints[a][s].color = Color.argb(
                        alpha,
                        Color.red(baseColor),
                        Color.green(baseColor),
                        Color.blue(baseColor)
                    )
                }
            }
        }
    }

    private fun lerpColor(c1: Int, c2: Int, t: Float): Int {
        val r = (Color.red(c1) + (Color.red(c2) - Color.red(c1)) * t).roundToInt().coerceIn(0, 255)
        val g = (Color.green(c1) + (Color.green(c2) - Color.green(c1)) * t).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(c1) + (Color.blue(c2) - Color.blue(c1)) * t).roundToInt().coerceIn(0, 255)
        val a = (Color.alpha(c1) + (Color.alpha(c2) - Color.alpha(c1)) * t).roundToInt().coerceIn(0, 255)
        return Color.argb(a, r, g, b)
    }
}
