package com.xyanisdev.projecta.data

import com.xyanisdev.projecta.domain.Ingredient
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.domain.Piece

object IngredientCatalog {
    val all: List<Ingredient> = listOf(
        Ingredient("감자", piece = Piece("개", 150)),
        Ingredient("김치", listOf("배추김치", "신김치", "묵은지")),
        Ingredient("달걀", listOf("계란"), piece = Piece("개", 50)),
        Ingredient("닭고기", listOf("닭", "닭다리", "닭다리살", "닭볶음탕용 닭")),
        Ingredient("당근", piece = Piece("개", 200)),
        Ingredient("대파", listOf("파"), variants = listOf("쪽파"), piece = Piece("대", 100)),
        Ingredient("돼지고기", listOf("돼지", "삼겹살", "목살", "앞다리살")),
        Ingredient("두부", piece = Piece("모", 300)),
        Ingredient("무", piece = Piece("토막", 300)),
        Ingredient("밥", listOf("쌀밥", "찬밥", "즉석밥"), piece = Piece("공기", 210)),
        Ingredient("버섯", listOf("표고버섯", "느타리버섯", "새송이버섯", "양송이버섯", "팽이버섯")),
        Ingredient("베이컨", piece = Piece("줄", 15)),
        Ingredient("부침가루", listOf("부침 가루")),
        Ingredient("소고기", listOf("쇠고기", "국거리", "불고기감")),
        Ingredient("스파게티면", listOf("파스타", "파스타면", "스파게티")),
        Ingredient("시금치", piece = Piece("단", 250)),
        Ingredient("식빵", listOf("빵"), piece = Piece("장", 35)),
        Ingredient("애호박", listOf("호박"), piece = Piece("개", 300)),
        Ingredient("양배추"),
        Ingredient("양파", piece = Piece("개", 200)),
        Ingredient("어묵", listOf("오뎅"), piece = Piece("장", 50)),
        Ingredient("오이", piece = Piece("개", 200)),
        Ingredient("우유", piece = Piece("컵", 200)),
        Ingredient("참치캔", listOf("참치", "참치 통조림"), piece = Piece("캔", 100)),
        Ingredient("치즈", listOf("슬라이스 치즈"), piece = Piece("장", 20)),
        Ingredient("콩나물", piece = Piece("봉지", 300)),
        Ingredient("토마토", variants = listOf("방울토마토"), piece = Piece("개", 200)),
    )

    private val byKey: Map<String, Ingredient> = buildMap {
        all.forEach { ingredient ->
            ingredient.allNames.forEach { put(it.toKey(), ingredient) }
        }
    }

    fun find(name: String): Ingredient? = byKey[name.toKey()]

    /** 입력한 이름 그대로일 때 쓸 수 있는 한 개 무게. */
    fun pieceFor(name: String): Piece? =
        find(name)?.takeIf { item -> item.variants.none { it.toKey() == name.toKey() } }?.piece

    /** 별칭을 대표 이름으로 바꾼다. 모르는 재료는 공백만 정리한다. */
    fun canonicalName(input: String): String =
        find(input)?.name ?: input.trim().replace(Regex("\\s+"), " ")

    fun search(query: String, limit: Int = 5): List<Ingredient> {
        val key = query.toKey()
        if (key.isEmpty()) return emptyList()
        return all
            .filter { item -> item.allNames.any { key in it.toKey() } }
            .sortedByDescending { it.name.toKey().startsWith(key) }
            .take(limit)
    }

    private val Ingredient.allNames get() = aliases + variants + name

    private fun String.toKey() = filterNot(Char::isWhitespace).lowercase()
}

val SamplePantry = listOf(
    PantryItem("감자", 320),
    PantryItem("양파", 180),
    PantryItem("당근", 70),
    PantryItem("달걀", 150),
    PantryItem("김치", 220),
    PantryItem("밥", 210),
    PantryItem("대파", 40),
)
