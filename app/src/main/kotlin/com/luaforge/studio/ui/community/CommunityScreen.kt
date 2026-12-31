package com.luaforge.studio.ui.community

import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.FormatAlignLeft
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.luaforge.studio.langs.lua.LuaLanguage
import com.luaforge.studio.ui.editor.EditorColorSchemeManager
import com.luaforge.studio.utils.NonBlockingToastState
import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    toast: NonBlockingToastState,
    modifier: Modifier = Modifier
) {
    var fabMenuExpanded by remember { mutableStateOf(false) }
    var showComposer by remember { mutableStateOf(false) }
    var composerTitle by remember { mutableStateOf("发布帖子") }
    var editorRef by remember { mutableStateOf<CodeEditor?>(null) }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Text(
                text = "社区正在积极搭建中.....",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "敬请期待更多内容",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            FloatingActionButtonMenu(
                expanded = fabMenuExpanded,
                button = {
                    ToggleFloatingActionButton(
                        checked = fabMenuExpanded,
                        onCheckedChange = { fabMenuExpanded = it }
                    ) {
                        val imageVector by remember {
                            derivedStateOf {
                                if (checkedProgress > 0.5f) Icons.Filled.Close else Icons.Filled.Add
                            }
                        }
                        Icon(
                            imageVector = imageVector,
                            contentDescription = null,
                            modifier = Modifier.animateIcon({ checkedProgress })
                        )
                    }
                }
            ) {
                FloatingActionButtonMenuItem(
                    onClick = {
                        fabMenuExpanded = false
                        composerTitle = "发布帖子"
                        showComposer = true
                    },
                    icon = { Icon(Icons.Filled.Create, contentDescription = null) },
                    text = { Text("发布帖子") }
                )
                FloatingActionButtonMenuItem(
                    onClick = {
                        fabMenuExpanded = false
                        composerTitle = "分享项目"
                        showComposer = true
                    },
                    icon = { Icon(Icons.Filled.Share, contentDescription = null) },
                    text = { Text("分享项目") }
                )
            }
        }
    }

    if (showComposer) {
        ModalBottomSheet(
            onDismissRequest = {
                editorRef?.release()
                editorRef = null
                showComposer = false
            },
            sheetState = sheetState,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                // 顶栏：标题 + 对齐 / 执行 + 关闭
                Surface(
                    tonalElevation = 1.dp,
                    color = colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = composerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        )
                        IconButton(
                            onClick = {
                                editorRef?.formatCodeAsync()
                                toast.showToast("已对齐")
                            }
                        ) {
                            Icon(Icons.Filled.FormatAlignLeft, contentDescription = "对齐")
                        }
                        IconButton(
                            onClick = {
                                toast.showToast("制作还在继续")
                            }
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "执行")
                        }
                        TextButton(
                            onClick = {
                                scope.launch {
                                    sheetState.hide()
                                    editorRef?.release()
                                    editorRef = null
                                    showComposer = false
                                }
                            }
                        ) { Text("确认") }
                    }
                }

                // 代码编辑器（配色与项目编辑器一致）
                AndroidView(
                    factory = { ctx ->
                        CodeEditor(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            typefaceText = android.graphics.Typeface.MONOSPACE
                            setTextSize(14f)
                            isWordwrap = false
                            setEditorLanguage(LuaLanguage())
                            val scheme = EditorColorScheme()
                            val isDark = (colorScheme.background.toArgb() and 0xFF) < 0x80
                            EditorColorSchemeManager.applyNonComposableThemeColors(
                                scheme = scheme,
                                seedColor = colorScheme.primary,
                                isDark = isDark,
                                primaryColor = colorScheme.primary.toArgb(),
                                backgroundColor = colorScheme.background.toArgb(),
                                onBackgroundColor = colorScheme.onBackground.toArgb(),
                                outlineColor = colorScheme.outline.toArgb(),
                                surfaceColor = colorScheme.surface.toArgb(),
                                onSurfaceColor = colorScheme.onSurface.toArgb()
                            )
                            this.colorScheme = scheme
                            setText(
                                if (composerTitle == "分享项目")
                                    "-- 分享项目说明\n-- 在此编写内容\n"
                                else
                                    "-- 发布帖子\n-- 在此编写内容\n"
                            )
                            editorRef = this
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            editorRef?.release()
            editorRef = null
        }
    }
}
