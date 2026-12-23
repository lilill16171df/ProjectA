package com.xyanisdev.projecta.domain

import kotlin.math.ceil

const val MAX_SERVINGS = 6

// 재료를 비우겠다고 음식을 남기면 의미가 없어서, 자동 추천은 여기까지만 한다.
private const val MAX_RECOMMENDED_SERVINGS = 4
private const val MIN_RATIO = 0.9
private const val MAX_RATIO = 1.2

// 곁들이는 재료는 두 배까지 넣어도 맛이 크게 달라지지 않는다.
private const val MAX_OPTIONAL_RATIO = 2.0
private const val MAX_SHORTAGES = 2

data class IngredientUse(val name: String, val useGrams: Int, val haveGrams: Int) {
    val leftoverGrams: Int get() = haveGrams - useGrams
    val isUsedUp: Boolean get() = leftoverGrams == 0
}

data class Shortage(val name: String, val needGrams: Int, val haveGrams: Int) {
    val missingGrams: Int get() = needGrams - haveGrams
}

data class RecipePlan(
    val recipe: Recipe,
    val servings: Int,
    val uses: List<IngredientUse>,
    val shortages: List<Shortage>,
) {
    val canCook: Boolean get() = shortages.isEmpty()
    val usedUp: List<IngredientUse> get() = uses.filter { it.isUsedUp }
    val totalUseGrams: Int get() = uses.sumOf { it.useGrams }
}

data class RecipeSuggestions(
    val cookable: List<RecipePlan>,
    val almost: List<RecipePlan>,
    /** 지금 만들 수 있는 어떤 레시피에도 들어가지 않는 재료. */
    val unusedNames: List<String>,
)

fun planRecipe(recipe: Recipe, pantry: List<PantryItem>, servings: Int): RecipePlan {
    val stock = pantry.associate { it.name to it.grams }
    val uses = mutableListOf<IngredientUse>()
    val shortages = mutableListOf<Shortage>()
    recipe.ingredients.forEach { ingredient ->
        val need = ingredient.gramsPerServing * servings
        val have = stock[ingredient.name] ?: 0
        val minimum = if (ingredient.flexible) ceil(need * MIN_RATIO).toInt() else need
        when {
            have >= minimum -> {
                // 조금 모자라거나 조금 남는 정도면 전부 넣어 자투리를 남기지 않는다.
                val maxRatio = if (ingredient.optional) MAX_OPTIONAL_RATIO else MAX_RATIO
                val useAll = ingredient.flexible && have <= need * maxRatio
                uses += IngredientUse(ingredient.name, if (useAll) have else need, have)
            }
            !ingredient.optional -> shortages += Shortage(ingredient.name, need, have)
            have > 0 && ingredient.flexible -> uses += IngredientUse(ingredient.name, have, have)
        }
    }
    return RecipePlan(recipe, servings, uses, shortages)
}

/** 만들 수 있는 최대 인분. 재료가 모자라면 0. */
fun maxServings(recipe: Recipe, pantry: List<PantryItem>): Int =
    (MAX_SERVINGS downTo 1).firstOrNull { planRecipe(recipe, pantry, it).canCook } ?: 0

/** 재료를 가장 많이 바닥내는 인분. 같으면 음식이 남지 않게 적은 쪽을 고른다. */
fun recommendPlan(recipe: Recipe, pantry: List<PantryItem>): RecipePlan? =
    (1..MAX_RECOMMENDED_SERVINGS)
        .map { planRecipe(recipe, pantry, it) }
        .filter { it.canCook }
        .maxByOrNull { it.usedUp.size }

fun suggestRecipes(recipes: List<Recipe>, pantry: List<PantryItem>): RecipeSuggestions {
    val cookable = recipes
        .mapNotNull { recommendPlan(it, pantry) }
        .sortedWith(
            compareByDescending<RecipePlan> { it.usedUp.size }
                .thenByDescending { it.totalUseGrams }
                .thenBy { it.recipe.minutes }
        )
    val cookableIds = cookable.mapTo(mutableSetOf()) { it.recipe.id }
    val pantryNames = pantry.mapTo(mutableSetOf()) { it.name }
    val almost = recipes
        .filter { it.id !in cookableIds }
        .map { planRecipe(it, pantry, servings = 1) }
        .filter { plan ->
            plan.shortages.size <= MAX_SHORTAGES &&
                plan.recipe.ingredients.any { !it.optional && it.name in pantryNames }
        }
        .sortedWith(compareBy({ it.shortages.size }, { it.shortages.sumOf(Shortage::missingGrams) }))
    val covered = cookable.flatMapTo(mutableSetOf()) { plan -> plan.uses.map { it.name } }
    return RecipeSuggestions(cookable, almost, pantry.map { it.name }.filter { it !in covered })
}
