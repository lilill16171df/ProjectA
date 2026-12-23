package com.xyanisdev.projecta.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.dropUnlessResumed
import com.xyanisdev.projecta.domain.RecipePlan
import com.xyanisdev.projecta.ui.component.AppCard
import com.xyanisdev.projecta.ui.component.AppIcons
import com.xyanisdev.projecta.ui.component.BottomActionBar
import com.xyanisdev.projecta.ui.component.ContentMaxWidth
import com.xyanisdev.projecta.ui.component.FeatureBand
import com.xyanisdev.projecta.ui.component.PillButton
import com.xyanisdev.projecta.ui.component.ScreenTopBar
import com.xyanisdev.projecta.ui.component.SectionTitle
import com.xyanisdev.projecta.ui.component.gramsText
import com.xyanisdev.projecta.ui.component.seasoningText
import com.xyanisdev.projecta.ui.theme.AppTheme

@Composable
fun RecipeDetailScreen(
    viewModel: RecipeDetailViewModel,
    onBack: () -> Unit,
    onStartCooking: (servings: Int) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val plan = state?.plan

    Scaffold(
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { ScreenTopBar(plan?.recipe?.name.orEmpty(), dropUnlessResumed(block = onBack)) },
        bottomBar = {
            if (plan != null) {
                BottomActionBar {
                    PillButton(
                        text = if (plan.canCook) "${plan.servings}인분 요리 시작" else "재료가 부족해요",
                        onClick = dropUnlessResumed { onStartCooking(plan.servings) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = plan.canCook,
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (plan == null) {
                Text(
                    "레시피를 찾을 수 없어요",
                    modifier = Modifier.padding(AppTheme.spacing.large),
                    style = AppTheme.typography.body1,
                    color = AppTheme.colors.onBackground,
                )
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = ContentMaxWidth)
                        .padding(AppTheme.spacing.normal),
                    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.normal),
                ) {
                    Overview(plan)
                    if (plan.canCook) {
                        ServingsCard(plan.servings, state?.maxServings ?: 1, viewModel::changeServings)
                    }
                    Ingredients(plan)
                    Seasonings(plan)
                    Steps(plan)
                }
            }
        }
    }
}

@Composable
private fun Overview(plan: RecipePlan) {
    FeatureBand {
        Text(
            when {
                !plan.canCook -> "재료가 조금 모자라요"
                plan.usedUp.isEmpty() -> "재료 ${plan.totalUseGrams}g을 써요"
                else -> "재료 ${plan.usedUp.size}가지를 싹 비워요"
            },
            style = AppTheme.typography.h3,
            color = Color.White,
        )
        Text(
            "${plan.recipe.description} · 약 ${plan.recipe.minutes}분",
            style = AppTheme.typography.body2,
            color = Color.White.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun ServingsCard(servings: Int, max: Int, onChange: (Int) -> Unit) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("인분", style = AppTheme.typography.button, color = AppTheme.colors.onSurface)
                Text(
                    "가진 재료로 최대 ${max}인분",
                    style = AppTheme.typography.body2,
                    color = AppTheme.colors.secondaryText,
                )
            }
            OutlinedIconButton(onClick = { onChange(-1) }, enabled = servings > 1) {
                Icon(AppIcons.Minus, contentDescription = "인분 줄이기")
            }
            Text(
                "$servings",
                modifier = Modifier
                    .padding(horizontal = AppTheme.spacing.normal)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = AppTheme.typography.button,
                color = AppTheme.colors.onSurface,
            )
            OutlinedIconButton(onClick = { onChange(1) }, enabled = servings < max) {
                Icon(AppIcons.Plus, contentDescription = "인분 늘리기")
            }
        }
    }
}

@Composable
private fun Ingredients(plan: RecipePlan) {
    SectionTitle("재료")
    AppCard {
        plan.shortages.forEach { shortage ->
            AmountRow(
                name = shortage.name,
                note = if (shortage.haveGrams > 0) "${shortage.missingGrams}g 부족" else "없음",
                noteColor = AppTheme.colors.error,
                amount = gramsText(shortage.name, shortage.needGrams),
            )
        }
        plan.uses.forEach { use ->
            AmountRow(
                name = use.name,
                note = if (use.isUsedUp) "다 써요" else "${use.leftoverGrams}g 남아요",
                noteColor = if (use.isUsedUp) AppTheme.colors.success else AppTheme.colors.secondaryText,
                amount = gramsText(use.name, use.useGrams),
            )
        }
    }
}

@Composable
private fun Seasonings(plan: RecipePlan) {
    SectionTitle("기본 양념")
    AppCard {
        plan.recipe.seasonings.forEach { AmountRow(name = it.name, amount = seasoningText(it, plan.servings)) }
        Spacer(Modifier.height(AppTheme.spacing.small))
        Text(
            "양념은 집에 있다고 보고 추천했어요. 시작하기 전에 확인해 주세요.",
            style = AppTheme.typography.caption,
            color = AppTheme.colors.secondaryText,
        )
    }
}

@Composable
private fun AmountRow(name: String, amount: String, note: String? = null, noteColor: Color = Color.Unspecified) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppTheme.spacing.small)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, style = AppTheme.typography.body1, color = AppTheme.colors.onSurface)
            if (note != null) Text(note, style = AppTheme.typography.caption, color = noteColor)
        }
        Text(amount, style = AppTheme.typography.body2, color = AppTheme.colors.onSurface)
    }
}

@Composable
private fun Steps(plan: RecipePlan) {
    SectionTitle("순서")
    AppCard {
        plan.recipe.steps.forEachIndexed { index, step ->
            Row(Modifier.padding(vertical = AppTheme.spacing.small)) {
                Text(
                    "${index + 1}",
                    modifier = Modifier.widthIn(min = AppTheme.spacing.large),
                    style = AppTheme.typography.button,
                    color = AppTheme.colors.heading,
                )
                Column {
                    Text(step.title, style = AppTheme.typography.button, color = AppTheme.colors.onSurface)
                    Text(step.instruction, style = AppTheme.typography.body2, color = AppTheme.colors.secondaryText)
                }
            }
        }
    }
}
