package com.xyanisdev.projecta.domain

import kotlin.math.ceil
import kotlin.math.roundToInt

const val MAX_SERVINGS = 6

private const val MIN_RATIO = 0.9
private const val MAX_RATIO = 1.2

// 곁들이는 재료는 두 배까지 넣어도 맛이 크게 달라지지 않는다.
private const val MAX_OPTIONAL_RATIO = 2.0

// 재료마다 조금씩 더 넣다가 간과 반죽이 어긋나지 않도록 전체 양도 제한한다.
private const val MAX_TOTAL_RATIO = 1.2
private const val MAX_SHORTAGES = 2
private const val MAX_COURSES = 3
private const val BEAM_WIDTH = 8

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

    /** 넣을 재료가 없는 단계를 뺀 실제 조리 순서. */
    val steps: List<CookingStep> = recipe.steps.filter { step ->
        step.onlyWith.isEmpty() || uses.any { it.name in step.onlyWith }
    }
}

/** 이어서 하면 재료를 가장 많이 쓰는 요리 순서. */
data class MealCourse(val plans: List<RecipePlan>, val leftovers: List<PantryItem>, val usedPercent: Int)

data class RecipeSuggestions(
    val cookable: List<RecipePlan>,
    val almost: List<RecipePlan>,
    val course: MealCourse?,
)

fun planRecipe(recipe: Recipe, pantry: List<PantryItem>, servings: Int): RecipePlan {
    val stock = pantry.associate { it.name to it.grams }
    val shortages = mutableListOf<Shortage>()
    val present = mutableListOf<Pair<RecipeIngredient, IngredientUse>>()
    recipe.ingredients.forEach { ingredient ->
        val need = ingredient.gramsPerServing * servings
        val have = stock[ingredient.name] ?: 0
        val minimum = if (ingredient.flexible) ceil(need * MIN_RATIO).toInt() else need
        when {
            ingredient.optional -> if (have > 0) present += ingredient to IngredientUse(ingredient.name, minOf(need, have), have)
            have >= minimum -> present += ingredient to IngredientUse(ingredient.name, minOf(need, have), have)
            else -> shortages += Shortage(ingredient.name, need, have)
        }
    }

    // 없는 선택 재료의 자리까지 포함한 여유분에, 적게 남는 것부터 마저 넣어 비운다.
    var room = (recipe.ingredients.sumOf { it.gramsPerServing } * servings * MAX_TOTAL_RATIO).toInt() -
        present.sumOf { it.second.useGrams }
    val emptied = present
        .filter { (ingredient, use) ->
            val maxRatio = if (ingredient.optional) MAX_OPTIONAL_RATIO else MAX_RATIO
            ingredient.flexible && use.haveGrams <= ingredient.gramsPerServing * servings * maxRatio
        }
        .sortedBy { it.second.leftoverGrams }
        .filter { (_, use) -> (use.leftoverGrams <= room).also { fits -> if (fits) room -= use.leftoverGrams } }
        .mapTo(mutableSetOf()) { it.second.name }
    val uses = present.map { (_, use) -> if (use.name in emptied) use.copy(useGrams = use.haveGrams) else use }
    return RecipePlan(recipe, servings, uses, shortages)
}

/** 만들 수 있는 최대 인분. 재료가 모자라면 0. */
fun maxServings(recipe: Recipe, pantry: List<PantryItem>): Int =
    (MAX_SERVINGS downTo 1).firstOrNull { planRecipe(recipe, pantry, it).canCook } ?: 0

/** [people]명이 먹을 만큼, 재료가 모자라면 되는 만큼만 만든다. */
fun planForPeople(recipe: Recipe, pantry: List<PantryItem>, people: Int): RecipePlan? =
    (people downTo 1).map { planRecipe(recipe, pantry, it) }.firstOrNull { it.canCook }

/** 지금보다 재료를 더 여러 가지 비울 수 있는 인분. 없으면 null. */
fun betterServings(current: RecipePlan, pantry: List<PantryItem>): RecipePlan? =
    (1..MAX_SERVINGS)
        .map { planRecipe(current.recipe, pantry, it) }
        .filter { it.canCook && it.usedUp.size > current.usedUp.size }
        .maxByOrNull { it.usedUp.size }

/** 가진 재료 중 이 요리가 쓰는 무게 비율. */
fun usedPercent(plan: RecipePlan, pantry: List<PantryItem>): Int =
    percent(plan.totalUseGrams, pantry.sumOf { it.grams })

fun suggestRecipes(recipes: List<Recipe>, pantry: List<PantryItem>, people: Int): RecipeSuggestions {
    val cookable = recipes
        .mapNotNull { planForPeople(it, pantry, people) }
        .sortedWith(compareByDescending<RecipePlan> { it.score(pantry) }.thenBy { it.recipe.minutes })
    val cookableIds = cookable.mapTo(mutableSetOf()) { it.recipe.id }
    val almost = recipes
        .filter { it.id !in cookableIds }
        .map { planRecipe(it, pantry, servings = 1) }
        .filter { it.shortages.size <= MAX_SHORTAGES && it.hasMeaningfulStock() }
        .sortedWith(compareBy({ it.shortages.size }, { it.shortages.sumOf(Shortage::missingGrams) }))
    return RecipeSuggestions(cookable, almost, planCourse(recipes, pantry, people))
}

/** 요리를 최대 [MAX_COURSES]개까지 이어 붙여 재료가 가장 적게 남는 순서를 찾는다. */
private fun planCourse(recipes: List<Recipe>, pantry: List<PantryItem>, people: Int): MealCourse? {
    data class Path(val plans: List<RecipePlan>, val left: List<PantryItem>) {
        val leftGrams = left.sumOf { it.grams }
    }

    val total = pantry.sumOf { it.grams }
    var frontier = listOf(Path(emptyList(), pantry))
    var best: Path? = null
    repeat(MAX_COURSES) {
        frontier = frontier
            .flatMap { path ->
                recipes
                    .filter { recipe -> path.plans.none { it.recipe.id == recipe.id } }
                    .mapNotNull { planForPeople(it, path.left, people) }
                    .map { Path(path.plans + it, it.leftoversOf(path.left)) }
            }
            .sortedWith(compareBy({ it.leftGrams }, { it.left.size }))
            .take(BEAM_WIDTH)
        val candidate = frontier.firstOrNull() ?: return@repeat
        if (candidate.leftGrams < (best?.leftGrams ?: total)) best = candidate
    }
    return best?.let { MealCourse(it.plans, it.left, percent(total - it.leftGrams, total)) }
}

private fun RecipePlan.leftoversOf(pantry: List<PantryItem>): List<PantryItem> {
    val used = uses.associate { it.name to it.useGrams }
    return pantry.map { it.copy(grams = it.grams - (used[it.name] ?: 0)) }.filter { it.grams > 0 }
}

// 무게만 보면 자투리가, 가짓수만 보면 많이 남은 재료가 밀려서 둘을 같은 비중으로 본다.
private fun RecipePlan.score(pantry: List<PantryItem>): Double =
    totalUseGrams.toDouble() / pantry.sumOf { it.grams } +
        uses.sumOf { it.useGrams.toDouble() / it.haveGrams } / pantry.size

// 필수 재료가 절반도 없으면 "조금만 더"라고 할 수 없다.
private fun RecipePlan.hasMeaningfulStock(): Boolean {
    val required = recipe.ingredients.filterNot { it.optional }.mapTo(mutableSetOf()) { it.name }
    return uses.any { it.name in required } || shortages.any { it.haveGrams * 2 >= it.needGrams }
}

// 조금이라도 남으면 100%라고 하지 않는다.
private fun percent(part: Int, total: Int): Int = when {
    total == 0 -> 0
    part >= total -> 100
    else -> (part * 100.0 / total).roundToInt().coerceAtMost(99)
}
