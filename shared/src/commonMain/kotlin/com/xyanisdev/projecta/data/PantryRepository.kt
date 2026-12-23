package com.xyanisdev.projecta.data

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

    /** 요리하고 남은 무게로 바꾼다. 0g이면 목록에서 뺀다. */
    fun applyLeftovers(leftovers: Map<String, Int>)

    /** 되돌리기용. 목록을 순서까지 그대로 바꾼다. */
    fun replaceAll(items: List<PantryItem>)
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

    override fun applyLeftovers(leftovers: Map<String, Int>) = _items.update { items ->
        items
            .map { it.copy(grams = leftovers[it.name] ?: it.grams) }
            .filter { it.grams > 0 }
    }

    override fun replaceAll(items: List<PantryItem>) {
        _items.value = items
    }
}
