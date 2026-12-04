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
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 11. Matrix Rain — falling ASCII character streams with glowing heads.
 */
class MatrixRainAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "matrix_rain",
        name = "Matrix Rain",
        description = "Cascading digital rain streams with luminous head glyphs and fading trails.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("matrix", "rain", "code", "cyber"),
        isFeatured = true
    )

    private val glyphs = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ$#@%&*+=?"

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val streamDensity = config.intensity.coerceIn(0.4f, 1.8f)

        for (col in 0 until grid.cols) {
            val activeRoll = MathUtils.hash1D(col, 13)
            if (activeRoll > 0.62f * streamDensity) continue

            val speed = 6f + MathUtils.hash1D(col, 31) * 14f
            val trailLen = (6f + MathUtils.hash1D(col, 47) * (grid.rows * 0.45f) * streamDensity)
                .coerceIn(3f, max(3f, grid.rows.toFloat()))
            val phase = MathUtils.hash1D(col, 79) * (grid.rows + trailLen + 12f)
            val cycle = grid.rows + trailLen + 6f
            val headPos = ((t * speed + phase) % cycle + cycle) % cycle

            for (row in 0 until grid.rows) {
                val dist = headPos - row
                if (dist >= 0f && dist < trailLen) {
                    val norm = 1f - (dist / trailLen)
                    val isHead = dist < 1.15f
                    val charSeed = floor(t * 7f).toInt() + col * 31 + row * 17
                    val gIdx = (MathUtils.hash1D(charSeed, 99) * glyphs.length).toInt()
                        .coerceIn(0, glyphs.length - 1)
                    val ch = glyphs[gIdx]
                    val lum = if (isHead) 1.0f else (norm.pow(1.4f) * 0.82f).coerceIn(0.1f, 0.85f)
                    grid.setCell(col, row, ch, lum, if (isHead) 1.0f else norm * 0.35f)
                }
            }
        }
    }
}

/**
 * 12. Space — 3D starfield warp with distant drifting planets.
 */
class SpaceAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "space",
        name = "Space",
        description = "3D warp-speed starfield rushing past a drifting ringed planetoid.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("space", "stars", "warp", "cosmos")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)
        val starCount = (110 * config.intensity).roundToInt().coerceIn(40, 260)

        for (i in 0 until starCount) {
            val angle = MathUtils.hash1D(i, 19) * MathUtils.TWO_PI
            val radial = 0.08f + MathUtils.hash1D(i, 41) * 0.95f
            val speed = 0.25f + MathUtils.hash1D(i, 63) * 0.55f
            val z = 1f - (((t * speed + MathUtils.hash1D(i, 88)) % 1f + 1f) % 1f)
            val invZ = 1f / (z + 0.08f)

            val px = (cx + cos(angle) * radial * grid.cols * 0.14f * invZ).roundToInt()
            val py = (cy + sin(angle) * radial * grid.rows * 0.14f * invZ).roundToInt()

            if (px in 0 until grid.cols && py in 0 until grid.rows) {
                val lum = (1f - z).coerceIn(0.18f, 1f)
                val ch = when {
                    lum > 0.85f -> '@'
                    lum > 0.65f -> '*'
                    lum > 0.4f -> '+'
                    else -> '.'
                }
                grid.setCellMaxIntensity(px, py, ch, lum, lum * 0.7f)
            }
        }

        // Drifting distant planetoid in upper-right quadrant
        val px = cx + grid.cols * 0.22f + sin(t * 0.3f) * 3f
        val py = cy - grid.rows * 0.18f + cos(t * 0.25f) * 1.5f
        val pr = max(2.8f, baseVisualRadius(grid, config, context) * 0.24f)
        val pry = pr / context.cellAspect
        val minX = (px - pr).roundToInt().coerceAtLeast(0)
        val maxX = (px + pr).roundToInt().coerceAtMost(grid.cols - 1)
        val minY = (py - pry).roundToInt().coerceAtLeast(0)
        val maxY = (py + pry).roundToInt().coerceAtMost(grid.rows - 1)
        val ramp = config.effectiveRamp()
        for (y in minY..maxY) {
            val ny = (y - py) / pry
            for (x in minX..maxX) {
                val nx = (x - px) / pr
                val r2 = nx * nx + ny * ny
                if (r2 <= 1f) {
                    val nz = sqrt(1f - r2)
                    val lum = (0.15f + (nx * -0.5f - ny * 0.4f + nz * 0.75f).coerceAtLeast(0f) * 0.85f)
                        .coerceIn(0.12f, 1f)
                    grid.setCell(x, y, AsciiGrid.rampChar(ramp, lum), lum, 0.9f)
                }
            }
        }
    }
}

/**
 * 13. Aquarium — animated multi-fish ecosystem, swaying kelp, and rising bubbles.
 */
class AquariumAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "aquarium",
        name = "Aquarium",
        description = "Living underwater ASCII reef with swimming fish, swaying kelp, and bubbles.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("aquarium", "fish", "water", "nature")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)

        // Subtle top water ripples
        for (x in 0 until grid.cols) {
            val wave = sin(x * 0.25f + t * 2.2f)
            grid.setCell(x, 1 + if (wave > 0.3f) 0 else 1, '~', 0.45f, 0.4f)
        }

        // Seafloor sand & pebbles
        val floorY = grid.rows - 2
        if (floorY > 4) {
            for (x in 0 until grid.cols) {
                val ch = if (MathUtils.hash1D(x, 12) > 0.75f) 'o' else '_'
                grid.setCell(x, floorY, ch, 0.45f, 0.1f)
                grid.setCell(x, floorY + 1, '.', 0.3f, 0.1f)
            }
        }

        // Swaying kelp stalks
        val kelpCount = max(3, grid.cols / 10)
        for (k in 0 until kelpCount) {
            val baseX = ((k + 0.5f) * grid.cols / kelpCount + (MathUtils.hash1D(k, 5) - 0.5f) * 4f).roundToInt()
            val height = (grid.rows * (0.22f + MathUtils.hash1D(k, 9) * 0.22f)).roundToInt()
            for (h in 1..height) {
                val y = floorY - h
                if (y <= 2) break
                val sway = sin(t * 2.1f + h * 0.45f + k * 1.3f) * (h / 5f).coerceAtMost(1.8f)
                val x = (baseX + sway).roundToInt()
                val ch = if (sway > 0.2f) ')' else if (sway < -0.2f) '(' else '|'
                grid.setCell(x, y, ch, 0.55f, 0.25f)
            }
        }

        // Multiple fish swimming across the screen
        val fishCount = (5 * config.intensity).roundToInt().coerceIn(3, 10)
        for (f in 0 until fishCount) {
            val goRight = f % 2 == 0
            val speed = 4.5f + MathUtils.hash1D(f, 21) * 5.5f
            val span = grid.cols + 18f
            val rawX = ((t * speed + MathUtils.hash1D(f, 33) * span) % span + span) % span
            val fx = if (goRight) rawX - 9f else (grid.cols + 9f) - rawX
            val baseY = grid.rows * (0.2f + 0.6f * MathUtils.hash1D(f, 44))
            val fy = baseY + sin(t * 1.8f + f * 2.1f) * 2.2f

            val sprite = when {
                f % 3 == 0 && goRight -> listOf("><(((º>")
                f % 3 == 0 && !goRight -> listOf("<º)))><")
                goRight -> listOf("  __", "><_'>", "  ''")
                else -> listOf(" __ ", "<'_><", " '' ")
            }
            grid.drawSprite(fx.roundToInt(), fy.roundToInt(), sprite, 0.92f, if (f % 2 == 0) 0.85f else 0.35f)
        }

        // Rising bubbles
        val bubbles = (14 * config.intensity).roundToInt().coerceIn(6, 30)
        for (b in 0 until bubbles) {
            val bxBase = MathUtils.hash1D(b, 71) * grid.cols
            val speed = 4f + MathUtils.hash1D(b, 83) * 4f
            val age = ((t * speed + MathUtils.hash1D(b, 95) * grid.rows) % grid.rows + grid.rows) % grid.rows
            val by = (grid.rows - 2 - age).roundToInt()
            val bx = (bxBase + sin(t * 2.5f + b) * 1.2f).roundToInt()
            val ch = if (age < grid.rows * 0.35f) '.' else if (age < grid.rows * 0.7f) 'o' else 'O'
            grid.setCellMaxIntensity(bx, by, ch, 0.75f, 0.9f)
        }
    }
}

/**
 * 14. Fire — procedural cellular ASCII fire simulation.
 */
class FireAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "fire",
        name = "Fire",
        description = "Procedural ASCII flame simulation with rising heat plumes and embers.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("fire", "flames", "procedural", "simulation")
    )

    private var heat: FloatArray = FloatArray(0)
    private var bufCols: Int = 0
    private var bufRows: Int = 0
    private var stepCounter: Int = 0

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val cols = grid.cols
        val rows = grid.rows
        if (cols != bufCols || rows != bufRows) {
            bufCols = cols
            bufRows = rows
            heat = FloatArray(cols * rows)
        }

        val ramp = config.effectiveRamp()
        val t = effectiveTime(timeSeconds, config)
        stepCounter++

        // Seed bottom fire bed with flickering noise
        val bottomRow = rows - 1
        for (x in 0 until cols) {
            val n = MathUtils.fbm2D(x * 0.22f, t * 5.5f, 2, seed = 31)
            val edgeFade = 1f - abs((x.toFloat() / max(1, cols - 1)) - 0.5f) * 0.55f
            heat[bottomRow * cols + x] = ((0.55f + n * 0.75f) * edgeFade * config.intensity).coerceIn(0f, 1.35f)
        }

        // Propagate heat upward with turbulence and cooling
        val coolingBase = (0.032f / config.intensity.coerceIn(0.5f, 1.8f)).coerceIn(0.015f, 0.06f)
        for (y in 0 until rows - 1) {
            val rowOffset = y * cols
            val belowOffset = (y + 1) * cols
            for (x in 0 until cols) {
                val left = heat[belowOffset + max(0, x - 1)]
                val center = heat[belowOffset + x]
                val right = heat[belowOffset + minOf(cols - 1, x + 1)]
                val wind = (MathUtils.hash2D(x + stepCounter, y, 7) - 0.48f) * 0.04f
                val cool = coolingBase * (0.6f + MathUtils.hash2D(x, y + stepCounter, 19) * 0.9f)
                val next = ((left * 0.24f + center * 0.52f + right * 0.24f) - cool + wind)
                    .coerceIn(0f, 1.25f)
                heat[rowOffset + x] = next
            }
        }

        // Render heat buffer to ASCII grid
        for (y in 0 until rows) {
            val rowOffset = y * cols
            for (x in 0 until cols) {
                val v = heat[rowOffset + x]
                if (v > 0.08f) {
                    val norm = v.coerceIn(0f, 1f)
                    val ch = AsciiGrid.rampChar(ramp, norm)
                    grid.setCell(x, y, ch, norm, norm)
                }
            }
        }

        // Floating sparks/embers above the flame tips
        val embers = (12 * config.intensity).roundToInt().coerceIn(4, 24)
        for (e in 0 until embers) {
            val age = ((t * 0.9f + MathUtils.hash1D(e, 14)) % 1f + 1f) % 1f
            val ex = (cols * (0.15f + 0.7f * MathUtils.hash1D(e, 28)) + sin(t * 4f + e) * 2.5f).roundToInt()
            val ey = (rows * (0.85f - age * 0.78f)).roundToInt()
            if (age > 0.1f) {
                grid.setCellMaxIntensity(ex, ey, if (age < 0.5f) '*' else '.', (1f - age) * 0.85f, 1f)
            }
        }
    }
}

/**
 * 15. Waves — layered animated ASCII ocean.
 */
class WavesAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "waves",
        name = "Waves",
        description = "Rolling ocean swells with foamy crests and shimmering moonlight reflections.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("ocean", "waves", "water", "zen")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val horizonY = (grid.rows * (0.34f + config.offsetY * 0.4f)).roundToInt().coerceIn(1, max(1, grid.rows - 4))

        // Subtle night sky stars above horizon
        for (i in 0 until 24) {
            val sx = (MathUtils.hash1D(i, 4) * grid.cols).toInt()
            val sy = (MathUtils.hash1D(i, 8) * (horizonY - 1)).toInt()
            val tw = 0.25f + 0.4f * MathUtils.pulseWave(t * 1.8f + i)
            grid.setCell(sx, sy, '.', tw, 0.3f)
        }

        // Layered sine waves from horizon down to bottom
        val waveLayers = max(4, (grid.rows - horizonY))
        for (y in horizonY until grid.rows) {
            val depth = (y - horizonY).toFloat() / max(1, waveLayers)
            val speed = 1.2f + depth * 2.6f
            val freq = 0.22f - depth * 0.08f
            val amp = (0.4f + depth * 1.4f) * config.intensity.coerceIn(0.5f, 1.8f)

            for (x in 0 until grid.cols) {
                val h1 = sin(x * freq + t * speed + y * 0.4f)
                val h2 = cos(x * freq * 1.7f - t * speed * 0.7f)
                val crest = (h1 * 0.65f + h2 * 0.35f) * amp

                val ch = when {
                    crest > 0.65f -> '^'
                    crest > 0.25f -> '~'
                    crest > -0.25f -> '-'
                    else -> '_'
                }
                val lum = (0.28f + depth * 0.45f + crest.coerceAtLeast(0f) * 0.28f).coerceIn(0.15f, 1f)
                val isFoam = crest > 0.65f
                grid.setCell(x, y, ch, lum, if (isFoam) 1f else depth * 0.4f)
            }
        }
    }
}

/**
 * 16. Galaxy — rotating logarithmic spiral galaxy.
 */
class GalaxyAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "galaxy",
        name = "Galaxy",
        description = "Rotating spiral galaxy of glowing ASCII stars and cosmic dust lanes.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("galaxy", "spiral", "space", "stars")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val rot = effectiveRotation(timeSeconds, config, 0.5f)
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)
        val radius = baseVisualRadius(grid, config, context) * 1.15f

        val starCount = (280 * config.intensity).roundToInt().coerceIn(100, 600)
        val arms = 3
        val tiltY = 0.58f // subtle inclination

        for (i in 0 until starCount) {
            val u = MathUtils.hash1D(i, 101)
            val r = u.pow(0.75f) * radius
            val armIndex = i % arms
            val armOffset = armIndex * (MathUtils.TWO_PI / arms)
            val scatter = (MathUtils.hash1D(i, 202) - 0.5f) * (0.45f + u * 0.85f)
            // Inner stars orbit slightly faster (differential rotation)
            val angularSpeed = rot * (1.35f - u * 0.6f)
            val theta = u * 4.4f + armOffset + scatter - angularSpeed

            val x = cx + cos(theta) * r
            val y = cy + (sin(theta) * r * tiltY) / context.cellAspect
            val ix = x.roundToInt()
            val iy = y.roundToInt()

            val coreGlow = (1f - u).pow(1.4f)
            val twinkle = 0.82f + 0.18f * sin(t * 3.5f + i)
            val lum = ((0.22f + coreGlow * 0.78f) * twinkle).coerceIn(0.15f, 1f)
            val ch = if (u < 0.1f) '@' else if (lum > 0.72f) '*' else AsciiGrid.rampChar(ramp, lum)
            grid.setCellMaxIntensity(ix, iy, ch, lum, 1f - u * 0.6f)
        }
    }
}

/**
 * 17. Black Hole — dark event horizon with swirling relativistic accretion disk.
 */
class BlackHoleAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "black_hole",
        name = "Black Hole",
        description = "Event horizon framed by a swirling accretion disk and gravitational lensing halo.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("black hole", "physics", "space", "gravity")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val rot = effectiveRotation(timeSeconds, config, 1.5f)
        val (cx, cy) = gridCenter(grid, config, context)
        val horizonR = baseVisualRadius(grid, config, context) * 0.38f

        // Background lensing stars
        for (i in 0 until 55) {
            val sx = (MathUtils.hash1D(i, 15) * grid.cols).toInt()
            val sy = (MathUtils.hash1D(i, 35) * grid.rows).toInt()
            val dist = hypot(sx - cx, (sy - cy) * context.cellAspect)
            if (dist > horizonR * 1.15f) {
                grid.setCell(sx, sy, '.', 0.35f, 0.2f)
            }
        }

        // Photon ring & lensed vertical halo
        val minX = (cx - horizonR * 3.1f).roundToInt().coerceAtLeast(0)
        val maxX = (cx + horizonR * 3.1f).roundToInt().coerceAtMost(grid.cols - 1)
        val minY = (cy - horizonR * 2.2f / context.cellAspect).roundToInt().coerceAtLeast(0)
        val maxY = (cy + horizonR * 2.2f / context.cellAspect).roundToInt().coerceAtMost(grid.rows - 1)

        for (y in minY..maxY) {
            val dy = (y - cy) * context.cellAspect
            for (x in minX..maxX) {
                val dx = x - cx
                val dist = hypot(dx, dy)
                if (dist < horizonR * 0.94f) {
                    // Event horizon void
                    continue
                }

                // Photon sphere bright edge
                val photonRing = kotlin.math.exp(-((dist - horizonR * 1.04f) / (horizonR * 0.16f)).pow(2f))
                // Tilted accretion disk ellipse
                val diskDist = hypot(dx, dy * 3.3f)
                val angle = atan2(dy * 3.3f, dx)
                val swirl = 0.5f + 0.5f * sin(angle * 3f + rot * 2.2f - diskDist * 0.35f)
                val doppler = (0.7f - 0.35f * (dx / (horizonR * 2.6f))).coerceIn(0.35f, 1.2f)
                val diskBand = if (diskDist in (horizonR * 0.96f)..(horizonR * 2.95f)) {
                    val radialFade = 1f - ((diskDist - horizonR * 0.96f) / (horizonR * 1.99f))
                    (radialFade.pow(0.75f) * (0.45f + 0.55f * swirl) * doppler).coerceIn(0f, 1f)
                } else 0f

                val lum = max(photonRing * 0.95f, diskBand * config.intensity.coerceAtMost(1.4f)).coerceIn(0f, 1f)
                if (lum > 0.12f) {
                    val ch = AsciiGrid.rampChar(ramp, lum)
                    grid.setCell(x, y, ch, lum, photonRing.coerceAtLeast(swirl * 0.7f))
                }
            }
        }
    }
}

/**
 * 18. DNA — rotating 3D double helix strand with base-pair rungs.
 */
class DnaAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "dna",
        name = "DNA",
        description = "Rotating 3D ASCII double helix with glowing base-pair rungs.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("dna", "helix", "3d", "science")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val rot = effectiveRotation(timeSeconds, config, 1.8f)
        val (cx, cy) = gridCenter(grid, config, context)
        val amplitude = baseVisualRadius(grid, config, context) * 0.45f
        val halfHeight = (grid.rows * 0.44f * config.objectSize).coerceIn(2f, max(2f, grid.rows * 0.49f))
        val startY = (cy - halfHeight).roundToInt().coerceAtLeast(0)
        val endY = (cy + halfHeight).roundToInt().coerceAtMost(grid.rows - 1)

        for (y in startY..endY) {
            val phase = (y - cy) * 0.28f + rot
            val sinP = sin(phase)
            val cosP = cos(phase)

            val x1 = (cx + sinP * amplitude).roundToInt()
            val z1 = cosP
            val x2 = (cx - sinP * amplitude).roundToInt()
            val z2 = -cosP

            // Draw base-pair rung every 2 rows
            if ((y and 1) == 0) {
                val left = minOf(x1, x2)
                val right = maxOf(x1, x2)
                val midZ = 0f
                for (rx in (left + 1) until right) {
                    val ch = if ((rx + y) % 3 == 0) '=' else '-'
                    grid.setDepthCell(rx, y, midZ + 2f, ch, 0.55f, 0.6f)
                }
            }

            // Draw strand 1 & strand 2 backbones
            val lum1 = (0.4f + (z1 + 1f) * 0.3f).coerceIn(0.25f, 1f)
            val ch1 = if (z1 > 0.3f) '@' else if (z1 > -0.2f) 'O' else 'o'
            grid.setDepthCell(x1, y, z1 + 2f, ch1, lum1, 0.9f)

            val lum2 = (0.4f + (z2 + 1f) * 0.3f).coerceIn(0.25f, 1f)
            val ch2 = if (z2 > 0.3f) '@' else if (z2 > -0.2f) 'O' else 'o'
            grid.setDepthCell(x2, y, z2 + 2f, ch2, lum2, 0.25f)
        }
    }
}

/**
 * 19. Clouds — slowly drifting procedural ASCII clouds.
 */
class CloudsAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "clouds",
        name = "Clouds",
        description = "Softly drifting procedural ASCII clouds floating across a calm sky.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("clouds", "sky", "calm", "procedural")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val t = effectiveTime(timeSeconds, config)
        val driftX = t * 0.35f
        val driftY = sin(t * 0.2f) * 0.12f
        val threshold = (0.52f - (config.intensity - 1f) * 0.1f).coerceIn(0.32f, 0.68f)

        for (y in 0 until grid.rows) {
            val ny = y * 0.14f + driftY
            for (x in 0 until grid.cols) {
                val nx = x * 0.065f - driftX
                val n = MathUtils.fbm2D(nx, ny, octaves = 3, seed = 64)
                if (n > threshold) {
                    val density = ((n - threshold) / (1f - threshold)).coerceIn(0f, 1f)
                    val ch = AsciiGrid.rampChar(ramp, density * 0.9f)
                    grid.setCell(x, y, ch, (0.28f + density * 0.72f).coerceIn(0.2f, 1f), density * 0.5f)
                } else if (MathUtils.hash2D(x, y, 5) > 0.992f) {
                    grid.setCell(x, y, '.', 0.22f, 0.8f)
                }
            }
        }
    }
}

/**
 * 20. Mountain — animated night landscape with parallax ridges, stars, and crescent moon.
 */
class MountainAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "mountain",
        name = "Mountain",
        description = "Moonlit parallax mountain range beneath twinkling stars and drifting mist.",
        category = AnimationCategory.ADVANCED,
        tags = listOf("mountain", "landscape", "night", "nature")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)

        // Twinkling night sky
        val starCount = (55 * config.intensity).roundToInt().coerceIn(20, 120)
        for (i in 0 until starCount) {
            val sx = (MathUtils.hash1D(i, 7) * grid.cols).toInt()
            val sy = (MathUtils.hash1D(i, 19) * (grid.rows * 0.58f)).toInt()
            val tw = 0.25f + 0.65f * MathUtils.pulseWave(t * 2.2f + i * 1.4f)
            grid.setCell(sx, sy, if (tw > 0.72f) '*' else '.', tw * 0.75f, 0.4f)
        }

        // Occasional shooting star
        val meteorCycle = (t * 0.35f) % 4f
        if (meteorCycle < 0.7f) {
            val mx = (grid.cols * 0.15f + meteorCycle * grid.cols * 0.9f).roundToInt()
            val my = (grid.rows * 0.12f + meteorCycle * grid.rows * 0.22f).roundToInt()
            grid.drawText(mx - 3, my - 1, "\\", 0.5f, 1f)
            grid.drawText(mx - 1, my, "\\*", 0.95f, 1f)
        }

        // Crescent moon
        val moonX = (grid.cols * 0.78f).roundToInt()
        val moonY = (grid.rows * 0.16f).roundToInt()
        grid.drawSprite(
            moonX,
            moonY,
            listOf(" _.._ ", "/    \\", "|  (_ ", " \\___/"),
            0.9f,
            0.85f
        )

        // Three parallax mountain layers
        val layers = listOf(
            Triple(0.55f, 0.35f, '.'),
            Triple(0.68f, 0.75f, ':'),
            Triple(0.80f, 1.35f, '#')
        )
        layers.forEachIndexed { idx, (baseFrac, speed, fillCh) ->
            val scroll = t * speed
            for (x in 0 until grid.cols) {
                val wx = x * 0.11f + scroll + idx * 17f
                val ridge = sin(wx) * 0.5f + sin(wx * 2.3f) * 0.25f + cos(wx * 0.45f) * 0.35f
                val peakY = (grid.rows * baseFrac - ridge * (grid.rows * 0.09f)).roundToInt()
                    .coerceIn(2, grid.rows - 1)

                grid.setCell(x, peakY, '^', 0.88f - idx * 0.1f, 0.6f)
                for (y in (peakY + 1) until grid.rows) {
                    val shade = (0.3f + idx * 0.22f).coerceIn(0.2f, 0.9f)
                    grid.setCell(x, y, fillCh, shade, idx * 0.2f)
                }
            }
        }
    }
}
