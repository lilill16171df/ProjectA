package com.xyanisdev.projecta.ui.component

import com.xyanisdev.projecta.data.IngredientCatalog
import com.xyanisdev.projecta.domain.Seasoning
import kotlin.math.roundToInt

/** 1.5를 1½로 표시한다. 계량스푼으로 잴 수 있는 0.5 단위까지만 쓴다. */
fun formatHalf(value: Double): String {
    val halves = (value * 2).roundToInt()
    val whole = halves / 2
    return when {
        halves % 2 == 0 -> "$whole"
        whole == 0 -> "½"
        else -> "$whole½"
    }
}

/** "약 2개"처럼 저울 없이 가늠할 수 있는 양. 반 개보다 한참 적으면 null. */
fun pieceHint(name: String, grams: Int): String? {
    val piece = IngredientCatalog.find(name)?.piece ?: return null
    val count = grams.toDouble() / piece.grams
    return if (count < 0.4) null else "약 ${formatHalf(count)}${piece.unit}"
}

fun gramsText(name: String, grams: Int): String =
    listOfNotNull("${grams}g", pieceHint(name, grams)).joinToString(" · ")

fun seasoningText(seasoning: Seasoning, servings: Int): String =
    formatHalf(seasoning.amountPerServing * servings) + seasoning.unit

fun formatTimer(totalSeconds: Int): String =
    "${(totalSeconds / 60).toString().padStart(2, '0')}:${(totalSeconds % 60).toString().padStart(2, '0')}"
