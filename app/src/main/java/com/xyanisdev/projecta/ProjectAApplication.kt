package com.xyanisdev.projecta

import android.app.Application
import com.xyanisdev.projecta.core.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class ProjectAApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidLogger()
            androidContext(this@ProjectAApplication)
        }
    }
}
