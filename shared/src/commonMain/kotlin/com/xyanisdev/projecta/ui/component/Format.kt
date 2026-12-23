package com.xyanisdev.projecta.ui.component

import com.xyanisdev.projecta.data.IngredientCatalog
import com.xyanisdev.projecta.domain.RecipePlan
import com.xyanisdev.projecta.domain.Seasoning
import kotlin.math.roundToInt

/** 1.25를 1¼로 표시한다. 계량스푼으로 잴 수 있는 ¼ 단위까지만 쓴다. */
fun formatQuarter(value: Double): String {
    val quarters = (value * 4).roundToInt()
    val whole = if (quarters >= 4 || quarters == 0) "${quarters / 4}" else ""
    return whole + listOf("", "¼", "½", "¾")[quarters % 4]
}

/** "약 2개"처럼 저울 없이 가늠할 수 있는 양. 반 개보다 한참 적으면 null. */
fun pieceHint(name: String, grams: Int): String? {
    val piece = IngredientCatalog.find(name)?.piece ?: return null
    val halves = (grams * 2.0 / piece.grams).roundToInt()
    return if (halves == 0) null else "약 ${formatQuarter(halves / 2.0)}${piece.unit}"
}

fun gramsText(name: String, grams: Int): String =
    listOfNotNull("${grams}g", pieceHint(name, grams)).joinToString(" · ")

fun seasoningText(seasoning: Seasoning, servings: Int): String {
    val amount = seasoning.amountPerServing * servings
    return when {
        seasoning.unit == "작은술" && amount >= 3 -> formatQuarter(amount / 3) + "큰술"
        seasoning.unit == "ml" -> "${amount.roundToInt()}ml · 약 ${formatQuarter(amount / 200)}컵"
        else -> formatQuarter(amount) + seasoning.unit
    }
}

/** 조리 시간은 1~2인분 기준이라 양이 많으면 더 걸린다. */
fun minutesText(plan: RecipePlan): String =
    if (plan.servings > 2) "${plan.recipe.minutes}분 이상" else "약 ${plan.recipe.minutes}분"

fun formatTimer(totalSeconds: Int): String =
    "${(totalSeconds / 60).toString().padStart(2, '0')}:${(totalSeconds % 60).toString().padStart(2, '0')}"
