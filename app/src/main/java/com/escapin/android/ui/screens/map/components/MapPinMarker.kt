package com.escapin.android.ui.screens.map.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.escapin.android.data.map.PinType
import com.escapin.android.ui.theme.AppTheme
import com.escapin.android.ui.theme.Spacing

// Drawing of a pin
private val PinWidth = 28.dp
private val PinHeight = 38.dp

// Touch area
private val TouchWidth = 44.dp
private val TouchHeight = 52.dp
private const val SelectedScale = 1.3f

@Composable
fun PinType.pinColor(): Color = when (this) {
    PinType.Mine -> AppTheme.colors.pinMine
    PinType.Friends -> AppTheme.colors.pinFriends
    PinType.Custom -> AppTheme.colors.pinCustom
}

/**
 * Pin on the map
 */
@Composable
fun MapPinMarker(
    type: PinType,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = type.pinColor()
    val ringColor = AppTheme.colors.primary
    val scale by animateFloatAsState(
        targetValue = if (selected) SelectedScale else 1f,
        label = "pinScale",
    )

    Box(
        modifier = modifier
            .size(TouchWidth, TouchHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(
            modifier = Modifier
                .size(PinWidth, PinHeight)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0.5f, 1f)
                },
        ) {
            drawPin(color = color, ringColor = ringColor)
        }
    }
}

private fun DrawScope.drawPin(color: Color, ringColor: Color) {
    val w = size.width
    val h = size.height
    val r = w / 2f

    val body = Path().apply {
        moveTo(r, h)
        cubicTo(w * 0.1f, h * 0.62f, 0f, h * 0.5f, 0f, r)
        arcTo(Rect(0f, 0f, w, w), 180f, 180f, false)
        cubicTo(w, h * 0.5f, w * 0.9f, h * 0.62f, r, h)
        close()
    }
    drawPath(body, color)

    val center = Offset(r, r)
    drawCircle(Color.White, radius = r * 0.62f, center = center)
    drawCircle(ringColor, radius = r * 0.42f, center = center, style = Stroke(width = r * 0.16f))
    drawCircle(color, radius = r * 0.16f, center = center)
}

@Preview(showBackground = true, name = "Pins")
@Composable
private fun MapPinMarkerPreview() {
    AppTheme {
        Row(
            modifier = Modifier.padding(Spacing.m),
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            PinType.entries.forEach { type ->
                MapPinMarker(type = type, description = type.name, selected = false, onClick = {})
            }
            MapPinMarker(type = PinType.Mine, description = "Sélectionné", selected = true, onClick = {})
        }
    }
}
