package com.ediblefin.app

import android.app.Application
import com.ediblefin.app.di.AppContainer
import com.ediblefin.app.di.DefaultAppContainer

/**
 * Application entry point initializing the manual [AppContainer] DI graph.
 */
class EdibleFinApp : Application() {
    lateinit var container: AppContainer
        private set

    companion object {
        /**
         * Process-level flag ensuring the cold start Home fish-row skeleton
         * is displayed exactly once during the application process lifetime.
         */
        var homeFishRowSkeletonShown: Boolean = false
    }

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }

    override fun onTerminate() {
        container.release()
        super.onTerminate()
    }
}
