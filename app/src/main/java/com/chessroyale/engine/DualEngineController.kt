package com.chessroyale.engine

import android.content.Context
import android.util.Log
import com.chessroyale.api.ChessRoyaleApi
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DualEngineController — управляет двумя движками одновременно.
 * Alexander (сенсей) + ShashChess (анализ). Singleton через Hilt.
 *
 * При наличии локальных бинарей использует UCIBridge (локальный процесс).
 * Если бинари не найдены (например, в эмуляторе без ассетов) — падает обратно
 * на RemoteEngineBridge, который обращается к FastAPI backend на 10.0.2.2:8000.
 */
@Singleton
class DualEngineController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: EngineSettingsStore,
    private val bootstrapper: EngineBootstrapper,
    private val api: ChessRoyaleApi
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // ── Движки ───────────────────────────────────────────────────────────────

    private val _alexander: EngineManager = EngineManager(
        engineId = EngineSettingsStore.ENGINE_ALEXANDER,
        enginePath = enginePath(EngineBootstrapper.ALEXANDER_BINARY),
        settings = settings
    )

    private val _shashchess: EngineManager = EngineManager(
        engineId = EngineSettingsStore.ENGINE_SHASHCHESS,
        enginePath = enginePath(EngineBootstrapper.SHASHCHESS_BINARY),
        settings = settings
    )

    // ── Мосты (высокоуровневый API) ──────────────────────────────────────────
    // Инициализируются как RemoteEngineBridge; переключаются на UCIBridge
    // в initialize() если локальные бинари доступны.

    var senseiBridge: IEngineBridge = RemoteEngineBridge(api)
        private set

    var analysisBridge: IEngineBridge = RemoteEngineBridge(api)
        private set

    // ── Публичный статус движков (для UI) ────────────────────────────────────
    // Когда работают локальные движки — отражают реальный EngineManager.State.
    // Когда используется remote — остаются в Idle (ошибки видны через API).

    private val _senseiState  = MutableStateFlow<EngineManager.State>(EngineManager.State.Idle)
    private val _analysisState = MutableStateFlow<EngineManager.State>(EngineManager.State.Idle)

    val senseiState:  Flow<EngineManager.State> = _senseiState
    val analysisState: Flow<EngineManager.State> = _analysisState

    // ── Инициализация ─────────────────────────────────────────────────────────

    /**
     * initialize — вызывать из Application.onCreate() на Dispatchers.IO.
     * 1. Извлекает ассеты (EngineBootstrapper)
     * 2. Если локальные бинари присутствуют — запускает локальные движки
     * 3. Иначе — оставляет RemoteEngineBridge (вызовы идут в FastAPI backend)
     */
    fun initialize() {
        scope.launch {
            bootstrapper.setup()
            val engineFile = File(enginePath(EngineBootstrapper.ALEXANDER_BINARY))
            val nnue = bootstrapper.nnuePath()
            settings.set(EngineSettingsStore.ENGINE_ALEXANDER,  "EvalFile", nnue)
            settings.set(EngineSettingsStore.ENGINE_SHASHCHESS, "EvalFile", nnue)

            if (engineFile.exists() && engineFile.canExecute()) {
                // Локальные движки доступны — переключаемся на локальные мосты
                senseiBridge = UCIBridge(_alexander)
                analysisBridge = UCIBridge(_shashchess)
                // Прокидываем реальный state в публичные flows
                launch { _alexander.state.collect { _senseiState.value = it } }
                launch { _shashchess.state.collect { _analysisState.value = it } }
                launch { _alexander.startup() }
                launch { _shashchess.startup() }
                Log.i("DualEngineController", "Using local engines")
            } else {
                Log.i("DualEngineController", "Local engines not found — using remote backend")
            }
        }
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /** Вызывать из Activity.onPause() если фоновый режим не включён. */
    fun pause() {
        _alexander.stop()
        _shashchess.stop()
    }

    /** Вызывать из Activity.onResume(). */
    fun resume() {
        scope.launch {
            if (senseiBridge is UCIBridge) {
                if (_alexander.state.value is EngineManager.State.Stopped ||
                    _alexander.state.value is EngineManager.State.Idle) {
                    _alexander.startup()
                }
                if (_shashchess.state.value is EngineManager.State.Stopped ||
                    _shashchess.state.value is EngineManager.State.Idle) {
                    _shashchess.startup()
                }
            }
        }
    }

    /** Вызывать из Activity.onDestroy(). */
    fun destroy() {
        scope.launch {
            _alexander.shutdown()
            _shashchess.shutdown()
        }
    }

    // ── Вспомогательное ──────────────────────────────────────────────────────

    private fun enginePath(binaryName: String): String =
        File(context.applicationInfo.nativeLibraryDir, binaryName).absolutePath
}
