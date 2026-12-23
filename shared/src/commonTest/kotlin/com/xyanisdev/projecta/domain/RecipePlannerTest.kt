package com.xyanisdev.projecta.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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
        assertEquals(100, planRecipe(withOption, pantry("감자" to 100, "당근" to 100), 1).uses.last().useGrams)
        assertEquals(50, planRecipe(withOption, pantry("감자" to 100, "당근" to 101), 1).uses.last().useGrams)
    }

    @Test
    fun `재료를 비우는 인분을 추천한다`() {
        assertEquals(3, recommendPlan(potato, pantry("감자" to 300))?.servings)
        assertEquals(1, recommendPlan(potato, pantry("감자" to 5000))?.servings)
        assertNull(recommendPlan(potato, pantry("감자" to 10)))
    }

    @Test
    fun `최대 인분은 재고와 상한을 넘지 않는다`() {
        assertEquals(0, maxServings(potato, emptyList()))
        assertEquals(2, maxServings(potato, pantry("감자" to 250)))
        assertEquals(MAX_SERVINGS, maxServings(potato, pantry("감자" to 5000)))
    }

    @Test
    fun `재료를 많이 비우는 레시피가 먼저 나온다`() {
        val one = recipe(RecipeIngredient("감자", 100), id = "one")
        val two = recipe(RecipeIngredient("감자", 100), RecipeIngredient("양파", 100), id = "two")
        val result = suggestRecipes(listOf(one, two), pantry("감자" to 100, "양파" to 100, "망고" to 50))
        assertEquals(listOf("two", "one"), result.cookable.map { it.recipe.id })
        assertEquals(listOf("망고"), result.unusedNames)
    }

    @Test
    fun `필수 재료가 하나도 없으면 아까운 레시피로도 추천하지 않는다`() {
        val onion = recipe(RecipeIngredient("양파", 100), RecipeIngredient("감자", 10, optional = true), id = "onion")
        val soup = recipe(RecipeIngredient("감자", 100), RecipeIngredient("소고기", 100), id = "soup")
        val result = suggestRecipes(listOf(onion, soup), pantry("감자" to 100))
        assertEquals(listOf("soup"), result.almost.map { it.recipe.id })
        assertTrue(result.cookable.isEmpty())
    }
}
