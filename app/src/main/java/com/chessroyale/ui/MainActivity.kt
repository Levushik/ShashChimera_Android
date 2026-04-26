package com.chessroyale.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.chessroyale.R
import com.chessroyale.databinding.ActivityMainBinding
import com.chessroyale.engine.DualEngineController
import com.chessroyale.engine.EngineManager
import com.chessroyale.engine.EngineService
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * MainActivity — единственная Activity. Хостит Navigation Component с 5 табами.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    @Inject lateinit var dualEngine: DualEngineController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        observeEngineState()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNav.setupWithNavController(navController)
    }

    private fun observeEngineState() {
        // Показываем пользователю если движок упал
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dualEngine.senseiState.collect { state ->
                    if (state is EngineManager.State.Error) {
                        Snackbar.make(binding.root, "Sensei: ${state.reason}", Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dualEngine.analysisState.collect { state ->
                    if (state is EngineManager.State.Error) {
                        Snackbar.make(binding.root, "Analysis engine: ${state.reason}", Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // Фоновый анализ — управляется настройкой; по умолчанию останавливаем расчёт
        val backgroundEnabled = false  // TODO: читать из EngineSettingsStore
        if (!backgroundEnabled) {
            dualEngine.pause()
        } else {
            startForegroundService(Intent(this, EngineService::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        dualEngine.resume()
        stopService(Intent(this, EngineService::class.java))
    }

    override fun onDestroy() {
        dualEngine.destroy()
        super.onDestroy()
    }
}
