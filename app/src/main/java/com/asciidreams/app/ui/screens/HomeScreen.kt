package com.asciidreams.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asciidreams.app.data.AppSettings
import com.asciidreams.app.ui.components.AsciiPreviewSurface
import com.asciidreams.app.ui.components.TerminalBadge
import com.asciidreams.app.ui.components.TerminalCard
import com.asciidreams.app.ui.theme.TerminalColors
import com.asciidreams.engine.core.AnimationRegistry
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.CustomAnimation

@Composable
fun HomeScreen(
    activeConfig: AnimationConfig,
    customAnimations: List<CustomAnimation>,
    settings: AppSettings,
    isWallpaperActive: Boolean,
    onApplyWallpaper: () -> Unit,
    onOpenQuickPreview: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenEditor: () -> Unit,
    onOpenCustomCreator: () -> Unit,
    onSelectFeatured: (String) -> Unit
) {
    val activeAnimation = remember(activeConfig, customAnimations) {
        AnimationRegistry.resolve(activeConfig, customAnimations)
    }
    val featuredList = remember {
        AnimationRegistry.builtInMetadata.filter { it.isFeatured }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "> ASCII_DREAMS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Living terminal universe // 30+ scenes",
                    style = MaterialTheme.typography.bodySmall,
                    color = TerminalColors.TextSecondary
                )
            }
            TerminalBadge(
                text = if (isWallpaperActive) "WALLPAPER LIVE" else "READY",
                active = isWallpaperActive
            )
        }

        // Currently selected wallpaper card
        TerminalCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ACTIVE SCENE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = TerminalColors.TextSecondary
                    )
                    Text(
                        text = activeAnimation.metadata.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = TerminalColors.TextPrimary
                    )
                }
                TerminalBadge(
                    text = "${activeConfig.fpsLimit} FPS",
                    active = true
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenQuickPreview() }
            ) {
                AsciiPreviewSurface(
                    animation = activeAnimation,
                    config = activeConfig,
                    modifier = Modifier.fillMaxSize(),
                    fontSizeMultiplier = 0.85f,
                    maxGridDim = 110
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = TerminalColors.Background.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, TerminalColors.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = "Quick Preview",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Preview",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TerminalColors.TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = activeAnimation.metadata.description,
                style = MaterialTheme.typography.bodySmall,
                color = TerminalColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onApplyWallpaper,
                    modifier = Modifier.weight(1.25f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isWallpaperActive) "Applied" else "Set Wallpaper",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenEditor,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TerminalColors.Border)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Customize",
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Featured animations carousel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "FEATURED SCENES",
                    style = MaterialTheme.typography.labelMedium,
                    color = TerminalColors.TextPrimary
                )
            }
            Text(
                text = "Tap to load",
                style = MaterialTheme.typography.bodySmall,
                color = TerminalColors.TextSecondary
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(featuredList, key = { it.id }) { meta ->
                val anim = remember(meta.id) { AnimationRegistry.createBuiltIn(meta.id) }
                val isSelected = activeConfig.animationId == meta.id && activeConfig.customAnimationId == null
                TerminalCard(
                    accentBorder = isSelected,
                    modifier = Modifier
                        .width(200.dp)
                        .clickable { onSelectFeatured(meta.id) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        AsciiPreviewSurface(
                            animation = anim,
                            config = activeConfig.copy(animationId = meta.id, customAnimationId = null),
                            animate = settings.thumbnailPreviewsEnabled,
                            targetFpsOverride = settings.thumbnailFps,
                            fontSizeMultiplier = 0.58f,
                            maxGridDim = 64,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = meta.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TerminalColors.TextPrimary
                    )
                    Text(
                        text = meta.category.displayName,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Action cards: Browse Gallery & Custom ASCII Creator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TerminalCard(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onOpenGallery() }
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Browse All 30",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Basic, Advanced & Creative scenes",
                    style = MaterialTheme.typography.bodySmall,
                    color = TerminalColors.TextSecondary
                )
            }

            TerminalCard(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onOpenCustomCreator() }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Create,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "ASCII Creator",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Build & share custom frame art",
                    style = MaterialTheme.typography.bodySmall,
                    color = TerminalColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
