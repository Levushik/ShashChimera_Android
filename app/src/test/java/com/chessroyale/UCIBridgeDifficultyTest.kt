package com.chessroyale

import com.chessroyale.engine.UCIBridge
import org.junit.Assert.*
import org.junit.Test

/**
 * Test 3 — UCIBridge.DIFFICULTY_MAP: таблица сложности Alexander.
 * Проверяем корректность параметров depth/skillLevel для каждого уровня.
 */
class UCIBridgeDifficultyTest {

    private val map = UCIBridge.DIFFICULTY_MAP

    @Test
    fun `all 5 difficulty levels exist`() {
        val expected = setOf("beginner", "easy", "medium", "hard", "expert")
        assertEquals(expected, map.keys)
    }

    @Test
    fun `difficulty levels are ordered by depth ascending`() {
        val depths = listOf("beginner", "easy", "medium", "hard", "expert")
            .map { map.getValue(it).depth }
        assertEquals(depths, depths.sorted())
    }

    @Test
    fun `difficulty levels are ordered by skillLevel ascending`() {
        val skills = listOf("beginner", "easy", "medium", "hard", "expert")
            .map { map.getValue(it).skillLevel }
        assertEquals(skills, skills.sorted())
    }

    @Test
    fun `beginner has lowest depth and skill`() {
        val b = map.getValue("beginner")
        assertTrue("beginner depth should be low", b.depth <= 6)
        assertTrue("beginner skill should be low", b.skillLevel <= 5)
    }

    @Test
    fun `expert has highest depth and skill`() {
        val e = map.getValue("expert")
        val maxDepth  = map.values.maxOf { it.depth }
        val maxSkill  = map.values.maxOf { it.skillLevel }
        assertEquals(maxDepth,  e.depth)
        assertEquals(maxSkill,  e.skillLevel)
    }

    @Test
    fun `no level has depth zero or skill level zero`() {
        map.values.forEach { params ->
            assertTrue("depth must be > 0", params.depth > 0)
            assertTrue("skillLevel must be > 0", params.skillLevel > 0)
        }
    }

    @Test
    fun `unknown difficulty key returns null`() {
        assertNull(map["grandmaster"])
        assertNull(map[""])
    }
}
