package com.example.spendly

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SpendlyApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
