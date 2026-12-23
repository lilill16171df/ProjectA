package com.xyanisdev.projecta.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.xyanisdev.projecta.feature.cooking.CookingScreen
import com.xyanisdev.projecta.feature.detail.RecipeDetailScreen
import com.xyanisdev.projecta.feature.pantry.PantryScreen
import com.xyanisdev.projecta.feature.recipes.RecipesScreen
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(NavSavedStateConfiguration, PantryRoute)

    fun back() {
        // 마지막 화면까지 빼면 NavDisplay가 그릴 것이 없다.
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun backToPantry() {
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = ::back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<PantryRoute> {
                PantryScreen(
                    viewModel = koinViewModel(),
                    onShowRecipes = { backStack.add(RecipesRoute) },
                )
            }
            entry<RecipesRoute> {
                RecipesScreen(
                    viewModel = koinViewModel(),
                    onBack = ::back,
                    onOpenRecipe = { id, servings -> backStack.add(RecipeDetailRoute(id, servings)) },
                )
            }
            entry<RecipeDetailRoute> { route ->
                RecipeDetailScreen(
                    viewModel = koinViewModel { parametersOf(route) },
                    onBack = ::back,
                    onAddIngredients = ::backToPantry,
                    onStartCooking = { servings -> backStack.add(CookingRoute(route.recipeId, servings)) },
                )
            }
            entry<CookingRoute> { route ->
                CookingScreen(
                    viewModel = koinViewModel { parametersOf(route) },
                    onExit = ::back,
                    onGoToPantry = ::backToPantry,
                    onMoreRecipes = {
                        backToPantry()
                        backStack.add(RecipesRoute)
                    },
                )
            }
        },
    )
}
