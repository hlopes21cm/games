package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameStorage
import com.example.engine.GameEngine
import com.example.model.CloudType
import com.example.model.CustomizationCategory
import com.example.model.GameEvent
import com.example.model.UnicornLoadout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GameEngineAndStorageTest {

    @Test
    fun `unicorn starts jumping automatically and climbs upward`() {
        val engine = GameEngine(Random(42))
        val initialY = engine.unicorn.y
        assertTrue(engine.unicorn.vy > 0f)

        val loadout = UnicornLoadout()
        repeat(15) {
            engine.update(0.016f, moveDir = 0, visibleWorldHeight = 760f, loadout = loadout)
        }
        assertTrue(engine.unicorn.y > initialY)
        assertTrue(engine.currentScore() > 0)
    }

    @Test
    fun `unicorn only bounces when descending onto top surface not from below`() {
        val engine = GameEngine(Random(7))
        val loadout = UnicornLoadout()

        // Find a cloud above the unicorn while unicorn is rising
        val upperCloud = engine.clouds.first { it.y > engine.unicorn.y + 40f }
        // Place unicorn directly below the upper cloud moving UPWARD
        engine.applyHorizontalDrag(upperCloud.x - engine.unicorn.x)
        var hitFromBelow = false
        for (step in 1..40) {
            val events = engine.update(0.016f, 0, 760f, loadout)
            if (engine.unicorn.vy > 0f && events.any {
                    it == GameEvent.JUMP_NORMAL || it == GameEvent.JUMP_ELASTIC || it == GameEvent.JUMP_MAGIC
                }
            ) {
                // Verify we did not bounce before peaking
                if (engine.unicorn.y < upperCloud.y - 10f) {
                    hitFromBelow = true
                }
            }
        }
        assertFalse(hitFromBelow)
    }

    @Test
    fun `horizontal drag wraps smoothly across screen edges`() {
        val engine = GameEngine(Random(1))
        val startX = engine.unicorn.x
        engine.applyHorizontalDrag(-startX - 15f)
        assertTrue(engine.unicorn.x in (GameEngine.WORLD_WIDTH - 20f)..GameEngine.WORLD_WIDTH)

        engine.applyHorizontalDrag(30f)
        assertTrue(engine.unicorn.x in 0f..25f)
    }

    @Test
    fun `generated clouds always stay within reachable jump height`() {
        val engine = GameEngine(Random(123))
        val maxNormalJump = (GameEngine.NORMAL_JUMP_VY * GameEngine.NORMAL_JUMP_VY) /
            (2f * kotlin.math.abs(GameEngine.GRAVITY))

        val sorted = engine.clouds.sortedBy { it.y }
        for (i in 1 until sorted.size) {
            val gap = sorted[i].y - sorted[i - 1].y
            assertTrue("Cloud gap $gap exceeded safe jump height $maxNormalJump", gap < maxNormalJump)
        }
    }

    @Test
    fun `falling below camera bottom triggers game over`() {
        val engine = GameEngine(Random(9))
        val loadout = UnicornLoadout()
        // Move unicorn far away from start cloud so it falls past bottom
        engine.applyHorizontalDrag(180f)
        var gameOver = false
        for (i in 0 until 240) {
            val events = engine.update(0.016f, 0, 760f, loadout)
            if (GameEvent.GAME_OVER in events) {
                gameOver = true
                break
            }
        }
        assertTrue(gameOver)
        assertTrue(engine.isGameOver)
    }

    @Test
    fun `local storage persists best score, coins, and unlocked customization across restarts`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage1 = GameStorage(context)

        val afterRun = storage1.saveRunResult(runScore = 850, runHeightMeters = 62, runCoins = 30, runStars = 7)
        assertEquals(850, afterRun.bestScore)
        assertEquals(50, afterRun.totalCoins) // 20 initial + 30 run

        val equipped = storage1.unlockAndEquip("hat_crown", CustomizationCategory.HAT, price = 40)
        assertNotNull(equipped)
        assertEquals(10, equipped!!.totalCoins)
        assertEquals("hat_crown", equipped.loadout.hatId)

        // Insufficient funds check
        val tooExpensive = storage1.unlockAndEquip("wings_cosmic", CustomizationCategory.WINGS, price = 85)
        assertNull(tooExpensive)

        // Simulate app restart with fresh GameStorage instance
        val storage2 = GameStorage(context)
        val reloaded = storage2.load()
        assertEquals(850, reloaded.bestScore)
        assertEquals(10, reloaded.totalCoins)
        assertTrue("hat_crown" in reloaded.unlockedIds)
        assertEquals("hat_crown", reloaded.loadout.hatId)
    }
}
