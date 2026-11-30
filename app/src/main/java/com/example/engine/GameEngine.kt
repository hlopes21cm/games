package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.model.CloudPlatform
import com.example.model.CloudType
import com.example.model.CustomizationCatalog
import com.example.model.EnvironmentBiome
import com.example.model.FloatingPopup
import com.example.model.GameEvent
import com.example.model.Particle
import com.example.model.RewardItem
import com.example.model.RewardType
import com.example.model.TrailStyle
import com.example.model.UnicornLoadout
import com.example.model.UnicornPose
import com.example.model.UnicornState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class GameEngine(
    private val random: Random = Random.Default
) {
    companion object {
        const val WORLD_WIDTH = 420f
        const val GRAVITY = -1780f
        const val NORMAL_JUMP_VY = 940f
        const val ELASTIC_JUMP_VY = 1380f
        const val MAGIC_JUMP_VY = 1860f
        const val BOOST_REWARD_VY = 1920f
        const val RAINBOW_REWARD_VY = 1280f
        const val MAX_HORIZ_SPEED = 420f
        const val FOOT_HALF_WIDTH = 18f
        const val COLLECT_RADIUS = 38f
        const val UNICORN_CENTER_Y_OFFSET = 26f
    }

    var unicorn = UnicornState()
        private set

    val clouds = mutableListOf<CloudPlatform>()
    val rewards = mutableListOf<RewardItem>()
    val particles = mutableListOf<Particle>()
    val popups = mutableListOf<FloatingPopup>()

    var cameraBottomY: Float = 0f
        private set

    var maxAltitude: Float = 0f
        private set

    var bonusScore: Int = 0
        private set

    var coinsCollected: Int = 0
        private set

    var starsCollected: Int = 0
        private set

    var elapsedTime: Float = 0f
        private set

    var currentBiome: EnvironmentBiome = EnvironmentBiome.ENCHANTED_SKY
        private set

    var isGameOver: Boolean = false
        private set

    private var nextId = 1
    private var highestCloudY = 0f
    private var trailSpawnAccumulator = 0f
    private var lastCloudType = CloudType.NORMAL
    private var lastCloudX = WORLD_WIDTH / 2f

    init {
        reset()
    }

    fun reset() {
        clouds.clear()
        rewards.clear()
        particles.clear()
        popups.clear()
        nextId = 1
        cameraBottomY = 0f
        maxAltitude = 0f
        bonusScore = 0
        coinsCollected = 0
        starsCollected = 0
        elapsedTime = 0f
        currentBiome = EnvironmentBiome.ENCHANTED_SKY
        isGameOver = false
        trailSpawnAccumulator = 0f

        // Guaranteed starting cloud directly beneath the unicorn
        val startCloud = CloudPlatform(
            id = nextId++,
            x = WORLD_WIDTH / 2f,
            y = 95f,
            halfWidth = 64f,
            type = CloudType.NORMAL
        )
        clouds.add(startCloud)
        highestCloudY = startCloud.y
        lastCloudType = CloudType.NORMAL
        lastCloudX = startCloud.x

        unicorn = UnicornState(
            x = WORLD_WIDTH / 2f,
            y = startCloud.y,
            vx = 0f,
            vy = NORMAL_JUMP_VY,
            facingRight = true,
            squashX = 0.92f,
            squashY = 1.08f,
            pose = UnicornPose.JUMPING
        )

        generateCloudsUpTo(1200f)
    }

    fun currentScore(): Int = (maxAltitude * 0.6f).toInt() + bonusScore

    fun currentHeightMeters(): Int = (maxAltitude / 18f).toInt()

    fun applyHorizontalDrag(deltaWorldX: Float) {
        if (isGameOver) return
        val newX = wrapX(unicorn.x + deltaWorldX)
        unicorn = unicorn.copy(
            x = newX,
            facingRight = if (abs(deltaWorldX) > 0.25f) deltaWorldX > 0f else unicorn.facingRight
        )
    }

    fun update(
        rawDtSeconds: Float,
        moveDir: Int,
        visibleWorldHeight: Float,
        loadout: UnicornLoadout
    ): List<GameEvent> {
        if (isGameOver) return emptyList()

        val dt = rawDtSeconds.coerceIn(0.001f, 0.045f)
        elapsedTime += dt
        val events = mutableListOf<GameEvent>()

        // 1. Horizontal keyboard/button steering
        val targetVx = moveDir * MAX_HORIZ_SPEED
        val blend = (dt * 14f).coerceIn(0f, 1f)
        val nextVx = unicorn.vx + (targetVx - unicorn.vx) * blend
        var nextX = wrapX(unicorn.x + nextVx * dt)
        val facingRight = when {
            moveDir > 0 -> true
            moveDir < 0 -> false
            else -> unicorn.facingRight
        }

        // 2. Vertical physics
        val prevY = unicorn.y
        val nextVy = unicorn.vy + GRAVITY * dt
        val nextY = prevY + unicorn.vy * dt + 0.5f * GRAVITY * dt * dt

        // Recover squash/stretch gently back to 1.0
        val squashRecover = (dt * 10f).coerceIn(0f, 1f)
        var squashX = unicorn.squashX + (1f - unicorn.squashX) * squashRecover
        var squashY = unicorn.squashY + (1f - unicorn.squashY) * squashRecover
        var boostTimer = (unicorn.boostTimer - dt).coerceAtLeast(0f)

        var resolvedY = nextY
        var resolvedVy = nextVy

        // 3. Move platforms & animate clouds
        for (cloud in clouds) {
            if (cloud.type == CloudType.MOVING && !cloud.disappearing) {
                cloud.x += cloud.vx * dt
                val minX = cloud.halfWidth + 10f
                val maxX = WORLD_WIDTH - cloud.halfWidth - 10f
                if (cloud.x < minX) {
                    cloud.x = minX
                    cloud.vx = abs(cloud.vx)
                } else if (cloud.x > maxX) {
                    cloud.x = maxX
                    cloud.vx = -abs(cloud.vx)
                }
            }
            if (cloud.bounceAnim > 0f) {
                cloud.bounceAnim = (cloud.bounceAnim - dt * 4.5f).coerceAtLeast(0f)
            }
            if (cloud.disappearing) {
                cloud.alpha = (cloud.alpha - dt * 4f).coerceAtLeast(0f)
                if (cloud.alpha <= 0f) {
                    cloud.removed = true
                }
            }
        }
        clouds.removeAll { it.removed }

        // 4. Swept top-surface collision ONLY while descending (nextVy < 0f)
        if (resolvedVy < 0f) {
            for (cloud in clouds) {
                if (cloud.disappearing) continue
                val crossedFromAbove = prevY >= cloud.y - 7f && resolvedY <= cloud.y + 8f
                if (crossedFromAbove && horizontalOverlap(nextX, cloud.x, cloud.halfWidth)) {
                    resolvedY = cloud.y
                    resolvedVy = when (cloud.type) {
                        CloudType.ELASTIC -> {
                            events.add(GameEvent.JUMP_ELASTIC)
                            ELASTIC_JUMP_VY
                        }
                        CloudType.MAGIC -> {
                            boostTimer = 0.9f
                            events.add(GameEvent.JUMP_MAGIC)
                            MAGIC_JUMP_VY
                        }
                        else -> {
                            events.add(GameEvent.JUMP_NORMAL)
                            NORMAL_JUMP_VY
                        }
                    }
                    squashX = 1.09f
                    squashY = 0.91f
                    cloud.bounceAnim = 1f
                    if (cloud.type == CloudType.TEMPORARY) {
                        cloud.disappearing = true
                    }
                    emitLandingParticles(nextX, cloud.y, cloud.type)
                    break
                }
            }
        }

        // 5. Update unicorn altitude & pose
        if (resolvedY > maxAltitude) {
            maxAltitude = resolvedY
        }

        val pose = when {
            boostTimer > 0f -> UnicornPose.CELEBRATING
            resolvedVy >= 0f -> UnicornPose.JUMPING
            else -> UnicornPose.FALLING
        }

        unicorn = UnicornState(
            x = nextX,
            y = resolvedY,
            vx = nextVx,
            vy = resolvedVy,
            facingRight = facingRight,
            squashX = squashX,
            squashY = squashY,
            boostTimer = boostTimer,
            pose = pose
        )

        // 6. Camera smoothly tracks upward only
        val targetCamBottom = resolvedY - visibleWorldHeight * 0.45f
        if (targetCamBottom > cameraBottomY) {
            cameraBottomY = targetCamBottom
        }

        // 7. Collect rewards
        val unicornCenterY = resolvedY + UNICORN_CENTER_Y_OFFSET
        for (reward in rewards) {
            if (reward.collected) continue
            val bobY = reward.baseY + sin(elapsedTime * 3.5f + reward.phase) * 5f
            val dx = shortestWrappedDx(nextX, reward.x)
            val dy = unicornCenterY - bobY
            if (dx * dx + dy * dy <= COLLECT_RADIUS * COLLECT_RADIUS) {
                reward.collected = true
                bonusScore += reward.type.scoreBonus
                coinsCollected += reward.type.coinValue
                starsCollected += reward.type.starValue

                when (reward.type) {
                    RewardType.STAR -> events.add(GameEvent.COLLECT_STAR)
                    RewardType.COIN -> events.add(GameEvent.COLLECT_COIN)
                    RewardType.CRYSTAL -> events.add(GameEvent.COLLECT_SPECIAL)
                    RewardType.BOOST -> {
                        unicorn = unicorn.copy(
                            vy = maxOf(unicorn.vy, BOOST_REWARD_VY),
                            boostTimer = 1.15f,
                            pose = UnicornPose.CELEBRATING
                        )
                        events.add(GameEvent.JUMP_MAGIC)
                    }
                    RewardType.RAINBOW -> {
                        unicorn = unicorn.copy(
                            vy = maxOf(unicorn.vy, RAINBOW_REWARD_VY),
                            boostTimer = 0.65f,
                            pose = UnicornPose.CELEBRATING
                        )
                        events.add(GameEvent.COLLECT_SPECIAL)
                    }
                }

                emitRewardBurst(reward.x, bobY, reward.type)
                popups.add(
                    FloatingPopup(
                        x = reward.x,
                        y = bobY + 18f,
                        text = reward.type.label,
                        color = popupColorFor(reward.type),
                        life = 0.95f
                    )
                )
            }
        }
        rewards.removeAll { it.collected || it.baseY < cameraBottomY - 120f }

        // 8. Check biome progression
        val newBiome = EnvironmentBiome.forScore(currentScore())
        if (newBiome != currentBiome) {
            currentBiome = newBiome
            events.add(GameEvent.BIOME_CHANGED)
        }

        // 9. Generate new clouds above viewport & cull old clouds below
        generateCloudsUpTo(cameraBottomY + visibleWorldHeight + 480f)
        clouds.removeAll { it.y < cameraBottomY - 120f }

        // 10. Emit unicorn magic trail particles
        emitTrailParticles(dt, loadout)

        // 11. Update particles and popups
        updateParticlesAndPopups(dt)

        // 12. Check Game Over (fell below camera bottom)
        if (resolvedY < cameraBottomY - 68f) {
            isGameOver = true
            unicorn = unicorn.copy(pose = UnicornPose.OOPS)
            events.add(GameEvent.GAME_OVER)
        }

        return events
    }

    private fun generateCloudsUpTo(targetY: Float) {
        while (highestCloudY < targetY) {
            val difficulty = (highestCloudY / 11000f).coerceIn(0f, 1f)
            val minGap = 58f + difficulty * 32f
            val maxGap = 128f + difficulty * 66f // Always <= 194f < max jump height (248f)
            val gapY = minGap + random.nextFloat() * (maxGap - minGap)
            val nextY = highestCloudY + gapY

            val halfWidth = 49f - difficulty * 11f
            val type = pickCloudType(currentScore(), gapY)

            // Pick horizontal X ensuring no impossible horizontal edge bias
            val minX = halfWidth + 14f
            val maxX = WORLD_WIDTH - halfWidth - 14f
            var nextX = minX + random.nextFloat() * (maxX - minX)

            // Gently avoid placing right on top of previous cloud if gap is small
            if (gapY < 80f && abs(nextX - lastCloudX) < 60f) {
                nextX = if (lastCloudX > WORLD_WIDTH / 2f) {
                    minX + random.nextFloat() * ((WORLD_WIDTH * 0.45f) - minX).coerceAtLeast(10f)
                } else {
                    (WORLD_WIDTH * 0.55f) + random.nextFloat() * (maxX - WORLD_WIDTH * 0.55f).coerceAtLeast(10f)
                }
            }

            val speed = if (type == CloudType.MOVING) {
                val baseSpeed = 58f + difficulty * 95f
                if (random.nextBoolean()) baseSpeed else -baseSpeed
            } else 0f

            val cloud = CloudPlatform(
                id = nextId++,
                x = nextX.coerceIn(minX, maxX),
                y = nextY,
                halfWidth = halfWidth,
                type = type,
                vx = speed
            )
            clouds.add(cloud)

            // If we spawned a TEMPORARY cloud with a tall gap, add a helper normal cloud on the other side
            if (type == CloudType.TEMPORARY && gapY > 145f) {
                val helperX = if (cloud.x > WORLD_WIDTH / 2f) {
                    minX + random.nextFloat() * 110f
                } else {
                    maxX - random.nextFloat() * 110f
                }.coerceIn(minX, maxX)
                clouds.add(
                    CloudPlatform(
                        id = nextId++,
                        x = helperX,
                        y = nextY - 26f,
                        halfWidth = halfWidth,
                        type = CloudType.NORMAL
                    )
                )
            }

            // Spawn collectible rewards above clouds!
            maybeSpawnReward(cloud, difficulty)

            highestCloudY = nextY
            lastCloudType = type
            lastCloudX = cloud.x
        }
    }

    private fun pickCloudType(score: Int, gapY: Float): CloudType {
        val roll = random.nextFloat()
        return when {
            score < 350 -> when {
                roll < 0.78f -> CloudType.NORMAL
                roll < 0.90f -> CloudType.ELASTIC
                else -> CloudType.MOVING
            }
            score < 1400 -> when {
                roll < 0.54f -> CloudType.NORMAL
                roll < 0.75f -> CloudType.MOVING
                roll < 0.88f -> CloudType.ELASTIC
                roll < 0.94f && lastCloudType != CloudType.TEMPORARY && gapY < 165f -> CloudType.TEMPORARY
                else -> CloudType.MAGIC
            }
            else -> when {
                roll < 0.38f -> CloudType.NORMAL
                roll < 0.67f -> CloudType.MOVING
                roll < 0.80f -> CloudType.ELASTIC
                roll < 0.93f && lastCloudType != CloudType.TEMPORARY -> CloudType.TEMPORARY
                else -> CloudType.MAGIC
            }
        }
    }

    private fun maybeSpawnReward(cloud: CloudPlatform, difficulty: Float) {
        if (cloud.type == CloudType.TEMPORARY || cloud.type == CloudType.MAGIC) return
        val spawnChance = 0.42f + difficulty * 0.08f
        if (random.nextFloat() > spawnChance) return

        val roll = random.nextFloat()
        val type = when {
            roll < 0.44f -> RewardType.COIN
            roll < 0.78f -> RewardType.STAR
            roll < 0.89f -> RewardType.CRYSTAL
            roll < 0.96f -> RewardType.RAINBOW
            else -> RewardType.BOOST
        }

        rewards.add(
            RewardItem(
                id = nextId++,
                x = cloud.x.coerceIn(32f, WORLD_WIDTH - 32f),
                baseY = cloud.y + 42f,
                type = type,
                phase = random.nextFloat() * (2f * PI.toFloat())
            )
        )
    }

    private fun horizontalOverlap(unicornX: Float, cloudX: Float, cloudHalfW: Float): Boolean {
        val threshold = cloudHalfW + FOOT_HALF_WIDTH
        if (abs(unicornX - cloudX) <= threshold) return true
        // Screen-wrap edge fairness
        if (abs((unicornX + WORLD_WIDTH) - cloudX) <= threshold) return true
        if (abs((unicornX - WORLD_WIDTH) - cloudX) <= threshold) return true
        return false
    }

    private fun shortestWrappedDx(x1: Float, x2: Float): Float {
        var dx = x1 - x2
        if (dx > WORLD_WIDTH / 2f) dx -= WORLD_WIDTH
        if (dx < -WORLD_WIDTH / 2f) dx += WORLD_WIDTH
        return dx
    }

    private fun wrapX(x: Float): Float {
        var wrapped = x % WORLD_WIDTH
        if (wrapped < 0f) wrapped += WORLD_WIDTH
        return wrapped
    }

    private fun emitLandingParticles(x: Float, y: Float, type: CloudType) {
        val baseColor = when (type) {
            CloudType.NORMAL -> Color(0xFFFFFFFF)
            CloudType.MOVING -> Color(0xFF8BF3DF)
            CloudType.ELASTIC -> Color(0xFFFF8EC6)
            CloudType.TEMPORARY -> Color(0xFFD8C2FF)
            CloudType.MAGIC -> Color(0xFFFFE066)
        }
        val count = if (type == CloudType.MAGIC || type == CloudType.ELASTIC) 14 else 8
        repeat(count) {
            val angle = random.nextFloat() * PI.toFloat()
            val speed = 45f + random.nextFloat() * 110f
            particles.add(
                Particle(
                    x = x + (random.nextFloat() - 0.5f) * 26f,
                    y = y + 4f,
                    vx = cos(angle) * speed * (if (random.nextBoolean()) 1f else -1f),
                    vy = sin(angle) * speed * 0.7f,
                    radius = 3.5f + random.nextFloat() * 4f,
                    color = baseColor,
                    life = 0.45f,
                    maxLife = 0.45f,
                    isStar = type == CloudType.MAGIC
                )
            )
        }
    }

    private fun emitRewardBurst(x: Float, y: Float, type: RewardType) {
        val colors = when (type) {
            RewardType.STAR -> listOf(Color(0xFFFFD84D), Color(0xFFFFF3B0))
            RewardType.COIN -> listOf(Color(0xFFFFC93C), Color(0xFFFF9F1C))
            RewardType.CRYSTAL -> listOf(Color(0xFF4CC9F0), Color(0xFFF72585))
            RewardType.BOOST -> listOf(Color(0xFFFF6FAE), Color(0xFFFFD84D), Color(0xFF64DFDF))
            RewardType.RAINBOW -> listOf(
                Color(0xFFFF6B9D),
                Color(0xFFFFC93C),
                Color(0xFF6BCB77),
                Color(0xFF4D96FF)
            )
        }
        repeat(14) { i ->
            val angle = (i.toFloat() / 14f) * (2f * PI.toFloat())
            val speed = 70f + random.nextFloat() * 90f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    radius = 4f + random.nextFloat() * 3.5f,
                    color = colors[i % colors.size],
                    life = 0.55f,
                    maxLife = 0.55f,
                    isStar = true
                )
            )
        }
    }

    private fun emitTrailParticles(dt: Float, loadout: UnicornLoadout) {
        val trail = CustomizationCatalog.resolveTrail(loadout.trailId)
        val interval = if (unicorn.boostTimer > 0f) 0.018f else 0.045f
        trailSpawnAccumulator += dt
        if (trailSpawnAccumulator < interval) return
        trailSpawnAccumulator = 0f

        val color = trail.colors[random.nextInt(trail.colors.size)]
        val isStar = trail.style == TrailStyle.STAR_DUST ||
            trail.style == TrailStyle.GALAXY_COMET ||
            unicorn.boostTimer > 0f
        particles.add(
            Particle(
                x = unicorn.x + (random.nextFloat() - 0.5f) * 18f,
                y = unicorn.y + 10f,
                vx = (random.nextFloat() - 0.5f) * 28f,
                vy = -30f - random.nextFloat() * 40f,
                radius = if (unicorn.boostTimer > 0f) 5.5f else 3.8f,
                color = color,
                life = 0.42f,
                maxLife = 0.42f,
                isStar = isStar
            )
        )
    }

    private fun updateParticlesAndPopups(dt: Float) {
        for (p in particles) {
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt
        }
        particles.removeAll { it.life <= 0f }

        for (pop in popups) {
            pop.y += 42f * dt
            pop.life -= dt
        }
        popups.removeAll { it.life <= 0f }
    }

    private fun popupColorFor(type: RewardType): Color = when (type) {
        RewardType.STAR -> Color(0xFFFFD84D)
        RewardType.COIN -> Color(0xFFFFB703)
        RewardType.CRYSTAL -> Color(0xFF4CC9F0)
        RewardType.BOOST -> Color(0xFFFF5D9E)
        RewardType.RAINBOW -> Color(0xFFB5179E)
    }
}
