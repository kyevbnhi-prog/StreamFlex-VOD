package com.example.ui.util

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LuminaPrimaryAccent
import com.example.ui.theme.LuminaSecondaryAccent

/**
 * Adds TV D-pad and hardware keyboard focus visibility (scale + luminous border)
 * while remaining completely smooth on touch devices.
 */
fun Modifier.luminaFocusable(
    shape: Shape = RoundedCornerShape(16.dp),
    focusedScale: Float = 1.04f,
    borderWidth: Dp = 2.5.dp,
    defaultBorderColor: Color = Color.Transparent,
    onFocused: (() -> Unit)? = null
): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "focus_scale"
    )

    val borderStroke = if (isFocused) {
        BorderStroke(
            width = borderWidth,
            brush = Brush.linearGradient(
                listOf(LuminaSecondaryAccent, LuminaPrimaryAccent)
            )
        )
    } else {
        BorderStroke(width = 1.dp, color = defaultBorderColor)
    }

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .border(border = borderStroke, shape = shape)
        .onFocusChanged { state ->
            isFocused = state.isFocused
            if (state.isFocused) {
                onFocused?.invoke()
            }
        }
        .focusable()
}

@Composable
fun rememberFocusState(): Pair<Boolean, (Boolean) -> Unit> {
    var focused by remember { mutableStateOf(false) }
    return focused to { focused = it }
}
