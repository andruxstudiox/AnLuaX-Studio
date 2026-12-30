package com.luaforge.studio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DrawerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * 左侧边缘滑动打开的抽屉。
 * 手势只挂在左侧窄条上，避免挡住编辑器/工具栏点击。
 */
@Composable
fun EdgeSwipeDismissibleDrawer(
    drawerState: DrawerState,
    modifier: Modifier = Modifier,
    edgeWidth: Float = 24f,
    gesturesEnabled: Boolean = true,
    drawerContent: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val edgeWidthDp = edgeWidth.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DismissibleNavigationDrawer(
            drawerState = drawerState,
            modifier = Modifier.fillMaxSize(),
            // 打开时允许手势关闭；关闭时用左侧边缘条打开，避免与编辑器横滑冲突
            gesturesEnabled = gesturesEnabled && drawerState.isOpen,
            drawerContent = drawerContent,
            content = {
                Box(Modifier.fillMaxSize()) {
                    content()

                    // 仅左侧边缘可滑开抽屉（不再全屏 pointerInput）
                    if (gesturesEnabled && drawerState.isClosed) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxHeight()
                                .width(edgeWidthDp)
                                .pointerInput(drawerState) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            var total = 0f
                                            var last = down.position.x
                                            while (down.pressed) {
                                                val event = awaitPointerEvent()
                                                val ch = event.changes.firstOrNull() ?: break
                                                total += ch.position.x - last
                                                last = ch.position.x
                                                if (total > 28f) {
                                                    ch.consume()
                                                    scope.launch { drawerState.open() }
                                                    break
                                                }
                                            }
                                        }
                                    }
                                }
                        )
                    }

                    if (drawerState.isOpen) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.32f))
                                .clickable(
                                    indication = null,
                                    interactionSource = null
                                ) {
                                    scope.launch { drawerState.close() }
                                }
                        )
                    }
                }
            }
        )
    }
}
