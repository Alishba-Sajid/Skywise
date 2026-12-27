package com.example.skywise

import android.app.Application
import com.example.skywise.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SkywiseApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@SkywiseApp)
            modules(appModule)
        }
    }
}
