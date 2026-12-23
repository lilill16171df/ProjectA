package com.xyanisdev.projecta.data

import com.xyanisdev.projecta.domain.IngredientUse
import com.xyanisdev.projecta.domain.PantryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface PantryRepository {
    val items: StateFlow<List<PantryItem>>

    /** 이미 있는 재료면 무게를 더한다. */
    fun add(name: String, grams: Int)
    fun setGrams(name: String, grams: Int)
    fun remove(name: String)
    fun consume(uses: List<IngredientUse>)
}

/** 앱을 종료하면 사라지는 MOCK 저장소. */
class InMemoryPantryRepository : PantryRepository {
    private val _items = MutableStateFlow<List<PantryItem>>(emptyList())
    override val items: StateFlow<List<PantryItem>> = _items.asStateFlow()

    override fun add(name: String, grams: Int) = _items.update { items ->
        if (items.any { it.name == name }) {
            items.map { if (it.name == name) it.copy(grams = it.grams + grams) else it }
        } else {
            listOf(PantryItem(name, grams)) + items
        }
    }

    override fun setGrams(name: String, grams: Int) = _items.update { items ->
        items.map { if (it.name == name) it.copy(grams = grams) else it }
    }

    override fun remove(name: String) = _items.update { items -> items.filter { it.name != name } }

    override fun consume(uses: List<IngredientUse>) = _items.update { items ->
        val used = uses.associate { it.name to it.useGrams }
        items
            .map { it.copy(grams = it.grams - (used[it.name] ?: 0)) }
            .filter { it.grams > 0 }
    }
}
