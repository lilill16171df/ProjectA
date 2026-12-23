package com.xyanisdev.projecta.feature.cooking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.xyanisdev.projecta.domain.MAX_GRAMS
import com.xyanisdev.projecta.domain.RecipePlan
import com.xyanisdev.projecta.ui.component.AmountRow
import com.xyanisdev.projecta.ui.component.AppCard
import com.xyanisdev.projecta.ui.component.BottomActionBar
import com.xyanisdev.projecta.ui.component.ContentMaxWidth
import com.xyanisdev.projecta.ui.component.FeatureBand
import com.xyanisdev.projecta.ui.component.PillButton
import com.xyanisdev.projecta.ui.component.PillStyle
import com.xyanisdev.projecta.ui.component.ScreenTopBar
import com.xyanisdev.projecta.ui.component.SectionTitle
import com.xyanisdev.projecta.ui.component.formatTimer
import com.xyanisdev.projecta.ui.component.gramsText
import com.xyanisdev.projecta.ui.component.seasoningText
import com.xyanisdev.projecta.ui.theme.AppTheme
import kotlinx.coroutines.delay

@Composable
fun CookingScreen(
    viewModel: CookingViewModel,
    onExit: () -> Unit,
    onGoToPantry: () -> Unit,
    onMoreRecipes: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val plan = state.plan
    var confirmExit by rememberSaveable { mutableStateOf(false) }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = plan != null && state.hasProgress,
        onBackCompleted = {
            when (state.stage) {
                CookingStage.Steps -> confirmExit = true
                CookingStage.Review -> viewModel.previous()
                CookingStage.Finished -> onGoToPantry()
            }
        },
    )

    if (plan == null) {
        MissingPlan(onGoToPantry)
        return
    }
    TimerAlarm(state.isAlerting)
    when (state.stage) {
        CookingStage.Steps -> StepContent(
            plan = plan,
            state = state,
            viewModel = viewModel,
            onClose = { if (state.hasProgress) confirmExit = true else onExit() },
        )
        CookingStage.Review -> ReviewContent(plan, state, viewModel)
        CookingStage.Finished -> FinishedContent(plan, state, viewModel::undoFinish, onGoToPantry, onMoreRecipes)
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            containerColor = AppTheme.colors.surface,
            title = { Text("요리를 그만할까요?", style = AppTheme.typography.h3) },
            text = { Text("진행한 단계와 타이머가 사라져요. 재료는 빼지 않아요.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmExit = false
                    onExit()
                }) { Text("그만하기") }
            },
            dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("계속 요리하기") } },
        )
    }
}

@Composable
private fun StepContent(
    plan: RecipePlan,
    state: CookingUiState,
    viewModel: CookingViewModel,
    onClose: () -> Unit,
) {
    val index = state.stepIndex
    var showIngredients by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        // 손에 양념이 묻은 채로 화면을 깨우지 않게 한다.
        modifier = Modifier.keepScreenOn(),
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            ScreenTopBar(plan.recipe.name, onClose, close = true) {
                TextButton(onClick = { showIngredients = true }) { Text("전체 재료") }
            }
        },
        bottomBar = {
            BottomActionBar {
                Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
                    PillButton(
                        "이전",
                        onClick = viewModel::previous,
                        modifier = Modifier.weight(1f),
                        style = PillStyle.Outlined,
                        enabled = index > 0,
                    )
                    PillButton(
                        if (index == plan.steps.lastIndex) "요리 완성" else "다음",
                        onClick = viewModel::next,
                        modifier = Modifier.weight(2f),
                    )
                }
            }
        },
    ) { innerPadding ->
        // 단계를 옮기면 스크롤이 맨 위에서 시작해야 한다.
        key(index) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                // 가로 화면에서는 타이머를 옆에 두어 스크롤 없이 보이게 한다.
                val sideBySide = maxWidth >= 600.dp && state.timers[index] != null
                Row(
                    modifier = Modifier
                        .widthIn(max = if (sideBySide) 960.dp else ContentMaxWidth)
                        .padding(horizontal = AppTheme.spacing.normal),
                    horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.large),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = AppTheme.spacing.small),
                        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
                    ) {
                        LinearProgressIndicator(
                            progress = { (index + 1f) / plan.steps.size },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OtherTimers(state, onOpen = viewModel::openStep)
                        StepBody(plan, state)
                        if (!sideBySide) TimerCard(plan, state, viewModel)
                    }
                    if (sideBySide) {
                        Column(
                            Modifier
                                .width(300.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = AppTheme.spacing.small)
                        ) { TimerCard(plan, state, viewModel) }
                    }
                }
            }
        }
    }

    if (showIngredients) IngredientsDialog(plan, onDismiss = { showIngredients = false })
}

@Composable
private fun StepBody(plan: RecipePlan, state: CookingUiState) {
    val step = plan.steps[state.stepIndex]
    // 글자를 크게 쓰면 타이머가 화면 아래로 밀리므로, 도는 동안에는 여기에도 남은 시간을 보여준다.
    val running = state.timers[state.stepIndex]?.takeIf { it.isRunning }
    Text(
        "${state.stepIndex + 1} / ${plan.steps.size}" +
            running?.let { " · ${formatTimer(it.remainingSeconds)} 남음" }.orEmpty(),
        style = AppTheme.typography.body2,
        color = AppTheme.colors.secondaryText,
    )
    Column(
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
    ) {
        Text(
            step.title,
            modifier = Modifier.semantics { heading() },
            style = AppTheme.typography.h1,
            color = AppTheme.colors.heading,
        )
        // 조리대에 두고 멀리서 읽으므로 본문보다 크게 쓴다.
        Text(step.instruction, style = AppTheme.typography.h2, color = AppTheme.colors.onBackground)
    }
    val amounts = step.uses.mapNotNull { name -> amountOf(plan, name)?.let { name to it } }
    if (amounts.isNotEmpty()) {
        AppCard { amounts.forEach { (name, amount) -> StepAmountRow(name, amount) } }
    }
}

@Composable
private fun StepAmountRow(name: String, amount: String) =
    AmountRow(name, amount, amountStyle = AppTheme.typography.h3)

/** 넣지 않는 선택 재료는 null이라 단계에 나오지 않는다. */
private fun amountOf(plan: RecipePlan, name: String): String? =
    plan.uses.find { it.name == name }?.let { gramsText(name, it.useGrams) }
        ?: plan.recipe.seasonings.find { it.name == name }?.let { seasoningText(it, plan.servings) }

@Composable
private fun IngredientsDialog(plan: RecipePlan, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppTheme.colors.surface,
        title = { Text("${plan.servings}인분 전체 재료", style = AppTheme.typography.h3) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                plan.uses.forEach { AmountRow(it.name, gramsText(it.name, it.useGrams)) }
                plan.recipe.seasonings.forEach { AmountRow(it.name, seasoningText(it, plan.servings)) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("닫기") } },
    )
}

@Composable
private fun TimerCard(plan: RecipePlan, state: CookingUiState, viewModel: CookingViewModel) {
    val step = state.stepIndex
    val timer = state.timers[step] ?: return
    AppCard {
        Text(
            if (timer.isDone) "시간이 다 됐어요" else formatTimer(timer.remainingSeconds),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .semantics { if (timer.isDone) liveRegion = LiveRegionMode.Assertive },
            style = if (timer.isDone) {
                AppTheme.typography.h1
            } else {
                AppTheme.typography.h1.copy(fontSize = 45.sp, lineHeight = 54.sp)
            },
            color = AppTheme.colors.heading,
        )
        if (timer.isAlerting) {
            PillButton(
                "알람 끄기",
                onClick = { viewModel.silenceTimer(step) },
                modifier = Modifier.fillMaxWidth().padding(top = AppTheme.spacing.small),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = AppTheme.spacing.small),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        ) {
            PillButton(
                "+1분",
                onClick = { viewModel.addMinute(step) },
                modifier = Modifier.weight(1f),
                style = PillStyle.Outlined,
            )
            PillButton(
                text = when {
                    timer.isDone -> "처음부터"
                    timer.isRunning -> "일시정지"
                    timer.isUntouched -> "타이머 시작"
                    else -> "계속"
                },
                onClick = { if (timer.isDone) viewModel.resetTimer(step) else viewModel.toggleTimer(step) },
                modifier = Modifier.weight(1f),
                style = PillStyle.Outlined,
            )
        }
        Text(
            if (plan.servings > 2) {
                "1~2인분 기준 시간이에요. 양이 많으니 나눠 익히거나 더 익혀 주세요. 알람은 이 화면을 켜둔 동안만 울려요."
            } else {
                "알람은 이 화면을 켜둔 동안만 울려요."
            },
            style = AppTheme.typography.caption,
            color = AppTheme.colors.secondaryText,
        )
    }
}

/** 다른 단계에서 켜둔 타이머를 놓치지 않게 보여준다. */
@Composable
private fun OtherTimers(state: CookingUiState, onOpen: (Int) -> Unit) {
    state.timers
        .filter { (step, timer) -> step != state.stepIndex && (timer.isRunning || timer.isAlerting) }
        .forEach { (step, timer) ->
            AppCard(onClick = { onOpen(step) }) {
                Text(
                    "${step + 1}단계 타이머 " +
                        if (timer.isDone) "시간이 다 됐어요" else formatTimer(timer.remainingSeconds),
                    style = AppTheme.typography.button,
                    color = AppTheme.colors.heading,
                )
            }
        }
}

/** 사용자가 끌 때까지 소리와 진동을 되풀이한다. */
@Composable
private fun TimerAlarm(isAlerting: Boolean) {
    val haptics = LocalHapticFeedback.current
    val beep = rememberTimerBeep()
    LaunchedEffect(isAlerting) {
        while (isAlerting) {
            beep()
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(2_000)
        }
    }
}

/** 단계가 끝난 뒤의 화면들이 함께 쓰는 틀. */
@Composable
private fun ResultScaffold(
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Scaffold(
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = topBar,
        bottomBar = { BottomActionBar(content = bottomBar) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(AppTheme.spacing.normal),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = ContentMaxWidth),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
            ) { content() }
        }
    }
}

@Composable
private fun ReviewContent(plan: RecipePlan, state: CookingUiState, viewModel: CookingViewModel) {
    ResultScaffold(
        topBar = { ScreenTopBar("남은 양 확인", viewModel::previous) },
        bottomBar = {
            PillButton(
                "재료 목록에 반영하기",
                onClick = viewModel::finish,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.leftoversValid,
            )
        },
    ) {
        Text(
            "레시피대로 썼을 때 남는 양이에요. 실제와 다르면 고쳐 주세요. 다 썼으면 0이에요.",
            style = AppTheme.typography.body1,
            color = AppTheme.colors.secondaryText,
        )
        AppCard {
            plan.uses.forEach { use ->
                val value = state.leftovers[use.name].orEmpty()
                val valid = value.toIntOrNull() in 0..MAX_GRAMS
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = AppTheme.spacing.tiny),
                    horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(use.name, style = AppTheme.typography.button, color = AppTheme.colors.onSurface)
                        Text(
                            "원래 ${use.haveGrams}g",
                            style = AppTheme.typography.body2,
                            color = AppTheme.colors.secondaryText,
                        )
                    }
                    OutlinedTextField(
                        value = value,
                        onValueChange = { input ->
                            viewModel.setLeftover(use.name, input.filter { it in '0'..'9' }.take(5))
                        },
                        modifier = Modifier
                            .width(140.dp)
                            .semantics { contentDescription = "${use.name} 남은 무게" },
                        suffix = { Text("g") },
                        singleLine = true,
                        isError = !valid,
                        supportingText = if (valid) null else ({ Text("무게를 확인해 주세요") }),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun FinishedContent(
    plan: RecipePlan,
    state: CookingUiState,
    onUndo: () -> Unit,
    onGoToPantry: () -> Unit,
    onMoreRecipes: () -> Unit,
) {
    val left = plan.uses.map { it.name to (state.leftovers[it.name]?.toIntOrNull() ?: 0) }
    val emptied = left.count { it.second == 0 }
    ResultScaffold(
        bottomBar = {
            Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
                PillButton(
                    "재료 보기",
                    onClick = dropUnlessResumed(block = onGoToPantry),
                    modifier = Modifier.weight(1f),
                    style = PillStyle.Outlined,
                )
                PillButton(
                    "남은 재료로 또 찾기",
                    onClick = dropUnlessResumed(block = onMoreRecipes),
                    modifier = Modifier.weight(2f),
                )
            }
        },
    ) {
        FeatureBand {
            Text(
                if (emptied == 0) "맛있게 드세요" else "재료 ${emptied}가지를 싹 비웠어요",
                modifier = Modifier.semantics { heading() },
                style = AppTheme.typography.h1,
                color = Color.White,
            )
            Text(
                "${plan.recipe.name} ${plan.servings}인분 완성",
                style = AppTheme.typography.body1,
                color = Color.White.copy(alpha = 0.7f),
            )
        }
        SectionTitle("쓴 재료")
        AppCard {
            left.forEach { (name, grams) ->
                AmountRow(
                    name = name,
                    amount = if (grams == 0) "다 썼어요" else "${grams}g 남음",
                    amountColor = if (grams == 0) AppTheme.colors.success else AppTheme.colors.secondaryText,
                )
            }
            TextButton(onClick = onUndo) { Text("되돌리고 남은 양 고치기") }
        }
    }
}

@Composable
private fun MissingPlan(onGoToPantry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(AppTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "재료 정보가 없어서 이어서 요리할 수 없어요",
            style = AppTheme.typography.h3,
            color = AppTheme.colors.onBackground,
        )
        PillButton("재료 다시 넣기", onClick = dropUnlessResumed(block = onGoToPantry))
    }
}
