package com.xyanisdev.projecta.feature

import com.xyanisdev.projecta.data.InMemoryPantryRepository
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.feature.pantry.AddResult
import com.xyanisdev.projecta.feature.pantry.InputError
import com.xyanisdev.projecta.feature.pantry.PantryViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PantryViewModelTest {
    private val viewModel = PantryViewModel(InMemoryPantryRepository())

    @Test
    fun `잘못된 입력은 저장하지 않는다`() {
        assertEquals(AddResult.Failed(InputError.BlankName), viewModel.add("  ", "100"))
        listOf("", "0", "20001").forEach {
            assertEquals(AddResult.Failed(InputError.InvalidGrams), viewModel.add("감자", it))
        }
        assertTrue(viewModel.items.value.isEmpty())
    }

    @Test
    fun `별칭으로 넣어도 같은 재료로 합친다`() {
        viewModel.add("달걀", "100")
        assertEquals(AddResult.Added(PantryItem("달걀", 150), merged = true, known = true), viewModel.add("계란", "50"))
    }

    @Test
    fun `합친 무게도 상한을 넘을 수 없다`() {
        viewModel.add("감자", "20000")
        assertEquals(AddResult.Failed(InputError.InvalidGrams), viewModel.add("감자", "1"))
    }

    @Test
    fun `무게 수정은 올바른 값만 저장한다`() {
        viewModel.add("감자", "100")
        assertFalse(viewModel.setGrams("감자", "0"))
        assertTrue(viewModel.setGrams("감자", "80"))
        assertEquals(80, viewModel.items.value.single().grams)
    }
}
