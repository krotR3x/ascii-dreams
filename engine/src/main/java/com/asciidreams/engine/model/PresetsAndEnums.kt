package com.asciidreams.engine.model

import kotlinx.serialization.Serializable

@Serializable
enum class AnimationCategory(val displayName: String) {
    BASIC("Basic"),
    ADVANCED("Advanced"),
    CREATIVE("Creative"),
    CUSTOM("Custom")
}

@Serializable
enum class AnimationDirection(val displayName: String) {
    FORWARD("Forward"),
    REVERSE("Reverse"),
    PING_PONG("Ping-Pong")
}

@Serializable
enum class CharacterSet(
    val displayName: String,
    val ramp: String
) {
    STANDARD("Standard", ".:-=+*#%@"),
    DENSE("Detailed", ".'`^\",:;Il!i><~+_-?][}{1)(|\\/tfjrxnuvczXYUJCLQ0OZmwqpdbkhao*#MW&8%B@$"),
    BLOCKS("Blocks", "░▒▓█"),
    BINARY("Binary", "01"),
    MATRIX("Matrix", "0123456789ABCDEF$*+-"),
    MINIMAL("Minimal", ".oO@"),
    BRAILLE("Dots", "·∘○◎●"),
    CUSTOM("Custom", ".:-=+*#%@")
}

enum class AsciiPreset(
    val displayName: String,
    val backgroundColor: Int,
    val characterColor: Int,
    val accentColor: Int,
    val useAccentGradient: Boolean
) {
    TERMINAL_GREEN(
        displayName = "Terminal Green",
        backgroundColor = 0xFF050A06.toInt(),
        characterColor = 0xFF00FF66.toInt(),
        accentColor = 0xFF66FFB2.toInt(),
        useAccentGradient = false
    ),
    AMBER_CRT(
        displayName = "Amber CRT",
        backgroundColor = 0xFF0D0802.toInt(),
        characterColor = 0xFFFFB000.toInt(),
        accentColor = 0xFFFFDF73.toInt(),
        useAccentGradient = false
    ),
    PURE_WHITE(
        displayName = "Pure White",
        backgroundColor = 0xFF000000.toInt(),
        characterColor = 0xFFF2F2F2.toInt(),
        accentColor = 0xFFFFFFFF.toInt(),
        useAccentGradient = false
    ),
    CYBERPUNK(
        displayName = "Cyberpunk",
        backgroundColor = 0xFF0A0414.toInt(),
        characterColor = 0xFF00F0FF.toInt(),
        accentColor = 0xFFFF007F.toInt(),
        useAccentGradient = true
    ),
    MIDNIGHT_BLUE(
        displayName = "Midnight Blue",
        backgroundColor = 0xFF030816.toInt(),
        characterColor = 0xFF60A5FA.toInt(),
        accentColor = 0xFF93C5FD.toInt(),
        useAccentGradient = false
    ),
    MONOCHROME(
        displayName = "Monochrome",
        backgroundColor = 0xFF101012.toInt(),
        characterColor = 0xFFB8B8C0.toInt(),
        accentColor = 0xFFE6E6EC.toInt(),
        useAccentGradient = false
    ),
    VAPORWAVE(
        displayName = "Vaporwave",
        backgroundColor = 0xFF140721.toInt(),
        characterColor = 0xFFFF71CE.toInt(),
        accentColor = 0xFF01CDFE.toInt(),
        useAccentGradient = true
    )
}
