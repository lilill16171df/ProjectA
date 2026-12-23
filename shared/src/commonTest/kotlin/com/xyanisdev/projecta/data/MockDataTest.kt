package com.xyanisdev.projecta.data

import com.xyanisdev.projecta.domain.IngredientUse
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.domain.suggestRecipes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MockDataTest {
    private val recipes = MockRecipeRepository().recipes

    @Test
    fun `모든 재료와 양념은 정확히 한 단계에서 쓴다`() {
        recipes.forEach { recipe ->
            val declared = recipe.ingredients.map { it.name } + recipe.seasonings.map { it.name }
            assertEquals(declared.sorted(), recipe.steps.flatMap { it.uses }.sorted(), recipe.name)
        }
    }

    @Test
    fun `레시피 재료와 카탈로그가 서로 빠짐없이 맞는다`() {
        val used = recipes.flatMap { recipe -> recipe.ingredients.map { it.name } }.toSet()
        assertEquals(IngredientCatalog.all.map { it.name }.toSet(), used)
    }

    @Test
    fun `레시피 id와 재료 이름과 별칭은 겹치지 않는다`() {
        assertEquals(recipes.size, recipes.map { it.id }.toSet().size)
        val names = IngredientCatalog.all.flatMap { it.aliases + it.name }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `타이머 합은 표시한 조리 시간을 넘지 않는다`() {
        recipes.forEach { recipe ->
            assertTrue(recipe.steps.sumOf { it.timerSeconds ?: 0 } <= recipe.minutes * 60, recipe.name)
        }
    }

    @Test
    fun `예시 재료로 바로 만들 수 있는 레시피가 있다`() {
        assertTrue(suggestRecipes(recipes, SamplePantry).cookable.size >= 3)
    }

    @Test
    fun `추천 순서대로 요리하면 예시 재료를 모두 비운다`() {
        val pantry = InMemoryPantryRepository()
        SamplePantry.forEach { pantry.add(it.name, it.grams) }
        repeat(10) {
            suggestRecipes(recipes, pantry.items.value).cookable.firstOrNull()?.let { pantry.consume(it.uses) }
        }
        assertEquals(emptyList(), pantry.items.value)
    }

    @Test
    fun `별칭과 공백을 대표 이름으로 바꾼다`() {
        assertEquals("달걀", IngredientCatalog.canonicalName(" 계란 "))
        assertEquals("참치캔", IngredientCatalog.canonicalName("참치통조림"))
        assertEquals("망고", IngredientCatalog.canonicalName(" 망고 "))
        assertNull(IngredientCatalog.find("망고"))
        assertEquals("감자", IngredientCatalog.search("감").first().name)
    }

    @Test
    fun `같은 재료는 합치고 다 쓰면 목록에서 뺀다`() {
        val pantry = InMemoryPantryRepository()
        pantry.add("감자", 100)
        pantry.add("감자", 50)
        pantry.add("양파", 80)
        assertEquals(150, pantry.items.value.first { it.name == "감자" }.grams)
        pantry.consume(listOf(IngredientUse("감자", 150, 150), IngredientUse("양파", 30, 80)))
        assertEquals(listOf(PantryItem("양파", 50)), pantry.items.value)
    }
}
