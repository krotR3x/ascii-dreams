package com.asciidreams.engine.core

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Reusable character-cell buffer for rendering a single ASCII frame without per-frame allocations.
 */
class AsciiGrid(
    initialCols: Int = 40,
    initialRows: Int = 60
) {
    var cols: Int = initialCols.coerceAtLeast(1)
        private set
    var rows: Int = initialRows.coerceAtLeast(1)
        private set

    var chars: CharArray = CharArray(cols * rows) { ' ' }
        private set
    var intensities: FloatArray = FloatArray(cols * rows)
        private set
    var accents: FloatArray = FloatArray(cols * rows)
        private set
    var zBuffer: FloatArray = FloatArray(cols * rows)
        private set

    fun resize(newCols: Int, newRows: Int) {
        val safeCols = newCols.coerceAtLeast(1)
        val safeRows = newRows.coerceAtLeast(1)
        if (safeCols == cols && safeRows == rows) return
        cols = safeCols
        rows = safeRows
        val size = cols * rows
        if (chars.size < size) {
            chars = CharArray(size) { ' ' }
            intensities = FloatArray(size)
            accents = FloatArray(size)
            zBuffer = FloatArray(size)
        }
    }

    fun clear() {
        val size = cols * rows
        chars.fill(' ', 0, size)
        intensities.fill(0f, 0, size)
        accents.fill(0f, 0, size)
        zBuffer.fill(Float.NEGATIVE_INFINITY, 0, size)
    }

    fun setCell(x: Int, y: Int, ch: Char, intensity: Float = 1f, accent: Float = 0f) {
        if (x < 0 || x >= cols || y < 0 || y >= rows) return
        val idx = y * cols + x
        chars[idx] = ch
        intensities[idx] = intensity.coerceIn(0f, 1f)
        accents[idx] = accent.coerceIn(0f, 1f)
    }

    fun setCellMaxIntensity(x: Int, y: Int, ch: Char, intensity: Float, accent: Float = 0f) {
        if (x < 0 || x >= cols || y < 0 || y >= rows) return
        val idx = y * cols + x
        val clamped = intensity.coerceIn(0f, 1f)
        if (clamped >= intensities[idx] || chars[idx] == ' ') {
            chars[idx] = ch
            intensities[idx] = clamped
            accents[idx] = accent.coerceIn(0f, 1f)
        }
    }

    fun setDepthCell(
        x: Int,
        y: Int,
        invDepth: Float,
        ch: Char,
        intensity: Float,
        accent: Float = 0f
    ) {
        if (x < 0 || x >= cols || y < 0 || y >= rows) return
        val idx = y * cols + x
        if (invDepth > zBuffer[idx]) {
            zBuffer[idx] = invDepth
            chars[idx] = ch
            intensities[idx] = intensity.coerceIn(0f, 1f)
            accents[idx] = accent.coerceIn(0f, 1f)
        }
    }

    fun drawText(x: Int, y: Int, text: String, intensity: Float = 1f, accent: Float = 0f) {
        if (y < 0 || y >= rows) return
        for (i in text.indices) {
            val cx = x + i
            if (cx in 0 until cols) {
                val ch = text[i]
                if (ch != ' ') {
                    setCell(cx, y, ch, intensity, accent)
                }
            }
        }
    }

    fun drawTextCentered(centerX: Int, y: Int, text: String, intensity: Float = 1f, accent: Float = 0f) {
        drawText(centerX - text.length / 2, y, text, intensity, accent)
    }

    fun drawSprite(
        topLeftX: Int,
        topLeftY: Int,
        lines: List<String>,
        intensity: Float = 1f,
        accent: Float = 0f,
        transparentChar: Char = ' '
    ) {
        for (rowIdx in lines.indices) {
            val y = topLeftY + rowIdx
            if (y !in 0 until rows) continue
            val line = lines[rowIdx]
            for (colIdx in line.indices) {
                val ch = line[colIdx]
                if (ch != transparentChar) {
                    setCell(topLeftX + colIdx, y, ch, intensity, accent)
                }
            }
        }
    }

    fun drawLine(
        x0: Int,
        y0: Int,
        x1: Int,
        y1: Int,
        ch: Char,
        intensity: Float = 1f,
        accent: Float = 0f
    ) {
        var cx = x0
        var cy = y0
        val dx = abs(x1 - x0)
        val sx = if (x0 < x1) 1 else -1
        val dy = -abs(y1 - y0)
        val sy = if (y0 < y1) 1 else -1
        var err = dx + dy
        var steps = 0
        val maxSteps = cols + rows + 16
        while (steps++ < maxSteps) {
            setCellMaxIntensity(cx, cy, ch, intensity, accent)
            if (cx == x1 && cy == y1) break
            val e2 = 2 * err
            if (e2 >= dy) {
                err += dy
                cx += sx
            }
            if (e2 <= dx) {
                err += dx
                cy += sy
            }
        }
    }

    companion object {
        fun rampChar(ramp: String, value: Float): Char {
            if (ramp.isEmpty()) return '#'
            val clamped = value.coerceIn(0f, 1f)
            val index = (clamped * (ramp.length - 1)).roundToInt().coerceIn(0, ramp.length - 1)
            return ramp[index]
        }
    }
}
