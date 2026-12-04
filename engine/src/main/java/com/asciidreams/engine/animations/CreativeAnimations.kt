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
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 21. Retro Computer — animated CRT terminal with typing logs and blinking cursor.
 */
class RetroComputerAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "retro_computer",
        name = "Retro Computer",
        description = "Vintage CRT terminal with live typing logs, scanlines, and blinking cursor.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("crt", "terminal", "retro", "computer"),
        isFeatured = true
    )

    private val scriptLines = listOf(
        "ASCII-DOS v4.2 [TTY0]",
        "MEM CHECK: 640K OK",
        "INIT GRAPHICS... OK",
        "> ./ascii_dreams --live",
        "LOADING UNIVERSE...",
        "STARS: ONLINE",
        "DREAMS: ACTIVE",
        "> status --fps=smooth",
        "RENDER LOOP RUNNING",
        "> echo \"HELLO WORLD\""
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)

        val maxW = max(8, grid.cols - 2)
        val maxH = max(5, grid.rows - 2)
        val boxW = (grid.cols * 0.84f * config.objectSize).roundToInt().coerceIn(minOf(22, maxW), maxW)
        val boxH = (grid.rows * 0.56f * config.objectSize).roundToInt().coerceIn(minOf(11, maxH), maxH)
        val left = (cx - boxW / 2f).roundToInt().coerceIn(0, max(0, grid.cols - boxW))
        val top = (cy - boxH / 2f).roundToInt().coerceIn(0, max(0, grid.rows - boxH - 2))
        val right = (left + boxW - 1).coerceAtMost(grid.cols - 1)
        val bottom = (top + boxH - 1).coerceAtMost(grid.rows - 1)

        // Outer monitor bezel
        for (x in left..right) {
            val ch = if (x == left || x == right) '+' else '-'
            grid.setCell(x, top, ch, 0.85f, 0.4f)
            grid.setCell(x, bottom, ch, 0.85f, 0.4f)
        }
        for (y in (top + 1) until bottom) {
            grid.setCell(left, y, '|', 0.85f, 0.4f)
            grid.setCell(right, y, '|', 0.85f, 0.4f)
        }
        // Monitor stand
        val midX = (left + right) / 2
        if (bottom + 2 < grid.rows) {
            grid.drawTextCentered(midX, bottom + 1, "|_____|", 0.6f, 0.2f)
            grid.drawTextCentered(midX, bottom + 2, "/=========\\", 0.7f, 0.3f)
        }

        // Animated typing lines inside screen
        val innerW = max(8, boxW - 4)
        val innerH = max(3, boxH - 3)
        val totalCharsPerCycle = 240
        val typedTotal = ((abs(t) * 22f).toInt()) % totalCharsPerCycle
        val activeLineIdx = (typedTotal / 24) % scriptLines.size
        val activeCharCount = (typedTotal % 24)

        val startLine = max(0, activeLineIdx - innerH + 1)
        var rowOffset = 0
        for (li in startLine..activeLineIdx) {
            val y = top + 2 + rowOffset
            if (y >= bottom) break
            val raw = scriptLines[li % scriptLines.size]
            val lineText = if (li == activeLineIdx) {
                raw.take(activeCharCount.coerceAtMost(raw.length))
            } else {
                raw
            }.take(innerW)
            grid.drawText(left + 2, y, lineText, 0.92f, if (raw.startsWith(">")) 0.9f else 0.35f)
            if (li == activeLineIdx && ((t * 2.5f).toInt() and 1) == 0) {
                val cursorX = (left + 2 + lineText.length).coerceAtMost(right - 1)
                grid.setCell(cursorX, y, '_', 1f, 1f)
            }
            rowOffset++
        }

        // CRT header bar
        grid.drawText(left + 2, top + 1, "TERMINAL // READY", 0.55f, 0.8f)
    }
}

/**
 * 22. Cat — animated ASCII cat with blinking eyes and swaying tail.
 */
class CatAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "cat",
        name = "Cat",
        description = "Cozy ASCII cat with blinking eyes, twitching ears, and swaying tail.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("cat", "cute", "pet", "cozy")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)

        val blink = (abs(t) % 4.0f) > 3.72f
        val earTwitch = (abs(t) % 5.5f) > 5.2f
        val tailPhase = ((t * 2.4f).toInt() % 3 + 3) % 3

        val ears = if (earTwitch) "   /\\_/\\   " else "   |\\_/|   "
        val eyes = if (blink) "  ( -.- )  " else "  ( o.o )  "
        val tail = when (tailPhase) {
            0 -> "  (___)~   "
            1 -> "  (___)_   "
            else -> "  (___)~~  "
        }

        val sprite = listOf(
            ears,
            eyes,
            "   > ^ <   ",
            "  /     \\  ",
            " |       | ",
            tail
        )

        val sx = (cx - sprite[0].length / 2f).roundToInt()
        val sy = (cy - sprite.size / 2f).roundToInt()
        grid.drawSprite(sx, sy, sprite, 0.96f, 0.65f)

        // Floating zZz / purr notes
        for (i in 0 until 3) {
            val age = ((t * 0.45f + i * 0.33f) % 1f + 1f) % 1f
            val zx = (cx + 7f + sin(t * 2f + i) * 1.5f + age * 2f).roundToInt()
            val zy = (sy - age * 5f).roundToInt()
            val ch = if (i % 2 == 0) 'z' else 'Z'
            grid.setCell(zx, zy, ch, (1f - age) * 0.75f, 0.9f)
        }
    }
}

/**
 * 23. UFO — flying saucer with rotating beacons and tractor beam.
 */
class UfoAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "ufo",
        name = "UFO",
        description = "Hovering flying saucer with chasing hull lights and pulsing tractor beam.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("ufo", "sci-fi", "space", "beam")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cxBase, cyBase) = gridCenter(grid, config, context)

        // Starry background
        for (i in 0 until 40) {
            val sx = (MathUtils.hash1D(i, 12) * grid.cols).toInt()
            val sy = (MathUtils.hash1D(i, 24) * grid.rows).toInt()
            val tw = 0.2f + 0.5f * MathUtils.pulseWave(t * 2f + i)
            grid.setCell(sx, sy, '.', tw, 0.2f)
        }

        val ux = cxBase + sin(t * 0.9f) * (grid.cols * 0.22f)
        val uy = cyBase - grid.rows * 0.08f + sin(t * 1.8f) * (grid.rows * 0.08f)

        val lightShift = ((t * 6f).toInt() % 5 + 5) % 5
        val rimBuilder = StringBuilder("(_")
        for (i in 0 until 5) {
            rimBuilder.append(if (i == lightShift) '*' else 'o')
            if (i < 4) rimBuilder.append('_')
        }
        rimBuilder.append("_)")

        val sprite = listOf(
            "    .---.    ",
            "  .'     '.  ",
            rimBuilder.toString(),
            "  '-------'  "
        )

        val sx = (ux - sprite[0].length / 2f).roundToInt()
        val sy = (uy - sprite.size / 2f).roundToInt()
        grid.drawSprite(sx, sy, sprite, 0.96f, 0.85f)

        // Pulsing tractor beam cone
        val beamH = (grid.rows * 0.34f * config.intensity.coerceIn(0.6f, 1.5f)).roundToInt().coerceIn(4, 22)
        val beamStartY = sy + sprite.size
        for (dy in 0 until beamH) {
            val by = beamStartY + dy
            if (by >= grid.rows) break
            val halfW = (2 + dy * 0.45f).roundToInt()
            val fade = (1f - dy / beamH.toFloat()) * (0.55f + 0.35f * sin(t * 5f - dy * 0.7f))
            for (dx in -halfW..halfW) {
                val bx = ux.roundToInt() + dx
                val isEdge = abs(dx) == halfW
                val ch = when {
                    isEdge && dx < 0 -> '/'
                    isEdge && dx > 0 -> '\\'
                    (dy + (t * 6f).toInt()) % 3 == 0 -> ':'
                    else -> '.'
                }
                grid.setCell(bx, by, ch, fade.coerceIn(0.1f, 0.85f), 0.95f)
            }
        }
    }
}

/**
 * 24. Rocket — ASCII spacecraft flying through deep space with flickering exhaust.
 */
class RocketAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "rocket",
        name = "Rocket",
        description = "Retro ASCII rocket cruising through a streaming starfield with exhaust plume.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("rocket", "space", "launch", "stars")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cxBase, cyBase) = gridCenter(grid, config, context)

        // Scrolling star streaks moving downward
        val starCount = (60 * config.intensity).roundToInt().coerceIn(25, 120)
        for (i in 0 until starCount) {
            val sx = (MathUtils.hash1D(i, 37) * grid.cols).toInt()
            val speed = 6f + MathUtils.hash1D(i, 53) * 14f
            val sy = (((MathUtils.hash1D(i, 61) * grid.rows + t * speed) % grid.rows + grid.rows) % grid.rows).toInt()
            val ch = if (speed > 14f) '|' else if (speed > 10f) ':' else '.'
            grid.setCell(sx, sy, ch, (speed / 20f).coerceIn(0.25f, 0.75f), 0.35f)
        }

        val rx = cxBase + sin(t * 1.3f) * 2.5f
        val ry = cyBase + cos(t * 1.9f) * 1.5f

        val rocketSprite = listOf(
            "    /\\    ",
            "   /  \\   ",
            "  | () |  ",
            "  |    |  ",
            " /| /\\ |\\ ",
            "/_|____|_\\"
        )

        val sx = (rx - rocketSprite[0].length / 2f).roundToInt()
        val sy = (ry - rocketSprite.size / 2f).roundToInt()
        grid.drawSprite(sx, sy, rocketSprite, 0.98f, 0.55f)

        // Flickering rocket exhaust plume
        val flameLen = (5 + (sin(t * 19f) * 1.8f + 1.8f)).roundToInt()
        val flameStartY = sy + rocketSprite.size
        for (dy in 0 until flameLen) {
            val fy = flameStartY + dy
            if (fy >= grid.rows) break
            val spread = max(0, 2 - dy / 2)
            for (dx in -spread..spread) {
                val fx = rx.roundToInt() + dx + ((sin(t * 25f + dy * 2f) * 0.6f).roundToInt())
                val ch = when {
                    dy == 0 -> 'W'
                    dy < 3 -> '*'
                    else -> '.'
                }
                val lum = (1f - dy / (flameLen + 0.5f)).coerceIn(0.2f, 1f)
                grid.setCell(fx, fy, ch, lum, 1f)
            }
        }
    }
}

/**
 * 25. Coffee — steaming ASCII coffee mug with curling aroma wisps.
 */
class CoffeeAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "coffee",
        name = "Coffee",
        description = "Warm ASCII coffee cup with gently rising, curling steam wisps.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("coffee", "steam", "cozy", "chill")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)

        val cup = listOf(
            "  .----------.   ",
            "  |~~~~~~~~~~|-. ",
            "  |  ASCII   | | ",
            "  |  DREAM   |-' ",
            "  \\          /   ",
            "   '--------'    ",
            " .------------.  ",
            " '------------'  "
        )

        val sx = (cx - cup[0].length / 2f).roundToInt()
        val sy = (cy - cup.size / 2f + 3f).roundToInt()
        grid.drawSprite(sx, sy, cup, 0.95f, 0.45f)

        // Procedural curling steam wisps
        val columns = listOf(-4, -1, 2, 5)
        val steamHeight = (10 * config.intensity.coerceIn(0.6f, 1.5f)).roundToInt().coerceIn(5, 16)
        for ((idx, offset) in columns.withIndex()) {
            for (h in 1..steamHeight) {
                val y = sy - h
                if (y < 0) break
                val sway = sin(t * 2.5f - h * 0.55f + idx * 1.4f) * (0.7f + h * 0.14f)
                val x = (cx + offset + sway).roundToInt()
                val fade = (1f - h / (steamHeight + 1f)).coerceIn(0.15f, 0.9f)
                val ch = when {
                    sway > 0.35f -> ')'
                    sway < -0.35f -> '('
                    h > steamHeight * 0.7f -> '.'
                    else -> '~'
                }
                grid.setCell(x, y, ch, fade, 0.85f)
            }
        }
    }
}

/**
 * 26. Clock — live terminal clock showing actual current time with animated border.
 */
class ClockAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "clock",
        name = "Clock",
        description = "Live digital ASCII terminal clock displaying current system time and seconds pulse.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("clock", "time", "terminal", "utility")
    )

    private val font = mapOf(
        '0' to listOf(" ██ ", "█  █", "█  █", "█  █", " ██ "),
        '1' to listOf("  █ ", " ██ ", "  █ ", "  █ ", " ███"),
        '2' to listOf(" ██ ", "█  █", "  █ ", " █  ", "████"),
        '3' to listOf("███ ", "   █", " ██ ", "   █", "███ "),
        '4' to listOf("█  █", "█  █", "████", "   █", "   █"),
        '5' to listOf("████", "█   ", "███ ", "   █", "███ "),
        '6' to listOf(" ██ ", "█   ", "███ ", "█  █", " ██ "),
        '7' to listOf("████", "   █", "  █ ", " █  ", " █  "),
        '8' to listOf(" ██ ", "█  █", " ██ ", "█  █", " ██ "),
        '9' to listOf(" ██ ", "█  █", " ███", "   █", " ██ "),
        ':' to listOf("   ", " # ", "   ", " # ", "   ")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val cal = Calendar.getInstance().apply { timeInMillis = context.currentTimeMillis }
        val hh = cal.get(Calendar.HOUR_OF_DAY)
        val mm = cal.get(Calendar.MINUTE)
        val ss = cal.get(Calendar.SECOND)
        val ms = cal.get(Calendar.MILLISECOND)

        val colonOn = ms < 550
        val sep = if (colonOn) ':' else ' '
        val timeStr = String.format("%02d%c%02d", hh, sep, mm)

        val (cx, cy) = gridCenter(grid, config, context)
        val digitW = 4
        val colonW = 3
        val totalW = 4 * digitW + colonW + 4 // spacing
        val startX = (cx - totalW / 2f).roundToInt()
        val startY = (cy - 3f).roundToInt()

        var cursorX = startX
        for (ch in timeStr) {
            val glyph = font[ch]
            if (glyph != null) {
                for (row in glyph.indices) {
                    val line = glyph[row]
                    for (col in line.indices) {
                        val gch = line[col]
                        if (gch != ' ') {
                            // Map block to active ramp brightest char for crispness
                            val outChar = if (ch == ':') ':' else '#'
                            grid.setCell(cursorX + col, startY + row, outChar, 0.98f, 0.7f)
                        }
                    }
                }
                cursorX += glyph[0].length + 1
            } else {
                cursorX += 4
            }
        }

        // Seconds readout & animated progress bar
        val secBarW = totalW.coerceAtLeast(16)
        val filled = ((ss + ms / 1000f) / 60f * secBarW).roundToInt().coerceIn(0, secBarW)
        val barStr = buildString {
            append('[')
            for (i in 0 until secBarW) {
                append(if (i < filled) '=' else '.')
            }
            append(']')
        }
        grid.drawTextCentered(cx.roundToInt(), startY + 7, String.format("SEC %02d", ss), 0.78f, 0.9f)
        grid.drawTextCentered(cx.roundToInt(), startY + 8, barStr, 0.72f, 0.45f)

        // Subtle animated scanner around the clock frame
        val t = effectiveTime(timeSeconds, config)
        val frameW = totalW + 8
        val frameH = 13
        val left = (cx - frameW / 2f).roundToInt()
        val top = startY - 2
        val perimeter = (frameW + frameH) * 2
        val runner = (((t * 14f).toInt() % perimeter) + perimeter) % perimeter
        for (x in left until (left + frameW)) {
            grid.setCell(x, top, '-', 0.3f, 0.2f)
            grid.setCell(x, top + frameH, '-', 0.3f, 0.2f)
        }
        for (y in (top + 1) until (top + frameH)) {
            grid.setCell(left, y, '|', 0.3f, 0.2f)
            grid.setCell(left + frameW - 1, y, '|', 0.3f, 0.2f)
        }
        // Highlight traveling pulse on perimeter
        val rx: Int
        val ry: Int
        when {
            runner < frameW -> { rx = left + runner; ry = top }
            runner < frameW + frameH -> { rx = left + frameW - 1; ry = top + (runner - frameW) }
            runner < 2 * frameW + frameH -> { rx = left + frameW - 1 - (runner - frameW - frameH); ry = top + frameH }
            else -> { rx = left; ry = top + frameH - (runner - 2 * frameW - frameH) }
        }
        grid.setCell(rx, ry, '*', 1f, 1f)
    }
}

/**
 * 27. Aquarium Window — circular submarine porthole looking into an underwater reef.
 */
class AquariumWindowAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "aquarium_window",
        name = "Aquarium Window",
        description = "Circular submarine porthole framing swimming fish, kelp, and rising bubbles.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("porthole", "aquarium", "window", "ocean")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)
        val radius = baseVisualRadius(grid, config, context) * 0.92f
        val radiusY = radius / context.cellAspect

        val minX = (cx - radius - 2).roundToInt().coerceAtLeast(0)
        val maxX = (cx + radius + 2).roundToInt().coerceAtMost(grid.cols - 1)
        val minY = (cy - radiusY - 2).roundToInt().coerceAtLeast(0)
        val maxY = (cy + radiusY + 2).roundToInt().coerceAtMost(grid.rows - 1)

        // Clip underwater simulation inside circular porthole
        for (y in minY..maxY) {
            val ny = (y - cy) / radiusY
            for (x in minX..maxX) {
                val nx = (x - cx) / radius
                val r2 = nx * nx + ny * ny
                if (r2 in 0.86f..1.08f) {
                    // Riveted metal porthole ring
                    val isRivet = (abs(nx) > 0.65f && abs(ny) > 0.65f) || (abs(nx) < 0.1f) || (abs(ny) < 0.1f)
                    grid.setCell(x, y, if (isRivet) 'O' else '#', 0.88f, 0.35f)
                } else if (r2 < 0.86f) {
                    // Underwater gradient + swaying kelp near bottom
                    if (ny > 0.25f) {
                        val kelpX = (nx * 6f).roundToInt()
                        if (abs(kelpX) % 2 == 1 && abs(nx * 6f - kelpX - sin(t * 2f + ny * 4f) * 0.28f) < 0.22f) {
                            grid.setCell(x, y, '(', 0.52f, 0.2f)
                            continue
                        }
                    }
                    // Subtle water caustics
                    val caustic = sin(nx * 5f + t * 2f) * cos(ny * 4f - t * 1.4f)
                    if (caustic > 0.55f) {
                        grid.setCell(x, y, '~', 0.28f, 0.5f)
                    }
                }
            }
        }

        // Bubbles & mini fish inside porthole radius
        for (b in 0 until 8) {
            val age = ((t * 0.5f + b * 0.13f) % 1f + 1f) % 1f
            val bx = cx + (MathUtils.hash1D(b, 8) - 0.5f) * radius * 1.1f + sin(t * 3f + b) * 0.8f
            val by = cy + radiusY * (0.7f - age * 1.4f)
            val d = hypot((bx - cx) / radius, (by - cy) / radiusY)
            if (d < 0.82f) {
                grid.setCell(bx.roundToInt(), by.roundToInt(), if (age > 0.5f) 'o' else '.', 0.8f, 0.9f)
            }
        }

        for (f in 0 until 3) {
            val dir = if (f % 2 == 0) 1f else -1f
            val fx = cx + sin(t * (0.7f + f * 0.25f) + f * 2f) * radius * 0.52f * dir
            val fy = cy + (f - 1) * radiusY * 0.34f + cos(t * 2f + f) * 0.7f
            val fishStr = if (cos(t * (0.7f + f * 0.25f) + f * 2f) * dir >= 0f) "><>" else "<><"
            for (c in fishStr.indices) {
                val px = fx.roundToInt() + c - 1
                val py = fy.roundToInt()
                if (hypot((px - cx) / radius, (py - cy) / radiusY) < 0.80f) {
                    grid.setCell(px, py, fishStr[c], 0.96f, 0.95f)
                }
            }
        }
    }
}

/**
 * 28. Digital Rain Face — abstract animated face emerging from falling digital rain.
 */
class DigitalRainFaceAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "digital_rain_face",
        name = "Digital Rain Face",
        description = "Abstract cybernetic face sculpted out of cascading digital rain glyphs.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("face", "cyberpunk", "digital rain", "abstract")
    )

    private val glyphs = "01#$%@&*+=:."

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)
        val rx = baseVisualRadius(grid, config, context) * 0.65f
        val ry = (rx * 1.25f) / context.cellAspect

        val blink = (abs(t) % 3.8f) > 3.55f
        val headTilt = sin(t * 0.8f) * 0.06f

        for (y in 0 until grid.rows) {
            val nyRaw = (y - cy) / ry
            for (x in 0 until grid.cols) {
                val nxRaw = (x - cx) / rx
                val nx = nxRaw * cos(headTilt) - nyRaw * sin(headTilt)
                val ny = nxRaw * sin(headTilt) + nyRaw * cos(headTilt)

                // Head silhouette ellipse
                val headDist = nx * nx + ny * ny
                val inHead = headDist <= 1.0f

                // Rain stream value per column
                val speed = 6f + MathUtils.hash1D(x, 19) * 8f
                val streamPos = ((y - t * speed + MathUtils.hash1D(x, 31) * 40f) % 14f + 14f) % 14f
                val rainPulse = (1f - streamPos / 14f).coerceIn(0f, 1f)

                if (!inHead) {
                    if (rainPulse > 0.65f) {
                        val ch = glyphs[((x * 7 + y * 13 + floor(t * 6f).toInt()) and 0x7FFFFFFF) % glyphs.length]
                        grid.setCell(x, y, ch, (rainPulse - 0.65f) * 0.85f, 0.2f)
                    }
                    continue
                }

                // Facial features (eyes, nose bridge, mouth)
                val leftEye = hypot((nx + 0.34f) * 1.4f, (ny + 0.18f) * if (blink) 7f else 2.6f) < 0.22f
                val rightEye = hypot((nx - 0.34f) * 1.4f, (ny + 0.18f) * if (blink) 7f else 2.6f) < 0.22f
                val nose = abs(nx) < 0.08f && ny in -0.05f..0.28f
                val mouthCurve = ny - (0.45f + 0.12f * nx * nx)
                val mouth = abs(mouthCurve) < (0.065f + 0.03f * sin(t * 2.5f)) && abs(nx) < 0.38f
                val rim = headDist > 0.84f

                val featureBoost = when {
                    leftEye || rightEye -> 1.0f
                    mouth -> 0.88f
                    nose || rim -> 0.72f
                    else -> 0.24f + rainPulse * 0.42f
                }

                val ch = when {
                    leftEye || rightEye -> if (blink) '-' else '@'
                    mouth -> '='
                    else -> glyphs[((x * 11 + y * 5 + floor(t * 8f).toInt()) and 0x7FFFFFFF) % glyphs.length]
                }
                grid.setCell(x, y, ch, featureBoost.coerceIn(0.15f, 1f), if (leftEye || rightEye) 1f else rainPulse * 0.5f)
            }
        }
    }
}

/**
 * 29. Floating Islands — procedurally generated sky-islands bobbing with waterfalls.
 */
class FloatingIslandsAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "floating_islands",
        name = "Floating Islands",
        description = "Procedural sky islands drifting in midair with cascading ASCII waterfalls.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("islands", "fantasy", "procedural", "sky")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val t = effectiveTime(timeSeconds, config)
        val (cx, cy) = gridCenter(grid, config, context)

        // Drifting background clouds
        for (c in 0 until 4) {
            val clX = (((t * (1.8f + c * 0.6f) + c * 19f) % (grid.cols + 16)) + (grid.cols + 16)) % (grid.cols + 16) - 8
            val clY = (grid.rows * (0.12f + c * 0.2f)).roundToInt()
            grid.drawText(clX.roundToInt(), clY, ".~^*^~.", 0.32f, 0.2f)
        }

        // Main central island + 2 smaller side islands
        drawIsland(grid, cx, cy + sin(t * 1.3f) * 1.4f, width = 18, hasWaterfall = true, t = t)
        drawIsland(grid, cx - grid.cols * 0.26f, cy - grid.rows * 0.16f + sin(t * 1.1f + 1.5f) * 1.2f, width = 10, hasWaterfall = false, t = t)
        drawIsland(grid, cx + grid.cols * 0.26f, cy - grid.rows * 0.1f + sin(t * 1.5f + 3.0f) * 1.2f, width = 12, hasWaterfall = true, t = t)
    }

    private fun drawIsland(
        grid: AsciiGrid,
        cx: Float,
        cy: Float,
        width: Int,
        hasWaterfall: Boolean,
        t: Float
    ) {
        val ix = cx.roundToInt()
        val iy = cy.roundToInt()
        val half = width / 2

        // Tiny ASCII trees on top
        grid.drawText(ix - half + 2, iy - 2, "/\\", 0.78f, 0.6f)
        grid.drawText(ix + 1, iy - 3, "/\\", 0.85f, 0.7f)
        grid.drawText(ix, iy - 2, "/||\\", 0.82f, 0.7f)

        // Grassy top plateau
        for (dx in -half..half) {
            val ch = if (dx == -half || dx == half) '.' else '_'
            grid.setCell(ix + dx, iy - 1, ch, 0.92f, 0.45f)
            grid.setCell(ix + dx, iy, '#', 0.85f, 0.3f)
        }

        // Tapered rocky underside
        val depth = max(3, width / 3)
        for (row in 1..depth) {
            val rowHalf = ((half * (1f - row.toFloat() / (depth + 0.5f)))).roundToInt()
            for (dx in -rowHalf..rowHalf) {
                val ch = when {
                    dx == -rowHalf -> '\\'
                    dx == rowHalf -> '/'
                    (dx + row) % 2 == 0 -> ':'
                    else -> 'v'
                }
                grid.setCell(ix + dx, iy + row, ch, (0.75f - row * 0.1f).coerceIn(0.25f, 0.85f), 0.15f)
            }
        }

        // Cascading animated waterfall
        if (hasWaterfall) {
            val wfX = ix - 2
            val fallLen = 9
            for (dy in 0 until fallLen) {
                val phase = ((dy - floor(t * 8f).toInt()) % 3 + 3) % 3
                val ch = if (dy == fallLen - 1) '~' else if (phase == 0) '|' else ':'
                grid.setCell(wfX, iy + dy, ch, (0.9f - dy * 0.08f).coerceIn(0.25f, 0.95f), 0.95f)
                grid.setCell(wfX + 1, iy + dy, if (phase == 1) '|' else '.', (0.85f - dy * 0.08f).coerceIn(0.2f, 0.9f), 0.95f)
            }
        }
    }
}

/**
 * 30. Particle Universe — swarm of particles morphing between mathematical attractors.
 */
class ParticleUniverseAnimation : AsciiAnimation {
    override val metadata = AnimationMetadata(
        id = "particle_universe",
        name = "Particle Universe",
        description = "Swarm of ASCII particles morphing between sphere, ring, vortex, and infinity shapes.",
        category = AnimationCategory.CREATIVE,
        tags = listOf("particles", "morph", "universe", "math")
    )

    override fun render(grid: AsciiGrid, timeSeconds: Float, config: AnimationConfig, context: RenderContext) {
        val ramp = config.effectiveRamp()
        val t = effectiveTime(timeSeconds, config)
        val rot = effectiveRotation(timeSeconds, config, 0.8f)
        val (cx, cy) = gridCenter(grid, config, context)
        val radius = baseVisualRadius(grid, config, context) * 0.95f

        val count = (220 * config.intensity).roundToInt().coerceIn(80, 480)
        val cycleDuration = 5.0f
        val totalShapes = 4
        val rawPhase = ((abs(t) / cycleDuration) % totalShapes)
        val shapeA = floor(rawPhase).toInt() % totalShapes
        val shapeB = (shapeA + 1) % totalShapes
        val blend = MathUtils.smoothstep(0.65f, 1.0f, rawPhase - floor(rawPhase))

        for (i in 0 until count) {
            val u = i.toFloat() / count
            val v = MathUtils.hash1D(i, 77)
            val (ax, ay, az) = sampleShape(shapeA, u, v, rot)
            val (bx, by, bz) = sampleShape(shapeB, u, v, rot)

            val x = MathUtils.lerp(ax, bx, blend)
            val y = MathUtils.lerp(ay, by, blend)
            val z = MathUtils.lerp(az, bz, blend)

            val persp = 1f / (2.6f - z * 0.7f)
            val px = (cx + x * radius * persp * 2.1f).roundToInt()
            val py = (cy + (y * radius * persp * 2.1f) / context.cellAspect).roundToInt()
            val lum = ((z + 1.1f) * 0.45f).coerceIn(0.22f, 1f)
            val ch = AsciiGrid.rampChar(ramp, lum)
            grid.setDepthCell(px, py, persp, ch, lum, u)
        }
    }

    private fun sampleShape(shape: Int, u: Float, v: Float, rot: Float): Triple<Float, Float, Float> {
        val angle = u * MathUtils.TWO_PI * 7f + rot
        return when (shape) {
            0 -> {
                // Fibonacci sphere
                val y = 1f - 2f * u
                val r = kotlin.math.sqrt(max(0f, 1f - y * y))
                val theta = u * 239.996f + rot
                Triple(cos(theta) * r, y, sin(theta) * r)
            }
            1 -> {
                // Orbital torus ring
                val major = u * MathUtils.TWO_PI + rot
                val minor = v * MathUtils.TWO_PI
                val r = 0.75f + 0.25f * cos(minor)
                Triple(r * cos(major), 0.25f * sin(minor) * cos(rot * 0.5f) + 0.35f * sin(major) * sin(rot * 0.5f), r * sin(major))
            }
            2 -> {
                // Swirling vortex spiral
                val r = u.pow(0.6f) * 1.1f
                val a = u * 18f - rot * 1.5f
                Triple(cos(a) * r, (u - 0.5f) * 1.1f, sin(a) * r)
            }
            else -> {
                // 3D Lemniscate (Infinity curve)
                val p = u * MathUtils.TWO_PI + rot
                val denom = 1f + sin(p) * sin(p)
                val lx = (cos(p) / denom) * 1.15f
                val ly = (sin(p) * cos(p) / denom) * 1.15f
                val lz = sin(p * 2f) * 0.35f
                Triple(lx, ly, lz)
            }
        }
    }
}
