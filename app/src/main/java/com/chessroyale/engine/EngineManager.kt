package com.chessroyale.engine

import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.io.BufferedWriter
import java.io.IOException
import java.io.OutputStreamWriter

/**
 * EngineManager — управляет одним UCI-процессом движка.
 * Жизненный цикл: Idle → Starting → Ready → Searching → Stopping → Stopped / Error.
 * Создавать по одному экземпляру на движок (Alexander + ShashChess).
 */
class EngineManager(
    private val engineId: String,
    private val enginePath: String,
    private val settings: EngineSettingsStore
) {
    private val TAG = "EngineManager[$engineId]"

    // ── State ────────────────────────────────────────────────────────────────

    sealed class State {
        object Idle      : State()
        object Starting  : State()
        object Ready     : State()
        object Searching : State()
        object Stopping  : State()
        object Stopped   : State()
        data class Error(val reason: String) : State()
    }

    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    // ── Потоки данных ────────────────────────────────────────────────────────

    // SharedFlow broadcasts every line to ALL subscribers simultaneously
    private val _rawFlow = MutableSharedFlow<String>(extraBufferCapacity = 200)

    /** Flow UCI info-строк — подписываться в ViewModel для анализа. */
    val infoFlow: Flow<UCIParser.InfoLine> = _rawFlow
        .filter { UCIParser.isInfo(it) }
        .mapNotNull { UCIParser.parseInfo(it) }
        .flowOn(Dispatchers.Default)

    /** Flow лучших ходов — bestmove после каждого go. */
    val bestMoveFlow: Flow<UCIParser.BestMove> = _rawFlow
        .filter { UCIParser.isBestMove(it) }
        .mapNotNull { UCIParser.parseBestMove(it) }
        .flowOn(Dispatchers.Default)

    // ── Процесс ──────────────────────────────────────────────────────────────

    private var process: Process? = null
    private var writer: BufferedWriter? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var restartAttempts = 0

    private val watchdog = EngineWatchdog(
        engineId = engineId,
        timeoutMs = 30_000L,
        onHang = {
            Log.w(TAG, "Watchdog triggered restart")
            handleError(EngineErrorHandler.EngineError.Hang(30_000L))
        }
    )

    // ── Публичный API ────────────────────────────────────────────────────────

    /**
     * startup — запускает движок и выполняет UCI handshake.
     * Безопасно вызывать повторно: если уже Running — no-op.
     */
    suspend fun startup() = withContext(Dispatchers.IO) {
        if (_state.value is State.Ready || _state.value is State.Starting) return@withContext
        _state.value = State.Starting

        // Предстартовая валидация
        EngineErrorHandler.validate(enginePath)?.let { error ->
            val recovery = EngineErrorHandler.handle(error)
            _state.value = State.Error((recovery as? EngineErrorHandler.Recovery.Fatal)?.userMessage ?: "Startup failed")
            return@withContext
        }

        try {
            // Запуск процесса (no .directory() — nativeLibraryDir is read-only)
            val pb = ProcessBuilder(enginePath)
                .redirectErrorStream(true)
            process = pb.start()
            writer = BufferedWriter(OutputStreamWriter(process!!.outputStream))

            // Читаем stdout в Channel
            scope.launch { readStdout() }
            // Следим за завершением
            scope.launch { watchExit() }

            // UCI handshake — start collecting BEFORE sending to avoid race
            sendAndAwait("uci", UCIParser::isUciOk, timeoutMs = 15_000)

            // setoption
            settings.getAll(engineId).forEach { (name, value) ->
                send("setoption name $name value $value")
            }

            // isready
            sendAndAwait("isready", UCIParser::isReadyOk, timeoutMs = 15_000)

            restartAttempts = 0
            _state.value = State.Ready
            watchdog.start(scope)
            Log.i(TAG, "Engine ready")

        } catch (e: TimeoutCancellationException) {
            _state.value = State.Error("Startup timeout")
            Log.e(TAG, "Startup timeout", e)
        } catch (e: Exception) {
            _state.value = State.Error(e.message ?: "Unknown startup error")
            Log.e(TAG, "Startup failed", e)
        }
    }

    /**
     * sendGo — отправляет позицию и команду go.
     * @param fen  FEN позиции
     * @param depth глубина расчёта
     * @param movetime время в мс (если задано — приоритет над depth)
     * @param skillLevel уровень Skill Level (только для Alexander)
     */
    suspend fun sendGo(
        fen: String,
        depth: Int = 20,
        movetime: Long? = null,
        skillLevel: Int? = null
    ) {
        if (_state.value !is State.Ready) return
        _state.value = State.Searching
        try {
            if (skillLevel != null) send("setoption name Skill Level value $skillLevel")
            send("position fen $fen")
            send(if (movetime != null) "go movetime $movetime" else "go depth $depth")
        } catch (e: Exception) {
            _state.value = State.Error(e.message ?: "Send go failed")
        }
    }

    /** Прервать текущий расчёт. */
    fun stop() {
        if (_state.value !is State.Searching) return
        trySend("stop")
    }

    /** Применить UCI-опцию к живому движку (для UI настроек). */
    fun applyOption(name: String, value: String) {
        settings.set(engineId, name, value)
        trySend("setoption name $name value $value")
    }

    /**
     * shutdown — graceful остановка.
     * stop → quit → wait 250ms → destroyForcibly.
     */
    suspend fun shutdown() = withContext(Dispatchers.IO) {
        if (_state.value is State.Stopped || _state.value is State.Stopping) return@withContext
        _state.value = State.Stopping
        watchdog.stop()

        trySend("stop")
        trySend("quit")

        // Ждём graceful exit
        repeat(25) {
            if (process?.isAlive == false) return@repeat
            delay(10)
        }
        process?.destroyForcibly()
        scope.cancel()
        _state.value = State.Stopped
        Log.i(TAG, "Engine stopped")
    }

    // ── Приватные методы ─────────────────────────────────────────────────────

    private suspend fun readStdout() {
        val reader = process!!.inputStream.bufferedReader()
        try {
            while (isActive) {
                val line = reader.readLine() ?: break
                watchdog.reset()
                _rawFlow.emit(line)
                Log.v(TAG, "← $line")
            }
        } catch (e: Exception) {
            Log.e(TAG, "stdout reader error: ${e.message}")
        }
    }

    private suspend fun watchExit() {
        try {
            val code = withContext(Dispatchers.IO) { process!!.waitFor() }
            if (_state.value !is State.Stopping && _state.value !is State.Stopped) {
                Log.e(TAG, "Engine exited unexpectedly with code $code")
                handleError(EngineErrorHandler.EngineError.ProcessCrash(code))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exit watcher error: ${e.message}")
        }
    }

    private suspend fun handleError(error: EngineErrorHandler.EngineError) {
        val recovery = EngineErrorHandler.handle(error)
        when (recovery) {
            is EngineErrorHandler.Recovery.Retry -> {
                if (restartAttempts < recovery.attempts) {
                    restartAttempts++
                    Log.w(TAG, "Restarting engine (attempt $restartAttempts)...")
                    _state.value = State.Idle
                    delay(recovery.delayMs)
                    startup()
                } else {
                    _state.value = State.Error("Engine failed after ${recovery.attempts} restart attempts")
                }
            }
            is EngineErrorHandler.Recovery.Fatal ->
                _state.value = State.Error(recovery.userMessage)
            is EngineErrorHandler.Recovery.Degrade -> {
                recovery.action()
                _state.value = State.Error(recovery.userMessage)
            }
        }
    }

    // Subscribes to the response BEFORE sending the command to avoid a missed-emission race.
    // Also races against process exit so a crashed engine fails in ~ms instead of waiting the
    // full timeout.
    private suspend fun sendAndAwait(command: String, predicate: (String) -> Boolean, timeoutMs: Long) {
        val proc = process ?: return
        withTimeout(timeoutMs) {
            coroutineScope {
                val responseJob = async { _rawFlow.first { predicate(it) } }
                // If the process dies before responding, surface the failure immediately.
                val exitJob = launch(Dispatchers.IO) {
                    val code = proc.waitFor()
                    if (responseJob.isActive) {
                        throw IOException("Engine process exited (code=$code) before responding to '$command'")
                    }
                }
                send(command)
                try {
                    responseJob.await()
                } finally {
                    exitJob.cancel()
                }
            }
        }
    }

    private fun send(command: String) {
        writer?.write("$command\n")
        writer?.flush()
        Log.v(TAG, "→ $command")
    }

    private fun trySend(command: String) {
        try { send(command) } catch (e: Exception) { Log.w(TAG, "trySend failed: $command") }
    }

    private val isActive get() = scope.isActive
}
