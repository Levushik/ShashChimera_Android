package com.chessroyale.engine

import android.util.Log
import kotlinx.coroutines.*

/**
 * EngineWatchdog — детектирует зависание движка по отсутствию вывода.
 * При срабатывании вызывает onHang callback (обычно → перезапуск).
 */
class EngineWatchdog(
    private val engineId: String,
    private val timeoutMs: Long = 30_000L,
    private val onHang: suspend () -> Unit
) {
    private val TAG = "EngineWatchdog[$engineId]"

    @Volatile private var lastOutputTime = System.currentTimeMillis()
    @Volatile private var active = false
    private var job: Job? = null

    /** Запустить мониторинг. Вызывать после успешного UCI handshake. */
    fun start(scope: CoroutineScope) {
        if (active) return
        active = true
        lastOutputTime = System.currentTimeMillis()
        job = scope.launch(Dispatchers.IO) {
            Log.d(TAG, "Watchdog started (timeout=${timeoutMs}ms)")
            while (isActive && active) {
                delay(CHECK_INTERVAL_MS)
                val silent = System.currentTimeMillis() - lastOutputTime
                if (active && silent > timeoutMs) {
                    Log.w(TAG, "Hang detected: no output for ${silent}ms")
                    active = false
                    onHang()
                    break
                }
            }
        }
    }

    /** Сбросить таймер — вызывать при каждой полученной строке от движка. */
    fun reset() {
        lastOutputTime = System.currentTimeMillis()
    }

    /** Остановить watchdog (при штатном shutdown). */
    fun stop() {
        active = false
        job?.cancel()
        job = null
        Log.d(TAG, "Watchdog stopped")
    }

    companion object {
        private const val CHECK_INTERVAL_MS = 5_000L
    }
}
