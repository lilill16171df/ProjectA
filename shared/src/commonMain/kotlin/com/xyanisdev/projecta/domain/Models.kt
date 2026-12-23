package com.xyanisdev.projecta.domain

/** 앱이 아는 식재료. [name]이 식별자라서 겹치면 안 된다. */
data class Ingredient(
    val name: String,
    val aliases: List<String> = emptyList(),
    /** 같은 재료로 치지만 크기가 달라 [piece]를 쓸 수 없는 이름. 예: 방울토마토. */
    val variants: List<String> = emptyList(),
    /** 저울 없이도 입력할 수 있게 하는 어림값. */
    val piece: Piece? = null,
)

data class Piece(val unit: String, val grams: Int)

/** 재료 하나에 입력할 수 있는 최대 무게. */
const val MAX_GRAMS = 20_000

data class PantryItem(val name: String, val grams: Int)

data class Recipe(
    val id: String,
    val name: String,
    val description: String,
    val minutes: Int,
    val ingredients: List<RecipeIngredient>,
    val seasonings: List<Seasoning>,
    val steps: List<CookingStep>,
)

/**
 * @property optional 없어도 만들 수 있지만, 있으면 넣어서 소진하는 재료.
 * @property flexible 양이 조금 달라도 결과가 망가지지 않는 재료. 가루류처럼 비율이 중요하면 false.
 */
data class RecipeIngredient(
    val name: String,
    val gramsPerServing: Int,
    val optional: Boolean = false,
    val flexible: Boolean = true,
)

/** 집에 있다고 가정하는 기본 양념. 재고를 확인하지 않는다. */
data class Seasoning(val name: String, val amountPerServing: Double, val unit: String)

/**
 * @property uses 이 단계에서 처음 쓰는 재료와 양념 이름. 단계 화면에 양을 함께 보여준다.
 * @property onlyWith 이 중 하나도 넣지 않으면 단계를 건너뛴다. 비어 있으면 항상 한다.
 */
data class CookingStep(
    val title: String,
    val instruction: String,
    val uses: List<String> = emptyList(),
    val timerSeconds: Int? = null,
    val onlyWith: List<String> = emptyList(),
)
