package com.xyanisdev.projecta.feature.cooking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.data.RecipeRepository
import com.xyanisdev.projecta.domain.MAX_GRAMS
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.domain.RecipePlan
import com.xyanisdev.projecta.domain.planRecipe
import com.xyanisdev.projecta.navigation.CookingRoute
import kotlin.time.Clock
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// 연타로 읽지 않은 단계를 건너뛰지 않게 한다.
private const val TAP_GUARD_MILLIS = 500L

data class StepTimer(
    val initialMillis: Long,
    val remainingMillis: Long = initialMillis,
    val endsAtMillis: Long? = null,
    /** 끝났는데 아직 사용자가 알람을 끄지 않았다. */
    val isAlerting: Boolean = false,
) {
    val isRunning: Boolean get() = endsAtMillis != null
    val isDone: Boolean get() = remainingMillis <= 0
    val isUntouched: Boolean get() = !isRunning && remainingMillis == initialMillis
    val remainingSeconds: Int get() = ((remainingMillis + 999) / 1000).toInt()
}

enum class CookingStage { Steps, Review, Finished }

data class CookingUiState(
    /** 재료가 모자라거나 레시피가 없으면 null. */
    val plan: RecipePlan?,
    val stage: CookingStage = CookingStage.Steps,
    val stepIndex: Int = 0,
    /** 단계 번호별 타이머. 다음 단계로 넘어가도 계속 돈다. */
    val timers: Map<Int, StepTimer> = emptyMap(),
    /** 요리하고 남은 무게. 입력 중인 글자 그대로 둔다. */
    val leftovers: Map<String, String> = emptyMap(),
) {
    val hasProgress: Boolean get() = stage != CookingStage.Steps || stepIndex > 0 || timers.values.any { !it.isUntouched }
    val isAlerting: Boolean get() = timers.values.any { it.isAlerting }
    val leftoversValid: Boolean get() = leftovers.values.all { it.toIntOrNull() in 0..MAX_GRAMS }
}

class CookingViewModel(
    route: CookingRoute,
    recipes: RecipeRepository,
    private val pantry: PantryRepository,
    // 화면이 꺼진 동안에도 흐르는 시간이 필요해서 단조 시계 대신 벽시계를 쓴다.
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {
    // 요리 중에는 시작할 때의 재료 양을 그대로 쓴다.
    private val plan = recipes.find(route.recipeId)
        ?.let { planRecipe(it, pantry.items.value, route.servings) }
        ?.takeIf { it.canCook }

    private val _uiState = MutableStateFlow(
        CookingUiState(
            plan = plan,
            timers = plan?.steps.orEmpty()
                .mapIndexedNotNull { index, step -> step.timerSeconds?.let { index to StepTimer(it * 1000L) } }
                .toMap(),
            leftovers = plan?.uses.orEmpty().associate { it.name to it.leftoverGrams.toString() },
        )
    )
    val uiState: StateFlow<CookingUiState> = _uiState.asStateFlow()

    private var ticker: Job? = null
    private var lastMoveMillis: Long? = null
    private var pantryBeforeFinish: List<PantryItem>? = null

    /** 마지막 단계에서는 남은 양을 확인하는 화면으로 간다. */
    fun next() {
        val lastIndex = plan?.steps?.lastIndex ?: return
        val now = nowMillis()
        if (lastMoveMillis?.let { now - it in 0 until TAP_GUARD_MILLIS } == true) return
        lastMoveMillis = now
        _uiState.update {
            when {
                it.stage != CookingStage.Steps -> it
                it.stepIndex == lastIndex -> it.copy(stage = CookingStage.Review)
                else -> it.copy(stepIndex = it.stepIndex + 1)
            }
        }
    }

    fun previous() = _uiState.update {
        if (it.stage == CookingStage.Review) {
            it.copy(stage = CookingStage.Steps)
        } else {
            it.copy(stepIndex = (it.stepIndex - 1).coerceAtLeast(0))
        }
    }

    fun openStep(index: Int) = _uiState.update { it.copy(stage = CookingStage.Steps, stepIndex = index) }

    fun toggleTimer(step: Int) {
        updateTimer(step) { timer ->
            when {
                timer.isDone -> timer
                timer.isRunning -> timer.at(nowMillis()).copy(endsAtMillis = null)
                else -> timer.copy(endsAtMillis = nowMillis() + timer.remainingMillis)
            }
        }
        startTicker()
    }

    fun resetTimer(step: Int) = updateTimer(step) { StepTimer(it.initialMillis) }

    fun silenceTimer(step: Int) = updateTimer(step) { it.copy(isAlerting = false) }

    fun addMinute(step: Int) {
        updateTimer(step) { timer ->
            timer.copy(
                remainingMillis = timer.remainingMillis + 60_000,
                endsAtMillis = if (timer.isDone) nowMillis() + 60_000 else timer.endsAtMillis?.plus(60_000),
                isAlerting = false,
            )
        }
        startTicker()
    }

    fun setLeftover(name: String, grams: String) =
        _uiState.update { it.copy(leftovers = it.leftovers + (name to grams)) }

    /** 남은 양을 재료 목록에 반영한다. */
    fun finish() {
        val state = _uiState.value
        if (state.stage != CookingStage.Review || !state.leftoversValid) return
        ticker?.cancel()
        pantryBeforeFinish = pantry.items.value
        pantry.applyLeftovers(state.leftovers.mapValues { it.value.toInt() })
        _uiState.update { current ->
            current.copy(
                stage = CookingStage.Finished,
                timers = current.timers.mapValues { StepTimer(it.value.initialMillis) },
            )
        }
    }

    fun undoFinish() {
        pantry.replaceAll(pantryBeforeFinish ?: return)
        pantryBeforeFinish = null
        _uiState.update { it.copy(stage = CookingStage.Review) }
    }

    private fun updateTimer(step: Int, transform: (StepTimer) -> StepTimer) = _uiState.update { state ->
        val timer = state.timers[step] ?: return@update state
        state.copy(timers = state.timers + (step to transform(timer)))
    }

    private fun startTicker() {
        if (ticker?.isActive == true) return
        ticker = viewModelScope.launch {
            while (isActive && _uiState.value.timers.values.any { it.isRunning }) {
                delay(200)
                val now = nowMillis()
                _uiState.update { state -> state.copy(timers = state.timers.mapValues { it.value.at(now) }) }
            }
        }
    }

    // 앱이 잠시 멈췄다 돌아와도 맞도록 틱을 세지 않고 끝나는 시각으로 계산한다.
    private fun StepTimer.at(now: Long): StepTimer {
        val end = endsAtMillis ?: return this
        val remaining = (end - now).coerceAtLeast(0)
        return if (remaining > 0) {
            copy(remainingMillis = remaining)
        } else {
            copy(remainingMillis = 0, endsAtMillis = null, isAlerting = true)
        }
    }
}
