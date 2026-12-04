package com.asciidreams.engine.animations

import com.asciidreams.engine.core.AsciiAnimation
import com.asciidreams.engine.core.AsciiGrid
import com.asciidreams.engine.core.MathUtils
import com.asciidreams.engine.core.RenderContext
import com.asciidreams.engine.core.baseVisualRadius
import com.asciidreams.engine.core.effectiveRotation
import com.asciidreams.engine.core.effectiveTime
import com.asciidreams.engine.core.gridCenter
import com.asciidreams.engine.model.AnimationCategory
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.AnimationMetadata
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 1. Classic rotating 3D ASCII Torus (Donut).
 */
class AsciiDonutAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "ascii_donut",
        name = "ASCII Donut",
        description = "Classic rotating 3D ASCII torus with real-time surface lighting.",
        category = AnimationCategory.BASIC,
        tags = listOf("3d", "torus", "classic", "retro"),
        isFeatured = true
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val rot = effectiveRotation(timeSeconds, config, 1.15f)
        val a = rot * 0.9f
        val b = rot * 0.48f
        val cosA = cos(a)
        val sinA = sin(a)
        val cosB = cos(b)
        val sinB = sin(b)

        val (cx, cy) = gridCenter(grid, config, context)
        val radius = baseVisualRadius(grid, config, context)
        val k1 = radius * 1.95f
        val k2 = 4.8f
        val r1 = 0.85f
        val r2 = 1.9f

        val thetaStep = (0.09f / config.intensity.coerceIn(0.6f, 1.8f)).coerceIn(0.045f, 0.14f)
        val phiStep = (0.032f / config.intensity.coerceIn(0.6f, 1.8f)).coerceIn(0.018f, 0.055f)

        var theta = 0f
        while (theta < MathUtils.TWO_PI) {
            val cosTheta = cos(theta)
            val sinTheta = sin(theta)
            val circleX = r2 + r1 * cosTheta
            val circleY = r1 * sinTheta

            var phi = 0f
            while (phi < MathUtils.TWO_PI) {
                val cosPhi = cos(phi)
                val sinPhi = sin(phi)

                val x = circleX * (cosB * cosPhi + sinA * sinB * sinPhi) - circleY * cosA * sinB
                val y = circleX * (sinB * cosPhi - sinA * cosB * sinPhi) + circleY * cosA * cosB
                val z = k2 + cosA * circleX * sinPhi + circleY * sinA
                val ooz = 1f / z

                val xp = (cx + k1 * ooz * x).roundToInt()
                val yp = (cy - (k1 / context.cellAspect) * ooz * y).roundToInt()

                val lum = cosPhi * cosTheta * sinB -
                    cosA * cosTheta * sinPhi -
                    sinA * sinTheta +
                    cosB * (cosA * sinTheta - cosTheta * sinA * sinPhi)

                if (lum > -0.15f) {
                    val normLum = ((lum + 0.15f) / 1.55f).coerceIn(0.08f, 1f)
                    val ch = AsciiGrid.rampChar(ramp, normLum)
                    grid.setDepthCell(xp, yp, ooz, ch, normLum, normLum * 0.65f)
                }
                phi += phiStep
            }
            theta += thetaStep
        }
    }
}

/**
 * 2. Bouncing 3D-shaded ASCII sphere with dynamic floor shadow.
 */
class FloatingBallAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "floating_ball",
        name = "Floating Ball",
        description = "Bouncing 3D ASCII sphere with spinning meridian bands and floor shadow.",
        category = AnimationCategory.BASIC,
        tags = listOf("3d", "sphere", "physics", "bounce")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val t = effectiveTime(timeSeconds, config)
        val rot = effectiveRotation(timeSeconds, config, 1.4f)
        val (cxBase, cyBase) = gridCenter(grid, config, context)
        val radius = baseVisualRadius(grid, config, context) * 0.56f
        val radiusY = radius / context.cellAspect

        val bouncePhase = abs(sin(t * 2.1f))
        val travelX = sin(t * 0.85f) * (grid.cols * 0.18f)
        val floorY = cyBase + radiusY * 1.45f
        val ballCx = cxBase + travelX
        val ballCy = floorY - radiusY * 0.95f - bouncePhase * (radiusY * 1.45f)

        // Draw dynamic shadow on floor
        val shadowScale = (1.15f - bouncePhase * 0.5f).coerceIn(0.4f, 1.2f)
        val shadowRx = radius * shadowScale
        val shadowRy = max(1f, shadowRx * 0.22f / context.cellAspect)
        val syMin = (floorY - shadowRy).roundToInt().coerceAtLeast(0)
        val syMax = (floorY + shadowRy).roundToInt().coerceAtMost(grid.rows - 1)
        val sxMin = (ballCx - shadowRx).roundToInt().coerceAtLeast(0)
        val sxMax = (ballCx + shadowRx).roundToInt().coerceAtMost(grid.cols - 1)
        for (y in syMin..syMax) {
            for (x in sxMin..sxMax) {
                val dx = (x - ballCx) / shadowRx
                val dy = (y - floorY) / shadowRy
                val d = dx * dx + dy * dy
                if (d <= 1f) {
                    val sInt = ((1f - d) * 0.42f * shadowScale).coerceIn(0.08f, 0.5f)
                    grid.setCell(x, y, if (d < 0.45f) '=' else '-', sInt, 0.1f)
                }
            }
        }

        // Draw 3D shaded sphere with spinning stripes
        val minX = (ballCx - radius - 1).roundToInt().coerceAtLeast(0)
        val maxX = (ballCx + radius + 1).roundToInt().coerceAtMost(grid.cols - 1)
        val minY = (ballCy - radiusY - 1).roundToInt().coerceAtLeast(0)
        val maxY = (ballCy + radiusY + 1).roundToInt().coerceAtMost(grid.rows - 1)

        val lx = -0.5f
        val ly = -0.55f
        val lz = 0.67f

        for (y in minY..maxY) {
            val ny = (y - ballCy) / radiusY
            for (x in minX..maxX) {
                val nx = (x - ballCx) / radius
                val r2 = nx * nx + ny * ny
                if (r2 <= 1f) {
                    val nz = sqrt(1f - r2)
                    val diffuse = (nx * lx + ny * ly + nz * lz).coerceAtLeast(0f)
                    val lon = atan2(nx, nz) + rot
                    val stripe = if ((sin(lon * 3f) * cos(ny * 4f)) > 0.1f) 0.18f else 0f
                    val lum = (0.14f + diffuse * 0.78f + stripe * config.intensity.coerceAtMost(1.3f)).coerceIn(0.1f, 1f)
                    val ch = AsciiGrid.rampChar(ramp, lum)
                    grid.setCell(x, y, ch, lum, diffuse * 0.8f)
                }
            }
        }
    }
}

/**
 * 3. Rotating Planet with procedural ASCII continents and ocean shading.
 */
class PlanetAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "planet",
        name = "Planet",
        description = "Rotating 3D world with procedural ASCII continents, oceans, and atmosphere.",
        category = AnimationCategory.BASIC,
        tags = listOf("space", "planet", "3d", "earth")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val rot = effectiveRotation(timeSeconds, config, 0.7f)
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)
        val radius = baseVisualRadius(grid, config, context) * 0.76f
        val radiusY = radius / context.cellAspect

        // Subtle background stars
        val starCount = (35 * config.intensity).roundToInt().coerceIn(10, 80)
        for (i in 0 until starCount) {
            val sx = (MathUtils.hash1D(i, 11) * grid.cols).toInt()
            val sy = (MathUtils.hash1D(i, 23) * grid.rows).toInt()
            val twinkle = 0.25f + 0.45f * MathUtils.pulseWave(t * 2f + i * 1.7f)
            grid.setCell(sx, sy, if (twinkle > 0.55f) '+' else '.', twinkle * 0.6f, 0.2f)
        }

        val tilt = 0.32f
        val cosTilt = cos(tilt)
        val sinTilt = sin(tilt)

        val minX = (cx - radius - 2).roundToInt().coerceAtLeast(0)
        val maxX = (cx + radius + 2).roundToInt().coerceAtMost(grid.cols - 1)
        val minY = (cy - radiusY - 2).roundToInt().coerceAtLeast(0)
        val maxY = (cy + radiusY + 2).roundToInt().coerceAtMost(grid.rows - 1)

        for (y in minY..maxY) {
            val ny = (y - cy) / radiusY
            for (x in minX..maxX) {
                val nx = (x - cx) / radius
                val r2 = nx * nx + ny * ny
                if (r2 <= 1f) {
                    val nz = sqrt(1f - r2)
                    // Apply axial tilt
                    val ty = ny * cosTilt - nz * sinTilt
                    val tz = ny * sinTilt + nz * cosTilt
                    val lon = atan2(nx, tz) + rot
                    val lat = atan2(ty, hypot(nx, tz))

                    val terrain = MathUtils.fbm2D(lon * 1.15f + 10f, lat * 1.8f + 5f, 3, seed = 77)
                    val light = (nx * 0.65f - ny * 0.35f + nz * 0.68f).coerceIn(0.06f, 1f)
                    val isLand = terrain > 0.51f
                    val surface = if (isLand) (0.55f + (terrain - 0.51f) * 1.4f) else 0.28f
                    val lum = (surface * (0.25f + 0.85f * light)).coerceIn(0.08f, 1f)
                    val ch = if (isLand) AsciiGrid.rampChar(ramp, lum) else if (light > 0.35f) '~' else '.'
                    grid.setCell(x, y, ch, lum, if (isLand) 0.75f else 0.2f)
                } else if (r2 <= 1.14f) {
                    // Thin atmospheric rim
                    val rim = 1f - (r2 - 1f) / 0.14f
                    val light = (nx * 0.65f - ny * 0.35f + 0.5f).coerceIn(0.1f, 1f)
                    grid.setCell(x, y, '.', rim * light * 0.55f, 0.9f)
                }
            }
        }
    }
}

/**
 * 4. Saturn — rotating 3D sphere with animated tilted orbital rings.
 */
class SaturnAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "saturn",
        name = "Saturn",
        description = "Rotating banded gas giant encircled by 3D tilted orbital rings.",
        category = AnimationCategory.BASIC,
        tags = listOf("space", "saturn", "rings", "3d")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val rot = effectiveRotation(timeSeconds, config, 0.9f)
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)
        val radius = baseVisualRadius(grid, config, context) * 0.52f
        val wobble = sin(t * 0.6f) * 0.14f
        val tiltX = 1.12f + wobble
        val tiltZ = -0.34f
        val cosTz = cos(tiltZ)
        val sinTz = sin(tiltZ)
        val cosTx = cos(tiltX)
        val sinTx = sin(tiltX)

        // 1. Render Planet Sphere with Z-buffer
        val rStep = 0.08f
        var lat = -PI.toFloat() / 2f
        while (lat <= PI.toFloat() / 2f) {
            val cosLat = cos(lat)
            val sinLat = sin(lat)
            var lon = -PI.toFloat() / 2f
            while (lon <= PI.toFloat() / 2f) {
                val sx = cosLat * sin(lon)
                val sy = sinLat
                val sz = cosLat * cos(lon)

                val rx = sx * cosTz - sy * sinTz
                val ry = sx * sinTz + sy * cosTz
                val xp = (cx + rx * radius).roundToInt()
                val yp = (cy + (ry * radius) / context.cellAspect).roundToInt()

                val band = 0.5f + 0.5f * sin(lat * 9f + sin(lon + rot) * 0.4f)
                val light = (sx * -0.45f + sy * -0.4f + sz * 0.8f).coerceIn(0.1f, 1f)
                val lum = (light * (0.45f + 0.55f * band)).coerceIn(0.1f, 1f)
                val ch = AsciiGrid.rampChar(ramp, lum)
                grid.setDepthCell(xp, yp, sz + 2f, ch, lum, band * 0.4f)
                lon += rStep
            }
            lat += rStep
        }

        // 2. Render 3D Ring Disc with Z-buffer so front passes over and back passes behind
        val ringParticles = (120 * config.intensity).roundToInt().coerceIn(60, 240)
        var r = 1.38f
        while (r <= 2.28f) {
            if (r in 1.78f..1.88f) {
                // Cassini Division gap
                r += 0.07f
                continue
            }
            val angleStep = MathUtils.TWO_PI / ringParticles
            var theta = 0f
            while (theta < MathUtils.TWO_PI) {
                val px = r * cos(theta + rot * 0.5f)
                val pzLocal = r * sin(theta + rot * 0.5f)
                val pyTilted = -pzLocal * sinTx
                val pzTilted = pzLocal * cosTx

                val rx = px * cosTz - pyTilted * sinTz
                val ry = px * sinTz + pyTilted * cosTz
                val xp = (cx + rx * radius).roundToInt()
                val yp = (cy + (ry * radius) / context.cellAspect).roundToInt()

                val ringShade = (0.45f + 0.45f * cos(theta * 2f + rot) + 0.25f * sin(r * 12f)).coerceIn(0.2f, 1f)
                val ch = if (r < 1.78f) AsciiGrid.rampChar(ramp, ringShade) else if (ringShade > 0.6f) ':' else '.'
                grid.setDepthCell(xp, yp, pzTilted + 2f, ch, ringShade, 0.9f)
                theta += angleStep
            }
            r += 0.075f
        }
    }
}

/**
 * 5. Rotating 3D wireframe ASCII Cube.
 */
class CubeAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "cube",
        name = "Cube",
        description = "Rotating 3D wireframe ASCII cube with perspective projection.",
        category = AnimationCategory.BASIC,
        tags = listOf("3d", "wireframe", "geometry", "cube")
    )

    private val vertices = arrayOf(
        floatArrayOf(-1f, -1f, -1f),
        floatArrayOf(1f, -1f, -1f),
        floatArrayOf(1f, 1f, -1f),
        floatArrayOf(-1f, 1f, -1f),
        floatArrayOf(-1f, -1f, 1f),
        floatArrayOf(1f, -1f, 1f),
        floatArrayOf(1f, 1f, 1f),
        floatArrayOf(-1f, 1f, 1f)
    )

    private val edges = arrayOf(
        0 to 1, 1 to 2, 2 to 3, 3 to 0,
        4 to 5, 5 to 6, 6 to 7, 7 to 4,
        0 to 4, 1 to 5, 2 to 6, 3 to 7
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val rot = effectiveRotation(timeSeconds, config, 1.0f)
        val ax = rot * 0.85f
        val ay = rot * 1.1f
        val az = rot * 0.45f

        val (cx, cy) = gridCenter(grid, config, context)
        val scale = baseVisualRadius(grid, config, context) * 1.55f

        val cosX = cos(ax); val sinX = sin(ax)
        val cosY = cos(ay); val sinY = sin(ay)
        val cosZ = cos(az); val sinZ = sin(az)

        val projX = IntArray(8)
        val projY = IntArray(8)
        val projZ = FloatArray(8)

        for (i in 0 until 8) {
            val vx = vertices[i][0]
            val vy = vertices[i][1]
            val vz = vertices[i][2]

            // Rotate X
            val y1 = vy * cosX - vz * sinX
            val z1 = vy * sinX + vz * cosX
            // Rotate Y
            val x2 = vx * cosY + z1 * sinY
            val z2 = -vx * sinY + z1 * cosY
            // Rotate Z
            val x3 = x2 * cosZ - y1 * sinZ
            val y3 = x2 * sinZ + y1 * cosZ

            val dist = 3.8f + z2
            val invZ = 1f / dist
            projX[i] = (cx + x3 * scale * invZ).roundToInt()
            projY[i] = (cy + (y3 * scale * invZ) / context.cellAspect).roundToInt()
            projZ[i] = invZ
        }

        // Draw edges with depth interpolation
        val steps = 36
        for ((a, b) in edges) {
            val x0 = projX[a].toFloat()
            val y0 = projY[a].toFloat()
            val z0 = projZ[a]
            val x1 = projX[b].toFloat()
            val y1 = projY[b].toFloat()
            val z1 = projZ[b]
            val dx = x1 - x0
            val dy = (y1 - y0) * context.cellAspect
            val edgeChar = when {
                abs(dx) > abs(dy) * 2.2f -> '-'
                abs(dy) > abs(dx) * 2.2f -> '|'
                (dx * dy) > 0f -> '\\'
                else -> '/'
            }
            for (s in 0..steps) {
                val u = s / steps.toFloat()
                val px = (x0 + (x1 - x0) * u).roundToInt()
                val py = (y0 + (y1 - y0) * u).roundToInt()
                val pz = z0 + (z1 - z0) * u
                val lum = ((pz - 0.18f) * 5.2f).coerceIn(0.28f, 1f)
                val ch = if (lum > 0.72f) AsciiGrid.rampChar(ramp, lum) else edgeChar
                grid.setDepthCell(px, py, pz, ch, lum, lum * 0.7f)
            }
        }

        // Highlight vertices
        for (i in 0 until 8) {
            val lum = ((projZ[i] - 0.16f) * 5.5f).coerceIn(0.45f, 1f)
            grid.setDepthCell(projX[i], projY[i], projZ[i] + 0.05f, '+', lum, 1f)
        }
    }
}

/**
 * 6. Animated pulsing Heart.
 */
class HeartAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "heart",
        name = "Heart",
        description = "Pulsing mathematical ASCII heart with rhythmic double-beat wave.",
        category = AnimationCategory.BASIC,
        tags = listOf("heart", "pulse", "math", "love")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val t = effectiveTime(timeSeconds, config)
        val rot = effectiveRotation(timeSeconds, config, 0.8f)

        // Realistic lub-dub heartbeat curve
        val beatCycle = (t * 1.15f) % 1f
        val beatNorm = if (beatCycle < 0f) beatCycle + 1f else beatCycle
        val pulse = 1f + 0.14f * expPulse(beatNorm, 0.14f, 0.05f) + 0.08f * expPulse(beatNorm, 0.30f, 0.06f)

        val (cx, cy) = gridCenter(grid, config, context)
        val size = baseVisualRadius(grid, config, context) * 0.78f * pulse
        val sizeY = size / context.cellAspect

        val minX = (cx - size * 1.35f).roundToInt().coerceAtLeast(0)
        val maxX = (cx + size * 1.35f).roundToInt().coerceAtMost(grid.cols - 1)
        val minY = (cy - sizeY * 1.35f).roundToInt().coerceAtLeast(0)
        val maxY = (cy + sizeY * 1.35f).roundToInt().coerceAtMost(grid.rows - 1)

        val shimmerDir = cos(rot)
        for (py in minY..maxY) {
            val y = -(py - cy) / sizeY * 1.25f + 0.15f
            for (px in minX..maxX) {
                val x = (px - cx) / size * 1.25f
                val a = x * x + y * y - 1f
                val f = a * a * a - x * x * y * y * y
                if (f <= 0f) {
                    val depth = (-f).coerceIn(0f, 1.4f).pow(0.32f)
                    val highlight = 0.5f + 0.5f * sin(x * 3f + rot * 2f + y * 2f) * shimmerDir
                    val lum = (0.32f + depth * 0.52f + highlight * 0.25f).coerceIn(0.15f, 1f)
                    val ch = AsciiGrid.rampChar(ramp, lum)
                    grid.setCell(px, py, ch, lum, 0.75f + 0.25f * highlight)
                } else if (f <= 0.18f * config.intensity) {
                    val glow = (1f - f / (0.18f * config.intensity)).coerceIn(0f, 1f) * 0.45f
                    grid.setCell(px, py, '.', glow, 0.9f)
                }
            }
        }
    }

    private fun expPulse(x: Float, center: Float, width: Float): Float {
        val d = (x - center) / width
        return kotlin.math.exp(-d * d)
    }
}

/**
 * 7. Twinkling multi-ray ASCII Star.
 */
class StarAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "star",
        name = "Star",
        description = "Twinkling ASCII star with rotating diffraction rays and sparkles.",
        category = AnimationCategory.BASIC,
        tags = listOf("star", "twinkle", "night", "sparkle")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val t = effectiveTime(timeSeconds, config)
        val rot = effectiveRotation(timeSeconds, config, 0.55f)
        val (cx, cy) = gridCenter(grid, config, context)
        val radius = baseVisualRadius(grid, config, context) * 0.95f

        val pulse = 0.85f + 0.18f * sin(t * 2.8f)
        val rEff = radius * pulse
        val minX = (cx - rEff - 2).roundToInt().coerceAtLeast(0)
        val maxX = (cx + rEff + 2).roundToInt().coerceAtMost(grid.cols - 1)
        val minY = (cy - rEff / context.cellAspect - 2).roundToInt().coerceAtLeast(0)
        val maxY = (cy + rEff / context.cellAspect + 2).roundToInt().coerceAtMost(grid.rows - 1)

        for (y in minY..maxY) {
            val dy = (y - cy) * context.cellAspect
            for (x in minX..maxX) {
                val dx = x - cx
                val dist = hypot(dx, dy)
                if (dist > rEff) continue
                val angle = atan2(dy, dx) - rot
                val rays = abs(cos(angle * 2.5f)).pow(5f)
                val core = (1f - dist / (rEff * 0.45f)).coerceIn(0f, 1f)
                val spike = (1f - dist / rEff).coerceIn(0f, 1f) * rays
                val lum = max(core, spike * 0.95f * config.intensity.coerceAtMost(1.4f)).coerceIn(0f, 1f)
                if (lum > 0.12f) {
                    val ch = if (dist < 1.5f) '@' else AsciiGrid.rampChar(ramp, lum)
                    grid.setCell(x, y, ch, lum, spike)
                }
            }
        }

        // Orbiting mini sparkles
        val sparkleCount = (14 * config.intensity).roundToInt().coerceIn(6, 28)
        for (i in 0 until sparkleCount) {
            val a = rot * 0.9f + i * (MathUtils.TWO_PI / sparkleCount)
            val orbit = rEff * (0.65f + 0.45f * MathUtils.hash1D(i, 91))
            val sx = (cx + cos(a) * orbit).roundToInt()
            val sy = (cy + sin(a) * orbit / context.cellAspect).roundToInt()
            val tw = MathUtils.pulseWave(t * 4f + i * 1.9f)
            if (tw > 0.35f) {
                grid.setCellMaxIntensity(sx, sy, if (tw > 0.78f) '*' else '+', tw * 0.85f, 1f)
            }
        }
    }
}

/**
 * 8. Animated Moon with smoothly cycling lunar phases.
 */
class MoonAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "moon",
        name = "Moon",
        description = "Cratered ASCII moon smoothly cycling through lunar phases.",
        category = AnimationCategory.BASIC,
        tags = listOf("moon", "phases", "night", "space")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val t = effectiveTime(timeSeconds, config)
        val phaseAngle = effectiveRotation(timeSeconds, config, 0.55f)
        val (cx, cy) = gridCenter(grid, config, context)
        val radius = baseVisualRadius(grid, config, context) * 0.75f
        val radiusY = radius / context.cellAspect

        // Starry sky
        val starCount = (45 * config.intensity).roundToInt().coerceIn(15, 90)
        for (i in 0 until starCount) {
            val sx = (MathUtils.hash1D(i, 3) * grid.cols).toInt()
            val sy = (MathUtils.hash1D(i, 7) * grid.rows).toInt()
            val tw = 0.2f + 0.5f * MathUtils.pulseWave(t * 2.2f + i * 2.3f)
            grid.setCell(sx, sy, if (tw > 0.6f) '*' else '.', tw * 0.6f, 0.3f)
        }

        val lx = cos(phaseAngle)
        val lz = sin(phaseAngle)
        val ly = -0.18f

        val minX = (cx - radius - 1).roundToInt().coerceAtLeast(0)
        val maxX = (cx + radius + 1).roundToInt().coerceAtMost(grid.cols - 1)
        val minY = (cy - radiusY - 1).roundToInt().coerceAtLeast(0)
        val maxY = (cy + radiusY + 1).roundToInt().coerceAtMost(grid.rows - 1)

        for (y in minY..maxY) {
            val ny = (y - cy) / radiusY
            for (x in minX..maxX) {
                val nx = (x - cx) / radius
                val r2 = nx * nx + ny * ny
                if (r2 <= 1f) {
                    val nz = sqrt(1f - r2)
                    val sun = (nx * lx + ny * ly + nz * lz).coerceAtLeast(0f)
                    val craterNoise = MathUtils.fbm2D(nx * 2.8f + 4f, ny * 2.8f + 9f, 3, seed = 109)
                    val albedo = if (craterNoise > 0.56f) 0.72f else 1.0f
                    // Subtle earthshine on dark side
                    val lum = (0.09f + sun * 0.91f * albedo).coerceIn(0.08f, 1f)
                    val ch = if (sun < 0.04f) '.' else AsciiGrid.rampChar(ramp, lum)
                    grid.setCell(x, y, ch, lum, sun * 0.45f)
                }
            }
        }
    }
}

/**
 * 9. Swimming ASCII Fish with wagging tail and bubbles.
 */
class FishAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "fish",
        name = "Fish",
        description = "Graceful ASCII fish swimming through currents with rising bubbles.",
        category = AnimationCategory.BASIC,
        tags = listOf("fish", "ocean", "swim", "cute")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cxBase, cyBase) = gridCenter(grid, config, context)

        val spanX = grid.cols * 0.36f
        val xPos = cxBase + sin(t * 0.65f) * spanX
        val vx = cos(t * 0.65f)
        val facingRight = vx >= 0f
        val yPos = cyBase + sin(t * 1.4f) * (grid.rows * 0.14f)
        val tailWag = if (sin(t * 8f) > 0f) 1 else 0

        val rightSprite = if (tailWag == 0) {
            listOf(
                "      __      ",
                "\\  .-'  `-.   ",
                " >{  o     )> ",
                "/  `-.____.'  ",
                "      `'      "
            )
        } else {
            listOf(
                "      __      ",
                " / .-'  `-.   ",
                "< {  o     )> ",
                " \\ `-.____.'  ",
                "      `'      "
            )
        }

        val leftSprite = if (tailWag == 0) {
            listOf(
                "      __      ",
                "   .-'  `-.  /",
                " <(     o  }< ",
                "  `.____.-'  \\",
                "      `'      "
            )
        } else {
            listOf(
                "      __      ",
                "   .-'  `-. \\ ",
                " <(     o  } >",
                "  `.____.-' / ",
                "      `'      "
            )
        }

        // Subtle water current lines
        val waveRows = max(3, grid.rows / 6)
        for (i in 0 until waveRows) {
            val wy = ((i + 0.5f) * grid.rows / waveRows).roundToInt()
            val wx = (((t * 6f + i * 13f) % (grid.cols + 10)) - 5).roundToInt()
            grid.drawText(wx, wy, "~ ~ ~", 0.22f, 0.2f)
        }

        val sprite = if (facingRight) rightSprite else leftSprite
        val sx = (xPos - sprite[0].length / 2f).roundToInt()
        val sy = (yPos - sprite.size / 2f).roundToInt()
        grid.drawSprite(sx, sy, sprite, 0.95f, 0.65f)

        // Rising bubbles from mouth
        val mouthX = if (facingRight) xPos + 7 else xPos - 7
        val bubbleCount = (7 * config.intensity).roundToInt().coerceIn(3, 14)
        for (b in 0 until bubbleCount) {
            val age = ((t * 0.8f + b * 0.17f) % 1f + 1f) % 1f
            val bx = (mouthX + sin(t * 3f + b * 2.1f) * 1.8f).roundToInt()
            val by = (yPos - age * grid.rows * 0.4f).roundToInt()
            val bChar = if (age < 0.33f) '.' else if (age < 0.7f) 'o' else 'O'
            grid.setCell(bx, by, bChar, (1f - age * 0.55f) * 0.85f, 0.9f)
        }
    }
}

/**
 * 10. Floating pixel-style ASCII Ghost.
 */
class GhostAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "ghost",
        name = "Ghost",
        description = "Retro arcade-style ASCII ghost bobbing through digital mist.",
        category = AnimationCategory.BASIC,
        tags = listOf("ghost", "retro", "pixel", "arcade")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cxBase, cyBase) = gridCenter(grid, config, context)

        val gx = cxBase + sin(t * 1.1f) * (grid.cols * 0.16f)
        val gy = cyBase + sin(t * 2.3f) * (grid.rows * 0.08f)
        val blink = (t % 3.4f) > 3.18f
        val lookRight = cos(t * 1.1f) >= 0f
        val eyeStr = when {
            blink -> "-   -"
            lookRight -> "o   o"
            else -> "@   @"
        }
        val hem = if (sin(t * 6f) > 0f) {
            "  /|\\/|\\/|\\/|\\  "
        } else {
            "  \\|/\\|/\\|/\\|/  "
        }

        val sprite = listOf(
            "    .-------.    ",
            "  .'         '.  ",
            " /   $eyeStr   \\ ",
            "|               |",
            "|    .-----.    |",
            "|               |",
            "|               |",
            hem
        )

        // Floating ectoplasm trail
        val wisps = (12 * config.intensity).roundToInt().coerceIn(5, 24)
        for (i in 0 until wisps) {
            val age = ((t * 0.7f + i * 0.11f) % 1f + 1f) % 1f
            val wx = (gx + (MathUtils.hash1D(i, 51) - 0.5f) * 14f + sin(t * 2f + i) * 2f).roundToInt()
            val wy = (gy + 4f + age * 10f).roundToInt()
            val ch = if (age < 0.4f) '*' else '.'
            grid.setCell(wx, wy, ch, (1f - age) * 0.65f, 0.9f)
        }

        val topX = (gx - sprite[0].length / 2f).roundToInt()
        val topY = (gy - sprite.size / 2f).roundToInt()
        grid.drawSprite(topX, topY, sprite, 0.95f, 0.5f)
    }
}
