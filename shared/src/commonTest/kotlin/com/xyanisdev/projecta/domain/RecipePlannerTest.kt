package com.xyanisdev.projecta.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecipePlannerTest {
    private fun recipe(vararg ingredients: RecipeIngredient, id: String = "r", minutes: Int = 10) =
        Recipe(id, id, "", minutes, ingredients.toList(), emptyList(), emptyList())

    private val potato = recipe(RecipeIngredient("감자", 100))

    private fun pantry(vararg items: Pair<String, Int>) = items.map { PantryItem(it.first, it.second) }

    @Test
    fun `조금 남는 재료는 전부 쓴다`() {
        val use = planRecipe(potato, pantry("감자" to 120), 1).uses.single()
        assertEquals(120, use.useGrams)
        assertTrue(use.isUsedUp)
    }

    @Test
    fun `많이 남는 재료는 필요한 만큼만 쓴다`() {
        val use = planRecipe(potato, pantry("감자" to 121), 1).uses.single()
        assertEquals(100, use.useGrams)
        assertEquals(21, use.leftoverGrams)
    }

    @Test
    fun `10퍼센트까지 모자라도 만들 수 있다`() {
        assertTrue(planRecipe(potato, pantry("감자" to 90), 1).canCook)
        val short = planRecipe(potato, pantry("감자" to 89), 1)
        assertFalse(short.canCook)
        assertEquals(11, short.shortages.single().missingGrams)
    }

    @Test
    fun `비율이 중요한 재료는 양을 조정하지 않는다`() {
        val flour = recipe(RecipeIngredient("부침가루", 100, flexible = false))
        assertFalse(planRecipe(flour, pantry("부침가루" to 99), 1).canCook)
        assertEquals(100, planRecipe(flour, pantry("부침가루" to 110), 1).uses.single().useGrams)
    }

    @Test
    fun `선택 재료는 없어도 되고 조금만 있어도 넣는다`() {
        val withOption = recipe(RecipeIngredient("감자", 100), RecipeIngredient("당근", 50, optional = true))
        assertTrue(planRecipe(withOption, pantry("감자" to 100), 1).canCook)
        val plan = planRecipe(withOption, pantry("감자" to 100, "당근" to 10), 1)
        assertEquals(10, plan.uses.last().useGrams)
        assertEquals(80, planRecipe(withOption, pantry("감자" to 100, "당근" to 80), 1).uses.last().useGrams)
        assertEquals(50, planRecipe(withOption, pantry("감자" to 100, "당근" to 81), 1).uses.last().useGrams)
    }

    @Test
    fun `먹을 인원만큼 만들고 모자라면 되는 만큼만 만든다`() {
        assertEquals(2, planForPeople(potato, pantry("감자" to 5000), 2)?.servings)
        assertEquals(1, planForPeople(potato, pantry("감자" to 150), 4)?.servings)
        assertNull(planForPeople(potato, pantry("감자" to 10), 2))
    }

    @Test
    fun `더 많이 비우는 인분이 있으면 알려준다`() {
        val stock = pantry("감자" to 300)
        assertEquals(3, betterServings(planRecipe(potato, stock, 1), stock)?.servings)
        assertNull(betterServings(planRecipe(potato, stock, 3), stock))
    }

    @Test
    fun `넣을 재료가 없는 단계는 뺀다`() {
        val steps = listOf(CookingStep("당근 볶기", "", onlyWith = listOf("당근")), CookingStep("끓이기", ""))
        val withStep = recipe(RecipeIngredient("감자", 100), RecipeIngredient("당근", 50, optional = true)).copy(steps = steps)
        assertEquals(1, planRecipe(withStep, pantry("감자" to 100), 1).steps.size)
        assertEquals(2, planRecipe(withStep, pantry("감자" to 100, "당근" to 5), 1).steps.size)
    }

    @Test
    fun `최대 인분은 재고와 상한을 넘지 않는다`() {
        assertEquals(0, maxServings(potato, emptyList()))
        assertEquals(2, maxServings(potato, pantry("감자" to 250)))
        assertEquals(MAX_SERVINGS, maxServings(potato, pantry("감자" to 5000)))
    }

    @Test
    fun `자투리 하나보다 많이 남은 재료를 줄이는 요리가 먼저 나온다`() {
        val crumbs = recipe(RecipeIngredient("양파", 10), id = "crumbs")
        val bulk = recipe(RecipeIngredient("양배추", 500), id = "bulk")
        val result = suggestRecipes(listOf(crumbs, bulk), pantry("양배추" to 520, "양파" to 10, "망고" to 50), 1)
        assertEquals(listOf("bulk", "crumbs"), result.cookable.map { it.recipe.id })
        val course = assertNotNull(result.course)
        assertEquals(2, course.plans.size)
        assertEquals(pantry("망고" to 50), course.leftovers)
        assertEquals(91, course.usedPercent)
    }

    @Test
    fun `재료가 턱없이 모자라면 조금만 더 있으면 된다고 하지 않는다`() {
        val onion = recipe(RecipeIngredient("양파", 100), RecipeIngredient("감자", 10, optional = true), id = "onion")
        val soup = recipe(RecipeIngredient("감자", 100), RecipeIngredient("소고기", 100), id = "soup")
        fun almost(potato: Int) =
            suggestRecipes(listOf(onion, soup), pantry("감자" to potato), 1).almost.map { it.recipe.id }
        assertEquals(listOf("soup"), almost(50))
        assertEquals(emptyList(), almost(49))
    }

    @Test
    fun `빈 재고에서도 계산이 깨지지 않는다`() {
        val result = suggestRecipes(listOf(potato), emptyList(), 2)
        assertTrue(result.cookable.isEmpty() && result.almost.isEmpty())
        assertNull(result.course)
    }
}
