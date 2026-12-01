package com.example.ui.screens.magic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaElectricBlue
import com.example.ui.theme.LuminaGold
import com.example.ui.theme.LuminaNeonCyan
import com.example.ui.theme.LuminaNeonDarkBg
import com.example.ui.theme.LuminaNeonPink
import com.example.ui.theme.LuminaNeonPurple
import com.example.ui.theme.LuminaSuccess
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable

private data class PaintStroke(
    val points: List<Offset>,
    val color: Color,
    val widthPx: Float,
    val glow: Boolean
)

private val neonPalette = listOf(
    LuminaNeonCyan,
    LuminaNeonPurple,
    LuminaNeonPink,
    LuminaElectricBlue,
    LuminaSuccess,
    LuminaGold,
    Color.White
)

@Composable
fun MagicPaintScreen(onBack: () -> Unit) {
    val strings = LocalAppStrings.current
    val strokes = remember { mutableStateListOf<PaintStroke>() }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedColor by remember { mutableStateOf(LuminaNeonCyan) }
    var brushWidth by remember { mutableFloatStateOf(12f) }
    var neonGlowEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuminaNeonDarkBg)
            .statusBarsPadding()
            .padding(16.dp)
            .testTag("magic_paint_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header with Undo & Clear
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(LuminaCardBg, CircleShape)
                        .luminaFocusable(shape = CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backAction, tint = LuminaTextPrimary)
                }
                Text(strings.catPaintTitle, style = MaterialTheme.typography.headlineSmall, color = LuminaTextPrimary)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    modifier = Modifier
                        .background(LuminaCardBg, CircleShape)
                        .luminaFocusable(shape = CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = strings.paintUndo, tint = LuminaTextPrimary)
                }
                IconButton(
                    onClick = { strokes.clear() },
                    modifier = Modifier
                        .background(LuminaCardBg, CircleShape)
                        .luminaFocusable(shape = CircleShape)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = strings.paintClear, tint = LuminaNeonPink)
                }
            }
        }

        // Digital Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0A0C18))
                .border(1.5.dp, LuminaBorder, RoundedCornerShape(24.dp))
                .pointerInput(selectedColor, brushWidth, neonGlowEnabled) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            activePoints = listOf(offset)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            activePoints = activePoints + change.position
                        },
                        onDragEnd = {
                            if (activePoints.isNotEmpty()) {
                                strokes.add(
                                    PaintStroke(
                                        points = activePoints,
                                        color = selectedColor,
                                        widthPx = brushWidth,
                                        glow = neonGlowEnabled
                                    )
                                )
                                activePoints = emptyList()
                            }
                        },
                        onDragCancel = { activePoints = emptyList() }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                fun drawPaintStroke(stroke: PaintStroke) {
                    if (stroke.points.isEmpty()) return
                    if (stroke.points.size == 1) {
                        val p = stroke.points.first()
                        if (stroke.glow) {
                            drawCircle(stroke.color.copy(alpha = 0.25f), radius = stroke.widthPx * 1.3f, center = p)
                        }
                        drawCircle(stroke.color, radius = stroke.widthPx / 2f, center = p)
                        return
                    }
                    val path = Path().apply {
                        moveTo(stroke.points.first().x, stroke.points.first().y)
                        for (i in 1 until stroke.points.size) {
                            lineTo(stroke.points[i].x, stroke.points[i].y)
                        }
                    }
                    if (stroke.glow) {
                        drawPath(
                            path = path,
                            color = stroke.color.copy(alpha = 0.24f),
                            style = Stroke(
                                width = stroke.widthPx * 2.2f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                    drawPath(
                        path = path,
                        color = stroke.color,
                        style = Stroke(
                            width = stroke.widthPx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                strokes.forEach { drawPaintStroke(it) }
                if (activePoints.isNotEmpty()) {
                    drawPaintStroke(
                        PaintStroke(
                            points = activePoints,
                            color = selectedColor,
                            widthPx = brushWidth,
                            glow = neonGlowEnabled
                        )
                    )
                }
            }
        }

        // Tools Panel: Colors, Brush Size & Neon Glow Toggle
        Surface(
            color = LuminaCardBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, LuminaBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    neonPalette.forEach { swatch ->
                        val isChosen = swatch == selectedColor
                        Box(
                            modifier = Modifier
                                .size(if (isChosen) 34.dp else 28.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    width = if (isChosen) 2.5.dp else 1.dp,
                                    color = if (isChosen) Color.White else LuminaBorder,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = swatch }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(strings.paintBrushSize, style = MaterialTheme.typography.labelMedium, color = LuminaTextSecondary)
                    Slider(
                        value = brushWidth,
                        onValueChange = { brushWidth = it },
                        valueRange = 4f..34f,
                        colors = SliderDefaults.colors(
                            thumbColor = selectedColor,
                            activeTrackColor = LuminaNeonPurple
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = LuminaNeonCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.paintGlowBrush, style = MaterialTheme.typography.labelSmall, color = LuminaTextPrimary)
                        Spacer(Modifier.width(6.dp))
                        Switch(
                            checked = neonGlowEnabled,
                            onCheckedChange = { neonGlowEnabled = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = LuminaNeonPurple)
                        )
                    }
                }
            }
        }
    }
}
