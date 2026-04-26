package com.chessroyale.engine

import android.util.Log
import java.io.File
import java.io.IOException

/**
 * EngineErrorHandler — классификация ошибок движка и стратегии восстановления.
 */
object EngineErrorHandler {

    private const val TAG = "EngineErrorHandler"

    // ── Типы ошибок ──────────────────────────────────────────────────────────

    sealed class EngineError {
        data class BinaryNotFound(val path: String)          : EngineError()
        data class NotExecutable(val path: String)           : EngineError()
        data class ProcessCrash(val exitCode: Int)           : EngineError()
        data class Hang(val silentMs: Long)                  : EngineError()
        data class PipeBroken(val cause: IOException)        : EngineError()
        data class ProtocolError(val unexpectedLine: String) : EngineError()
        data class StartupTimeout(val command: String)       : EngineError()
        data class OutOfMemory(val message: String)          : EngineError()
    }

    // ── Стратегии восстановления ─────────────────────────────────────────────

    sealed class Recovery {
        /** Перезапустить движок, макс N попыток с задержкой. */
        data class Retry(val attempts: Int, val delayMs: Long, val userMessage: String) : Recovery()
        /** Снизить параметры и продолжить (например, уменьшить Hash). */
        data class Degrade(val userMessage: String, val action: suspend () -> Unit) : Recovery()
        /** Невосстановимо — показать пользователю. */
        data class Fatal(val userMessage: String) : Recovery()
    }

    // ── Обработка ────────────────────────────────────────────────────────────

    fun handle(error: EngineError): Recovery {
        return when (error) {
            is EngineError.BinaryNotFound -> {
                Log.e(TAG, "Binary not found: ${error.path}")
                Recovery.Fatal("Файл движка не найден. Переустановите приложение.")
            }
            is EngineError.NotExecutable -> {
                Log.e(TAG, "Not executable: ${error.path}")
                Recovery.Fatal("Повреждён бинарь движка. Переустановите приложение.")
            }
            is EngineError.ProcessCrash -> {
                Log.e(TAG, "Engine crashed, exit code: ${error.exitCode}")
                Recovery.Retry(attempts = 2, delayMs = 1_000,
                    userMessage = "Движок завис. Перезапускаю...")
            }
            is EngineError.Hang -> {
                Log.w(TAG, "Engine hang: no output for ${error.silentMs}ms")
                Recovery.Retry(attempts = 1, delayMs = 2_000,
                    userMessage = "Движок не отвечает. Перезапускаю...")
            }
            is EngineError.PipeBroken -> {
                Log.e(TAG, "Pipe broken: ${error.cause.message}")
                Recovery.Retry(attempts = 1, delayMs = 500,
                    userMessage = "Потеряна связь с движком. Переподключаю...")
            }
            is EngineError.ProtocolError -> {
                Log.e(TAG, "Protocol error: ${error.unexpectedLine}")
                Recovery.Fatal("Движок несовместим с UCI-протоколом.")
            }
            is EngineError.StartupTimeout -> {
                Log.e(TAG, "Startup timeout on command: ${error.command}")
                Recovery.Retry(attempts = 1, delayMs = 1_000,
                    userMessage = "Движок долго запускается. Повторяю...")
            }
            is EngineError.OutOfMemory -> {
                Log.e(TAG, "OOM: ${error.message}")
                Recovery.Degrade(userMessage = "Нехватка памяти. Снижаю Hash до 32 MB.") {}
            }
        }
    }

    // ── Предстартовая валидация ──────────────────────────────────────────────

    /**
     * validate — проверяет бинарь движка перед запуском.
     * Вызывать до ProcessBuilder.start().
     */
    fun validate(path: String): EngineError? {
        val file = File(path)
        return when {
            !file.exists()     -> EngineError.BinaryNotFound(path)
            !file.canExecute() -> EngineError.NotExecutable(path)
            file.length() == 0L -> EngineError.BinaryNotFound("Empty file: $path")
            else               -> null
        }
    }
}
