@file:OptIn(ExperimentalMaterial3Api::class)

package com.ashu.pocketplanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashu.pocketplanner.data.FontChoice
import com.ashu.pocketplanner.data.Settings

private val SWATCHES = listOf(
    0xFFFFD28AL, 0xFFFFFFFFL, 0xFFFF8FB1L, 0xFF8FD3FFL, 0xFF7DF2C4L, 0xFFC9A8FFL, 0xFFFF9F5AL, 0xFFFFEE7AL, 0xFF1B1B2FL,
)

@Composable
fun MotivationText(text: String, font: FontChoice, size: Int, color: Long, center: Boolean, bold: Boolean, modifier: Modifier = Modifier) {
    val f = remember(font) { fontsFor(font) }
    Text(
        text,
        modifier = modifier,
        style = TextStyle(
            fontFamily = f.display,
            fontSize = (size * f.scale).sp,
            lineHeight = (size * f.scale * 1.22f).sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = Color(color),
            textAlign = if (center) TextAlign.Center else TextAlign.Start,
            shadow = Shadow(Color.Black.copy(alpha = 0.35f), blurRadius = 6f),
        ),
    )
}

/** The motivation card on Today. Tap it to write or restyle. */
@Composable
fun MotivationCard(st: Settings, onEdit: () -> Unit) {
    val p = LocalPalette.current
    Glass(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).clickable(onClick = onEdit)) {
        if (st.motivation.isBlank()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("✨", fontSize = 22.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Add your motivation", style = MaterialTheme.typography.titleMedium, color = p.text, fontWeight = FontWeight.SemiBold)
                    Text("A line to keep you going. It shows here and on your widget.", style = MaterialTheme.typography.bodySmall, color = p.sub)
                }
            }
        } else {
            MotivationText(
                st.motivation, st.motivationFont, st.motivationSize, st.motivationColor, st.motivationCenter, st.motivationBold,
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            )
        }
    }
}

@Composable
fun MotivationSheet(st: Settings, onDismiss: () -> Unit, onSave: (Settings) -> Unit) {
    val p = LocalPalette.current
    var text by remember { mutableStateOf(st.motivation) }
    var font by remember { mutableStateOf(st.motivationFont) }
    var size by remember { mutableFloatStateOf(st.motivationSize.toFloat()) }
    var color by remember { mutableStateOf(st.motivationColor) }
    var center by remember { mutableStateOf(st.motivationCenter) }
    var bold by remember { mutableStateOf(st.motivationBold) }
    var onWidget by remember { mutableStateOf(st.motivationOnWidget) }
    var wheel by remember { mutableStateOf(false) }
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = p.sheet, contentColor = p.text) {
        Column(
            Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Your motivation", style = MaterialTheme.typography.headlineSmall, color = p.text, fontWeight = FontWeight.Bold)

            // Live preview on a dark glass card, like the widget.
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 90.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF15122A))
                    .border(1.dp, p.border, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                contentAlignment = Alignment.Center,
            ) {
                MotivationText(
                    text.ifBlank { "Small steps every day 🌱" }, font, size.toInt(), color, center, bold,
                    Modifier.fillMaxWidth(),
                )
            }

            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 160) text = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Small steps every day 🌱") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = p.accent, unfocusedBorderColor = p.border,
                    focusedTextColor = p.text, unfocusedTextColor = p.text, cursorColor = p.accent,
                    focusedPlaceholderColor = p.sub, unfocusedPlaceholderColor = p.sub,
                ),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                supportingText = { Text("${text.length}/160", color = p.sub) },
            )

            Label("Font")
            ChipRow {
                FontChoice.entries.forEach { f ->
                    val fonts = remember(f) { fontsFor(f) }
                    val on = f == font
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (on) p.accent.copy(alpha = 0.2f) else p.glassHi)
                            .border(1.dp, if (on) p.accent else p.border, RoundedCornerShape(16.dp))
                            .clickable { font = f }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Aa", fontFamily = fonts.display, fontSize = (24 * fonts.scale).sp, color = p.text, fontWeight = FontWeight.Bold)
                        Text(f.label, style = MaterialTheme.typography.labelSmall, color = p.sub)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Label("Size", Modifier.weight(1f))
                Text("${size.toInt()}", style = MaterialTheme.typography.labelLarge, color = p.text, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("A", fontSize = 13.sp, color = p.sub)
                Slider(
                    value = size,
                    onValueChange = { size = it },
                    valueRange = 14f..40f,
                    steps = 25,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent, inactiveTrackColor = p.glassHi),
                )
                Text("A", fontSize = 24.sp, color = p.sub)
            }

            Label("Colour")
            ChipRow {
                SWATCHES.forEach { c ->
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(c))
                            .border(if (c == color) 3.dp else 1.dp, if (c == color) p.accent else p.border, CircleShape)
                            .clickable { color = c; wheel = false },
                    )
                }
                GlassChip("🎨 Any colour", wheel) { wheel = !wheel }
            }
            if (wheel) ColorWheel(color) { color = it }

            Label("Style")
            ChipRow {
                GlassChip("Centre", center) { center = true }
                GlassChip("Left", !center) { center = false }
                GlassChip("Bold", bold) { bold = !bold }
            }

            Glass(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                    ToggleRow("Show on widget", "Appears under the date on your home-screen widget", onWidget) { onWidget = it }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (st.motivation.isNotBlank()) {
                    TextButton(onClick = { onSave(st.copy(motivation = "")) }) { Text("Clear", color = p.danger) }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Cancel", color = p.sub) }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            st.copy(
                                motivation = text.trim(), motivationFont = font, motivationSize = size.toInt(),
                                motivationColor = color, motivationCenter = center, motivationBold = bold, motivationOnWidget = onWidget,
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent),
                ) { Text("Save", fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}
