package com.xyanisdev.projecta.feature.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xyanisdev.projecta.data.BookmarkRepository
import com.xyanisdev.projecta.data.MealSettings
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.data.RecipeRepository
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.domain.RecipePlan
import com.xyanisdev.projecta.domain.planForPeople
import com.xyanisdev.projecta.domain.planRecipe
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class BookmarksUiState(val pantry: List<PantryItem>, val people: Int, val plans: List<RecipePlan>)

class BookmarksViewModel(
    bookmarks: BookmarkRepository,
    pantry: PantryRepository,
    private val recipes: RecipeRepository,
    settings: MealSettings,
) : ViewModel() {
    val uiState: StateFlow<BookmarksUiState> =
        combine(bookmarks.recipeIds, pantry.items, settings.people, ::toUiState)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                toUiState(bookmarks.recipeIds.value, pantry.items.value, settings.people.value),
            )

    // 지금 만들 수 없는 레시피도 부족한 재료와 함께 보여준다.
    private fun toUiState(ids: List<String>, items: List<PantryItem>, people: Int) = BookmarksUiState(
        pantry = items,
        people = people,
        plans = ids.mapNotNull(recipes::find).map { recipe ->
            planForPeople(recipe, items, people) ?: planRecipe(recipe, items, servings = 1)
        },
    )
}
