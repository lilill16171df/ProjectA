package com.xyanisdev.projecta

import android.app.Application
import com.xyanisdev.projecta.core.di.initKoin

class ProjectAApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
