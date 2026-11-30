package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.audio.SoundEngine
import com.example.data.GameStorage
import com.example.data.PersistedProgress
import com.example.engine.GameEngine
import com.example.model.AppScreen
import com.example.model.CustomizationItem
import com.example.model.GameEvent
import com.example.model.GameHudState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = GameStorage(application)
    val soundEngine = SoundEngine()
    val engine = GameEngine()

    private val _progress = MutableStateFlow(storage.load())
    val progress: StateFlow<PersistedProgress> = _progress.asStateFlow()

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _hud = MutableStateFlow(
        GameHudState(bestScore = _progress.value.bestScore)
    )
    val hud: StateFlow<GameHudState> = _hud.asStateFlow()

    private var biomeBannerTimer = 0f

    init {
        soundEngine.setEnabled(_progress.value.soundEnabled)
    }

    fun onForegroundChanged(inForeground: Boolean) {
        soundEngine.onForegroundChanged(inForeground)
        if (!inForeground && _currentScreen.value == AppScreen.PLAYING && !_hud.value.isGameOver) {
            pauseGame()
        }
    }

    fun toggleSound() {
        val next = !_progress.value.soundEnabled
        storage.setSoundEnabled(next)
        _progress.update { it.copy(soundEnabled = next) }
        soundEngine.setEnabled(next)
        if (next) {
            soundEngine.playButtonClick()
        }
    }

    fun startNewGame() {
        soundEngine.playButtonClick()
        engine.reset()
        biomeBannerTimer = 2.4f
        _hud.value = GameHudState(
            score = 0,
            heightMeters = 0,
            coinsThisRun = 0,
            starsThisRun = 0,
            bestScore = _progress.value.bestScore,
            biome = engine.currentBiome,
            isPaused = false,
            isGameOver = false,
            isNewRecord = false,
            showDragHint = true,
            biomeBannerText = engine.currentBiome.title
        )
        _currentScreen.value = AppScreen.PLAYING
    }

    fun openCustomize() {
        soundEngine.playButtonClick()
        _currentScreen.value = AppScreen.CUSTOMIZE
    }

    fun returnToMenu() {
        soundEngine.playButtonClick()
        _hud.update { it.copy(isPaused = false, isGameOver = false) }
        _currentScreen.value = AppScreen.HOME
    }

    fun pauseGame() {
        if (_hud.value.isGameOver) return
        soundEngine.playButtonClick()
        _hud.update { it.copy(isPaused = true) }
    }

    fun resumeGame() {
        soundEngine.playButtonClick()
        _hud.update { it.copy(isPaused = false) }
    }

    fun onHorizontalDrag(deltaWorldX: Float) {
        if (_hud.value.isPaused || _hud.value.isGameOver) return
        engine.applyHorizontalDrag(deltaWorldX)
    }

    fun stepFrame(dtSeconds: Float, moveDir: Int, visibleWorldHeight: Float) {
        if (_currentScreen.value != AppScreen.PLAYING || _hud.value.isPaused || _hud.value.isGameOver) {
            return
        }

        val events = engine.update(
            rawDtSeconds = dtSeconds,
            moveDir = moveDir,
            visibleWorldHeight = visibleWorldHeight,
            loadout = _progress.value.loadout
        )

        var newBanner = _hud.value.biomeBannerText
        if (biomeBannerTimer > 0f) {
            biomeBannerTimer -= dtSeconds
            if (biomeBannerTimer <= 0f) {
                newBanner = null
            }
        }

        for (event in events) {
            when (event) {
                GameEvent.JUMP_NORMAL -> soundEngine.playJump()
                GameEvent.JUMP_ELASTIC -> soundEngine.playElasticJump()
                GameEvent.JUMP_MAGIC -> soundEngine.playMagicBoost()
                GameEvent.COLLECT_STAR -> soundEngine.playStarCollect()
                GameEvent.COLLECT_COIN -> soundEngine.playCoinCollect()
                GameEvent.COLLECT_SPECIAL -> soundEngine.playSpecialCollect()
                GameEvent.BIOME_CHANGED -> {
                    biomeBannerTimer = 2.6f
                    newBanner = engine.currentBiome.title
                    soundEngine.playSpecialCollect()
                }
                GameEvent.GAME_OVER -> {
                    soundEngine.playGameOver()
                    handleGameOver()
                    return
                }
            }
        }

        val score = engine.currentScore()
        _hud.update {
            it.copy(
                score = score,
                heightMeters = engine.currentHeightMeters(),
                coinsThisRun = engine.coinsCollected,
                starsThisRun = engine.starsCollected,
                biome = engine.currentBiome,
                showDragHint = engine.elapsedTime < 4.5f,
                biomeBannerText = newBanner
            )
        }
    }

    private fun handleGameOver() {
        val runScore = engine.currentScore()
        val runHeight = engine.currentHeightMeters()
        val runCoins = engine.coinsCollected
        val runStars = engine.starsCollected
        val prevBest = _progress.value.bestScore

        val updated = storage.saveRunResult(
            runScore = runScore,
            runHeightMeters = runHeight,
            runCoins = runCoins,
            runStars = runStars
        )
        _progress.value = updated
        _hud.update {
            it.copy(
                score = runScore,
                heightMeters = runHeight,
                coinsThisRun = runCoins,
                starsThisRun = runStars,
                bestScore = updated.bestScore,
                biome = engine.currentBiome,
                isGameOver = true,
                isNewRecord = runScore > prevBest && runScore > 0
            )
        }
    }

    fun selectOrPurchaseItem(item: CustomizationItem): Boolean {
        val wasUnlocked = item.id in _progress.value.unlockedIds
        val result = storage.unlockAndEquip(
            itemId = item.id,
            category = item.category,
            price = item.price
        )
        return if (result != null) {
            _progress.value = result
            if (!wasUnlocked) {
                soundEngine.playStarCollect()
            } else {
                soundEngine.playButtonClick()
            }
            true
        } else {
            false
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
