package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.CustomizationCatalog
import com.example.model.CustomizationCategory
import com.example.model.UnicornLoadout

data class PersistedProgress(
    val bestScore: Int = 0,
    val bestHeightMeters: Int = 0,
    val totalCoins: Int = 20, // Welcome coins so kids can try customizing quickly!
    val totalStars: Int = 0,
    val soundEnabled: Boolean = true,
    val unlockedIds: Set<String> = CustomizationCatalog.defaultUnlockedIds,
    val loadout: UnicornLoadout = UnicornLoadout()
)

class GameStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): PersistedProgress {
        val unlocked = prefs.getStringSet(KEY_UNLOCKED_IDS, null)?.toSet()
            ?: CustomizationCatalog.defaultUnlockedIds
        return PersistedProgress(
            bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
            bestHeightMeters = prefs.getInt(KEY_BEST_HEIGHT, 0),
            totalCoins = prefs.getInt(KEY_TOTAL_COINS, 20),
            totalStars = prefs.getInt(KEY_TOTAL_STARS, 0),
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            unlockedIds = unlocked + CustomizationCatalog.defaultUnlockedIds,
            loadout = UnicornLoadout(
                bodyId = prefs.getString(KEY_EQUIPPED_BODY, "body_snow") ?: "body_snow",
                maneId = prefs.getString(KEY_EQUIPPED_MANE, "mane_rainbow") ?: "mane_rainbow",
                hatId = prefs.getString(KEY_EQUIPPED_HAT, "hat_none") ?: "hat_none",
                wingsId = prefs.getString(KEY_EQUIPPED_WINGS, "wings_none") ?: "wings_none",
                trailId = prefs.getString(KEY_EQUIPPED_TRAIL, "trail_soft") ?: "trail_soft"
            )
        )
    }

    fun saveRunResult(
        runScore: Int,
        runHeightMeters: Int,
        runCoins: Int,
        runStars: Int
    ): PersistedProgress {
        val current = load()
        val newBestScore = maxOf(current.bestScore, runScore)
        val newBestHeight = maxOf(current.bestHeightMeters, runHeightMeters)
        val newTotalCoins = current.totalCoins + runCoins
        val newTotalStars = current.totalStars + runStars

        prefs.edit()
            .putInt(KEY_BEST_SCORE, newBestScore)
            .putInt(KEY_BEST_HEIGHT, newBestHeight)
            .putInt(KEY_TOTAL_COINS, newTotalCoins)
            .putInt(KEY_TOTAL_STARS, newTotalStars)
            .apply()

        return current.copy(
            bestScore = newBestScore,
            bestHeightMeters = newBestHeight,
            totalCoins = newTotalCoins,
            totalStars = newTotalStars
        )
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun unlockAndEquip(itemId: String, category: CustomizationCategory, price: Int): PersistedProgress? {
        val current = load()
        val alreadyUnlocked = itemId in current.unlockedIds
        if (!alreadyUnlocked && current.totalCoins < price) {
            return null
        }

        val updatedCoins = if (alreadyUnlocked) current.totalCoins else current.totalCoins - price
        val updatedUnlocked = current.unlockedIds + itemId
        val updatedLoadout = when (category) {
            CustomizationCategory.BODY -> current.loadout.copy(bodyId = itemId)
            CustomizationCategory.MANE -> current.loadout.copy(maneId = itemId)
            CustomizationCategory.HAT -> current.loadout.copy(hatId = itemId)
            CustomizationCategory.WINGS -> current.loadout.copy(wingsId = itemId)
            CustomizationCategory.TRAIL -> current.loadout.copy(trailId = itemId)
        }

        prefs.edit()
            .putInt(KEY_TOTAL_COINS, updatedCoins)
            .putStringSet(KEY_UNLOCKED_IDS, updatedUnlocked)
            .putString(KEY_EQUIPPED_BODY, updatedLoadout.bodyId)
            .putString(KEY_EQUIPPED_MANE, updatedLoadout.maneId)
            .putString(KEY_EQUIPPED_HAT, updatedLoadout.hatId)
            .putString(KEY_EQUIPPED_WINGS, updatedLoadout.wingsId)
            .putString(KEY_EQUIPPED_TRAIL, updatedLoadout.trailId)
            .apply()

        return current.copy(
            totalCoins = updatedCoins,
            unlockedIds = updatedUnlocked,
            loadout = updatedLoadout
        )
    }

    companion object {
        private const val PREFS_NAME = "unicorn_clouds_prefs"
        private const val KEY_BEST_SCORE = "best_score"
        private const val KEY_BEST_HEIGHT = "best_height"
        private const val KEY_TOTAL_COINS = "total_coins"
        private const val KEY_TOTAL_STARS = "total_stars"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_UNLOCKED_IDS = "unlocked_ids"
        private const val KEY_EQUIPPED_BODY = "equipped_body"
        private const val KEY_EQUIPPED_MANE = "equipped_mane"
        private const val KEY_EQUIPPED_HAT = "equipped_hat"
        private const val KEY_EQUIPPED_WINGS = "equipped_wings"
        private const val KEY_EQUIPPED_TRAIL = "equipped_trail"
    }
}
