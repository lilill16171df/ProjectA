package com.xyanisdev.projecta.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xyanisdev.projecta.data.MealSettings
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.data.RecipeRepository
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.domain.RecipeSuggestions
import com.xyanisdev.projecta.domain.suggestRecipes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class RecipesUiState(val pantry: List<PantryItem>, val people: Int, val suggestions: RecipeSuggestions)

class RecipesViewModel(
    pantry: PantryRepository,
    private val recipes: RecipeRepository,
    private val settings: MealSettings,
) : ViewModel() {
    val uiState: StateFlow<RecipesUiState> = combine(pantry.items, settings.people, ::toUiState)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            toUiState(pantry.items.value, settings.people.value),
        )

    fun changePeople(delta: Int) = settings.changePeople(delta)

    private fun toUiState(items: List<PantryItem>, people: Int) =
        RecipesUiState(items, people, suggestRecipes(recipes.recipes, items, people))
}
