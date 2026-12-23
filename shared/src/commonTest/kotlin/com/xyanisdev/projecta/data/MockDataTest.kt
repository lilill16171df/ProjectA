package com.xyanisdev.projecta.data

import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.domain.planRecipe
import com.xyanisdev.projecta.domain.suggestRecipes
import kotlin.random.Random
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
        val names = IngredientCatalog.all.flatMap { it.aliases + it.variants + it.name }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `타이머 합은 표시한 조리 시간을 넘지 않는다`() {
        recipes.forEach { recipe ->
            assertTrue(recipe.steps.sumOf { it.timerSeconds ?: 0 } <= recipe.minutes * 60, recipe.name)
        }
    }

    @Test
    fun `어떤 재료 조합이든 필요한 재료와 양념이 모두 단계에 나온다`() {
        recipes.forEach { recipe ->
            val required = recipe.ingredients.filterNot { it.optional }
            val base = required.map { PantryItem(it.name, it.gramsPerServing) }
            val stocks = listOf(base) + recipe.ingredients.filter { it.optional }.map {
                base + PantryItem(it.name, it.gramsPerServing)
            }
            stocks.forEach { stock ->
                val plan = planRecipe(recipe, stock, 1)
                assertTrue(plan.canCook, recipe.name)
                val shown = plan.steps.flatMap { it.uses }.toSet()
                val expected = plan.uses.map { it.name } + recipe.seasonings.map { it.name }
                assertTrue(shown.containsAll(expected), "${recipe.name}: ${expected - shown}")
            }
        }
    }

    @Test
    fun `추천은 가진 양과 레시피 비율을 넘지 않는다`() {
        val random = Random(7)
        repeat(300) {
            val stock = IngredientCatalog.all.shuffled(random).take(8).map { PantryItem(it.name, random.nextInt(10, 800)) }
            val result = suggestRecipes(recipes, stock, random.nextInt(1, 7))
            result.cookable.forEach { plan ->
                val limit = plan.recipe.ingredients.sumOf { it.gramsPerServing } * plan.servings * 1.2
                assertTrue(plan.uses.all { it.useGrams in 1..it.haveGrams }, plan.recipe.name)
                assertTrue(plan.totalUseGrams <= limit, plan.recipe.name)
            }
            result.course?.let { course ->
                val used = course.plans.sumOf { it.totalUseGrams }
                assertEquals(stock.sumOf { it.grams } - used, course.leftovers.sumOf { it.grams })
                assertTrue(used >= result.cookable.maxOf { it.totalUseGrams })
            }
        }
    }

    @Test
    fun `예시 재료는 두 명이 세 끼 안에 대부분 쓴다`() {
        val course = suggestRecipes(recipes, SamplePantry, 2).course
        println("예시 코스: ${course?.usedPercent}% ${course?.plans?.map { it.recipe.name }} 남음 ${course?.leftovers}")
        assertTrue((course?.usedPercent ?: 0) >= 80)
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
    fun `크기가 다른 이름에는 개당 무게를 붙이지 않는다`() {
        assertEquals("토마토", IngredientCatalog.canonicalName("방울토마토"))
        assertNull(IngredientCatalog.pieceFor("방울토마토"))
        assertEquals(50, IngredientCatalog.pieceFor("계란")?.grams)
    }

    @Test
    fun `같은 재료는 합치고 0g이 되면 목록에서 뺀다`() {
        val pantry = InMemoryPantryRepository()
        pantry.add("감자", 100)
        pantry.add("감자", 50)
        pantry.add("양파", 80)
        assertEquals(150, pantry.items.value.first { it.name == "감자" }.grams)
        pantry.applyLeftovers(mapOf("감자" to 0, "양파" to 50))
        assertEquals(listOf(PantryItem("양파", 50)), pantry.items.value)
    }
}
