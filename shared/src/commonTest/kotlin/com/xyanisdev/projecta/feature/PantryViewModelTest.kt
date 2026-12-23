package com.xyanisdev.projecta.feature

import com.xyanisdev.projecta.data.InMemoryPantryRepository
import com.xyanisdev.projecta.domain.PantryItem
import com.xyanisdev.projecta.feature.pantry.AddResult
import com.xyanisdev.projecta.feature.pantry.InputError
import com.xyanisdev.projecta.feature.pantry.PantryViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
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
        assertEquals(AddResult.Failed(InputError.TooMuchInTotal), viewModel.add("감자", "1"))
    }

    @Test
    fun `삭제를 되돌리면 원래 자리로 돌아온다`() {
        listOf("감자", "양파", "당근").forEach { viewModel.add(it, "100") }
        val before = viewModel.items.value
        viewModel.remove(before[1])
        viewModel.undoRemove()
        assertEquals(before, viewModel.items.value)
    }

    @Test
    fun `되돌리기 전에 새로 넣은 재료는 덮어쓰지 않는다`() {
        viewModel.add("감자", "100")
        viewModel.remove(viewModel.items.value.single())
        viewModel.add("감자", "30")
        viewModel.undoRemove()
        assertEquals(PantryItem("감자", 30), viewModel.items.value.single())
    }

    @Test
    fun `수정은 올바른 값만 저장한다`() {
        listOf("양파", "감자").forEach { viewModel.add(it, "100") }
        val before = viewModel.items.value
        assertEquals(AddResult.Failed(InputError.InvalidGrams), viewModel.edit("감자", "감자", "0"))
        assertEquals(AddResult.Failed(InputError.BlankName), viewModel.edit("감자", " ", "80"))
        assertEquals(AddResult.Failed(InputError.DuplicateName), viewModel.edit("감자", "양파", "80"))
        assertEquals(before, viewModel.items.value)
    }

    @Test
    fun `이름과 무게를 수정해도 자리는 그대로다`() {
        listOf("양파", "감자").forEach { viewModel.add(it, "100") }
        viewModel.edit("감자", "감자", "80")
        assertEquals(PantryItem("감자", 80), viewModel.items.value.first())
        viewModel.edit("감자", "계란", "50")
        assertEquals(listOf(PantryItem("달걀", 50), PantryItem("양파", 100)), viewModel.items.value)
    }
}
