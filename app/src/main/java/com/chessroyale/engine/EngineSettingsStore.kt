package com.chessroyale.engine

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * EngineSettingsStore — хранение UCI-опций движков в SharedPreferences.
 * Ключи: "{engineId}__{optionName}", например "alexander__Hash".
 */
@Singleton
class EngineSettingsStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("engine_settings", Context.MODE_PRIVATE)

    // ── Значения по умолчанию ────────────────────────────────────────────────

    private val defaults: Map<String, Map<String, String>> = mapOf(
        ENGINE_ALEXANDER to mapOf(
            "Hash"            to "64",
            "Threads"         to "2",
            "Skill Level"     to "10",
            "EvalFile"        to "${context.filesDir}/networks/nn-37f18f62d772.nnue",
            "Avatar File"     to "${context.filesDir}/avatars/medium.avt",
            "Experience File" to "${context.filesDir}/profiles/experience.exp"
        ),
        ENGINE_SHASHCHESS to mapOf(
            "Hash"    to "128",
            "Threads" to "2",
            "EvalFile" to "${context.filesDir}/networks/nn-37f18f62d772.nnue"
        )
    )

    // ── API ──────────────────────────────────────────────────────────────────

    fun set(engineId: String, key: String, value: String) {
        prefs.edit { putString(keyFor(engineId, key), value) }
    }

    fun get(engineId: String, key: String): String {
        val stored = prefs.getString(keyFor(engineId, key), null)
        return stored ?: defaults[engineId]?.get(key) ?: ""
    }

    fun getAll(engineId: String): Map<String, String> {
        val result = (defaults[engineId] ?: emptyMap()).toMutableMap()
        prefs.all
            .filterKeys { it.startsWith("${engineId}__") }
            .forEach { (k, v) ->
                result[k.removePrefix("${engineId}__")] = v.toString()
            }
        return result
    }

    /** Сбросить настройки движка к дефолтам. */
    fun reset(engineId: String) {
        prefs.edit {
            prefs.all.keys
                .filter { it.startsWith("${engineId}__") }
                .forEach { remove(it) }
        }
    }

    /** Версия ассетов — для первого запуска / обновления. */
    var assetVersion: String
        get()      = prefs.getString(KEY_ASSET_VERSION, "") ?: ""
        set(value) = prefs.edit { putString(KEY_ASSET_VERSION, value) }

    private fun keyFor(engineId: String, option: String) = "${engineId}__$option"

    companion object {
        const val ENGINE_ALEXANDER  = "alexander"
        const val ENGINE_SHASHCHESS = "shashchess"
        private const val KEY_ASSET_VERSION = "asset_version"
    }
}
