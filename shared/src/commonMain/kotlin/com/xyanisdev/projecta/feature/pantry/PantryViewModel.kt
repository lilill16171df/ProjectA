package com.xyanisdev.projecta.feature.pantry

import androidx.lifecycle.ViewModel
import com.xyanisdev.projecta.data.IngredientCatalog
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.data.SamplePantry
import com.xyanisdev.projecta.domain.MAX_GRAMS
import com.xyanisdev.projecta.domain.PantryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class InputError(val message: String) {
    BlankName("재료 이름을 입력해 주세요"),
    InvalidGrams("1g부터 20,000g 사이로 입력해 주세요"),
    TooMuchInTotal("원래 있던 것과 합쳐서 20,000g을 넘을 수 없어요"),
}

sealed interface AddResult {
    data class Added(val item: PantryItem, val merged: Boolean, val known: Boolean) : AddResult
    data class Failed(val error: InputError) : AddResult
}

data class RemovedItem(val item: PantryItem, val index: Int)

class PantryViewModel(private val pantry: PantryRepository) : ViewModel() {
    private val _lastRemoved = MutableStateFlow<RemovedItem?>(null)

    /** 되돌릴 수 있는 삭제. 화면을 돌려도 유지한다. */
    val lastRemoved: StateFlow<RemovedItem?> = _lastRemoved.asStateFlow()

    val items: StateFlow<List<PantryItem>> = pantry.items

    fun add(nameInput: String, gramsInput: String): AddResult {
        val name = IngredientCatalog.canonicalName(nameInput)
        if (name.isEmpty()) return AddResult.Failed(InputError.BlankName)
        val grams = parseGrams(gramsInput) ?: return AddResult.Failed(InputError.InvalidGrams)
        val before = items.value.find { it.name == name }
        if ((before?.grams ?: 0) + grams > MAX_GRAMS) return AddResult.Failed(InputError.TooMuchInTotal)
        pantry.add(name, grams)
        return AddResult.Added(
            item = PantryItem(name, (before?.grams ?: 0) + grams),
            merged = before != null,
            known = IngredientCatalog.find(name) != null,
        )
    }

    /** @return 저장했으면 true. 무게가 올바르지 않으면 바꾸지 않는다. */
    fun setGrams(name: String, gramsInput: String): Boolean {
        val grams = parseGrams(gramsInput) ?: return false
        pantry.setGrams(name, grams)
        return true
    }

    fun remove(item: PantryItem) {
        _lastRemoved.value = RemovedItem(item, items.value.indexOf(item))
        pantry.remove(item.name)
    }

    fun undoRemove() {
        val removed = _lastRemoved.value ?: return
        // 그사이 같은 재료를 새로 넣었다면 새로 넣은 값을 남긴다.
        if (items.value.none { it.name == removed.item.name }) {
            pantry.replaceAll(
                items.value.toMutableList().apply { add(removed.index.coerceIn(0, size), removed.item) }
            )
        }
        _lastRemoved.value = null
    }

    fun forgetRemoved() {
        _lastRemoved.value = null
    }

    fun fillSample() = SamplePantry.asReversed().forEach { pantry.add(it.name, it.grams) }

    private fun parseGrams(input: String): Int? = input.toIntOrNull()?.takeIf { it in 1..MAX_GRAMS }
}
