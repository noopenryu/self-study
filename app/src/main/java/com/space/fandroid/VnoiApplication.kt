package com.space.fandroid

import android.app.Application
import com.space.fandroid.di.AppContainer

class VnoiApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
