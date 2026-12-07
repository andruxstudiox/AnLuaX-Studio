package com.luaforge.studio.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * AnLuaX Studio shapes — aligned with Metrolist Material 3 Expressive radii
 */
val AnLuaXShapes = Shapes(
    extraSmall = RoundedCornerShape(16.dp),
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

val PillShape = RoundedCornerShape(50)
val GeometricCardShape = RoundedCornerShape(28.dp)
val GeometricMediumShape = RoundedCornerShape(20.dp)
val GeometricChipShape = RoundedCornerShape(16.dp)
val GeometricCircleShape: Shape = CircleShape

@Composable
fun createDynamicShapes(shapeSizeIndex: Int): Shapes {
    val targetBaseSize = when (shapeSizeIndex) {
        0 -> 12f
        1 -> 16f
        2 -> 20f
        3 -> 28f
        else -> 20f
    }
    val animatedBaseSize = remember { Animatable(targetBaseSize) }
    LaunchedEffect(targetBaseSize) {
        animatedBaseSize.animateTo(
            targetValue = targetBaseSize,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    val base = animatedBaseSize.value.dp
    return Shapes(
        extraSmall = RoundedCornerShape((base.value * 0.8f).dp),
        small = RoundedCornerShape(base),
        medium = RoundedCornerShape((base.value * 1.2f).dp),
        large = RoundedCornerShape((base.value * 1.4f).dp),
        extraLarge = RoundedCornerShape((base.value * 1.6f).dp)
    )
}
