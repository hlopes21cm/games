package com.example.ui.canvas

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.engine.GameEngine
import com.example.model.CloudPlatform
import com.example.model.CloudType
import com.example.model.EnvironmentBiome
import com.example.model.FloatingPopup
import com.example.model.Particle
import com.example.model.RewardItem
import com.example.model.RewardType
import com.example.model.UnicornLoadout
import com.example.ui.canvas.UnicornPainter.drawStarShape
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object GameCanvasRenderer {

    private val popupTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val popupStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        style = Paint.Style.STROKE
        color = android.graphics.Color.WHITE
    }

    fun drawWorld(
        scope: DrawScope,
        engine: GameEngine,
        loadout: UnicornLoadout
    ) {
        val w = scope.size.width
        val h = scope.size.height
        if (w <= 0f || h <= 0f) return

        val unitScale = w / GameEngine.WORLD_WIDTH
        val visibleWorldHeight = h / unitScale
        val camY = engine.cameraBottomY
        val time = engine.elapsedTime
        val score = engine.currentScore()

        fun worldToScreenY(worldY: Float): Float = h - (worldY - camY) * unitScale

        // 1. Sky Background with smooth biome interpolation
        drawBiomeSky(scope, w, h, camY, time, score, unitScale)

        // 2. Clouds
        for (cloud in engine.clouds) {
            val screenY = worldToScreenY(cloud.y)
            if (screenY < -80f || screenY > h + 80f) continue
            drawCloudPlatform(scope, cloud, cloud.x * unitScale, screenY, unitScale, time)
        }

        // 3. Collectibles
        for (reward in engine.rewards) {
            if (reward.collected) continue
            val bobY = reward.baseY + sin(time * 3.5f + reward.phase) * 5f
            val screenY = worldToScreenY(bobY)
            if (screenY < -60f || screenY > h + 60f) continue
            drawRewardItem(scope, reward, reward.x * unitScale, screenY, unitScale, time)
        }

        // 4. Particles
        for (p in engine.particles) {
            val screenY = worldToScreenY(p.y)
            if (screenY < -40f || screenY > h + 40f) continue
            drawParticle(scope, p, p.x * unitScale, screenY, unitScale)
        }

        // 5. Unicorn (including smooth edge-wrap twin when crossing screen border)
        val u = engine.unicorn
        val unicornScreenY = worldToScreenY(u.y)
        UnicornPainter.drawUnicorn(
            scope = scope,
            centerX = u.x * unitScale,
            feetY = unicornScreenY,
            unitScale = unitScale,
            facingRight = u.facingRight,
            squashX = u.squashX,
            squashY = u.squashY,
            pose = u.pose,
            animTime = time,
            loadout = loadout
        )
        if (u.x < 36f) {
            UnicornPainter.drawUnicorn(
                scope = scope,
                centerX = (u.x + GameEngine.WORLD_WIDTH) * unitScale,
                feetY = unicornScreenY,
                unitScale = unitScale,
                facingRight = u.facingRight,
                squashX = u.squashX,
                squashY = u.squashY,
                pose = u.pose,
                animTime = time,
                loadout = loadout
            )
        } else if (u.x > GameEngine.WORLD_WIDTH - 36f) {
            UnicornPainter.drawUnicorn(
                scope = scope,
                centerX = (u.x - GameEngine.WORLD_WIDTH) * unitScale,
                feetY = unicornScreenY,
                unitScale = unitScale,
                facingRight = u.facingRight,
                squashX = u.squashX,
                squashY = u.squashY,
                pose = u.pose,
                animTime = time,
                loadout = loadout
            )
        }

        // 6. Floating score popups
        for (popup in engine.popups) {
            drawPopup(scope, popup, popup.x * unitScale, worldToScreenY(popup.y), unitScale)
        }
    }

    fun drawBiomeSky(
        scope: DrawScope,
        w: Float,
        h: Float,
        camY: Float,
        time: Float,
        score: Int,
        unitScale: Float
    ) {
        val biomes = EnvironmentBiome.entries
        var currentIdx = 0
        for (i in biomes.indices) {
            if (score >= biomes[i].minScore) currentIdx = i
        }
        val curr = biomes[currentIdx]
        val next = biomes[(currentIdx + 1).coerceAtMost(biomes.lastIndex)]
        val blend = if (curr == next) 0f else {
            val span = (next.minScore - curr.minScore).coerceAtLeast(1)
            val progress = ((score - curr.minScore).toFloat() / span).coerceIn(0f, 1f)
            ((progress - 0.65f) / 0.35f).coerceIn(0f, 1f)
        }

        val topColor = lerp(curr.skyTop, next.skyTop, blend)
        val bottomColor = lerp(curr.skyBottom, next.skyBottom, blend)

        scope.drawRect(
            brush = Brush.verticalGradient(colors = listOf(topColor, bottomColor)),
            size = Size(w, h)
        )

        // Distant decorative rainbow arc (Enchanted Sky & Rainbow Kingdom)
        if (currentIdx <= 1) {
            val rainbowAlpha = if (currentIdx == 0) 0.28f else 0.42f
            val arcCenter = Offset(w * 0.5f, h * 0.42f + (camY * 0.04f * unitScale) % (h * 0.5f))
            val rainbowBands = listOf(
                Color(0xFFFF7EB6),
                Color(0xFFFFC168),
                Color(0xFFFFEC70),
                Color(0xFF7BE495),
                Color(0xFF72C6FF),
                Color(0xFFC084FC)
            )
            rainbowBands.forEachIndexed { idx, bandColor ->
                val radius = w * (0.48f - idx * 0.032f)
                scope.drawArc(
                    color = bandColor.copy(alpha = rainbowAlpha),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(arcCenter.x - radius, arcCenter.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                )
            }
        }

        // Twinkling stars in Star, Moon, and Galaxy biomes
        if (currentIdx >= 2 || (currentIdx == 1 && blend > 0.2f)) {
            val starAlphaBase = if (currentIdx >= 2) 0.85f else blend
            for (i in 0 until 26) {
                val sx = ((i * 73 + 29) % 100) / 100f * w
                val rawY = ((i * 137 + 53) % 100) / 100f * h
                val sy = (rawY + camY * 0.12f * unitScale) % h
                val twinkle = (0.45f + 0.55f * sin(time * 2.5f + i * 1.1f)) * starAlphaBase
                val r = (2.2f + (i % 3) * 1.4f) * unitScale
                scope.drawStarShape(
                    center = Offset(sx, sy),
                    outerRadius = r,
                    color = Color(0xFFFFF3B0).copy(alpha = twinkle)
                )
            }
        }

        // Glowing Moon in Moon Kingdom & Galaxy
        if (currentIdx >= 3) {
            val moonCenter = Offset(w * 0.76f, h * 0.22f)
            val moonR = 36f * unitScale
            scope.drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66FFF5BA), Color.Transparent),
                    center = moonCenter,
                    radius = moonR * 2.1f
                ),
                radius = moonR * 2.1f,
                center = moonCenter
            )
            scope.drawCircle(
                color = Color(0xFFFFF6C9),
                radius = moonR,
                center = moonCenter
            )
            scope.drawCircle(
                color = Color(0xFFEBDCA0),
                radius = moonR * 0.22f,
                center = Offset(moonCenter.x - moonR * 0.3f, moonCenter.y - moonR * 0.15f)
            )
            scope.drawCircle(
                color = Color(0xFFEBDCA0),
                radius = moonR * 0.14f,
                center = Offset(moonCenter.x + moonR * 0.25f, moonCenter.y + moonR * 0.28f)
            )
        }

        // Cosmic nebula swirls in Magic Galaxy
        if (currentIdx == 4) {
            val nebulaPos = Offset(w * 0.28f, h * 0.35f)
            scope.drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FF6FAE), Color(0x2264DFDF), Color.Transparent),
                    center = nebulaPos,
                    radius = w * 0.42f
                ),
                radius = w * 0.42f,
                center = nebulaPos
            )
        }

        // Soft parallax background clouds
        val cloudTint = if (curr.isNightSky) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.48f)
        for (i in 0 until 5) {
            val cx = (((i * 110f) + time * (6f + i * 2f)) % (w + 140f)) - 70f
            val cy = ((i * h * 0.23f + camY * 0.18f * unitScale) % (h + 100f)) - 40f
            drawDecorativeFluffyCloud(scope, cx, cy, 34f * unitScale, cloudTint)
        }
    }

    private fun drawDecorativeFluffyCloud(
        scope: DrawScope,
        cx: Float,
        cy: Float,
        halfW: Float,
        color: Color
    ) {
        scope.drawCircle(color = color, radius = halfW * 0.46f, center = Offset(cx - halfW * 0.45f, cy))
        scope.drawCircle(color = color, radius = halfW * 0.62f, center = Offset(cx, cy - halfW * 0.16f))
        scope.drawCircle(color = color, radius = halfW * 0.44f, center = Offset(cx + halfW * 0.46f, cy))
        scope.drawRoundRect(
            color = color,
            topLeft = Offset(cx - halfW * 0.78f, cy - halfW * 0.15f),
            size = Size(halfW * 1.56f, halfW * 0.56f),
            cornerRadius = CornerRadius(halfW * 0.28f, halfW * 0.28f)
        )
    }

    private fun drawCloudPlatform(
        scope: DrawScope,
        cloud: CloudPlatform,
        cx: Float,
        topY: Float,
        unitScale: Float,
        time: Float
    ) {
        val hw = cloud.halfWidth * unitScale
        val bounceY = sin(cloud.bounceAnim * PI.toFloat()) * 6f * unitScale
        val y = topY + bounceY
        val alpha = cloud.alpha

        val (mainColor, shadeColor, outlineColor) = when (cloud.type) {
            CloudType.NORMAL -> Triple(
                Color(0xFFFFFFFF),
                Color(0xFFD6EEFF),
                Color(0xFF9ACCF8)
            )
            CloudType.MOVING -> Triple(
                Color(0xFFD5FFF4),
                Color(0xFF7BE8D2),
                Color(0xFF28B59B)
            )
            CloudType.ELASTIC -> Triple(
                Color(0xFFFFCFE6),
                Color(0xFFFF79B6),
                Color(0xFFE0428A)
            )
            CloudType.TEMPORARY -> Triple(
                Color(0xFFF3E8FF),
                Color(0xFFD0B3FF),
                Color(0xFF9A72DF)
            )
            CloudType.MAGIC -> Triple(
                Color(0xFFFFF5BA),
                Color(0xFFFFCA3A),
                Color(0xFFF77F00)
            )
        }

        // Magic aura behind MAGIC clouds
        if (cloud.type == CloudType.MAGIC) {
            val pulse = 1.15f + 0.12f * sin(time * 5f + cloud.id)
            scope.drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x77FFE066), Color(0x33FF6FAE), Color.Transparent),
                    center = Offset(cx, y + 10f * unitScale),
                    radius = hw * 1.3f * pulse
                ),
                topLeft = Offset(cx - hw * 1.25f * pulse, y - 16f * unitScale),
                size = Size(hw * 2.5f * pulse, 52f * unitScale)
            )
        }

        // Elastic spring cushion under ELASTIC clouds
        if (cloud.type == CloudType.ELASTIC) {
            val springH = (8f - cloud.bounceAnim * 3f) * unitScale
            scope.drawRoundRect(
                color = Color(0xFFFFD166).copy(alpha = alpha),
                topLeft = Offset(cx - hw * 0.42f, y + 14f * unitScale),
                size = Size(hw * 0.84f, springH + 8f * unitScale),
                cornerRadius = CornerRadius(6f * unitScale, 6f * unitScale)
            )
            scope.drawRoundRect(
                color = Color(0xFFFF4D8D).copy(alpha = alpha),
                topLeft = Offset(cx - hw * 0.48f, y - 3f * unitScale),
                size = Size(hw * 0.96f, 6f * unitScale),
                cornerRadius = CornerRadius(4f * unitScale, 4f * unitScale)
            )
        }

        // Fluffy cloud body composed of 3 overlapping puffs + rounded base
        val puffY = y + 6f * unitScale
        val baseH = 19f * unitScale

        // Underside shadow
        scope.drawRoundRect(
            color = shadeColor.copy(alpha = alpha),
            topLeft = Offset(cx - hw, y + 4f * unitScale),
            size = Size(hw * 2f, baseH),
            cornerRadius = CornerRadius(baseH / 2f, baseH / 2f)
        )
        // Cloud puffs
        scope.drawCircle(
            color = mainColor.copy(alpha = alpha),
            radius = hw * 0.36f,
            center = Offset(cx - hw * 0.52f, puffY)
        )
        scope.drawCircle(
            color = mainColor.copy(alpha = alpha),
            radius = hw * 0.44f,
            center = Offset(cx, y + 2f * unitScale)
        )
        scope.drawCircle(
            color = mainColor.copy(alpha = alpha),
            radius = hw * 0.35f,
            center = Offset(cx + hw * 0.52f, puffY)
        )
        // Smooth top deck
        scope.drawRoundRect(
            color = mainColor.copy(alpha = alpha),
            topLeft = Offset(cx - hw * 0.96f, y),
            size = Size(hw * 1.92f, baseH * 0.82f),
            cornerRadius = CornerRadius(baseH * 0.41f, baseH * 0.41f)
        )

        // Subtle colored rim on top
        scope.drawLine(
            color = outlineColor.copy(alpha = alpha * 0.55f),
            start = Offset(cx - hw * 0.72f, y + 2f * unitScale),
            end = Offset(cx + hw * 0.72f, y + 2f * unitScale),
            strokeWidth = 2.2f * unitScale,
            cap = StrokeCap.Round
        )

        // Type-specific cute badges
        when (cloud.type) {
            CloudType.MOVING -> {
                val arrowAlpha = alpha * 0.85f
                scope.drawCircle(Color(0xFF14B8A6).copy(alpha = arrowAlpha), 2.5f * unitScale, Offset(cx - hw * 0.48f, y + 9f * unitScale))
                scope.drawCircle(Color(0xFF14B8A6).copy(alpha = arrowAlpha), 2.5f * unitScale, Offset(cx + hw * 0.48f, y + 9f * unitScale))
            }
            CloudType.TEMPORARY -> {
                // Dotted dissolve sparkle dots
                for (k in -1..1) {
                    scope.drawCircle(
                        color = Color(0xFF8B5CF6).copy(alpha = alpha * 0.5f),
                        radius = 2.0f * unitScale,
                        center = Offset(cx + k * 14f * unitScale, y + 9f * unitScale)
                    )
                }
            }
            CloudType.MAGIC -> {
                scope.drawStarShape(
                    center = Offset(cx, y + 9f * unitScale),
                    outerRadius = 6.5f * unitScale,
                    color = Color(0xFFFF5D9E).copy(alpha = alpha)
                )
            }
            else -> Unit
        }
    }

    private fun drawRewardItem(
        scope: DrawScope,
        reward: RewardItem,
        cx: Float,
        cy: Float,
        unitScale: Float,
        time: Float
    ) {
        when (reward.type) {
            RewardType.STAR -> {
                val pulse = 1f + 0.1f * sin(time * 5f + reward.phase)
                scope.drawCircle(
                    color = Color(0x55FFE066),
                    radius = 18f * unitScale * pulse,
                    center = Offset(cx, cy)
                )
                scope.drawStarShape(
                    center = Offset(cx, cy),
                    outerRadius = 13f * unitScale * pulse,
                    color = Color(0xFFFFC93C)
                )
                scope.drawStarShape(
                    center = Offset(cx, cy),
                    outerRadius = 7.5f * unitScale * pulse,
                    color = Color(0xFFFFF5B8)
                )
            }
            RewardType.COIN -> {
                val spinX = (0.35f + 0.65f * abs(cos(time * 4.2f + reward.phase)))
                scope.withTransform({
                    translate(cx, cy)
                    scale(scaleX = spinX, scaleY = 1f, pivot = Offset.Zero)
                }) {
                    drawCircle(
                        color = Color(0xFFFFA928),
                        radius = 12f * unitScale,
                        center = Offset.Zero
                    )
                    drawCircle(
                        color = Color(0xFFFFD84D),
                        radius = 9.5f * unitScale,
                        center = Offset.Zero
                    )
                    drawStarShape(Offset.Zero, 4.5f * unitScale, Color(0xFFFFF7D6))
                }
            }
            RewardType.CRYSTAL -> {
                val r = 13f * unitScale
                val diamond = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.78f, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.78f, cy)
                    close()
                }
                scope.drawCircle(
                    color = Color(0x444CC9F0),
                    radius = 19f * unitScale,
                    center = Offset(cx, cy)
                )
                scope.drawPath(
                    diamond,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF72EFDD), Color(0xFF4CC9F0), Color(0xFFB5179E)),
                        start = Offset(cx - r, cy - r),
                        end = Offset(cx + r, cy + r)
                    )
                )
                scope.drawPath(
                    diamond,
                    color = Color.White,
                    style = Stroke(width = 1.6f * unitScale)
                )
            }
            RewardType.BOOST -> {
                val pulse = 1f + 0.12f * sin(time * 8f)
                scope.drawCircle(
                    color = Color(0x66FF6FAE),
                    radius = 20f * unitScale * pulse,
                    center = Offset(cx, cy)
                )
                // Cute mini rainbow rocket badge
                val body = Path().apply {
                    moveTo(cx, cy - 15f * unitScale)
                    cubicTo(
                        cx + 11f * unitScale, cy - 4f * unitScale,
                        cx + 9f * unitScale, cy + 10f * unitScale,
                        cx, cy + 11f * unitScale
                    )
                    cubicTo(
                        cx - 9f * unitScale, cy + 10f * unitScale,
                        cx - 11f * unitScale, cy - 4f * unitScale,
                        cx, cy - 15f * unitScale
                    )
                    close()
                }
                scope.drawPath(body, color = Color(0xFFFF5D9E))
                scope.drawCircle(Color(0xFF72EFDD), 4f * unitScale, Offset(cx, cy - 2f * unitScale))
                scope.drawStarShape(Offset(cx, cy + 14f * unitScale), 5.5f * unitScale, Color(0xFFFFD84D))
            }
            RewardType.RAINBOW -> {
                val bands = listOf(
                    Color(0xFFFF6B9D),
                    Color(0xFFFFC93C),
                    Color(0xFF6BCB77),
                    Color(0xFF4D96FF)
                )
                bands.forEachIndexed { i, c ->
                    val rad = (15f - i * 2.8f) * unitScale
                    scope.drawArc(
                        color = c,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - rad, cy - rad + 4f * unitScale),
                        size = Size(rad * 2f, rad * 2f),
                        style = Stroke(width = 2.8f * unitScale, cap = StrokeCap.Round)
                    )
                }
                // Mini clouds at rainbow ends
                scope.drawCircle(Color.White, 4.5f * unitScale, Offset(cx - 14f * unitScale, cy + 5f * unitScale))
                scope.drawCircle(Color.White, 4.5f * unitScale, Offset(cx + 14f * unitScale, cy + 5f * unitScale))
            }
        }
    }

    private fun drawParticle(
        scope: DrawScope,
        p: Particle,
        sx: Float,
        sy: Float,
        unitScale: Float
    ) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        val r = p.radius * unitScale * (0.5f + 0.5f * alpha)
        if (p.isStar) {
            scope.drawStarShape(Offset(sx, sy), r * 1.4f, p.color.copy(alpha = alpha))
        } else {
            scope.drawCircle(p.color.copy(alpha = alpha), r, Offset(sx, sy))
        }
    }

    private fun drawPopup(
        scope: DrawScope,
        popup: FloatingPopup,
        sx: Float,
        sy: Float,
        unitScale: Float
    ) {
        val alpha = ((popup.life / popup.maxLife) * 1.4f).coerceIn(0f, 1f)
        val textSizePx = 15f * unitScale
        popupStrokePaint.textSize = textSizePx
        popupStrokePaint.strokeWidth = 4.5f * unitScale
        popupStrokePaint.alpha = (alpha * 255).toInt()

        popupTextPaint.textSize = textSizePx
        popupTextPaint.color = popup.color.toArgb()
        popupTextPaint.alpha = (alpha * 255).toInt()

        val canvas = scope.drawContext.canvas.nativeCanvas
        canvas.drawText(popup.text, sx, sy, popupStrokePaint)
        canvas.drawText(popup.text, sx, sy, popupTextPaint)
    }
}
