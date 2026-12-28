package com.luaforge.studio.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.animateFloatAsState

@Composable
fun ContainedLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    val infinite = rememberInfiniteTransition(label = "contained_loader")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rot"
    )
    val sweep by infinite.animateFloat(
        initialValue = 40f,
        targetValue = 280f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweep"
    )
    Canvas(modifier = modifier.size(size)) {
        val stroke = (size.toPx() * 0.12f).coerceAtLeast(3f)
        val inset = stroke / 2
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(this.size.width - stroke, this.size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        rotate(rotation) {
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun AnimatedCheckCross(
    checked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    checkedColor: Color = MaterialTheme.colorScheme.primary,
    uncheckedColor: Color = MaterialTheme.colorScheme.outline
) {
    val progress = remember { Animatable(if (checked) 1f else 0f) }
    LaunchedEffect(checked) {
        progress.animateTo(
            targetValue = if (checked) 1f else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    val p = progress.value
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.minDimension
        val stroke = w * 0.12f
        drawCircle(
            color = if (p > 0.5f) checkedColor else uncheckedColor,
            radius = w * 0.42f,
            style = Stroke(width = stroke)
        )
        if (p > 0.45f) {
            val t = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
            val start = Offset(w * 0.28f, w * 0.52f)
            val mid = Offset(w * 0.42f, w * 0.66f)
            val end = Offset(w * 0.72f, w * 0.34f)
            if (t < 0.5f) {
                val lt = t * 2f
                drawLine(
                    color = checkedColor,
                    start = start,
                    end = Offset(start.x + (mid.x - start.x) * lt, start.y + (mid.y - start.y) * lt),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            } else {
                val lt = (t - 0.5f) * 2f
                drawLine(color = checkedColor, start = start, end = mid, strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(
                    color = checkedColor,
                    start = mid,
                    end = Offset(mid.x + (end.x - mid.x) * lt, mid.y + (end.y - mid.y) * lt),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        } else if (p < 0.45f) {
            val t = (1f - p / 0.45f).coerceIn(0f, 1f)
            drawLine(
                color = uncheckedColor.copy(alpha = t * 0.9f),
                start = Offset(w * 0.32f, w * 0.32f),
                end = Offset(w * 0.32f + (w * 0.36f) * t, w * 0.32f + (w * 0.36f) * t),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = uncheckedColor.copy(alpha = t * 0.9f),
                start = Offset(w * 0.68f, w * 0.32f),
                end = Offset(w * 0.68f - (w * 0.36f) * t, w * 0.32f + (w * 0.36f) * t),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun ExpressiveCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        AnimatedCheckCross(checked = checked)
    }
}

/**
 * Animated check / cross for selection controls (Material 3 Expressive feel)
 */
@Composable
fun AnimatedSelectionMark(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = MaterialTheme.colorScheme.outline
) {
    val progress = remember { Animatable(if (selected) 1f else 0f) }
    LaunchedEffect(selected) {
        progress.animateTo(
            if (selected) 1f else 0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        )
    }
    Canvas(modifier = modifier.size(size).clickable(enabled = false, onClick = {})) {
        val stroke = (size.toPx() * 0.12f).coerceAtLeast(2.5f)
        val p = progress.value
        // circle
        drawCircle(
            color = if (p > 0.5f) selectedColor else unselectedColor,
            style = Stroke(width = stroke),
            radius = size.toPx() / 2 - stroke
        )
        if (p > 0.05f) {
            // check path grows
            val s = size.toPx()
            val start = Offset(s * 0.28f, s * 0.52f)
            val mid = Offset(s * 0.42f, s * 0.68f)
            val end = Offset(s * 0.72f, s * 0.32f)
            val phase = ((p - 0.05f) / 0.95f).coerceIn(0f, 1f)
            if (phase < 0.45f) {
                val t = phase / 0.45f
                drawLine(
                    color = selectedColor,
                    start = start,
                    end = Offset(start.x + (mid.x - start.x) * t, start.y + (mid.y - start.y) * t),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            } else {
                drawLine(selectedColor, start, mid, strokeWidth = stroke, cap = StrokeCap.Round)
                val t = (phase - 0.45f) / 0.55f
                drawLine(
                    color = selectedColor,
                    start = mid,
                    end = Offset(mid.x + (end.x - mid.x) * t, mid.y + (end.y - mid.y) * t),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}


/**
 * Pixel / Expressive 风格：按下轻微放大再回弹
 */
@Composable
fun Modifier.expressiveClickScale(
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    pressedScale: Float = 1.04f
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "expressive_scale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}