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
 * AnLuaX Studio — Material 3 Expressive 几何形状系统
 * 大圆角、胶囊、圆形，强调几何感
 */

/** 胶囊按钮 / 扩展 FAB */
val PillShape = RoundedCornerShape(50)

/** 大卡片 / 底部 sheet */
val GeometricCardShape = RoundedCornerShape(28.dp)

/** 中卡片 */
val GeometricMediumShape = RoundedCornerShape(20.dp)

/** 小芯片 / chip */
val GeometricChipShape = RoundedCornerShape(16.dp)

/** 圆形头像 / 图标容器 */
val GeometricCircleShape: Shape = CircleShape

@Composable
fun createDynamicShapes(shapeSizeIndex: Int): Shapes {
    // Expressive：整体更大圆角
    val targetBaseSize = when (shapeSizeIndex) {
        0 -> 8f
        1 -> 12f
        2 -> 16f  // 默认更圆
        3 -> 24f
        else -> 16f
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
        extraSmall = RoundedCornerShape(base * 0.5f),
        small = RoundedCornerShape(base * 0.75f),
        medium = RoundedCornerShape(base),
        large = RoundedCornerShape(base * 1.5f),
        extraLarge = RoundedCornerShape(base * 2.25f)
    )
}
