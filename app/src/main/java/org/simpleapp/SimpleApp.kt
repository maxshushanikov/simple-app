package org.simpleapp

import android.app.Application

class SimpleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
