package com.asciidreams.engine.model

import kotlinx.serialization.Serializable

@Serializable
data class AnimationConfig(
    val animationId: String = "ascii_donut",
    val customAnimationId: String? = null,
    val presetName: String? = AsciiPreset.TERMINAL_GREEN.name,
    val density: Float = 1.0f,
    val fontSizeSp: Float = 13f,
    val animationSpeed: Float = 1.0f,
    val fpsLimit: Int = 30,
    val backgroundColor: Int = AsciiPreset.TERMINAL_GREEN.backgroundColor,
    val characterColor: Int = AsciiPreset.TERMINAL_GREEN.characterColor,
    val accentColor: Int = AsciiPreset.TERMINAL_GREEN.accentColor,
    val useAccentGradient: Boolean = false,
    val characterSet: CharacterSet = CharacterSet.STANDARD,
    val customCharacterSet: String = ".:-=+*#%@",
    val objectSize: Float = 1.0f,
    val offsetX: Float = 0.0f,
    val offsetY: Float = 0.0f,
    val rotationSpeed: Float = 1.0f,
    val direction: AnimationDirection = AnimationDirection.FORWARD,
    val brightness: Float = 1.0f,
    val intensity: Float = 1.0f
) {
    fun effectiveRamp(): String {
        val raw = if (characterSet == CharacterSet.CUSTOM) {
            customCharacterSet.ifBlank { CharacterSet.STANDARD.ramp }
        } else {
            characterSet.ramp
        }
        return raw.ifEmpty { ".:-=+*#%@" }
    }

    fun applyPreset(preset: AsciiPreset): AnimationConfig = copy(
        presetName = preset.name,
        backgroundColor = preset.backgroundColor,
        characterColor = preset.characterColor,
        accentColor = preset.accentColor,
        useAccentGradient = preset.useAccentGradient
    )

    fun sanitized(): AnimationConfig = copy(
        density = density.coerceIn(0.5f, 1.6f),
        fontSizeSp = fontSizeSp.coerceIn(7f, 28f),
        animationSpeed = animationSpeed.coerceIn(0.2f, 3.0f),
        fpsLimit = fpsLimit.coerceIn(10, 60),
        objectSize = objectSize.coerceIn(0.4f, 2.0f),
        offsetX = offsetX.coerceIn(-0.5f, 0.5f),
        offsetY = offsetY.coerceIn(-0.5f, 0.5f),
        rotationSpeed = rotationSpeed.coerceIn(0.0f, 3.0f),
        brightness = brightness.coerceIn(0.3f, 1.5f),
        intensity = intensity.coerceIn(0.3f, 2.0f)
    )
}

@Serializable
data class AnimationMetadata(
    val id: String,
    val name: String,
    val description: String,
    val category: AnimationCategory,
    val tags: List<String> = emptyList(),
    val isFeatured: Boolean = false
)

@Serializable
enum class CustomMotionMode(val displayName: String) {
    NONE("Frame-by-Frame / Static"),
    PULSE("Breathing Pulse"),
    FLOAT("Gentle Float"),
    WAVE("Horizontal Wave"),
    SHIMMER("Digital Shimmer")
}

@Serializable
data class CustomAnimation(
    val id: String,
    val name: String,
    val description: String = "Custom ASCII creation",
    val frames: List<String>,
    val frameDurationMs: Int = 250,
    val motionMode: CustomMotionMode = CustomMotionMode.NONE,
    val defaultConfig: AnimationConfig? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
