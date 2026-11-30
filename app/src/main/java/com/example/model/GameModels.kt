package com.example.model

import androidx.compose.ui.graphics.Color

enum class AppScreen {
    HOME,
    PLAYING,
    CUSTOMIZE
}

enum class CloudType {
    NORMAL,
    MOVING,
    ELASTIC,
    TEMPORARY,
    MAGIC
}

enum class RewardType(
    val scoreBonus: Int,
    val coinValue: Int,
    val starValue: Int,
    val label: String
) {
    STAR(scoreBonus = 25, coinValue = 0, starValue = 1, label = "+25 ★"),
    COIN(scoreBonus = 10, coinValue = 1, starValue = 0, label = "+1 Moeda"),
    CRYSTAL(scoreBonus = 60, coinValue = 3, starValue = 1, label = "+60 💎"),
    BOOST(scoreBonus = 80, coinValue = 1, starValue = 0, label = "TURBO!"),
    RAINBOW(scoreBonus = 120, coinValue = 5, starValue = 2, label = "+120 🌈")
}

enum class EnvironmentBiome(
    val title: String,
    val minScore: Int,
    val skyTop: Color,
    val skyBottom: Color,
    val accentColor: Color,
    val isNightSky: Boolean
) {
    ENCHANTED_SKY(
        title = "Céu Encantado",
        minScore = 0,
        skyTop = Color(0xFF63BEFF),
        skyBottom = Color(0xFFDFF4FF),
        accentColor = Color(0xFFFFD86B),
        isNightSky = false
    ),
    RAINBOW_KINGDOM(
        title = "Reino dos Arco-Íris",
        minScore = 900,
        skyTop = Color(0xFF9F8CFF),
        skyBottom = Color(0xFFFFD6EC),
        accentColor = Color(0xFFFF86C8),
        isNightSky = false
    ),
    STAR_KINGDOM(
        title = "Reino das Estrelas",
        minScore = 2200,
        skyTop = Color(0xFF3E3A8E),
        skyBottom = Color(0xFFA28BFF),
        accentColor = Color(0xFFFFE066),
        isNightSky = true
    ),
    MOON_KINGDOM(
        title = "Reino da Lua",
        minScore = 4000,
        skyTop = Color(0xFF1E2258),
        skyBottom = Color(0xFF655DBB),
        accentColor = Color(0xFFF6F0B2),
        isNightSky = true
    ),
    MAGIC_GALAXY(
        title = "Galáxia Mágica",
        minScore = 6200,
        skyTop = Color(0xFF140D33),
        skyBottom = Color(0xFF7B2CBF),
        accentColor = Color(0xFF64DFDF),
        isNightSky = true
    );

    companion object {
        fun forScore(score: Int): EnvironmentBiome {
            return entries.lastOrNull { score >= it.minScore } ?: ENCHANTED_SKY
        }
    }
}

enum class UnicornPose {
    JUMPING,
    FALLING,
    CELEBRATING,
    OOPS
}

data class UnicornState(
    val x: Float = 210f,
    val y: Float = 96f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facingRight: Boolean = true,
    val squashX: Float = 1f,
    val squashY: Float = 1f,
    val boostTimer: Float = 0f,
    val pose: UnicornPose = UnicornPose.JUMPING
)

data class CloudPlatform(
    val id: Int,
    var x: Float,
    val y: Float,
    val halfWidth: Float,
    val type: CloudType,
    var vx: Float = 0f,
    var bounceAnim: Float = 0f,
    var disappearing: Boolean = false,
    var alpha: Float = 1f,
    var removed: Boolean = false
)

data class RewardItem(
    val id: Int,
    val x: Float,
    val baseY: Float,
    val type: RewardType,
    val phase: Float = 0f,
    var collected: Boolean = false
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var color: Color,
    var life: Float,
    val maxLife: Float,
    val isStar: Boolean = false
)

data class FloatingPopup(
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    var life: Float,
    val maxLife: Float = 0.95f
)

enum class GameEvent {
    JUMP_NORMAL,
    JUMP_ELASTIC,
    JUMP_MAGIC,
    COLLECT_STAR,
    COLLECT_COIN,
    COLLECT_SPECIAL,
    BIOME_CHANGED,
    GAME_OVER
}

data class GameHudState(
    val score: Int = 0,
    val heightMeters: Int = 0,
    val coinsThisRun: Int = 0,
    val starsThisRun: Int = 0,
    val bestScore: Int = 0,
    val biome: EnvironmentBiome = EnvironmentBiome.ENCHANTED_SKY,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val isNewRecord: Boolean = false,
    val showDragHint: Boolean = true,
    val biomeBannerText: String? = null
)
