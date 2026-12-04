package com.asciidreams.app.data

import android.content.Context
import android.content.SharedPreferences
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.CustomAnimation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
enum class UiAccent(
    val displayName: String,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    TERMINAL_GREEN("Terminal Green", 0xFF00FF66, 0xFF33FFAA),
    AMBER_CRT("Amber CRT", 0xFFFFB000, 0xFFFFD866),
    CYBER_CYAN("Cyber Cyan", 0xFF00F0FF, 0xFFFF007F),
    VAPOR_PINK("Vaporwave", 0xFFFF71CE, 0xFF01CDFE)
}

@Serializable
data class AppSettings(
    val batterySaverAutoThrottle: Boolean = true,
    val thumbnailPreviewsEnabled: Boolean = true,
    val thumbnailFps: Int = 12,
    val parallaxEnabled: Boolean = true,
    val uiAccent: UiAccent = UiAccent.TERMINAL_GREEN
)

class PreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _configFlow = MutableStateFlow(loadConfig())
    val configFlow: StateFlow<AnimationConfig> = _configFlow.asStateFlow()

    private val _customAnimationsFlow = MutableStateFlow(loadCustomAnimations())
    val customAnimationsFlow: StateFlow<List<CustomAnimation>> = _customAnimationsFlow.asStateFlow()

    private val _settingsFlow = MutableStateFlow(loadSettings())
    val settingsFlow: StateFlow<AppSettings> = _settingsFlow.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            KEY_CONFIG -> _configFlow.value = loadConfig()
            KEY_CUSTOM_ANIMATIONS -> _customAnimationsFlow.value = loadCustomAnimations()
            KEY_SETTINGS -> _settingsFlow.value = loadSettings()
        }
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun updateConfig(config: AnimationConfig) {
        val sanitized = config.sanitized()
        _configFlow.value = sanitized
        prefs.edit().putString(KEY_CONFIG, json.encodeToString(sanitized)).apply()
    }

    fun saveCustomAnimation(custom: CustomAnimation) {
        val updated = _customAnimationsFlow.value
            .filterNot { it.id == custom.id } + custom
        _customAnimationsFlow.value = updated.sortedByDescending { it.createdAtMillis }
        prefs.edit().putString(KEY_CUSTOM_ANIMATIONS, json.encodeToString(_customAnimationsFlow.value)).apply()
    }

    fun deleteCustomAnimation(id: String) {
        val updated = _customAnimationsFlow.value.filterNot { it.id == id }
        _customAnimationsFlow.value = updated
        prefs.edit().putString(KEY_CUSTOM_ANIMATIONS, json.encodeToString(updated)).apply()
        if (_configFlow.value.customAnimationId == id) {
            updateConfig(_configFlow.value.copy(animationId = "ascii_donut", customAnimationId = null))
        }
    }

    fun updateSettings(settings: AppSettings) {
        val safe = settings.copy(thumbnailFps = settings.thumbnailFps.coerceIn(5, 24))
        _settingsFlow.value = safe
        prefs.edit().putString(KEY_SETTINGS, json.encodeToString(safe)).apply()
    }

    private fun loadConfig(): AnimationConfig {
        val raw = prefs.getString(KEY_CONFIG, null) ?: return AnimationConfig()
        return runCatching { json.decodeFromString<AnimationConfig>(raw).sanitized() }
            .getOrDefault(AnimationConfig())
    }

    private fun loadCustomAnimations(): List<CustomAnimation> {
        val raw = prefs.getString(KEY_CUSTOM_ANIMATIONS, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<CustomAnimation>>(raw) }
            .getOrDefault(emptyList())
    }

    private fun loadSettings(): AppSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return AppSettings()
        return runCatching { json.decodeFromString<AppSettings>(raw) }
            .getOrDefault(AppSettings())
    }

    companion object {
        private const val PREFS_NAME = "ascii_dreams_prefs"
        private const val KEY_CONFIG = "active_config"
        private const val KEY_CUSTOM_ANIMATIONS = "custom_animations"
        private const val KEY_SETTINGS = "app_settings"
    }
}
