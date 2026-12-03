package com.devcodex.app

import android.app.Application
import com.devcodex.app.core.di.AppContainer
import com.devcodex.app.core.di.DefaultAppContainer

/**
 * Application entry point owning the singleton [AppContainer].
 */
class MainApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
