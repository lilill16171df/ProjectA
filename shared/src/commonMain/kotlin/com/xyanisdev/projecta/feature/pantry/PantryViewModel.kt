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
    DuplicateName("이미 목록에 있는 재료예요"),
    InvalidGrams("1g부터 20,000g 사이로 입력해 주세요"),
    TooMuchInTotal("원래 있던 것과 합쳐서 20,000g을 넘을 수 없어요");

    /** 무게가 아니라 이름 칸의 오류인지. */
    val isAboutName: Boolean get() = this == BlankName || this == DuplicateName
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

    /** 목록에서의 자리는 그대로 두고 이름과 무게를 바꾼다. 다른 재료와 이름이 겹치면 바꾸지 않는다. */
    fun edit(oldName: String, nameInput: String, gramsInput: String): AddResult {
        val name = IngredientCatalog.canonicalName(nameInput)
        if (name.isEmpty()) return AddResult.Failed(InputError.BlankName)
        if (name != oldName && items.value.any { it.name == name }) return AddResult.Failed(InputError.DuplicateName)
        val grams = parseGrams(gramsInput) ?: return AddResult.Failed(InputError.InvalidGrams)
        val edited = PantryItem(name, grams)
        pantry.replaceAll(items.value.map { if (it.name == oldName) edited else it })
        return AddResult.Added(edited, merged = false, known = IngredientCatalog.find(name) != null)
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
