package com.gameteract.app

import android.app.Application
import com.gameteract.app.di.AppContainer

/**
 * Application class for GAMETERACT.
 * Initializes the DI container with application context.
 */
class GameteractApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize the DI container with app context
        // (needed by SupabaseStorageRepository for ContentResolver access)
        AppContainer.init(this)
    }
}
