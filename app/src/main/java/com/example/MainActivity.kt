package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.UnicornCloudsTheme

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnicornCloudsTheme {
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> gameViewModel.onForegroundChanged(true)
                            Lifecycle.Event.ON_PAUSE -> gameViewModel.onForegroundChanged(false)
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                val screen by gameViewModel.currentScreen.collectAsStateWithLifecycle()
                val progress by gameViewModel.progress.collectAsStateWithLifecycle()
                val hud by gameViewModel.hud.collectAsStateWithLifecycle()

                Crossfade(
                    targetState = screen,
                    animationSpec = tween(240),
                    label = "screen_transition"
                ) { activeScreen ->
                    when (activeScreen) {
                        AppScreen.HOME -> HomeScreen(
                            progress = progress,
                            onPlayClick = { gameViewModel.startNewGame() },
                            onCustomizeClick = { gameViewModel.openCustomize() },
                            onToggleSound = { gameViewModel.toggleSound() }
                        )
                        AppScreen.PLAYING -> GameScreen(
                            viewModel = gameViewModel,
                            hud = hud,
                            loadout = progress.loadout,
                            soundEnabled = progress.soundEnabled,
                            totalCoins = progress.totalCoins
                        )
                        AppScreen.CUSTOMIZE -> CustomizeScreen(
                            progress = progress,
                            onSelectItem = { item -> gameViewModel.selectOrPurchaseItem(item) },
                            onBack = { gameViewModel.returnToMenu() }
                        )
                    }
                }
            }
        }
    }
}
