package com.xyanisdev.projecta.feature.cooking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.xyanisdev.projecta.domain.RecipePlan
import com.xyanisdev.projecta.ui.component.AppCard
import com.xyanisdev.projecta.ui.component.BottomActionBar
import com.xyanisdev.projecta.ui.component.ContentMaxWidth
import com.xyanisdev.projecta.ui.component.FeatureBand
import com.xyanisdev.projecta.ui.component.PillButton
import com.xyanisdev.projecta.ui.component.PillStyle
import com.xyanisdev.projecta.ui.component.ScreenTopBar
import com.xyanisdev.projecta.ui.component.SectionTitle
import com.xyanisdev.projecta.ui.component.Tag
import com.xyanisdev.projecta.ui.component.formatTimer
import com.xyanisdev.projecta.ui.component.gramsText
import com.xyanisdev.projecta.ui.component.seasoningText
import com.xyanisdev.projecta.ui.theme.AppTheme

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
    val hasProgress = state.stepIndex > 0 || state.timers.values.any { it.isRunning }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = plan != null && (state.isFinished || hasProgress),
        onBackCompleted = { if (state.isFinished) onGoToPantry() else confirmExit = true },
    )

    when {
        plan == null -> MissingPlan(onGoToPantry)
        state.isFinished -> FinishedContent(plan, onGoToPantry, onMoreRecipes)
        else -> StepContent(
            plan = plan,
            state = state,
            viewModel = viewModel,
            onClose = { if (hasProgress) confirmExit = true else onExit() },
        )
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
    val steps = plan.recipe.steps
    val index = state.stepIndex
    val isLast = index == steps.lastIndex

    Scaffold(
        // 손에 양념이 묻은 채로 화면을 깨우지 않게 한다.
        modifier = Modifier.keepScreenOn(),
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { ScreenTopBar(plan.recipe.name, onClose, close = true) },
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
                        if (isLast) "요리 완성" else "다음",
                        onClick = if (isLast) viewModel::finish else viewModel::next,
                        modifier = Modifier.weight(2f),
                    )
                }
            }
        },
    ) { innerPadding ->
        // 단계를 옮기면 스크롤이 맨 위에서 시작해야 한다.
        key(index) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = ContentMaxWidth)
                        .fillMaxWidth()
                        .padding(AppTheme.spacing.normal),
                    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
                ) {
                    LinearProgressIndicator(
                        progress = { (index + 1f) / steps.size },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OtherTimers(state, onOpen = viewModel::moveTo)
                    StepBody(plan, index)
                    state.timers[index]?.let { timer ->
                        TimerCard(
                            timer = timer,
                            onToggle = { viewModel.toggleTimer(index) },
                            onAddMinute = { viewModel.addMinute(index) },
                            onReset = { viewModel.resetTimer(index) },
                        )
                    }
                }
            }
        }
        TimerHaptics(state.timers.values.count { it.isDone })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepBody(plan: RecipePlan, index: Int) {
    val step = plan.recipe.steps[index]
    Column(
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
    ) {
        Text(
            "${index + 1} / ${plan.recipe.steps.size}",
            style = AppTheme.typography.body2,
            color = AppTheme.colors.secondaryText,
        )
        Text(
            step.title,
            modifier = Modifier.semantics { heading() },
            style = AppTheme.typography.h1,
            color = AppTheme.colors.heading,
        )
        // 조리대에 두고 멀리서 읽으므로 본문보다 크게 쓴다.
        Text(
            step.instruction,
            style = AppTheme.typography.h2,
            color = AppTheme.colors.onBackground,
        )
    }
    val amounts = step.uses.mapNotNull { name -> amountOf(plan, name)?.let { "$name $it" } }
    if (amounts.isNotEmpty()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        ) {
            amounts.forEach { Tag(it, emphasized = true) }
        }
    }
}

/** 없는 선택 재료는 null이라 단계에 나오지 않는다. */
private fun amountOf(plan: RecipePlan, name: String): String? =
    plan.uses.find { it.name == name }?.let { gramsText(name, it.useGrams) }
        ?: plan.recipe.seasonings.find { it.name == name }?.let { seasoningText(it, plan.servings) }

@Composable
private fun TimerCard(timer: StepTimer, onToggle: () -> Unit, onAddMinute: () -> Unit, onReset: () -> Unit) {
    AppCard {
        Text(
            if (timer.isDone) "시간이 다 됐어요" else formatTimer(timer.remainingSeconds),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .semantics { if (timer.isDone) liveRegion = LiveRegionMode.Assertive },
            style = AppTheme.typography.h1.copy(fontSize = 45.sp, lineHeight = 54.sp),
            color = AppTheme.colors.heading,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = AppTheme.spacing.small),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        ) {
            PillButton("+1분", onClick = onAddMinute, modifier = Modifier.weight(1f), style = PillStyle.Outlined)
            if (timer.isDone) {
                PillButton("다시", onClick = onReset, modifier = Modifier.weight(1f), style = PillStyle.Outlined)
            } else {
                PillButton(
                    text = when {
                        timer.isRunning -> "일시정지"
                        timer.remainingMillis < timer.totalSeconds * 1000L -> "계속"
                        else -> "타이머 시작"
                    },
                    onClick = onToggle,
                    modifier = Modifier.weight(1f),
                    style = PillStyle.Outlined,
                )
            }
        }
    }
}

/** 다른 단계에서 켜둔 타이머를 놓치지 않게 보여준다. */
@Composable
private fun OtherTimers(state: CookingUiState, onOpen: (Int) -> Unit) {
    state.timers
        .filter { (step, timer) -> step != state.stepIndex && (timer.isRunning || timer.isDone) }
        .forEach { (step, timer) ->
            AppCard(onClick = { onOpen(step) }) {
                Text(
                    "${step + 1}단계 " + if (timer.isDone) "시간이 다 됐어요" else formatTimer(timer.remainingSeconds),
                    style = AppTheme.typography.button,
                    color = AppTheme.colors.heading,
                )
            }
        }
}

@Composable
private fun TimerHaptics(doneCount: Int) {
    val haptics = LocalHapticFeedback.current
    var notified by rememberSaveable { mutableStateOf(0) }
    LaunchedEffect(doneCount) {
        if (doneCount > notified) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        notified = doneCount
    }
}

@Composable
private fun FinishedContent(plan: RecipePlan, onGoToPantry: () -> Unit, onMoreRecipes: () -> Unit) {
    Scaffold(
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            BottomActionBar {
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
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(AppTheme.spacing.normal),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
        ) {
            FeatureBand {
                Text(
                    if (plan.usedUp.isEmpty()) "맛있게 드세요" else "재료 ${plan.usedUp.size}가지를 싹 비웠어요",
                    modifier = Modifier.semantics { heading() },
                    style = AppTheme.typography.h1,
                    color = Color.White,
                )
                Text(
                    "${plan.recipe.name} ${plan.servings}인분에 재료 ${plan.totalUseGrams}g을 썼어요.",
                    style = AppTheme.typography.body1,
                    color = Color.White.copy(alpha = 0.7f),
                )
            }
            SectionTitle("쓴 재료")
            AppCard {
                plan.uses.forEach { use ->
                    Row(Modifier.fillMaxWidth().padding(vertical = AppTheme.spacing.small)) {
                        Text(
                            use.name,
                            modifier = Modifier.weight(1f),
                            style = AppTheme.typography.body1,
                            color = AppTheme.colors.onSurface,
                        )
                        Text(
                            if (use.isUsedUp) "다 썼어요" else "${use.leftoverGrams}g 남음",
                            style = AppTheme.typography.body1,
                            color = if (use.isUsedUp) AppTheme.colors.success else AppTheme.colors.secondaryText,
                        )
                    }
                }
                Text(
                    "가진 재료에서 자동으로 뺐어요. 실제와 다르면 재료 화면에서 고쳐 주세요.",
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.secondaryText,
                )
            }
        }
    }
}

@Composable
private fun MissingPlan(onGoToPantry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(PaddingValues(AppTheme.spacing.large)),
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
