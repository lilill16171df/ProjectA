package com.xyanisdev.projecta.feature.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.xyanisdev.projecta.ui.component.RecipeCard
import com.xyanisdev.projecta.ui.component.ScreenTopBar
import com.xyanisdev.projecta.ui.theme.AppTheme

@Composable
fun BookmarksScreen(
    viewModel: BookmarksViewModel,
    onOpenRecipe: (recipeId: String, servings: Int) -> Unit,
    tabBar: @Composable () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { ScreenTopBar("북마크한 레시피", onBack = null) },
        bottomBar = tabBar,
    ) { innerPadding ->
        val contentModifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)
        if (state.plans.isEmpty()) {
            NoBookmarks(contentModifier)
            return@Scaffold
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(300.dp),
            modifier = contentModifier,
            contentPadding = PaddingValues(AppTheme.spacing.normal),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
        ) {
            items(state.plans, key = { it.recipe.id }) { plan ->
                RecipeCard(
                    plan = plan,
                    pantry = state.pantry,
                    people = state.people,
                    onClick = dropUnlessResumed { onOpenRecipe(plan.recipe.id, plan.servings) },
                )
            }
        }
    }
}

@Composable
private fun NoBookmarks(modifier: Modifier) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(AppTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "아직 북마크한 레시피가 없어요",
            style = AppTheme.typography.h3,
            color = AppTheme.colors.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            "마음에 드는 레시피를 북마크해 보세요.",
            style = AppTheme.typography.body1,
            color = AppTheme.colors.secondaryText,
            textAlign = TextAlign.Center,
        )
    }
}
