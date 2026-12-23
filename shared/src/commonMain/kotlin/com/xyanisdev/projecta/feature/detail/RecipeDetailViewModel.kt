package com.xyanisdev.projecta.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.data.RecipeRepository
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.domain.RecipePlan
import com.xyanisdev.projecta.domain.betterServings
import com.xyanisdev.projecta.domain.maxServings
import com.xyanisdev.projecta.domain.planRecipe
import com.xyanisdev.projecta.navigation.RecipeDetailRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class RecipeDetailUiState(
    val plan: RecipePlan,
    val maxServings: Int,
    /** 재료를 더 여러 가지 비우는 다른 인분. */
    val better: RecipePlan?,
)

class RecipeDetailViewModel(
    route: RecipeDetailRoute,
    recipes: RecipeRepository,
    pantry: PantryRepository,
) : ViewModel() {
    private val recipe = recipes.find(route.recipeId)
    private val servings = MutableStateFlow(route.servings)

    /** 레시피를 찾을 수 없으면 null. */
    val uiState: StateFlow<RecipeDetailUiState?> = combine(pantry.items, servings, ::toUiState)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            toUiState(pantry.items.value, servings.value),
        )

    fun changeServings(delta: Int) {
        val max = uiState.value?.maxServings ?: return
        servings.update { (it + delta).coerceIn(1, max.coerceAtLeast(1)) }
    }

    private fun toUiState(items: List<PantryItem>, servings: Int): RecipeDetailUiState? {
        recipe ?: return null
        val max = maxServings(recipe, items)
        val plan = planRecipe(recipe, items, servings.coerceIn(1, max.coerceAtLeast(1)))
        return RecipeDetailUiState(plan, max, betterServings(plan, items))
    }
}
