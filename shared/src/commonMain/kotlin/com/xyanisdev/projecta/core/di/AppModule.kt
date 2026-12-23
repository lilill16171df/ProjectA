package com.xyanisdev.projecta.core.di

import com.xyanisdev.projecta.data.InMemoryPantryRepository
import com.xyanisdev.projecta.data.MealSettings
import com.xyanisdev.projecta.data.MockRecipeRepository
import com.xyanisdev.projecta.data.PantryRepository
import com.xyanisdev.projecta.data.RecipeRepository
import com.xyanisdev.projecta.feature.cooking.CookingViewModel
import com.xyanisdev.projecta.feature.detail.RecipeDetailViewModel
import com.xyanisdev.projecta.feature.pantry.PantryViewModel
import com.xyanisdev.projecta.feature.recipes.RecipesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<PantryRepository> { InMemoryPantryRepository() }
    single<RecipeRepository> { MockRecipeRepository() }
    single { MealSettings() }

    viewModel { PantryViewModel(get()) }
    viewModel { RecipesViewModel(get(), get(), get()) }
    viewModel { params -> RecipeDetailViewModel(params.get(), get(), get()) }
    viewModel { params -> CookingViewModel(params.get(), get(), get()) }
}
