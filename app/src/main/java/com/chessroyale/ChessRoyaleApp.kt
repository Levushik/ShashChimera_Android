package com.chessroyale

import android.app.Application
import com.chessroyale.engine.DualEngineController
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ChessRoyaleApp — точка инициализации приложения.
 * Hilt DI root + запуск движков при старте.
 */
@HiltAndroidApp
class ChessRoyaleApp : Application() {

    @Inject lateinit var dualEngine: DualEngineController

    private val appScope = MainScope()

    override fun onCreate() {
        super.onCreate()
        appScope.launch(Dispatchers.IO) {
            dualEngine.initialize()
        }
    }
}
