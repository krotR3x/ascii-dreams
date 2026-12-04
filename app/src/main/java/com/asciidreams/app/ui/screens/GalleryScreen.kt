package com.asciidreams.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asciidreams.app.data.AppSettings
import com.asciidreams.app.ui.components.AsciiPreviewSurface
import com.asciidreams.app.ui.components.TerminalCard
import com.asciidreams.app.ui.theme.TerminalColors
import com.asciidreams.engine.animations.CustomAsciiAnimation
import com.asciidreams.engine.core.AnimationRegistry
import com.asciidreams.engine.core.AsciiAnimation
import com.asciidreams.engine.model.AnimationCategory
import com.asciidreams.engine.model.AnimationConfig
import com.asciidreams.engine.model.CustomAnimation

private data class GalleryItem(
    val key: String,
    val animation: AsciiAnimation,
    val previewConfig: AnimationConfig,
    val isCustom: Boolean,
    val customModel: CustomAnimation? = null
)

@Composable
fun GalleryScreen(
    activeConfig: AnimationConfig,
    customAnimations: List<CustomAnimation>,
    settings: AppSettings,
    onSelectBuiltIn: (String) -> Unit,
    onSelectCustom: (CustomAnimation) -> Unit,
    onEditCustom: (CustomAnimation) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onCreateNewCustom: () -> Unit,
    onCustomizeActive: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AnimationCategory?>(null) }

    val allItems = remember(activeConfig, customAnimations) {
        val builtIns = AnimationRegistry.builtInFactories.map { factory ->
            val anim = factory()
            GalleryItem(
                key = anim.metadata.id,
                animation = anim,
                previewConfig = activeConfig.copy(
                    animationId = anim.metadata.id,
                    customAnimationId = null
                ),
                isCustom = false
            )
        }
        val customs = customAnimations.map { custom ->
            val anim = CustomAsciiAnimation(custom)
            GalleryItem(
                key = "custom:${custom.id}",
                animation = anim,
                previewConfig = (custom.defaultConfig ?: activeConfig).copy(
                    animationId = "custom:${custom.id}",
                    customAnimationId = custom.id
                ),
                isCustom = true,
                customModel = custom
            )
        }
        customs + builtIns
    }

    val filtered = remember(allItems, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        allItems.filter { item ->
            val catOk = selectedCategory == null || item.animation.metadata.category == selectedCategory
            val qOk = q.isEmpty() ||
                item.animation.metadata.name.lowercase().contains(q) ||
                item.animation.metadata.description.lowercase().contains(q) ||
                item.animation.metadata.tags.any { it.lowercase().contains(q) }
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "> GALLERY",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${filtered.size} animated ASCII scenes",
                    style = MaterialTheme.typography.bodySmall,
                    color = TerminalColors.TextSecondary
                )
            }
            Surface(
                onClick = onCreateNewCustom,
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New Custom",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "New Custom",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search animations, tags...", fontFamily = FontFamily.Monospace) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = TerminalColors.Border,
                focusedContainerColor = TerminalColors.Surface,
                unfocusedContainerColor = TerminalColors.Surface
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("All (${allItems.size})", fontFamily = FontFamily.Monospace) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
            AnimationCategory.entries.forEach { cat ->
                val count = allItems.count { it.animation.metadata.category == cat }
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text("${cat.displayName} ($count)", fontFamily = FontFamily.Monospace) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (selectedCategory == AnimationCategory.CUSTOM) {
                        "No custom creations yet. Tap '+ New Custom' to build one!"
                    } else {
                        "No animations matched \"$searchQuery\""
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TerminalColors.TextSecondary
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.key }) { item ->
                    val isSelected = if (item.isCustom) {
                        activeConfig.customAnimationId == item.customModel?.id
                    } else {
                        activeConfig.customAnimationId == null &&
                            activeConfig.animationId == item.animation.metadata.id
                    }

                    TerminalCard(
                        accentBorder = isSelected,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (item.isCustom && item.customModel != null) {
                                    onSelectCustom(item.customModel)
                                } else {
                                    onSelectBuiltIn(item.animation.metadata.id)
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .clip(RoundedCornerShape(8.dp))
                        ) {
                            AsciiPreviewSurface(
                                animation = item.animation,
                                config = item.previewConfig,
                                animate = settings.thumbnailPreviewsEnabled,
                                targetFpsOverride = settings.thumbnailFps,
                                fontSizeMultiplier = 0.56f,
                                maxGridDim = 60,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (isSelected) {
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier
                                            .padding(3.dp)
                                            .size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = item.animation.metadata.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = TerminalColors.TextPrimary
                        )
                        Text(
                            text = item.animation.metadata.category.displayName,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.animation.metadata.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TerminalColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    if (item.isCustom && item.customModel != null) {
                                        onSelectCustom(item.customModel)
                                    } else {
                                        onSelectBuiltIn(item.animation.metadata.id)
                                    }
                                    onCustomizeActive()
                                },
                                shape = RoundedCornerShape(6.dp),
                                color = TerminalColors.SurfaceElevated,
                                border = BorderStroke(1.dp, TerminalColors.Border)
                            ) {
                                Text(
                                    text = if (isSelected) "Customize" else "Select",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = TerminalColors.TextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }

                            if (item.isCustom && item.customModel != null) {
                                Row {
                                    IconButton(
                                        onClick = { onEditCustom(item.customModel) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit Custom",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteCustom(item.customModel.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete Custom",
                                            tint = TerminalColors.Danger,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
