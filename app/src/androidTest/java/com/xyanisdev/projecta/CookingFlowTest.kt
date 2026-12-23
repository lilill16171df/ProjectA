package com.xyanisdev.projecta

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.domain.PantryItem
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class CookingFlowTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val pantry: PantryRepository get() = GlobalContext.get().get()

    @Before
    fun clearPantry() {
        rule.runOnUiThread { pantry.replaceAll(emptyList()) }
        rule.waitForIdle()
    }

    private fun addIngredient(name: String, grams: String) {
        rule.onNodeWithText("재료 추가").performClick()
        rule.onNode(hasSetTextAction() and hasText("재료 이름")).performTextInput(name)
        rule.onNode(hasSetTextAction() and hasText("무게")).performTextInput(grams)
        rule.onNodeWithText("추가하기").performScrollTo().performClick()
        rule.waitForIdle()
    }

    private fun recreate() {
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
    }

    @Test
    fun cookFromTypedIngredientToEmptyPantry() {
        addIngredient("오이", "300")
        assertEquals(listOf(PantryItem("오이", 300)), pantry.items.value)

        rule.runOnUiThread { rule.activity.currentFocus?.clearFocus() }
        rule.waitUntil(5_000) { rule.onAllNodesWithText("이 재료로 레시피 찾기").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("이 재료로 레시피 찾기").performClick()
        rule.onNodeWithText("남는 재료가 없어요.").assertIsDisplayed()
        rule.onAllNodesWithText("오이무침").onFirst().performScrollTo().performClick()
        rule.onNodeWithText("2인분 요리 시작").performClick()

        rule.onNodeWithText("타이머 시작").performScrollTo().performClick()
        rule.onNodeWithText("다음").performClick()
        recreate()
        rule.onNodeWithText("2 / 2").assertIsDisplayed()
        rule.onNodeWithText("1단계 타이머", substring = true).assertIsDisplayed()

        Thread.sleep(600) // 연타 방지 시간
        rule.onNodeWithText("요리 완성").performClick()
        assertEquals(300, pantry.items.value.single().grams)
        rule.onNodeWithText("재료 목록에 반영하기").performClick()
        rule.onNodeWithText("재료 1가지를 싹 비웠어요").assertIsDisplayed()
        assertEquals(emptyList<PantryItem>(), pantry.items.value)

        rule.onNodeWithText("되돌리고 남은 양 고치기").performClick()
        rule.waitForIdle()
        assertEquals(300, pantry.items.value.single().grams)
    }

    @Test
    fun editExpandsInsideRowAndSaves() {
        rule.runOnUiThread { pantry.add("감자", 200) }
        rule.onNodeWithText("수정").performClick()
        rule.onNode(hasSetTextAction() and hasText("무게")).performTextReplacement("150")
        recreate()
        rule.onNode(hasSetTextAction() and hasText("150")).assertIsDisplayed()
        rule.onNodeWithText("저장").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals(PantryItem("감자", 150), pantry.items.value.single())
        rule.onNodeWithText("저장").assertDoesNotExist()
    }

    @Test
    fun undoRemoveSurvivesRecreation() {
        addIngredient("감자", "200")
        rule.onNodeWithContentDescription("감자 삭제").performScrollTo().performClick()
        recreate()
        rule.onNodeWithText("되돌리기").performClick()
        rule.waitForIdle()
        assertEquals(PantryItem("감자", 200), pantry.items.value.single())
    }

    @Test
    fun bookmarkedRecipeShowsInBookmarkTab() {
        rule.runOnUiThread { pantry.add("오이", 300) }
        rule.onNodeWithText("가능한 레시피").performClick()
        rule.onAllNodesWithText("오이무침").onFirst().performScrollTo().performClick()
        rule.onNodeWithContentDescription("북마크").performClick()
        rule.onNodeWithContentDescription("북마크").assertIsOn()
        rule.onNodeWithContentDescription("뒤로").performClick()
        rule.onNodeWithText("북마크").performClick()
        rule.onNodeWithText("북마크한 레시피").assertIsDisplayed()
        rule.onNodeWithText("오이무침").assertIsDisplayed()

        // 저장소는 테스트끼리 공유하므로 북마크를 풀어 둔다.
        rule.onNodeWithText("오이무침").performClick()
        rule.onNodeWithContentDescription("북마크").performClick()
        rule.onNodeWithContentDescription("뒤로").performClick()
        rule.onNodeWithText("아직 북마크한 레시피가 없어요").assertIsDisplayed()

        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.onNodeWithText("오늘은 뭘 비울까요?").assertIsDisplayed()
    }
}
