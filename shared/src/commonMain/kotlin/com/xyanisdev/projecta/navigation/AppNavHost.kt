package com.xyanisdev.projecta.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.xyanisdev.projecta.feature.bookmarks.BookmarksScreen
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

    // 재료 탭을 항상 맨 아래에 두어 다른 탭에서 뒤로 가면 재료 탭으로 돌아온다.
    fun selectTab(tab: AppTab) {
        if (backStack.last() == tab.route) return
        backToPantry()
        if (tab != AppTab.Pantry) backStack.add(tab.route)
    }

    // 탭끼리는 화면이 겹치며 움직이지 않고 바로 바뀐다.
    val tabMetadata = NavDisplay.transitionSpec { EnterTransition.None togetherWith ExitTransition.None } +
        NavDisplay.popTransitionSpec { EnterTransition.None togetherWith ExitTransition.None }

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
                    onShowRecipes = { selectTab(AppTab.Recipes) },
                    tabBar = { AppTabBar(AppTab.Pantry, ::selectTab) },
                )
            }
            entry<RecipesRoute>(metadata = tabMetadata) {
                RecipesScreen(
                    viewModel = koinViewModel(),
                    onAddIngredients = ::backToPantry,
                    onOpenRecipe = { id, servings -> backStack.add(RecipeDetailRoute(id, servings)) },
                    tabBar = { AppTabBar(AppTab.Recipes, ::selectTab) },
                )
            }
            entry<BookmarksRoute>(metadata = tabMetadata) {
                BookmarksScreen(
                    viewModel = koinViewModel(),
                    onOpenRecipe = { id, servings -> backStack.add(RecipeDetailRoute(id, servings)) },
                    tabBar = { AppTabBar(AppTab.Bookmarks, ::selectTab) },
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
                    onMoreRecipes = { selectTab(AppTab.Recipes) },
                )
            }
        },
    )
}
