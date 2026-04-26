package com.chessroyale

import com.chessroyale.engine.EngineErrorHandler
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

/**
 * Test 4 — EngineErrorHandler: классификация ошибок и validate().
 */
class EngineErrorHandlerTest {

    private lateinit var tempDir: File
    private lateinit var executableFile: File

    @Before
    fun setup() {
        tempDir = createTempDir("engine_test")
        executableFile = File(tempDir, "engine").apply {
            writeText("#!/bin/sh")
            setExecutable(true)
        }
    }

    // ── validate() ────────────────────────────────────────────────────────────

    @Test
    fun `validate returns null for existing executable`() {
        assertNull(EngineErrorHandler.validate(executableFile.absolutePath))
    }

    @Test
    fun `validate returns BinaryNotFound for missing path`() {
        val error = EngineErrorHandler.validate("/no/such/engine")
        assertNotNull(error)
        assertTrue(error is EngineErrorHandler.EngineError.BinaryNotFound)
    }

    @Test
    fun `validate returns NotExecutable for non-executable file`() {
        val noExec = File(tempDir, "noexec").apply {
            writeText("data")
            setExecutable(false)
        }
        val error = EngineErrorHandler.validate(noExec.absolutePath)
        assertNotNull(error)
        assertTrue(error is EngineErrorHandler.EngineError.NotExecutable)
    }

    @Test
    fun `validate returns BinaryNotFound for empty file`() {
        val empty = File(tempDir, "empty").apply { createNewFile(); setExecutable(true) }
        val error = EngineErrorHandler.validate(empty.absolutePath)
        assertNotNull(error)
        assertTrue(error is EngineErrorHandler.EngineError.BinaryNotFound)
    }

    // ── handle() → Recovery ───────────────────────────────────────────────────

    @Test
    fun `ProcessCrash recovery is Retry with positive attempts`() {
        val r = EngineErrorHandler.handle(EngineErrorHandler.EngineError.ProcessCrash(1))
        assertTrue(r is EngineErrorHandler.Recovery.Retry)
        assertTrue((r as EngineErrorHandler.Recovery.Retry).attempts > 0)
    }

    @Test
    fun `BinaryNotFound recovery is Fatal with non-blank message`() {
        val r = EngineErrorHandler.handle(EngineErrorHandler.EngineError.BinaryNotFound("/x"))
        assertTrue(r is EngineErrorHandler.Recovery.Fatal)
        assertTrue((r as EngineErrorHandler.Recovery.Fatal).userMessage.isNotBlank())
    }

    @Test
    fun `NotExecutable recovery is Fatal`() {
        val r = EngineErrorHandler.handle(EngineErrorHandler.EngineError.NotExecutable("/x"))
        assertTrue(r is EngineErrorHandler.Recovery.Fatal)
    }

    @Test
    fun `StartupTimeout recovery is Retry`() {
        val r = EngineErrorHandler.handle(EngineErrorHandler.EngineError.StartupTimeout("isready"))
        assertTrue(r is EngineErrorHandler.Recovery.Retry)
    }

    @Test
    fun `Hang recovery is Retry`() {
        val r = EngineErrorHandler.handle(EngineErrorHandler.EngineError.Hang(30_000))
        assertTrue(r is EngineErrorHandler.Recovery.Retry)
    }

    @Test
    fun `OutOfMemory recovery is Degrade`() {
        val r = EngineErrorHandler.handle(EngineErrorHandler.EngineError.OutOfMemory("heap"))
        assertTrue(r is EngineErrorHandler.Recovery.Degrade)
        assertTrue((r as EngineErrorHandler.Recovery.Degrade).userMessage.isNotBlank())
    }
}
