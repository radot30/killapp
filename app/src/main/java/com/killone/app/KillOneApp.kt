package com.killone.app

import android.app.Application
import com.killone.app.data.PreferencesRepository

class KillOneApp : Application() {
    lateinit var preferencesRepository: PreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = PreferencesRepository(this)
    }
}
