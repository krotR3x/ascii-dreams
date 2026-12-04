package com.asciidreams.engine

import com.asciidreams.engine.core.AnimationRegistry
import com.asciidreams.engine.core.AsciiGrid
import com.asciidreams.engine.core.RenderContext
import com.asciidreams.engine.model.AnimationCategory
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.AsciiPreset
import com.asciidreams.engine.model.CustomAnimation
import com.asciidreams.engine.model.CustomMotionMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineUnitTests {
    @Test
    fun allThirtyBuiltInAnimationsExistAndRenderNonEmptyFrames() {
        assertEquals(30, AnimationRegistry.builtInFactories.size)
        val grid = AsciiGrid(60, 40)
        val config = AnimationConfig()
        val context = RenderContext(cellAspect = 1.8f, parallaxX = 0f, currentTimeMillis = 1733320000000L)

        AnimationRegistry.builtInFactories.forEach { factory ->
            val anim = factory()
            grid.clear()
            anim.render(grid, 2.5f, config, context)
            val nonBlank = (0 until grid.cols * grid.rows).count { grid.chars[it] != ' ' }
            assertTrue("Animation ${anim.metadata.id} rendered empty frame", nonBlank > 0)
        }
    }

    @Test
    fun categoriesHaveExpectedCounts() {
        val grouped = AnimationRegistry.builtInMetadata.groupBy { it.category }
        assertEquals(10, grouped[AnimationCategory.BASIC]?.size)
        assertEquals(10, grouped[AnimationCategory.ADVANCED]?.size)
        assertEquals(10, grouped[AnimationCategory.CREATIVE]?.size)
    }

    @Test
    fun customAnimationAndExportImportRoundTrip() {
        val custom = CustomAnimation(
            id = "custom_test",
            name = "Smiley",
            frames = listOf(":-)", ";-)"),
            frameDurationMs = 200,
            motionMode = CustomMotionMode.FLOAT
        )
        val config = AnimationConfig(
            animationId = "custom:custom_test",
            customAnimationId = "custom_test"
        ).applyPreset(AsciiPreset.CYBERPUNK)

        val json = AnimationRegistry.exportConfigJson(config, custom)
        val imported = AnimationRegistry.importBundleJson(json).getOrThrow()
        assertEquals(config.characterColor, imported.config?.characterColor)
        assertEquals("Smiley", imported.customAnimation?.name)

        val grid = AsciiGrid(40, 20)
        val anim = AnimationRegistry.resolve(config, listOf(custom))
        anim.render(grid, 0.3f, config, RenderContext())
        val nonBlank = (0 until grid.cols * grid.rows).count { grid.chars[it] != ' ' }
        assertTrue(nonBlank >= 3)
    }

    @Test
    fun allPresetsDirectionsAndScreenOrientationsRenderWithoutErrors() {
        val portrait = AsciiGrid(45, 95)
        val landscape = AsciiGrid(110, 42)
        val tiny = AsciiGrid(12, 12)
        val grids = listOf(portrait, landscape, tiny)

        val base = AnimationConfig()
        com.asciidreams.engine.model.AsciiPreset.entries.forEach { preset ->
            com.asciidreams.engine.model.AnimationDirection.entries.forEach { dir ->
                val cfg = base.applyPreset(preset).copy(
                    direction = dir,
                    characterSet = com.asciidreams.engine.model.CharacterSet.BLOCKS
                )
                AnimationRegistry.builtInFactories.forEach { factory ->
                    val anim = factory()
                    grids.forEach { g ->
                        g.clear()
                        anim.render(g, 4.2f, cfg, RenderContext(cellAspect = 1.85f, parallaxX = 0.25f))
                    }
                }
            }
        }
    }
}
