package com.asciidreams.engine.core

import com.asciidreams.engine.animations.AquariumAnimation
import com.asciidreams.engine.animations.AquariumWindowAnimation
import com.asciidreams.engine.animations.AsciiDonutAnimation
import com.asciidreams.engine.animations.BlackHoleAnimation
import com.asciidreams.engine.animations.CatAnimation
import com.asciidreams.engine.animations.ClockAnimation
import com.asciidreams.engine.animations.CloudsAnimation
import com.asciidreams.engine.animations.CoffeeAnimation
import com.asciidreams.engine.animations.CubeAnimation
import com.asciidreams.engine.animations.CustomAsciiAnimation
import com.asciidreams.engine.animations.DigitalRainFaceAnimation
import com.asciidreams.engine.animations.DnaAnimation
import com.asciidreams.engine.animations.FireAnimation
import com.asciidreams.engine.animations.FishAnimation
import com.asciidreams.engine.animations.FloatingBallAnimation
import com.asciidreams.engine.animations.FloatingIslandsAnimation
import com.asciidreams.engine.animations.GalaxyAnimation
import com.asciidreams.engine.animations.GhostAnimation
import com.asciidreams.engine.animations.HeartAnimation
import com.asciidreams.engine.animations.MatrixRainAnimation
import com.asciidreams.engine.animations.MoonAnimation
import com.asciidreams.engine.animations.MountainAnimation
import com.asciidreams.engine.animations.ParticleUniverseAnimation
import com.asciidreams.engine.animations.PlanetAnimation
import com.asciidreams.engine.animations.RetroComputerAnimation
import com.asciidreams.engine.animations.RocketAnimation
import com.asciidreams.engine.animations.SaturnAnimation
import com.asciidreams.engine.animations.SpaceAnimation
import com.asciidreams.engine.animations.StarAnimation
import com.asciidreams.engine.animations.UfoAnimation
import com.asciidreams.engine.animations.WavesAnimation
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.CustomAnimation
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class ExportBundle(
    val version: Int = 1,
    val config: AnimationConfig? = null,
    val customAnimation: CustomAnimation? = null
)

/**
 * Central registry of all 30 built-in ASCII animations plus custom animation instantiation
 * and portable JSON import/export.
 */
object AnimationRegistry {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    val builtInFactories: List<() -> AsciiAnimation> = listOf(
        // Basic (1-10)
        ::AsciiDonutAnimation,
        ::FloatingBallAnimation,
        ::PlanetAnimation,
        ::SaturnAnimation,
        ::CubeAnimation,
        ::HeartAnimation,
        ::StarAnimation,
        ::MoonAnimation,
        ::FishAnimation,
        ::GhostAnimation,
        // Advanced (11-20)
        ::MatrixRainAnimation,
        ::SpaceAnimation,
        ::AquariumAnimation,
        ::FireAnimation,
        ::WavesAnimation,
        ::GalaxyAnimation,
        ::BlackHoleAnimation,
        ::DnaAnimation,
        ::CloudsAnimation,
        ::MountainAnimation,
        // Creative (21-30)
        ::RetroComputerAnimation,
        ::CatAnimation,
        ::UfoAnimation,
        ::RocketAnimation,
        ::CoffeeAnimation,
        ::ClockAnimation,
        ::AquariumWindowAnimation,
        ::DigitalRainFaceAnimation,
        ::FloatingIslandsAnimation,
        ::ParticleUniverseAnimation
    )

    val builtInMetadata = builtInFactories.map { it().metadata }
    private val factoryById = builtInFactories.associateBy { it().metadata.id }

    fun createBuiltIn(id: String): AsciiAnimation {
        val factory = factoryById[id] ?: ::AsciiDonutAnimation
        return factory()
    }

    fun resolve(config: AnimationConfig, customAnimations: List<CustomAnimation>): AsciiAnimation {
        val customId = config.customAnimationId
        if (customId != null) {
            val found = customAnimations.firstOrNull { it.id == customId }
            if (found != null) return CustomAsciiAnimation(found)
        }
        if (config.animationId.startsWith("custom:")) {
            val idPart = config.animationId.removePrefix("custom:")
            val found = customAnimations.firstOrNull { it.id == idPart }
            if (found != null) return CustomAsciiAnimation(found)
        }
        return createBuiltIn(config.animationId)
    }

    fun exportConfigJson(config: AnimationConfig, customAnimation: CustomAnimation? = null): String {
        return json.encodeToString(ExportBundle(version = 1, config = config, customAnimation = customAnimation))
    }

    fun importBundleJson(rawJson: String): Result<ExportBundle> = runCatching {
        val trimmed = rawJson.trim()
        if (trimmed.contains("\"frames\"")) {
            // Accept either ExportBundle or direct CustomAnimation JSON
            runCatching { json.decodeFromString<ExportBundle>(trimmed) }
                .getOrElse {
                    val custom = json.decodeFromString<CustomAnimation>(trimmed)
                    ExportBundle(customAnimation = custom)
                }
        } else {
            runCatching { json.decodeFromString<ExportBundle>(trimmed) }
                .getOrElse {
                    val cfg = json.decodeFromString<AnimationConfig>(trimmed)
                    ExportBundle(config = cfg)
                }
        }
    }
}
