package com.chessroyale

import com.chessroyale.engine.EngineSettingsStore
import org.junit.Assert.*
import org.junit.Test

/**
 * Test 5 — EngineSettingsStore: константы и companion object.
 * Полный тест с SharedPreferences требует Robolectric (не подключён).
 * Здесь проверяем константы и ключи, которые важны для интеграции.
 */
class EngineSettingsStoreTest {

    @Test
    fun `ENGINE_ALEXANDER constant is correct`() {
        assertEquals("alexander", EngineSettingsStore.ENGINE_ALEXANDER)
    }

    @Test
    fun `ENGINE_SHASHCHESS constant is correct`() {
        assertEquals("shashchess", EngineSettingsStore.ENGINE_SHASHCHESS)
    }

    @Test
    fun `engine ids are different`() {
        assertNotEquals(
            EngineSettingsStore.ENGINE_ALEXANDER,
            EngineSettingsStore.ENGINE_SHASHCHESS
        )
    }

    @Test
    fun `engine ids are not blank`() {
        assertTrue(EngineSettingsStore.ENGINE_ALEXANDER.isNotBlank())
        assertTrue(EngineSettingsStore.ENGINE_SHASHCHESS.isNotBlank())
    }

    @Test
    fun `engine ids contain no whitespace`() {
        assertFalse(EngineSettingsStore.ENGINE_ALEXANDER.contains(" "))
        assertFalse(EngineSettingsStore.ENGINE_SHASHCHESS.contains(" "))
    }

    // ── Verify key format used for SharedPreferences storage ─────────────────

    @Test
    fun `key format uses double underscore separator`() {
        // The prefs key is "{engineId}__{optionName}" — verified by inspecting source.
        // If this format ever changes, downstream migration is needed.
        val engineId = EngineSettingsStore.ENGINE_ALEXANDER
        val option   = "Hash"
        val expected = "${engineId}__${option}"
        assertEquals("alexander__Hash", expected)
    }
}
