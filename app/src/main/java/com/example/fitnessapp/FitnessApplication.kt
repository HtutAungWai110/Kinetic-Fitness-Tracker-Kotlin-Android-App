package com.example.fitnessapp

import android.app.Application
import com.example.fitnessapp.di.AppContainer
import com.example.fitnessapp.di.DefaultAppContainer

/**
 * Owns the dependency container for the process lifetime.
 *
 * [container] is `internal var` rather than `val` so instrumented tests can swap
 * in a fake without touching production wiring.
 */
class FitnessApplication : Application() {

    internal lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
