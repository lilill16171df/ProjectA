package com.xyanisdev.projecta.feature.pantry

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.xyanisdev.projecta.data.IngredientCatalog
import com.xyanisdev.projecta.domain.MAX_GRAMS
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.ui.component.AppCard
import com.xyanisdev.projecta.ui.component.AppIcons
import com.xyanisdev.projecta.ui.component.BottomActionBar
import com.xyanisdev.projecta.ui.component.PillButton
import com.xyanisdev.projecta.ui.component.PillShape
import com.xyanisdev.projecta.ui.component.PillStyle
import com.xyanisdev.projecta.ui.component.SectionTitle
import com.xyanisdev.projecta.ui.component.gramsText
import com.xyanisdev.projecta.ui.theme.AppTheme
import kotlinx.coroutines.launch

@Composable
fun PantryScreen(viewModel: PantryViewModel, onShowRecipes: () -> Unit, tabBar: @Composable () -> Unit) {
    val items by viewModel.items.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editingName by rememberSaveable { mutableStateOf<String?>(null) }

    fun showMessage(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }

    val lastRemoved by viewModel.lastRemoved.collectAsState()
    LaunchedEffect(lastRemoved) {
        val removed = lastRemoved ?: return@LaunchedEffect
        val result = snackbar.showSnackbar(
            message = "${removed.item.name} 삭제함",
            actionLabel = "되돌리기",
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) viewModel.undoRemove() else viewModel.forgetRemoved()
    }

    // 키보드가 올라오면 좁은 화면에서 입력칸이 보이도록 하단 버튼과 탭을 숨긴다.
    val ime = WindowInsets.ime
    val density = LocalDensity.current
    val imeVisible by remember(ime, density) { derivedStateOf { ime.getBottom(density) > 0 } }

    Scaffold(
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (!imeVisible) {
                Column {
                    if (items.isNotEmpty()) {
                        // 시스템 바 여백은 아래의 탭이 차지한다.
                        BottomActionBar(
                            Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        ) {
                            PillButton(
                                text = "이 재료로 레시피 찾기",
                                onClick = dropUnlessResumed(block = onShowRecipes),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    tabBar()
                }
            }
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(300.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(AppTheme.spacing.normal),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
        ) {
            item(key = "header", contentType = "header", span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Text(
                        "오늘은 뭘 비울까요?",
                        modifier = Modifier.semantics { heading() },
                        style = AppTheme.typography.h1,
                        color = AppTheme.colors.heading,
                    )
                    Text(
                        "남은 재료와 무게를 적으면 싹 비울 수 있는 레시피를 찾아드려요.",
                        style = AppTheme.typography.body1,
                        color = AppTheme.colors.secondaryText,
                    )
                }
            }
            item(key = "form", contentType = "form", span = { GridItemSpan(maxLineSpan) }) {
                IngredientForm(
                    pantrySize = items.size,
                    onAdd = { name, grams ->
                        viewModel.add(name, grams).also { result ->
                            if (result is AddResult.Added) {
                                when {
                                    !result.known ->
                                        showMessage("${result.item.name}: 아직 이 재료를 쓰는 레시피가 없어요")
                                    result.merged ->
                                        showMessage("${result.item.name}: 원래 있던 것과 합쳐서 ${result.item.grams}g")
                                }
                            }
                        }
                    },
                )
            }
            if (items.isEmpty()) {
                item(key = "empty", contentType = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    EmptyPantry(onFillSample = viewModel::fillSample)
                }
            } else {
                item(key = "title", contentType = "title", span = { GridItemSpan(maxLineSpan) }) {
                    SectionTitle("가진 재료 ${items.size}가지")
                }
                items(items, key = { it.name }, contentType = { "item" }) { item ->
                    PantryRow(
                        item = item,
                        onEdit = { editingName = item.name },
                        onRemove = { viewModel.remove(item) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    items.find { it.name == editingName }?.let { item ->
        EditGramsDialog(
            item = item,
            onSave = { viewModel.setGrams(item.name, it) },
            onDismiss = { editingName = null },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IngredientForm(pantrySize: Int, onAdd: (name: String, grams: String) -> AddResult) {
    var name by rememberSaveable { mutableStateOf("") }
    var grams by rememberSaveable { mutableStateOf("") }
    // 재료가 채워지면 지난 오류는 의미가 없다.
    var error by remember(pantrySize) { mutableStateOf<InputError?>(null) }
    val nameFocus = remember { FocusRequester() }
    val gramsFocus = remember { FocusRequester() }
    val matchedPiece = remember(name) { IngredientCatalog.pieceFor(name) }
    val suggestions = remember(name) {
        IngredientCatalog.search(name).filter { it.name != name.trim() }
    }

    fun submit() {
        when (val result = onAdd(name, grams)) {
            is AddResult.Added -> {
                name = ""
                grams = ""
                error = null
                nameFocus.requestFocus()
            }
            is AddResult.Failed -> {
                error = result.error
                if (result.error == InputError.BlankName) nameFocus.requestFocus() else gramsFocus.requestFocus()
            }
        }
    }

    AppCard {
        val nameField: @Composable (Modifier) -> Unit = { fieldModifier ->
            Column(fieldModifier) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(20)
                        if (error == InputError.BlankName) error = null
                    },
                    modifier = Modifier.fillMaxWidth().focusRequester(nameFocus),
                    label = { Text("재료 이름") },
                    placeholder = { Text("예: 감자") },
                    singleLine = true,
                    isError = error == InputError.BlankName,
                    supportingText = error?.takeIf { it == InputError.BlankName }?.let { { Text(it.message) } },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { gramsFocus.requestFocus() }),
                )
                if (suggestions.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
                        suggestions.forEach { suggestion ->
                            SuggestionChip(
                                onClick = {
                                    name = suggestion.name
                                    gramsFocus.requestFocus()
                                },
                                label = { Text(suggestion.name) },
                                shape = PillShape,
                            )
                        }
                    }
            }
        }
        }
        val weightField: @Composable (Modifier) -> Unit = { fieldModifier ->
            Column(fieldModifier) {
                OutlinedTextField(
                    value = grams,
                    onValueChange = { input ->
                        grams = input.filter { it in '0'..'9' }.take(5)
                        if ((error != null && error != InputError.BlankName)) error = null
                    },
                    modifier = Modifier.fillMaxWidth().focusRequester(gramsFocus),
                    label = { Text("무게") },
                    suffix = { Text("g") },
                    singleLine = true,
                    isError = (error != null && error != InputError.BlankName),
                    supportingText = error?.takeIf { it != InputError.BlankName }?.let { { Text(it.message) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
                    fun addGrams(amount: Int) {
                        grams = ((grams.toIntOrNull() ?: 0) + amount).coerceAtMost(MAX_GRAMS).toString()
                        if ((error != null && error != InputError.BlankName)) error = null
                    }
                    matchedPiece?.let { piece ->
                        SuggestionChip(
                            onClick = { addGrams(piece.grams) },
                            label = { Text("+1${piece.unit} (약 ${piece.grams}g)") },
                            shape = PillShape,
                        )
                    }
                    listOf(10, 100).forEach { amount ->
                        SuggestionChip(
                            onClick = { addGrams(amount) },
                            label = { Text("+${amount}g") },
                            shape = PillShape,
                        )
                    }
            }
        }
        }
        // 가로 화면에서는 나란히 두어 추가 버튼까지 한눈에 보이게 한다.
        BoxWithConstraints {
            if (maxWidth >= 560.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal)) {
                    nameField(Modifier.weight(1f))
                    weightField(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
                    nameField(Modifier.fillMaxWidth())
                    weightField(Modifier.fillMaxWidth())
                }
            }
        }
        Spacer(Modifier.height(AppTheme.spacing.small))
        PillButton("재료 추가", onClick = ::submit, modifier = Modifier.fillMaxWidth(), style = PillStyle.Outlined)
    }
}

@Composable
private fun EmptyPantry(onFillSample: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = AppTheme.spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
    ) {
        Text(
            "아직 넣은 재료가 없어요",
            style = AppTheme.typography.body1,
            color = AppTheme.colors.secondaryText,
        )
        PillButton("예시 재료로 해보기", onClick = onFillSample, style = PillStyle.Outlined)
    }
}

@Composable
private fun PantryRow(
    item: PantryItem,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier
                    .weight(1f)
                    .clickable(onClickLabel = "무게 수정", onClick = onEdit)
            ) {
                Text(item.name, style = AppTheme.typography.button, color = AppTheme.colors.onSurface)
                Text(
                    gramsText(item.name, item.grams),
                    style = AppTheme.typography.body2,
                    color = AppTheme.colors.secondaryText,
                )
            }
            TextButton(onClick = onEdit) { Text("수정") }
            IconButton(onClick = onRemove) {
                Icon(
                    AppIcons.Delete,
                    contentDescription = "${item.name} 삭제",
                    tint = AppTheme.colors.secondaryText,
                )
            }
        }
    }
}

@Composable
private fun EditGramsDialog(item: PantryItem, onSave: (String) -> Boolean, onDismiss: () -> Unit) {
    var grams by rememberSaveable(item.name) { mutableStateOf(item.grams.toString()) }
    var invalid by rememberSaveable(item.name) { mutableStateOf(false) }

    fun save() {
        if (onSave(grams)) onDismiss() else invalid = true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppTheme.colors.surface,
        title = { Text("${item.name} 남은 무게", style = AppTheme.typography.h3) },
        text = {
            OutlinedTextField(
                value = grams,
                onValueChange = { input ->
                    grams = input.filter { it in '0'..'9' }.take(5)
                    invalid = false
                },
                label = { Text("무게") },
                suffix = { Text("g") },
                singleLine = true,
                isError = invalid,
                supportingText = if (invalid) {
                    { Text(InputError.InvalidGrams.message) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { save() }),
            )
        },
        confirmButton = { TextButton(onClick = ::save) { Text("저장") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("취소") } },
    )
}
