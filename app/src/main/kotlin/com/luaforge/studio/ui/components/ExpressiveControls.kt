package com.luaforge.studio.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Flutter-like elastic / Material Expressive spring */
val ExpressiveSpring = spring<Float>(
    dampingRatio = 0.55f,
    stiffness = 380f
)

val ExpressiveShape = RoundedCornerShape(28.dp)
val ExpressivePill = RoundedCornerShape(50)

/**
 * 按下：横向略压扁 + 纵向拉伸（类似 Flutter AnimatedScale / elastic）
 * 松手：弹簧回弹
 */
@Composable
fun Modifier.expressivePressScale(
    enabled: Boolean = true,
    pressedScale: Float = 1.05f,
    stretchY: Float = 1.08f,
    compressX: Float = 0.96f,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val sx by animateFloatAsState(
        targetValue = if (pressed && enabled) compressX * pressedScale else 1f,
        animationSpec = ExpressiveSpring,
        label = "sx"
    )
    val sy by animateFloatAsState(
        targetValue = if (pressed && enabled) stretchY else 1f,
        animationSpec = ExpressiveSpring,
        label = "sy"
    )
    return this.graphicsLayer {
        scaleX = sx
        scaleY = sy
    }
}

@Composable
fun ExpressiveClickable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ExpressiveShape,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .expressivePressScale(enabled = enabled, interactionSource = interaction)
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
fun ExpressiveIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    IconButton(
        onClick = onClick,
        modifier = modifier.expressivePressScale(
            enabled = enabled,
            pressedScale = 1.1f,
            stretchY = 1.12f,
            compressX = 0.94f,
            interactionSource = interaction
        ),
        enabled = enabled,
        interactionSource = interaction
    ) { content() }
}

@Composable
fun ExpressiveFilledButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.expressivePressScale(enabled = enabled, interactionSource = interaction),
        enabled = enabled,
        shape = ExpressivePill,
        interactionSource = interaction,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) { content() }
}

@Composable
fun ExpressiveTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.expressivePressScale(enabled = enabled, interactionSource = interaction),
        enabled = enabled,
        shape = ExpressivePill,
        interactionSource = interaction,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) { content() }
}

@Composable
fun ContainedLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    val infinite = rememberInfiniteTransition(label = "contained_loader")
    val rotation by infinite.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "rot"
    )
    val sweep by infinite.animateFloat(
        initialValue = 48f, targetValue = 280f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sweep"
    )
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.12f, cap = StrokeCap.Round)
        drawArc(color = trackColor, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = stroke)
        rotate(rotation) {
            drawArc(color = color, startAngle = -90f, sweepAngle = sweep, useCenter = false, style = stroke)
        }
    }
}

@Composable
fun CheckMorphIcon(
    checked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val progress = remember { Animatable(if (checked) 1f else 0f) }
    LaunchedEffect(checked) {
        progress.animateTo(if (checked) 1f else 0f, animationSpec = ExpressiveSpring)
    }
    Canvas(modifier = modifier.size(size)) {
        val p = progress.value
        val w = size.toPx() * 0.12f
        if (p < 0.5f) {
            val t = p * 2f
            val a = 1f - t
            drawLine(color.copy(alpha = a), Offset(size.toPx() * 0.25f, size.toPx() * 0.25f), Offset(size.toPx() * 0.75f, size.toPx() * 0.75f), w, StrokeCap.Round)
            drawLine(color.copy(alpha = a), Offset(size.toPx() * 0.75f, size.toPx() * 0.25f), Offset(size.toPx() * 0.25f, size.toPx() * 0.75f), w, StrokeCap.Round)
        } else {
            val t = (p - 0.5f) * 2f
            drawLine(color, Offset(size.toPx() * 0.2f, size.toPx() * 0.5f), Offset(size.toPx() * (0.2f + 0.2f * t), size.toPx() * (0.5f + 0.2f * t)), w, StrokeCap.Round)
            drawLine(color, Offset(size.toPx() * 0.4f, size.toPx() * 0.7f), Offset(size.toPx() * (0.4f + 0.4f * t), size.toPx() * (0.7f - 0.4f * t)), w, StrokeCap.Round)
        }
    }
}
