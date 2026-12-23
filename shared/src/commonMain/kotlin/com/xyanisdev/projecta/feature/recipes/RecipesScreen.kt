package com.xyanisdev.projecta.feature.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.xyanisdev.projecta.domain.MAX_SERVINGS
import com.xyanisdev.projecta.domain.MealCourse
import com.xyanisdev.projecta.domain.RecipePlan
import com.xyanisdev.projecta.domain.usedPercent
import com.xyanisdev.projecta.ui.component.AppCard
import com.xyanisdev.projecta.ui.component.CountStepper
import com.xyanisdev.projecta.ui.component.FeatureBand
import com.xyanisdev.projecta.ui.component.PillButton
import com.xyanisdev.projecta.ui.component.ScreenTopBar
import com.xyanisdev.projecta.ui.component.SectionTitle
import com.xyanisdev.projecta.ui.component.Tag
import com.xyanisdev.projecta.ui.component.minutesText
import com.xyanisdev.projecta.ui.theme.AppTheme

@Composable
fun RecipesScreen(
    viewModel: RecipesViewModel,
    onBack: () -> Unit,
    onOpenRecipe: (recipeId: String, servings: Int) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val suggestions = state.suggestions
    val direction = LocalLayoutDirection.current
    val gap = AppTheme.spacing.normal

    Scaffold(
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { ScreenTopBar("추천 레시피", dropUnlessResumed(block = onBack)) },
    ) { innerPadding ->
        if (suggestions.cookable.isEmpty() && suggestions.almost.isEmpty()) {
            NoRecipes(onBack, Modifier.padding(innerPadding))
            return@Scaffold
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(300.dp),
            modifier = Modifier.fillMaxSize().consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(direction) + gap,
                end = innerPadding.calculateEndPadding(direction) + gap,
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + gap,
            ),
            verticalArrangement = Arrangement.spacedBy(gap),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            item(key = "summary", contentType = "summary", span = { GridItemSpan(maxLineSpan) }) {
                Summary(suggestions.course)
            }
            item(key = "people", contentType = "people", span = { GridItemSpan(maxLineSpan) }) {
                CountStepper(
                    title = "먹을 사람",
                    description = "인원만큼만 만들어서 음식도 남기지 않아요",
                    count = state.people,
                    max = MAX_SERVINGS,
                    onChange = viewModel::changePeople,
                )
            }
            if (suggestions.cookable.isNotEmpty()) {
                recipeSection("바로 만들 수 있어요", suggestions.cookable, state, onOpenRecipe)
            }
            if (suggestions.almost.isNotEmpty()) {
                recipeSection("조금만 더 있으면 돼요", suggestions.almost, state, onOpenRecipe)
            }
        }
    }
}

private fun LazyGridScope.recipeSection(
    title: String,
    plans: List<RecipePlan>,
    state: RecipesUiState,
    onOpenRecipe: (String, Int) -> Unit,
) {
    item(key = title, contentType = "title", span = { GridItemSpan(maxLineSpan) }) { SectionTitle(title) }
    items(plans, key = { it.recipe.id }, contentType = { "recipe" }) { plan ->
        RecipeCard(plan, state, onClick = dropUnlessResumed { onOpenRecipe(plan.recipe.id, plan.servings) })
    }
}

@Composable
private fun Summary(course: MealCourse?) {
    FeatureBand {
        Text(
            when {
                course == null -> "아직 바로 만들 수 있는 건 없어요"
                course.plans.size == 1 -> "한 가지만 하면 재료의 ${course.usedPercent}%를 써요"
                else -> "${course.plans.size}가지를 이어서 하면 재료의 ${course.usedPercent}%를 써요"
            },
            style = AppTheme.typography.h3,
            color = Color.White,
        )
        if (course == null) {
            Text(
                "아래 레시피는 재료 한두 가지만 더 있으면 돼요.",
                style = AppTheme.typography.body2,
                color = Color.White.copy(alpha = 0.7f),
            )
        } else {
            Text(
                course.plans.joinToString(" → ") { "${it.recipe.name} ${it.servings}인분" },
                style = AppTheme.typography.body1,
                color = Color.White,
            )
            Text(
                if (course.leftovers.isEmpty()) {
                    "남는 재료가 없어요."
                } else {
                    "그래도 남는 재료: " + course.leftovers.joinToString(", ") { "${it.name} ${it.grams}g" }
                },
                style = AppTheme.typography.body2,
                color = Color.White.copy(alpha = 0.7f),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeCard(plan: RecipePlan, state: RecipesUiState, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Text(plan.recipe.name, style = AppTheme.typography.h3, color = AppTheme.colors.onSurface)
        Text(
            when {
                !plan.canCook -> minutesText(plan)
                plan.servings < state.people -> "${minutesText(plan)} · 재료가 ${plan.servings}인분만큼 있어요"
                else -> "${minutesText(plan)} · ${plan.servings}인분"
            },
            style = AppTheme.typography.body2,
            color = AppTheme.colors.secondaryText,
        )
        Spacer(Modifier.height(AppTheme.spacing.tiny))
        Text(plan.recipe.description, style = AppTheme.typography.body2, color = AppTheme.colors.onSurface)
        Spacer(Modifier.height(AppTheme.spacing.small))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        ) {
            if (plan.canCook) {
                Tag("가진 재료의 ${usedPercent(plan, state.pantry)}% 사용")
                plan.usedUp.forEach { Tag("${it.name} 다 써요", emphasized = true) }
            } else {
                plan.shortages.forEach { Tag("${it.name} ${it.missingGrams}g 더 필요") }
            }
        }
    }
}

@Composable
private fun NoRecipes(onBack: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(AppTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "이 재료로 만들 레시피를 찾지 못했어요",
            style = AppTheme.typography.h3,
            color = AppTheme.colors.onBackground,
        )
        Text(
            "감자, 양파, 달걀 같은 기본 재료를 더 넣어보세요.",
            style = AppTheme.typography.body1,
            color = AppTheme.colors.secondaryText,
        )
        PillButton("재료 더 넣기", onClick = dropUnlessResumed(block = onBack), modifier = Modifier.fillMaxWidth())
    }
}
