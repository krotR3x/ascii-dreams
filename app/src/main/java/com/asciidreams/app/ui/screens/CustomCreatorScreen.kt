package com.asciidreams.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asciidreams.app.ui.components.AsciiPreviewSurface
import com.asciidreams.app.ui.components.TerminalCard
import com.asciidreams.app.ui.components.TerminalSlider
import com.asciidreams.app.ui.theme.TerminalColors
import com.asciidreams.engine.animations.CustomAsciiAnimation
import com.asciidreams.engine.core.AnimationRegistry
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.CustomAnimation
import com.asciidreams.engine.model.CustomMotionMode
import java.util.UUID
import kotlin.math.roundToInt

private val quickPaletteChars = listOf(
    "█", "▓", "▒", "░", "*", "+", "#", "@", ".", ":", "-", "/", "\\", "|", "_", "~", "<", ">", "(", ")", "o", "O"
)

private val sampleTemplates = listOf(
    "Blinking Bot" to listOf(
        "  [o_o]  \n /|___|\\ \n  /   \\  ",
        "  [-_-]  \n /|___|\\ \n  /   \\  ",
        "  [o_o]  \n \\|___|/ \n  /   \\  "
    ),
    "Tiny Ship" to listOf(
        "    /\\    \n   /==\\   \n  <|  |>  \n   *  *   ",
        "    /\\    \n   /==\\   \n  <|  |>  \n  .*  *.  "
    ),
    "Dream Pulse" to listOf(
        "  . * .  \n * ASCII *\n  ' * '  ",
        " *  .  * \n.  DREAM .\n *  '  * "
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomCreatorScreen(
    existingCustom: CustomAnimation?,
    baseConfig: AnimationConfig,
    onBack: () -> Unit,
    onSaveCustom: (CustomAnimation, Boolean) -> Unit,
    onApplyWallpaper: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val customId = remember(existingCustom) {
        existingCustom?.id ?: UUID.randomUUID().toString().take(8)
    }
    var name by remember(existingCustom) {
        mutableStateOf(existingCustom?.name ?: "My ASCII Dream")
    }
    var description by remember(existingCustom) {
        mutableStateOf(existingCustom?.description ?: "Custom frame-based ASCII art")
    }
    val frames = remember(existingCustom) {
        mutableStateListOf<String>().apply {
            addAll(existingCustom?.frames?.ifEmpty { null } ?: sampleTemplates.first().second)
        }
    }
    var activeFrameIdx by remember { mutableIntStateOf(0) }
    var frameDurationMs by remember(existingCustom) {
        mutableIntStateOf(existingCustom?.frameDurationMs ?: 320)
    }
    var motionMode by remember(existingCustom) {
        mutableStateOf(existingCustom?.motionMode ?: CustomMotionMode.FLOAT)
    }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val currentCustom = CustomAnimation(
        id = customId,
        name = name.ifBlank { "Untitled ASCII" },
        description = description,
        frames = frames.toList(),
        frameDurationMs = frameDurationMs,
        motionMode = motionMode,
        defaultConfig = baseConfig.copy(
            animationId = "custom:$customId",
            customAnimationId = customId
        )
    )
    val previewAnimation = remember(currentCustom) { CustomAsciiAnimation(currentCustom) }
    val previewConfig = remember(baseConfig, customId) {
        baseConfig.copy(animationId = "custom:$customId", customAnimationId = customId)
    }

    val safeIndex = activeFrameIdx.coerceIn(0, (frames.size - 1).coerceAtLeast(0))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        text = "> CUSTOM_CREATOR",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Frame-by-frame & procedural motion",
                        style = MaterialTheme.typography.bodySmall,
                        color = TerminalColors.TextSecondary
                    )
                }
            }
            Row {
                IconButton(onClick = { showImportDialog = true }) {
                    Icon(Icons.Rounded.Download, contentDescription = "Import JSON")
                }
                IconButton(onClick = {
                    val exported = AnimationRegistry.exportConfigJson(previewConfig, currentCustom)
                    clipboard.setText(AnnotatedString(exported))
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, exported)
                        putExtra(Intent.EXTRA_SUBJECT, "ASCII Dreams: ${currentCustom.name}")
                    }
                    context.startActivity(Intent.createChooser(intent, "Export Custom ASCII"))
                    onShowMessage("Copied & opened share sheet")
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = "Export JSON")
                }
            }
        }

        // Live preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
        ) {
            AsciiPreviewSurface(
                animation = previewAnimation,
                config = previewConfig,
                fontSizeMultiplier = 0.85f,
                maxGridDim = 90,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Metadata fields
        TerminalCard {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Creation Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Templates row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Templates:",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = TerminalColors.TextSecondary
            )
            sampleTemplates.forEach { (tplName, tplFrames) ->
                FilterChip(
                    selected = false,
                    onClick = {
                        frames.clear()
                        frames.addAll(tplFrames)
                        activeFrameIdx = 0
                        name = tplName
                    },
                    label = { Text(tplName, fontFamily = FontFamily.Monospace) }
                )
            }
        }

        // Frame Timeline & Text Editor
        TerminalCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FRAMES (${frames.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            frames.add(frames[safeIndex])
                            activeFrameIdx = frames.size - 1
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate Frame", modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = {
                            frames.add("  *  \n *** \n  *  ")
                            activeFrameIdx = frames.size - 1
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Blank Frame", modifier = Modifier.size(18.dp))
                    }
                    if (frames.size > 1) {
                        IconButton(
                            onClick = {
                                frames.removeAt(safeIndex)
                                activeFrameIdx = (safeIndex - 1).coerceAtLeast(0)
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Delete Frame",
                                tint = TerminalColors.Danger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                frames.indices.forEach { idx ->
                    FilterChip(
                        selected = idx == safeIndex,
                        onClick = { activeFrameIdx = idx },
                        label = { Text("Frame ${idx + 1}", fontFamily = FontFamily.Monospace) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = frames[safeIndex],
                onValueChange = { updated -> frames[safeIndex] = updated },
                label = { Text("Frame ${safeIndex + 1} ASCII Art") },
                minLines = 6,
                maxLines = 12,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    lineHeight = 18.sp
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Quick Insert Characters",
                style = MaterialTheme.typography.bodySmall,
                color = TerminalColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickPaletteChars.forEach { ch ->
                    Surface(
                        onClick = { frames[safeIndex] = frames[safeIndex] + ch },
                        shape = RoundedCornerShape(6.dp),
                        color = TerminalColors.SurfaceElevated,
                        border = BorderStroke(1.dp, TerminalColors.Border)
                    ) {
                        Text(
                            text = ch,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Motion & Timing
        TerminalCard {
            TerminalSlider(
                label = "Frame Duration",
                valueText = "$frameDurationMs ms",
                value = frameDurationMs.toFloat(),
                onValueChange = { frameDurationMs = it.roundToInt() },
                valueRange = 80f..1500f
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Procedural Motion Mode",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CustomMotionMode.entries.forEach { mode ->
                    FilterChip(
                        selected = motionMode == mode,
                        onClick = { motionMode = mode },
                        label = { Text(mode.displayName, fontFamily = FontFamily.Monospace) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Save / Apply actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onSaveCustom(currentCustom, true)
                    onShowMessage("Saved '${currentCustom.name}' & selected it")
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, TerminalColors.Border)
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save", fontFamily = FontFamily.Monospace)
            }
            Button(
                onClick = {
                    onSaveCustom(currentCustom, true)
                    onApplyWallpaper()
                },
                modifier = Modifier.weight(1.3f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save & Apply", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = TerminalColors.Surface,
            title = { Text("Import Custom ASCII JSON", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("Paste JSON") },
                    minLines = 5,
                    maxLines = 8,
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    AnimationRegistry.importBundleJson(importText)
                        .onSuccess { bundle ->
                            val imported = bundle.customAnimation
                            if (imported != null) {
                                name = imported.name
                                description = imported.description
                                frames.clear()
                                frames.addAll(imported.frames.ifEmpty { listOf("*") })
                                activeFrameIdx = 0
                                frameDurationMs = imported.frameDurationMs
                                motionMode = imported.motionMode
                                showImportDialog = false
                                importText = ""
                                onShowMessage("Loaded custom creation '${imported.name}'")
                            } else {
                                onShowMessage("JSON did not contain custom frames")
                            }
                        }
                        .onFailure {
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
