package com.chessroyale.engine

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.chessroyale.R
import com.chessroyale.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * EngineService — ForegroundService для фонового анализа.
 * Запускается только если пользователь включил "Background Analysis" в настройках.
 * В обычном режиме движки управляются напрямую через DualEngineController.
 */
@AndroidEntryPoint
class EngineService : Service() {

    @Inject lateinit var dualEngine: DualEngineController

    companion object {
        const val NOTIF_ID      = 1001
        const val CHANNEL_ID    = "engine_channel"
        const val EXTRA_ENGINE  = "engine_id"
        const val ACTION_STOP   = "com.chessroyale.engine.STOP"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val engineId = intent?.getStringExtra(EXTRA_ENGINE) ?: "background"
        startForeground(NOTIF_ID, buildNotification("Анализирует: $engineId"))

        // Движки уже запущены через DualEngineController.initialize() в App.onCreate()
        // Service только держит процесс приложения живым в фоне
        return START_STICKY
    }

    override fun onDestroy() {
        // Останавливаем расчёт, но не убиваем движки (они живут в DualEngineController)
        dualEngine.pause()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ── Уведомление ──────────────────────────────────────────────────────────

    private fun buildNotification(text: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 0,
            Intent(this, EngineService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Chess Royale")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_delete, "Стоп", stopIntent)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Chess Engine",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Фоновый анализ позиций" }
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}
