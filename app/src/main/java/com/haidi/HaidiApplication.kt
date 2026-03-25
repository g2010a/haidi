package com.haidi

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * Haidi Application class.
 * 
 * Haidi is an AI inference service for Android that allows users to:
 * - Download and register local-running models
 * - Register OpenAI-compatible online providers
 * - Share content from any app for AI processing
 */
@HiltAndroidApp
class HaidiApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        
        Timber.d("Haidi Application initialized")
    }
}
