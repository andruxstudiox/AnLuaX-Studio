package com.luaforge.studio.ui.analyse

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import com.luaforge.studio.ui.components.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import java.io.File
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.androlua.LuaLexer
import com.androlua.LuaTokenTypes
import com.luaforge.studio.R
import com.luaforge.studio.langs.lua.tools.CompleteHashmapUtils
import com.luaforge.studio.utils.LogCatcher
import com.luaforge.studio.utils.NonBlockingToastState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 导入分析屏幕
 *
 * @param codeContent 当前编辑器中的代码文本
 * @param projectPath 项目路径（可选，用于递归分析导入的文件，暂未使用）
 * @param onBack 返回回调
 * @param toast KToast状态
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyseScreen(
    codeContent: String,
    projectPath: String? = null,
    onBack: () -> Unit,
    toast: NonBlockingToastState,
    /** 将生成的 import 行自动写入当前编辑器 */
    onApplyImports: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    // 菜单展开状态
    var menuExpanded by remember { mutableStateOf(false) }

    // 状态
    var isLoading by remember { mutableStateOf(true) }
    /** true = 当前文件；false = 工程全部 .lua/.aly */
    var singleFileMode by remember { mutableStateOf(true) }
    var fileCount by remember { mutableStateOf(1) }
    val classItems = remember { mutableStateListOf<ClassItem>() }
    val selectionState = remember { mutableStateMapOf<String, Boolean>() }

    // 歧义选择对话框状态
    var showAmbiguousDialog by remember { mutableStateOf(false) }
    var ambiguousItem by remember { mutableStateOf<ClassItem?>(null) }
    var onAmbiguousChoice by remember { mutableStateOf<(String?) -> Unit>({}) }

    // 加载类映射并分析代码（单文件 / 全工程）
    LaunchedEffect(singleFileMode, codeContent, projectPath) {
        isLoading = true
        withContext(Dispatchers.IO) {
            try {
                val classMap = CompleteHashmapUtils.loadHashMapFromFile2(context, "classMap.dat")
                    ?: emptyMap()
                val codes = mutableListOf<String>()
                if (singleFileMode) {
                    codes.add(codeContent)
                    fileCount = 1
                } else {
                    val root = projectPath?.let { File(it) }
                    if (root != null && root.isDirectory) {
                        root.walkTopDown()
                            .filter { it.isFile && (it.extension.equals("lua", true) || it.extension.equals("aly", true)) }
                            .forEach { f ->
                                try { codes.add(f.readText()) } catch (_: Exception) {}
                            }
                        fileCount = codes.size
                    } else {
                        codes.add(codeContent)
                        fileCount = 1
                    }
                }
                val result = mutableSetOf<String>()
                for (code in codes) {
                    result.addAll(analyzeCodeForClasses(code, classMap))
                }
                val grouped = result.groupBy { it.substringAfterLast('.') }
                val items = grouped.map { (shortName, fullNames) ->
                    ClassItem(
                        shortName = shortName,
                        candidates = fullNames.distinct().sorted()
                    )
                }.sortedBy { it.shortName }
                classItems.clear()
                classItems.addAll(items)
                selectionState.clear()
                // 自动勾选：代码里还没有对应 import 的项
                val existingImports = codeContent.lines()
                    .map { it.trim() }
                    .filter { it.startsWith("import ") }
                    .toSet()
                items.forEach { item ->
                    val already = item.candidates.any { full ->
                        "import \"$full\"" in existingImports || "import '$full'" in existingImports
                    }
                    selectionState[item.shortName] = !already
                }
            } catch (e: Exception) {
                LogCatcher.e("AnalyseScreen", "分析失败", e)
                scope.launch { toast.showToast(context.getString(R.string.analyse_analysis_failed, e.message)) }
            } finally {
                isLoading = false
            }
        }
    }

    // 全选所有项
    fun selectAll() {
        classItems.forEach { item ->
            selectionState[item.shortName] = true
        }
    }

    // 取消全选
    fun deselectAll() {
        classItems.forEach { item ->
            selectionState[item.shortName] = false
        }
    }

    // 反选
    fun invertSelection() {
        classItems.forEach { item ->
            val current = selectionState[item.shortName] ?: false
            selectionState[item.shortName] = !current
        }
    }


    /** 合并 import，跳过已有行 */
    fun mergeImportsIntoCode(code: String, importLines: List<String>): String {
        val existing = code.lines()
            .map { it.trim() }
            .filter { it.startsWith("import ") }
            .toSet()
        val toAdd = importLines.map { it.trim() }.filter { it.isNotEmpty() && it !in existing }
        if (toAdd.isEmpty()) return code
        val lines = code.lines().toMutableList()
        var insertAt = 0
        // 插在最后一个 import / require 之后
        for (i in lines.indices) {
            val tr = lines[i].trim()
            if (tr.startsWith("import ") || tr.startsWith("require ") || tr.startsWith("--")) {
                insertAt = i + 1
            } else if (tr.isNotEmpty() && insertAt > 0) {
                break
            } else if (tr.isNotEmpty() && insertAt == 0) {
                break
            }
        }
        lines.addAll(insertAt, toAdd)
        if (insertAt < lines.size && lines[insertAt + toAdd.size - 1].isNotEmpty()
            && insertAt + toAdd.size < lines.size && lines[insertAt + toAdd.size].isNotEmpty()) {
            // ensure blank line after imports block
        }
        return lines.joinToString("\n")
    }

    fun buildImportLines(selectedItems: List<ClassItem>, chosen: Map<String, String> = emptyMap()): List<String> {
        return selectedItems.map { item ->
            val full = chosen[item.shortName] ?: item.candidates.first()
            "import \"$full\""
        }
    }

    fun applyAutoComplete(chosen: Map<String, String> = emptyMap()) {
        var selectedItems = classItems.filter { selectionState[it.shortName] == true }
        if (selectedItems.isEmpty() && classItems.isNotEmpty()) {
            // 未选择时默认补全全部检测项
            classItems.forEach { selectionState[it.shortName] = true }
            selectedItems = classItems.toList()
        }
        if (selectedItems.isEmpty()) {
            scope.launch { toast.showToast(context.getString(R.string.analyse_please_select_classes)) }
            return
        }
        val ambiguousItems = selectedItems.filter { it.candidates.size > 1 && it.shortName !in chosen }
        when {
            ambiguousItems.isEmpty() -> {
                val lines = buildImportLines(selectedItems, chosen)
                val merged = mergeImportsIntoCode(codeContent, lines)
                if (merged == codeContent) {
                    scope.launch { toast.showToast("所选 import 已存在，无需补全") }
                } else {
                    onApplyImports(merged)
                    clipboardManager.setText(AnnotatedString(lines.joinToString("\n")))
                    scope.launch { toast.showToast("已自动补全 ${lines.size} 条 import") }
                    onBack()
                }
            }
            ambiguousItems.size == 1 -> {
                val item = ambiguousItems.first()
                ambiguousItem = item
                showAmbiguousDialog = true
                onAmbiguousChoice = { selectedFullName ->
                    if (selectedFullName != null) {
                        val map = chosen + (item.shortName to selectedFullName)
                        applyAutoComplete(map)
                    }
                    showAmbiguousDialog = false
                    ambiguousItem = null
                }
            }
            else -> {
                scope.launch { toast.showToast(context.getString(R.string.analyse_multiple_ambiguous)) }
            }
        }
    }

    // 仍支持仅复制
    fun copySelected() {
        val selectedItems = classItems.filter { selectionState[it.shortName] == true }
        if (selectedItems.isEmpty()) {
            scope.launch { toast.showToast(context.getString(R.string.analyse_please_select_classes)) }
            return
        }
        val ambiguous = selectedItems.filter { it.candidates.size > 1 }
        if (ambiguous.isNotEmpty()) {
            scope.launch { toast.showToast("请先用「自动补全」处理有多个候选的类") }
            return
        }
        val lines = buildImportLines(selectedItems)
        clipboardManager.setText(AnnotatedString(lines.joinToString("\n")))
        scope.launch { toast.showToast(context.getString(R.string.analyse_import_copied, lines.size)) }
    }

    BackHandler {
        onBack()
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.code_editor_analyse),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (singleFileMode)
                                "当前文件 · ${classItems.size} 项"
                            else
                                "全部文件($fileCount) · ${classItems.size} 项",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cancel))
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.SelectAll, contentDescription = stringResource(R.string.analyse_select_all))
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.analyse_select_all)) },
                                onClick = { selectAll(); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.analyse_invert_selection)) },
                                onClick = { invertSelection(); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.analyse_deselect_all)) },
                                onClick = { deselectAll(); menuExpanded = false }
                            )
                        }
                    }
                    IconButton(onClick = { copySelected() }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.analyse_copy_selected))
                    }
                    IconButton(onClick = { applyAutoComplete() }) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = "一键补全")
                    }
                    TextButton(onClick = { applyAutoComplete() }) {
                        Text("一键补全")
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = colorScheme.surface,
                    scrolledContainerColor = colorScheme.surfaceContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ContainedLoadingIndicator()
                }
            } else if (classItems.isEmpty()) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = singleFileMode,
                            onClick = { singleFileMode = true },
                            label = { Text("单文件检查") }
                        )
                        FilterChip(
                            selected = !singleFileMode,
                            onClick = { singleFileMode = false },
                            label = { Text("全部文件检查") },
                            enabled = !projectPath.isNullOrBlank()
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxSize().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.analyse_no_classes_detected),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(Modifier.fillMaxSize()) {

                // 单文件 / 全工程切换
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = singleFileMode,
                        onClick = { singleFileMode = true },
                        label = { Text("单文件检查") }
                    )
                    FilterChip(
                        selected = !singleFileMode,
                        onClick = { singleFileMode = false },
                        label = { Text("全部文件检查") },
                        enabled = !projectPath.isNullOrBlank()
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(classItems) { item ->
                        ClassListItem(
                            item = item,
                            isChecked = selectionState[item.shortName] ?: false,
                            onCheckedChange = { checked: Boolean ->
                                selectionState[item.shortName] = checked
                            }
                        )
                    }
                }
                } // Column
            }
        }
    }

    // 歧义选择对话框（支持滚动）
    if (showAmbiguousDialog && ambiguousItem != null) {
        val item = ambiguousItem!!
        var selectedFullName by remember { mutableStateOf(item.candidates.first()) }

        AlertDialog(
            onDismissRequest = {
                showAmbiguousDialog = false
                ambiguousItem = null
            },
            title = { Text(stringResource(R.string.java_api_ambiguous_title)) },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .heightIn(max = 300.dp) // 限制最大高度，超长可滚动
                        .fillMaxWidth()
                ) {
                    items(item.candidates) { fullName ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFullName = fullName }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedFullName == fullName,
                                onClick = { selectedFullName = fullName }
                            )
                            Text(
                                text = fullName,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onAmbiguousChoice(selectedFullName) }
                ) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAmbiguousDialog = false
                        ambiguousItem = null
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

/**
 * 类项数据 - 支持多个候选完整类名
 */
data class ClassItem(
    val shortName: String,
    val candidates: List<String>
) {
    // 为了方便，取第一个作为主要完整名用于显示
    val primaryFullName: String get() = candidates.firstOrNull() ?: ""
}

@Composable
fun ClassListItem(
    item: ClassItem,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(24.dp),
        onClick = { onCheckedChange(!isChecked) },
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = onCheckedChange
            )
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.shortName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isChecked) MaterialTheme.typography.bodyLarge.fontWeight else null
                    )
                    if (item.candidates.size > 1) {
                        Text(
                            text = stringResource(R.string.analyse_more_items, item.candidates.size - 1),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.primary,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
                Text(
                    text = item.primaryFullName,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 分析代码，找出可能引用的 Java 类
 *
 * @param code Lua 代码
 * @param classMap 短类名 -> 完整类名列表的映射
 * @return 匹配的完整类名列表
 */
private suspend fun analyzeCodeForClasses(
    code: String,
    classMap: Map<String, List<String>>
): List<String> = withContext(Dispatchers.IO) {
    val result = mutableSetOf<String>()
    val lexer = LuaLexer(code)
    try {
        var lastTokenType: LuaTokenTypes? = null
        while (true) {
            val token = lexer.advance() ?: break
            if (lastTokenType != LuaTokenTypes.DOT && token == LuaTokenTypes.NAME) {
                val identifier = lexer.yytext()
                // 检查标识符是否可能是类名（以大写字母开头？）
                if (identifier.isNotEmpty() && identifier[0].isUpperCase()) {
                    classMap[identifier]?.let { candidates ->
                        result.addAll(candidates)
                    }
                }
            }
            lastTokenType = token
        }
    } catch (e: Exception) {
        LogCatcher.e("AnalyseScreen", "解析代码失败", e)
    }
    return@withContext result.toList()
}