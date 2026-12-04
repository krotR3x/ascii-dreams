package com.asciidreams.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asciidreams.app.BuildConfig
import com.asciidreams.app.data.AppSettings
import com.asciidreams.app.data.UiAccent
import com.asciidreams.app.ui.components.TerminalBadge
import com.asciidreams.app.ui.components.TerminalCard
import com.asciidreams.app.ui.components.TerminalSlider
import com.asciidreams.app.ui.components.TerminalSwitchRow
import com.asciidreams.app.ui.theme.TerminalColors
import com.asciidreams.engine.model.AnimationConfig
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    activeConfig: AnimationConfig,
    settings: AppSettings,
    isWallpaperActive: Boolean,
    isLiveWallpaperSupported: Boolean,
    onUpdateConfig: (AnimationConfig) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onApplyWallpaper: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "> SETTINGS",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Wallpaper status
        TerminalCard(accentBorder = isWallpaperActive) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Live Wallpaper Service", style = MaterialTheme.typography.titleMedium)
                }
                TerminalBadge(
                    text = if (isWallpaperActive) "ACTIVE" else "INACTIVE",
                    active = isWallpaperActive
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (!isLiveWallpaperSupported) {
                    "This device firmware reports limited live wallpaper support."
                } else if (isWallpaperActive) {
                    "ASCII Dreams is actively rendering on your home screen. Rendering automatically pauses whenever your screen is off or covered."
                } else {
                    "Tap below to open the Android live wallpaper picker and apply ASCII Dreams."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TerminalColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onApplyWallpaper,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (isWallpaperActive) "Open Wallpaper Picker" else "Set as Live Wallpaper",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Performance & Battery
        TerminalCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Performance & FPS", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            TerminalSlider(
                label = "Wallpaper FPS Limit",
                valueText = "${activeConfig.fpsLimit} FPS",
                value = activeConfig.fpsLimit.toFloat(),
                onValueChange = { onUpdateConfig(activeConfig.copy(fpsLimit = it.roundToInt())) },
                valueRange = 10f..60f,
                steps = 9
            )
            TerminalSlider(
                label = "Gallery Thumbnail FPS",
                valueText = "${settings.thumbnailFps} FPS",
                value = settings.thumbnailFps.toFloat(),
                onValueChange = { onUpdateSettings(settings.copy(thumbnailFps = it.roundToInt())) },
                valueRange = 5f..24f
            )
            TerminalSwitchRow(
                title = "Animate Gallery Thumbnails",
                subtitle = "Disable on low-end devices for smoother scrolling",
                checked = settings.thumbnailPreviewsEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(thumbnailPreviewsEnabled = it)) }
            )
        }

        TerminalCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Battery Optimization", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(6.dp))
            TerminalSwitchRow(
                title = "Battery Saver Auto-Throttle",
                subtitle = "Automatically cap live wallpaper at 15 FPS when Android Battery Saver is active",
                checked = settings.batterySaverAutoThrottle,
                onCheckedChange = { onUpdateSettings(settings.copy(batterySaverAutoThrottle = it)) }
            )
            TerminalSwitchRow(
                title = "Home Screen Swipe Parallax",
                subtitle = "Subtle horizontal shift when swiping launcher pages",
                checked = settings.parallaxEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(parallaxEnabled = it)) }
            )
        }

        // Theme selection
        TerminalCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Interface Accent Theme", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UiAccent.entries.forEach { accent ->
                    FilterChip(
                        selected = settings.uiAccent == accent,
                        onClick = { onUpdateSettings(settings.copy(uiAccent = accent)) },
                        label = { Text(accent.displayName, fontFamily = FontFamily.Monospace) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Open-source info
        TerminalCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Source Information", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            InfoLine("Application", "ASCII Dreams v${BuildConfig.VERSION_NAME}")
            InfoLine("License", "MIT Open Source License")
            InfoLine("Engine", "Zero-alloc Canvas AsciiRenderer (:engine)")
            InfoLine("Built-in Scenes", "30 procedural ASCII animations")
            InfoLine("Privacy", "100% offline, zero telemetry, zero ads")
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = TerminalColors.TextSecondary
        )
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = TerminalColors.TextPrimary
        )
    }
}
