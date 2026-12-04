package com.asciidreams.app.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.asciidreams.app.ui.theme.TerminalColors

private val swatchPalette = listOf(
    0xFF000000.toInt(),
    0xFF050A06.toInt(),
    0xFF0D0802.toInt(),
    0xFF030816.toInt(),
    0xFF140721.toInt(),
    0xFF00FF66.toInt(),
    0xFFFFB000.toInt(),
    0xFF00F0FF.toInt(),
    0xFFFF007F.toInt(),
    0xFFFF71CE.toInt(),
    0xFF60A5FA.toInt(),
    0xFFF5F5F5.toInt(),
    0xFFFF5555.toInt(),
    0xFFBD93F9.toInt()
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPickerDialog(
    title: String,
    initialColor: Int,
    onDismiss: () -> Unit,
    onColorSelected: (Int) -> Unit
) {
    var r by remember { mutableIntStateOf(AndroidColor.red(initialColor)) }
    var g by remember { mutableIntStateOf(AndroidColor.green(initialColor)) }
    var b by remember { mutableIntStateOf(AndroidColor.blue(initialColor)) }
    var hexInput by remember {
        mutableStateOf(String.format("#%02X%02X%02X", r, g, b))
    }

    val currentColor = AndroidColor.rgb(r, g, b)

    fun syncFromRgb(nr: Int, ng: Int, nb: Int) {
        r = nr.coerceIn(0, 255)
        g = ng.coerceIn(0, 255)
        b = nb.coerceIn(0, 255)
        hexInput = String.format("#%02X%02X%02X", r, g, b)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TerminalColors.Surface,
        title = {
            Text(title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(currentColor))
                            .border(1.dp, TerminalColors.Border, RoundedCornerShape(10.dp))
                    )
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { raw ->
                            hexInput = raw.take(7)
                            val clean = raw.removePrefix("#")
                            if (clean.length == 6) {
                                clean.toIntOrNull(16)?.let { rgb ->
                                    r = (rgb shr 16) and 0xFF
                                    g = (rgb shr 8) and 0xFF
                                    b = rgb and 0xFF
                                }
                            }
                        },
                        singleLine = true,
                        label = { Text("Hex") },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                        modifier = Modifier.weight(1f)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    swatchPalette.forEach { swatch ->
                        val selected = swatch == currentColor
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(swatch))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else TerminalColors.Border,
                                    shape = CircleShape
                                )
                                .clickable {
                                    syncFromRgb(
                                        AndroidColor.red(swatch),
                                        AndroidColor.green(swatch),
                                        AndroidColor.blue(swatch)
                                    )
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                TerminalSlider(
                    label = "Red",
                    valueText = "$r",
                    value = r.toFloat(),
                    onValueChange = { syncFromRgb(it.toInt(), g, b) },
                    valueRange = 0f..255f
                )
                TerminalSlider(
                    label = "Green",
                    valueText = "$g",
                    value = g.toFloat(),
                    onValueChange = { syncFromRgb(r, it.toInt(), b) },
                    valueRange = 0f..255f
                )
                TerminalSlider(
                    label = "Blue",
                    valueText = "$b",
                    value = b.toFloat(),
                    onValueChange = { syncFromRgb(r, g, it.toInt()) },
                    valueRange = 0f..255f
                )
            }
        },
        confirmButton = {
            Button(onClick = { onColorSelected(currentColor) }) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
