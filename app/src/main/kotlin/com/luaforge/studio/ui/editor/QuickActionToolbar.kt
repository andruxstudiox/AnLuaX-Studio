package com.luaforge.studio.ui.editor

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

data class QuickAction(
    val labelResId: Int,
    val key: String,
    val onClick: () -> Unit
)

private fun iconForAction(key: String): ImageVector = when (key) {
    "新建" -> Icons.Filled.NoteAdd
    "保存" -> Icons.Filled.Save
    "格式化" -> Icons.Filled.AutoFixHigh
    "布局助手" -> Icons.Filled.Dashboard
    "打开" -> Icons.Filled.ContentPaste
    "构建项目" -> Icons.Filled.Build
    else -> Icons.Filled.GridView
}

@Composable
fun QuickActionToolbar(
    actions: List<QuickAction>,
    modifier: Modifier = Modifier,
    scrollState: ScrollState
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Prefer primary row order like reference: 新建 保存 格式化 布局助手
            val preferred = listOf("新建", "保存", "格式化", "布局助手")
            val ordered = preferred.mapNotNull { k -> actions.find { it.key == k } } +
                actions.filter { it.key !in preferred }
            ordered.take(6).forEach { action ->
                QuickActionButton(action = action)
            }
        }
    }
}

@Composable
fun QuickActionButton(
    action: QuickAction,
    modifier: Modifier = Modifier
) {
    TextButton(
        onClick = action.onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(
            imageVector = iconForAction(action.key),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(action.labelResId),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}
