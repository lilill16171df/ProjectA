package com.xyanisdev.projecta.core.di

import org.koin.core.context.startKoin

fun initKoin() {
    startKoin {
        printLogger()
        modules(appModule)
    }
}
