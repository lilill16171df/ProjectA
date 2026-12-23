package com.xyanisdev.projecta.feature.pantry

import androidx.lifecycle.ViewModel
import com.xyanisdev.projecta.data.IngredientCatalog
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.data.SamplePantry
import com.xyanisdev.projecta.domain.PantryItem
import kotlinx.coroutines.flow.StateFlow

const val MAX_GRAMS = 20_000

enum class InputError(val message: String) {
    BlankName("재료 이름을 입력해 주세요"),
    InvalidGrams("1g부터 20,000g 사이로 입력해 주세요"),
}

sealed interface AddResult {
    data class Added(val item: PantryItem, val merged: Boolean, val known: Boolean) : AddResult
    data class Failed(val error: InputError) : AddResult
}

class PantryViewModel(private val pantry: PantryRepository) : ViewModel() {
    val items: StateFlow<List<PantryItem>> = pantry.items

    fun add(nameInput: String, gramsInput: String): AddResult {
        val name = IngredientCatalog.canonicalName(nameInput)
        if (name.isEmpty()) return AddResult.Failed(InputError.BlankName)
        val grams = parseGrams(gramsInput) ?: return AddResult.Failed(InputError.InvalidGrams)
        val before = items.value.find { it.name == name }
        if ((before?.grams ?: 0) + grams > MAX_GRAMS) return AddResult.Failed(InputError.InvalidGrams)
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

    fun remove(item: PantryItem) = pantry.remove(item.name)

    fun undoRemove(item: PantryItem) = pantry.add(item.name, item.grams)

    fun fillSample() = SamplePantry.asReversed().forEach { pantry.add(it.name, it.grams) }

    private fun parseGrams(input: String): Int? = input.toIntOrNull()?.takeIf { it in 1..MAX_GRAMS }
}
