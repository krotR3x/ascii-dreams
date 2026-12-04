package com.asciidreams.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asciidreams.app.ui.components.AsciiPreviewSurface
import com.asciidreams.app.ui.components.ColorPickerDialog
import com.asciidreams.app.ui.components.TerminalCard
import com.asciidreams.app.ui.components.TerminalSlider
import com.asciidreams.app.ui.components.TerminalSwitchRow
import com.asciidreams.app.ui.theme.TerminalColors
import com.asciidreams.engine.core.AnimationRegistry
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.AnimationDirection
import com.asciidreams.engine.model.AsciiPreset
import com.asciidreams.engine.model.CharacterSet
import com.asciidreams.engine.model.CustomAnimation
import kotlin.math.roundToInt

private enum class ColorTarget {
    BACKGROUND, CHARACTER, ACCENT
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(
    activeConfig: AnimationConfig,
    customAnimations: List<CustomAnimation>,
    onSaveConfig: (AnimationConfig) -> Unit,
    onImportCustomAndConfig: (CustomAnimation?, AnimationConfig?) -> Unit,
    onApplyWallpaper: () -> Unit,
    onOpenFullscreenPreview: () -> Unit,
    onOpenCustomCreator: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var draft by remember(activeConfig) { mutableStateOf(activeConfig) }
    LaunchedEffect(activeConfig) {
        draft = activeConfig
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeColorTarget by remember { mutableStateOf<ColorTarget?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val previewAnim = remember(draft, customAnimations) {
        AnimationRegistry.resolve(draft, customAnimations)
    }

    fun updateDraft(updated: AnimationConfig) {
        draft = updated.sanitized()
        onSaveConfig(draft)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header + compact live preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "> EDITOR // ${previewAnim.metadata.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Changes update live wallpaper in real time",
                        style = MaterialTheme.typography.bodySmall,
                        color = TerminalColors.TextSecondary
                    )
                }
                Row {
                    IconButton(onClick = {
                        val exported = AnimationRegistry.exportConfigJson(
                            draft,
                            customAnimations.firstOrNull { it.id == draft.customAnimationId }
                        )
                        clipboard.setText(AnnotatedString(exported))
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, exported)
                            putExtra(Intent.EXTRA_SUBJECT, "ASCII Dreams Config")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Export ASCII Config"))
                        onShowMessage("Configuration copied & ready to share")
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Export JSON")
                    }
                    IconButton(onClick = { showImportDialog = true }) {
                        Icon(Icons.Rounded.Download, contentDescription = "Import JSON")
                    }
                    IconButton(onClick = onOpenCustomCreator) {
                        Icon(Icons.Rounded.Create, contentDescription = "Custom ASCII Editor")
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            ) {
                AsciiPreviewSurface(
                    animation = previewAnim,
                    config = draft,
                    fontSizeMultiplier = 0.78f,
                    maxGridDim = 100,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onOpenFullscreenPreview,
                        shape = RoundedCornerShape(8.dp),
                        color = TerminalColors.Background.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, TerminalColors.Border)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = "Fullscreen",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(6.dp).size(18.dp)
                        )
                    }
                    Surface(
                        onClick = {
                            onSaveConfig(draft)
                            onApplyWallpaper()
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Wallpaper,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Apply",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // Control tabs
        val tabs = listOf("Presets", "Motion", "Grid", "Colors")
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = TerminalColors.Surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = title,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                )
            }
        }

        // Tab content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    Text(
                        text = "COLOR & ATMOSPHERE PRESETS",
                        style = MaterialTheme.typography.labelMedium,
                        color = TerminalColors.TextSecondary
                    )
                    AsciiPreset.entries.forEach { preset ->
                        val isSelected = draft.presetName == preset.name
                        TerminalCard(
                            accentBorder = isSelected,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { updateDraft(draft.applyPreset(preset)) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(preset.backgroundColor))
                                            .border(1.dp, TerminalColors.Border, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "@#",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            color = Color(preset.characterColor),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = preset.displayName,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = if (preset.useAccentGradient) "Dual-tone neon gradient" else "Classic monochrome phosphor",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TerminalColors.TextSecondary
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Active",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    TerminalCard {
                        TerminalSlider(
                            label = "Animation Speed",
                            valueText = String.format("%.2fx", draft.animationSpeed),
                            value = draft.animationSpeed,
                            onValueChange = { updateDraft(draft.copy(animationSpeed = it)) },
                            valueRange = 0.2f..3.0f
                        )
                        TerminalSlider(
                            label = "Rotation Speed",
                            valueText = String.format("%.2fx", draft.rotationSpeed),
                            value = draft.rotationSpeed,
                            onValueChange = { updateDraft(draft.copy(rotationSpeed = it)) },
                            valueRange = 0.0f..3.0f
                        )
                        TerminalSlider(
                            label = "FPS Limit",
                            valueText = "${draft.fpsLimit} FPS",
                            value = draft.fpsLimit.toFloat(),
                            onValueChange = { updateDraft(draft.copy(fpsLimit = it.roundToInt())) },
                            valueRange = 10f..60f,
                            steps = 9
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Animation Direction",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TerminalColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AnimationDirection.entries.forEach { dir ->
                                FilterChip(
                                    selected = draft.direction == dir,
                                    onClick = { updateDraft(draft.copy(direction = dir)) },
                                    label = { Text(dir.displayName, fontFamily = FontFamily.Monospace) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                    }

                    TerminalCard {
                        TerminalSlider(
                            label = "Object Size",
                            valueText = String.format("%.2fx", draft.objectSize),
                            value = draft.objectSize,
                            onValueChange = { updateDraft(draft.copy(objectSize = it)) },
                            valueRange = 0.4f..2.0f
                        )
                        TerminalSlider(
                            label = "Horizontal Position",
                            valueText = "${(draft.offsetX * 100).roundToInt()}%",
                            value = draft.offsetX,
                            onValueChange = { updateDraft(draft.copy(offsetX = it)) },
                            valueRange = -0.45f..0.45f
                        )
                        TerminalSlider(
                            label = "Vertical Position",
                            valueText = "${(draft.offsetY * 100).roundToInt()}%",
                            value = draft.offsetY,
                            onValueChange = { updateDraft(draft.copy(offsetY = it)) },
                            valueRange = -0.45f..0.45f
                        )
                    }
                }

                2 -> {
                    TerminalCard {
                        TerminalSlider(
                            label = "ASCII Character Density",
                            valueText = String.format("%.2fx", draft.density),
                            value = draft.density,
                            onValueChange = { updateDraft(draft.copy(density = it)) },
                            valueRange = 0.5f..1.6f
                        )
                        TerminalSlider(
                            label = "Font Size",
                            valueText = "${draft.fontSizeSp.roundToInt()} sp",
                            value = draft.fontSizeSp,
                            onValueChange = { updateDraft(draft.copy(fontSizeSp = it)) },
                            valueRange = 7f..26f
                        )
                        TerminalSlider(
                            label = "Brightness",
                            valueText = "${(draft.brightness * 100).roundToInt()}%",
                            value = draft.brightness,
                            onValueChange = { updateDraft(draft.copy(brightness = it)) },
                            valueRange = 0.3f..1.5f
                        )
                        TerminalSlider(
                            label = "Animation Intensity",
                            valueText = "${(draft.intensity * 100).roundToInt()}%",
                            value = draft.intensity,
                            onValueChange = { updateDraft(draft.copy(intensity = it)) },
                            valueRange = 0.3f..2.0f
                        )
                    }

                    TerminalCard {
                        Text(
                            text = "Character Set",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CharacterSet.entries.forEach { cs ->
                                FilterChip(
                                    selected = draft.characterSet == cs,
                                    onClick = { updateDraft(draft.copy(characterSet = cs)) },
                                    label = { Text(cs.displayName, fontFamily = FontFamily.Monospace) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                        if (draft.characterSet == CharacterSet.CUSTOM) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = draft.customCharacterSet,
                                onValueChange = {
                                    updateDraft(draft.copy(customCharacterSet = it))
                                },
                                label = { Text("Custom Ramp (dim -> bright)") },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Ramp: ${draft.characterSet.ramp}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = TerminalColors.TextSecondary
                            )
                        }
                    }
                }

                3 -> {
                    TerminalCard {
                        ColorRowItem(
                            title = "Background Color",
                            colorInt = draft.backgroundColor,
                            onClick = { activeColorTarget = ColorTarget.BACKGROUND }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ColorRowItem(
                            title = "ASCII Character Color",
                            colorInt = draft.characterColor,
                            onClick = { activeColorTarget = ColorTarget.CHARACTER }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ColorRowItem(
                            title = "Accent / Glow Color",
                            colorInt = draft.accentColor,
                            onClick = { activeColorTarget = ColorTarget.ACCENT }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TerminalSwitchRow(
                            title = "Dual-Tone Color Gradient",
                            subtitle = "Blend primary & accent colors across the ASCII grid",
                            checked = draft.useAccentGradient,
                            onCheckedChange = {
                                updateDraft(draft.copy(useAccentGradient = it, presetName = null))
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val reset = AnimationConfig(
                            animationId = draft.animationId,
                            customAnimationId = draft.customAnimationId
                        )
                        updateDraft(reset)
                        onShowMessage("Reset parameters to defaults")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TerminalColors.Border)
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset", fontFamily = FontFamily.Monospace)
                }
                Button(
                    onClick = {
                        onSaveConfig(draft)
                        onShowMessage("Saved configuration to live wallpaper")
                    },
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Config", fontFamily = FontFamily.Monospace)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    activeColorTarget?.let { target ->
        val initial = when (target) {
            ColorTarget.BACKGROUND -> draft.backgroundColor
            ColorTarget.CHARACTER -> draft.characterColor
            ColorTarget.ACCENT -> draft.accentColor
        }
        val label = when (target) {
            ColorTarget.BACKGROUND -> "Background Color"
            ColorTarget.CHARACTER -> "ASCII Character Color"
            ColorTarget.ACCENT -> "Accent / Glow Color"
        }
        ColorPickerDialog(
            title = label,
            initialColor = initial,
            onDismiss = { activeColorTarget = null },
            onColorSelected = { selected ->
                val updated = when (target) {
                    ColorTarget.BACKGROUND -> draft.copy(backgroundColor = selected, presetName = null)
                    ColorTarget.CHARACTER -> draft.copy(characterColor = selected, presetName = null)
                    ColorTarget.ACCENT -> draft.copy(accentColor = selected, presetName = null)
                }
                updateDraft(updated)
                activeColorTarget = null
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = TerminalColors.Surface,
            title = { Text("Import ASCII Config JSON", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Paste an exported ASCII Dreams JSON configuration below:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TerminalColors.TextSecondary
                    )
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        minLines = 5,
                        maxLines = 8,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val result = AnimationRegistry.importBundleJson(importText)
                    result.onSuccess { bundle ->
                        onImportCustomAndConfig(bundle.customAnimation, bundle.config)
                        showImportDialog = false
                        importText = ""
                        onShowMessage("Imported configuration successfully")
                    }.onFailure {
                        onShowMessage("Invalid JSON format")
                    }
                }) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ColorRowItem(
    title: String,
    colorInt: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = String.format("#%06X", 0xFFFFFF and colorInt),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = TerminalColors.TextSecondary
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(colorInt))
                    .border(1.dp, TerminalColors.Border, CircleShape)
            )
        }
    }
}
