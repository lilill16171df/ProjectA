package com.xyanisdev.projecta.feature

import com.xyanisdev.projecta.data.InMemoryPantryRepository
import com.xyanisdev.projecta.data.MockRecipeRepository
import com.xyanisdev.projecta.feature.cooking.CookingStage
import com.xyanisdev.projecta.feature.cooking.CookingViewModel
import com.xyanisdev.projecta.navigation.CookingRoute
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CookingViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val pantry = InMemoryPantryRepository().apply { add("오이", 200) }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    // 오이무침: 1단계에 5분 타이머가 있고 모두 2단계다.
    private fun TestScope.viewModel() =
        CookingViewModel(CookingRoute("cucumber-salad", 1), MockRecipeRepository(), pantry) { currentTime }

    @Test
    fun `단계는 처음과 끝을 넘지 않는다`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.previous()
        assertEquals(0, viewModel.uiState.value.stepIndex)
        repeat(5) { viewModel.next() }
        assertEquals(1, viewModel.uiState.value.stepIndex, "연타는 한 번만 넘긴다")
        advanceTimeBy(600)
        repeat(5) { viewModel.next() }
        assertEquals(CookingStage.Review, viewModel.uiState.value.stage)
        assertEquals(200, pantry.items.value.single().grams)
    }

    @Test
    fun `남은 양을 확인한 뒤에만 재료를 빼고 되돌릴 수 있다`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.finish()
        assertEquals(200, pantry.items.value.single().grams, "확인 전에는 빼지 않는다")
        viewModel.next()
        advanceTimeBy(600)
        viewModel.next()
        repeat(2) { viewModel.finish() }
        assertEquals(50, pantry.items.value.single().grams)
        viewModel.undoFinish()
        assertTrue(viewModel.uiState.value.timers.getValue(0).isUntouched, "되돌려도 타이머는 남는다")
        assertEquals(200, pantry.items.value.single().grams)
        viewModel.setLeftover("오이", "")
        viewModel.finish()
        assertEquals(200, pantry.items.value.single().grams, "빈 값은 반영하지 않는다")
        viewModel.setLeftover("오이", "0")
        viewModel.finish()
        assertTrue(pantry.items.value.isEmpty())
    }

    @Test
    fun `타이머는 다른 단계로 가도 돌고 일시정지하면 멈춘다`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.toggleTimer(0)
        viewModel.next()
        advanceTimeBy(60_000)
        runCurrent()
        assertEquals(240, viewModel.uiState.value.timers.getValue(0).remainingSeconds)
        viewModel.toggleTimer(0)
        advanceTimeBy(60_000)
        assertEquals(240, viewModel.uiState.value.timers.getValue(0).remainingSeconds)
        viewModel.toggleTimer(0)
        advanceTimeBy(241_000)
        assertTrue(viewModel.uiState.value.timers.getValue(0).isDone)
    }

    @Test
    fun `끝난 타이머에 1분을 더하면 다시 돈다`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.toggleTimer(0)
        advanceTimeBy(301_000)
        assertTrue(viewModel.uiState.value.isAlerting)
        viewModel.addMinute(0)
        assertFalse(viewModel.uiState.value.isAlerting)
        assertTrue(viewModel.uiState.value.timers.getValue(0).isRunning)
        advanceTimeBy(61_000)
        assertTrue(viewModel.uiState.value.timers.getValue(0).isDone)
        assertFalse(viewModel.uiState.value.timers.getValue(0).isRunning)
    }

    @Test
    fun `재료가 모자라면 요리를 시작하지 않는다`() = runTest(dispatcher) {
        pantry.setGrams("오이", 10)
        assertNull(viewModel().uiState.value.plan)
    }
}
