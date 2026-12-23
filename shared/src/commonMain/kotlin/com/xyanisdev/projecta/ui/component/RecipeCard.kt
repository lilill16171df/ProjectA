package com.xyanisdev.projecta.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.domain.RecipePlan
import com.xyanisdev.projecta.domain.usedPercent
import com.xyanisdev.projecta.ui.theme.AppTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeCard(plan: RecipePlan, pantry: List<PantryItem>, people: Int, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Text(plan.recipe.name, style = AppTheme.typography.h3, color = AppTheme.colors.onSurface)
        Text(
            when {
                !plan.canCook -> minutesText(plan)
                plan.servings < people -> "${minutesText(plan)} · 재료가 ${plan.servings}인분만큼 있어요"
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
                Tag("가진 재료의 ${usedPercent(plan, pantry)}% 사용")
                plan.usedUp.forEach { Tag("${it.name} 다 써요", emphasized = true) }
            } else {
                plan.shortages.forEach { Tag("${it.name} ${it.missingGrams}g 더 필요") }
            }
        }
    }
}
