package com.xyanisdev.projecta.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.data.RecipeRepository
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.domain.RecipeSuggestions
import com.xyanisdev.projecta.domain.suggestRecipes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RecipesUiState(val pantrySize: Int, val suggestions: RecipeSuggestions)

class RecipesViewModel(pantry: PantryRepository, private val recipes: RecipeRepository) : ViewModel() {
    val uiState: StateFlow<RecipesUiState> = pantry.items
        .map(::toUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), toUiState(pantry.items.value))

    private fun toUiState(items: List<PantryItem>) =
        RecipesUiState(items.size, suggestRecipes(recipes.recipes, items))
}
