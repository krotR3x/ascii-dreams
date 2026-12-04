package com.asciidreams.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.asciidreams.app.ui.components.AsciiPreviewSurface
import com.asciidreams.app.ui.theme.TerminalColors
import com.asciidreams.engine.core.AnimationRegistry
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.CustomAnimation

@Composable
fun FullscreenPreviewScreen(
    config: AnimationConfig,
    customAnimations: List<CustomAnimation>,
    onBack: () -> Unit,
    onCustomize: () -> Unit,
    onApplyWallpaper: () -> Unit
) {
    var showHud by remember { mutableStateOf(true) }
    val animation = remember(config, customAnimations) {
        AnimationRegistry.resolve(config, customAnimations)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showHud = !showHud }
    ) {
        AsciiPreviewSurface(
            animation = animation,
            config = config,
            modifier = Modifier.fillMaxSize()
        )

        AnimatedVisibility(
            visible = showHud,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                shape = RoundedCornerShape(12.dp),
                color = TerminalColors.Background.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, TerminalColors.Border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = TerminalColors.TextPrimary
                            )
                        }
                        Column {
                            Text(
                                text = animation.metadata.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tap screen to hide HUD",
                                style = MaterialTheme.typography.bodySmall,
                                color = TerminalColors.TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onCustomize) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Customize",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showHud,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCustomize,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TerminalColors.Border)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit", fontFamily = FontFamily.Monospace)
                }
                Button(
                    onClick = onApplyWallpaper,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply Wallpaper", fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
