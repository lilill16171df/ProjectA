package com.xyanisdev.projecta.feature.cooking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.data.RecipeRepository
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

data class StepTimer(val totalSeconds: Int, val remainingMillis: Long, val endsAtMillis: Long? = null) {
    val isRunning: Boolean get() = endsAtMillis != null
    val isDone: Boolean get() = remainingMillis <= 0
    val remainingSeconds: Int get() = ((remainingMillis + 999) / 1000).toInt()
}

data class CookingUiState(
    /** 재료가 모자라거나 레시피가 없으면 null. */
    val plan: RecipePlan?,
    val stepIndex: Int = 0,
    /** 단계 번호별 타이머. 다음 단계로 넘어가도 계속 돈다. */
    val timers: Map<Int, StepTimer> = emptyMap(),
    val isFinished: Boolean = false,
)

class CookingViewModel(
    route: CookingRoute,
    recipes: RecipeRepository,
    private val pantry: PantryRepository,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {
    // 요리 중에는 시작할 때의 재료 양을 그대로 쓴다.
    private val plan = recipes.find(route.recipeId)
        ?.let { planRecipe(it, pantry.items.value, route.servings) }
        ?.takeIf { it.canCook }

    private val _uiState = MutableStateFlow(
        CookingUiState(
            plan = plan,
            timers = plan?.recipe?.steps.orEmpty()
                .mapIndexedNotNull { index, step ->
                    step.timerSeconds?.let { index to StepTimer(it, it * 1000L) }
                }
                .toMap(),
        )
    )
    val uiState: StateFlow<CookingUiState> = _uiState.asStateFlow()

    private var ticker: Job? = null

    fun next() = moveTo(_uiState.value.stepIndex + 1)

    fun previous() = moveTo(_uiState.value.stepIndex - 1)

    fun moveTo(index: Int) {
        val lastIndex = plan?.recipe?.steps?.lastIndex ?: return
        _uiState.update { it.copy(stepIndex = index.coerceIn(0, lastIndex)) }
    }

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

    fun resetTimer(step: Int) = updateTimer(step) { StepTimer(it.totalSeconds, it.totalSeconds * 1000L) }

    fun addMinute(step: Int) {
        updateTimer(step) { timer ->
            timer.copy(
                totalSeconds = timer.totalSeconds + 60,
                remainingMillis = timer.remainingMillis + 60_000,
                endsAtMillis = if (timer.isDone) nowMillis() + 60_000 else timer.endsAtMillis?.plus(60_000),
            )
        }
        startTicker()
    }

    /** 쓴 재료를 뺀다. 여러 번 눌러도 한 번만 뺀다. */
    fun finish() {
        if (plan == null || _uiState.value.isFinished) return
        ticker?.cancel()
        _uiState.update { it.copy(isFinished = true) }
        pantry.consume(plan.uses)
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
        return copy(remainingMillis = remaining, endsAtMillis = end.takeIf { remaining > 0 })
    }
}
