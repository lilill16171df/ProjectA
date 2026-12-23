package com.xyanisdev.projecta.feature

import com.xyanisdev.projecta.data.InMemoryBookmarkRepository
import com.xyanisdev.projecta.data.InMemoryPantryRepository
import com.xyanisdev.projecta.data.MealSettings
import com.xyanisdev.projecta.data.MockRecipeRepository
import com.xyanisdev.projecta.feature.bookmarks.BookmarksViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class BookmarksViewModelTest {
    private val bookmarks = InMemoryBookmarkRepository()
    private val pantry = InMemoryPantryRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun plans() =
        BookmarksViewModel(bookmarks, pantry, MockRecipeRepository(), MealSettings()).uiState.value.plans

    @Test
    fun `최근에 북마크한 레시피가 앞에 오고 다시 누르면 빠진다`() {
        bookmarks.toggle("cucumber-salad")
        bookmarks.toggle("kimchi-fried-rice")
        assertEquals(listOf("kimchi-fried-rice", "cucumber-salad"), plans().map { it.recipe.id })
        bookmarks.toggle("kimchi-fried-rice")
        assertEquals(listOf("cucumber-salad"), plans().map { it.recipe.id })
    }

    @Test
    fun `재료가 없어도 북마크는 보이고 재료가 생기면 만들 수 있다`() {
        bookmarks.toggle("cucumber-salad")
        assertFalse(plans().single().canCook)
        pantry.add("오이", 300)
        assertTrue(plans().single().canCook)
        assertEquals(2, plans().single().servings)
    }
}
