package com.asciidreams.app

import android.app.Application
import com.asciidreams.app.data.PreferencesRepository

class AsciiDreamsApplication : Application() {
    lateinit var repository: PreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = PreferencesRepository(this)
    }
}
