package com.xyanisdev.projecta.data

import com.xyanisdev.projecta.domain.MAX_SERVINGS
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 앱을 쓰는 동안 유지하는 식사 인원. */
class MealSettings {
    private val _people = MutableStateFlow(2)
    val people: StateFlow<Int> = _people.asStateFlow()

    fun changePeople(delta: Int) = _people.update { (it + delta).coerceIn(1, MAX_SERVINGS) }
}
