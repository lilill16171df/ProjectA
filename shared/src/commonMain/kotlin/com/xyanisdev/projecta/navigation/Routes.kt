package com.xyanisdev.projecta.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object PantryRoute : NavKey

@Serializable
data object RecipesRoute : NavKey

@Serializable
data object BookmarksRoute : NavKey

@Serializable
data class RecipeDetailRoute(val recipeId: String, val servings: Int) : NavKey

@Serializable
data class CookingRoute(val recipeId: String, val servings: Int) : NavKey

// iOS에는 리플렉션이 없어서 백스택을 저장할 때 쓸 직렬화 정보를 직접 등록한다.
val NavSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(PantryRoute::class)
            subclass(RecipesRoute::class)
            subclass(BookmarksRoute::class)
            subclass(RecipeDetailRoute::class)
            subclass(CookingRoute::class)
        }
    }
}
