package com.xyanisdev.projecta.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface BookmarkRepository {
    /** 북마크한 레시피 id. 최근에 넣은 것이 앞이다. */
    val recipeIds: StateFlow<List<String>>

    fun toggle(recipeId: String)
}

/** 앱을 종료하면 사라지는 MOCK 저장소. */
class InMemoryBookmarkRepository : BookmarkRepository {
    private val _recipeIds = MutableStateFlow<List<String>>(emptyList())
    override val recipeIds: StateFlow<List<String>> = _recipeIds.asStateFlow()

    override fun toggle(recipeId: String) = _recipeIds.update { ids ->
        if (recipeId in ids) ids - recipeId else listOf(recipeId) + ids
    }
}
