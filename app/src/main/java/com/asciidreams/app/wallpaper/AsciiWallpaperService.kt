package com.asciidreams.app.wallpaper

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import android.os.PowerManager
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.asciidreams.app.AsciiDreamsApplication
import com.asciidreams.app.data.AppSettings
import com.asciidreams.engine.core.AnimationRegistry
import com.asciidreams.engine.core.AsciiAnimation
import com.asciidreams.engine.core.AsciiRenderer
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.CustomAnimation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.min

class AsciiWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = AsciiWallpaperEngine()

    inner class AsciiWallpaperEngine : Engine() {
        private val renderer = AsciiRenderer()
        private var renderThread: HandlerThread? = null
        private var renderHandler: Handler? = null
        private var engineScope: CoroutineScope? = null

        @Volatile
        private var visible: Boolean = false

        @Volatile
        private var surfaceWidth: Int = 0

        @Volatile
        private var surfaceHeight: Int = 0

        @Volatile
        private var parallaxX: Float = 0f

        @Volatile
        private var activeConfig: AnimationConfig = AnimationConfig()

        @Volatile
        private var customAnimations: List<CustomAnimation> = emptyList()

        @Volatile
        private var appSettings: AppSettings = AppSettings()

        @Volatile
        private var activeAnimation: AsciiAnimation = AnimationRegistry.createBuiltIn(activeConfig.animationId)

        private var startElapsedMs: Long = SystemClock.elapsedRealtime()
        private val powerManager: PowerManager? by lazy {
            getSystemService(Context.POWER_SERVICE) as? PowerManager
        }

        private val drawRunnable = object : Runnable {
            override fun run() {
                if (!visible) return
                val frameStartMs = SystemClock.elapsedRealtime()
                drawFrame(frameStartMs)

                val effectiveFps = computeEffectiveFps()
                val frameIntervalMs = (1000L / effectiveFps.coerceIn(5, 60)).coerceAtLeast(16L)
                val renderCostMs = SystemClock.elapsedRealtime() - frameStartMs
                val delayMs = (frameIntervalMs - renderCostMs).coerceAtLeast(8L)

                if (visible) {
                    renderHandler?.postDelayed(this, delayMs)
                }
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setOffsetNotificationsEnabled(true)

            val thread = HandlerThread("AsciiWallpaperEngine").apply { start() }
            renderThread = thread
            renderHandler = Handler(thread.looper)

            val repo = (applicationContext as AsciiDreamsApplication).repository
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
            engineScope = scope

            scope.launch {
                combine(
                    repo.configFlow,
                    repo.customAnimationsFlow,
                    repo.settingsFlow
                ) { cfg, customs, settings ->
                    Triple(cfg, customs, settings)
                }.collect { (cfg, customs, settings) ->
                    activeConfig = cfg
                    customAnimations = customs
                    appSettings = settings
                    activeAnimation = AnimationRegistry.resolve(cfg, customs)
                    if (visible) {
                        scheduleImmediateFrame()
                    }
                }
            }
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            val rect = holder.surfaceFrame
            surfaceWidth = rect.width()
            surfaceHeight = rect.height()
            if (visible) {
                scheduleImmediateFrame()
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceWidth = width
            surfaceHeight = height
            if (visible) {
                scheduleImmediateFrame()
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            renderHandler?.removeCallbacks(drawRunnable)
            if (visible) {
                scheduleImmediateFrame()
            }
        }

        override fun onOffsetsChanged(
            xOffset: Float,
            yOffset: Float,
            xOffsetStep: Float,
            yOffsetStep: Float,
            xPixelOffset: Int,
            yPixelOffset: Int
        ) {
            parallaxX = if (appSettings.parallaxEnabled) (xOffset - 0.5f) else 0f
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            renderHandler?.removeCallbacks(drawRunnable)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            visible = false
            renderHandler?.removeCallbacks(drawRunnable)
            engineScope?.cancel()
            engineScope = null
            renderThread?.quitSafely()
            renderThread = null
            renderHandler = null
            super.onDestroy()
        }

        private fun scheduleImmediateFrame() {
            val handler = renderHandler ?: return
            handler.removeCallbacks(drawRunnable)
            handler.post(drawRunnable)
        }

        private fun computeEffectiveFps(): Int {
            val configured = activeConfig.fpsLimit.coerceIn(10, 60)
            val isPowerSave = powerManager?.isPowerSaveMode == true
            return if (isPowerSave && appSettings.batterySaverAutoThrottle) {
                min(configured, 15)
            } else {
                configured
            }
        }

        private fun drawFrame(nowElapsedMs: Long) {
            if (surfaceWidth <= 0 || surfaceHeight <= 0) return
            val holder = surfaceHolder ?: return
            if (!holder.surface.isValid) return

            val timeSec = (nowElapsedMs - startElapsedMs) / 1000f
            val scaledDensity = resources.displayMetrics.density * resources.configuration.fontScale
            val anim = activeAnimation
            val cfg = activeConfig
            val px = if (appSettings.parallaxEnabled) parallaxX else 0f

            var canvas: android.graphics.Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    renderer.renderFrame(
                        canvas = canvas,
                        widthPx = surfaceWidth,
                        heightPx = surfaceHeight,
                        scaledDensity = scaledDensity,
                        animation = anim,
                        config = cfg,
                        timeSeconds = timeSec,
                        parallaxX = px,
                        currentTimeMillis = System.currentTimeMillis()
                    )
                }
            } catch (_: Throwable) {
                // Surface may tear down concurrently during rotation or unlock; fail gracefully.
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Throwable) {
                    }
                }
            }
        }
    }
}
