package com.chessroyale.engine

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * EngineBootstrapper — extracts non-engine assets (NNUE, avatars) from APK on first run.
 * Engine binaries live in jniLibs and are installed by Android to nativeLibraryDir automatically.
 */
@Singleton
class EngineBootstrapper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: EngineSettingsStore
) {
    companion object {
        private const val TAG = "EngineBootstrapper"
        private const val CURRENT_VERSION = "4.0"  // bumped: engines moved to jniLibs

        const val ALEXANDER_BINARY  = "libalexander.so"
        const val SHASHCHESS_BINARY = "libshashchess.so"
        const val NNUE_FILE         = "nn-37f18f62d772.nnue"
    }

    /**
     * setup — extract assets (NNUE, avatars) on first run. Skips if version unchanged.
     * Engines are installed by Android from jniLibs; no extraction needed here.
     */
    fun setup() {
        if (settings.assetVersion == CURRENT_VERSION) {
            Log.d(TAG, "Assets up to date ($CURRENT_VERSION), skip extraction")
            return
        }
        Log.i(TAG, "Extracting assets version $CURRENT_VERSION...")
        extractNetworks()
        extractAvatars()
        createProfilesDir()
        settings.assetVersion = CURRENT_VERSION
        Log.i(TAG, "Asset extraction done")
    }

    /** Path to an engine binary installed by Android from jniLibs. */
    fun enginePath(binaryName: String): String =
        File(context.applicationInfo.nativeLibraryDir, binaryName).absolutePath

    fun nnuePath(): String = File(context.filesDir, "networks/$NNUE_FILE").absolutePath
    // ── Private ──────────────────────────────────────────────────────────────

    private fun extractNetworks() {
        val destDir = File(context.filesDir, "networks").also { it.mkdirs() }
        extractAsset("networks/$NNUE_FILE", File(destDir, NNUE_FILE))
    }

    private fun extractAvatars() {
        val destDir = File(context.filesDir, "avatars").also { it.mkdirs() }
        val avatarAssets = try {
            context.assets.list("avatars") ?: emptyArray()
        } catch (e: Exception) {
            Log.w(TAG, "No avatars in assets: ${e.message}")
            emptyArray()
        }
        avatarAssets.forEach { name ->
            extractAsset("avatars/$name", File(destDir, name))
        }
        Log.d(TAG, "Avatars extracted: ${avatarAssets.size}")
    }

    private fun createProfilesDir() {
        File(context.filesDir, "profiles").mkdirs()
    }

    private fun extractAsset(assetPath: String, dest: File): Boolean {
        return try {
            context.assets.open(assetPath).use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "Asset not found, skipping: $assetPath")
            false
        }
    }
}
