package com.asciidreams.engine.core

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

object MathUtils {
    const val TWO_PI: Float = (2.0 * PI).toFloat()

    fun hash2D(x: Int, y: Int, seed: Int = 0): Float {
        var h = x * 374761393 + y * 668265263 + seed * 1442695041
        h = (h xor (h ushr 13)) * 1274126177
        h = h xor (h ushr 16)
        return ((h and 0x7FFFFFFF).toFloat() / 0x7FFFFFFF.toFloat())
    }

    fun hash1D(n: Int, seed: Int = 0): Float {
        var h = n * 747796405 + seed * 2891336453.toInt()
        h = ((h ushr ((h ushr 28) + 4)) xor h) * 277803737
        h = h xor (h ushr 22)
        return ((h and 0x7FFFFFFF).toFloat() / 0x7FFFFFFF.toFloat())
    }

    fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    fun valueNoise2D(x: Float, y: Float, seed: Int = 42): Float {
        val xi = floor(x).toInt()
        val yi = floor(y).toInt()
        val xf = x - xi
        val yf = y - yi
        val u = xf * xf * (3f - 2f * xf)
        val v = yf * yf * (3f - 2f * yf)

        val n00 = hash2D(xi, yi, seed)
        val n10 = hash2D(xi + 1, yi, seed)
        val n01 = hash2D(xi, yi + 1, seed)
        val n11 = hash2D(xi + 1, yi + 1, seed)

        val nx0 = lerp(n00, n10, u)
        val nx1 = lerp(n01, n11, u)
        return lerp(nx0, nx1, v)
    }

    fun fbm2D(x: Float, y: Float, octaves: Int = 3, seed: Int = 42): Float {
        var value = 0f
        var amp = 0.5f
        var freq = 1f
        var norm = 0f
        for (i in 0 until octaves) {
            value += amp * valueNoise2D(x * freq, y * freq, seed + i * 17)
            norm += amp
            amp *= 0.5f
            freq *= 2.02f
        }
        return if (norm > 0f) value / norm else 0f
    }

    fun triangleWave(t: Float, period: Float): Float {
        if (period <= 0f) return t
        val phase = ((t % period) + period) % period / period
        return if (phase < 0.5f) phase * 2f * period else (2f - phase * 2f) * period
    }

    fun pulseWave(t: Float): Float = 0.5f + 0.5f * sin(t)
}
