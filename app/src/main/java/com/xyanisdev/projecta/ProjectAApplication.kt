package com.xyanisdev.projecta

import android.app.Application
import com.xyanisdev.projecta.core.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class ProjectAApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@ProjectAApplication)
            modules(appModule)
        }
    }
}
