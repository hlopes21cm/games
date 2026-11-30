package com.example.ui.canvas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.model.CustomizationCatalog
import com.example.model.HatStyle
import com.example.model.UnicornLoadout
import com.example.model.UnicornPose
import com.example.model.WingStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object UnicornPainter {
    private val OutlineColor = Color(0xFF3A245E)

    fun drawUnicorn(
        scope: DrawScope,
        centerX: Float,
        feetY: Float,
        unitScale: Float,
        facingRight: Boolean,
        squashX: Float = 1f,
        squashY: Float = 1f,
        pose: UnicornPose = UnicornPose.JUMPING,
        animTime: Float = 0f,
        loadout: UnicornLoadout = UnicornLoadout()
    ) {
        val body = CustomizationCatalog.resolveBody(loadout.bodyId)
        val mane = CustomizationCatalog.resolveMane(loadout.maneId)
        val hat = CustomizationCatalog.resolveHat(loadout.hatId)
        val wings = CustomizationCatalog.resolveWings(loadout.wingsId)

        val dirSign = if (facingRight) 1f else -1f

        scope.withTransform({
            translate(left = centerX, top = feetY)
            scale(
                scaleX = dirSign * squashX * unitScale,
                scaleY = squashY * unitScale,
                pivot = Offset.Zero
            )
        }) {
            val strokeW = 1.6f
            val wave = sin(animTime * 7.5f)
            val wingFlap = sin(animTime * 11f) * 4.5f

            // 1. Boost aura when active
            if (pose == UnicornPose.CELEBRATING) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x66FFE066),
                            Color(0x33FF6FAE),
                            Color.Transparent
                        ),
                        center = Offset(0f, -28f),
                        radius = 44f
                    ),
                    radius = 44f,
                    center = Offset(0f, -28f)
                )
            }

            // 2. Flowing Tail (behind body)
            drawTail(mane.colors, wave, strokeW)

            // 3. Back Legs
            val backLegOffset = when (pose) {
                UnicornPose.JUMPING -> 3f
                UnicornPose.FALLING -> -3f + wave * 2f
                UnicornPose.CELEBRATING -> 2f + wave * 2f
                UnicornPose.OOPS -> wave * 4f
            }
            drawLeg(x = -12f, yTop = -14f, angleOffset = backLegOffset, bodyColor = body.shadeColor, strokeW = strokeW)
            drawLeg(x = 5f, yTop = -14f, angleOffset = -backLegOffset * 0.7f, bodyColor = body.shadeColor, strokeW = strokeW)

            // 4. Wings (behind body / upper back)
            if (wings.style != WingStyle.NONE) {
                drawWings(wings.style, wings.primaryColor, wings.secondaryColor, wingFlap, strokeW)
            }

            // 5. Chubby Torso
            drawOval(
                color = body.bodyColor,
                topLeft = Offset(-20f, -33f),
                size = Size(34f, 23f)
            )
            // Soft bottom shading crescent
            drawArc(
                color = body.shadeColor,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(-19f, -31f),
                size = Size(32f, 20f),
                style = Stroke(width = 4.2f, cap = StrokeCap.Round)
            )
            // Belly patch
            drawOval(
                color = body.bellyColor,
                topLeft = Offset(-11f, -23f),
                size = Size(17f, 10f)
            )
            // Torso outline
            drawOval(
                color = OutlineColor,
                topLeft = Offset(-20f, -33f),
                size = Size(34f, 23f),
                style = Stroke(width = strokeW)
            )

            // 6. Front Legs
            val frontLegLift = when (pose) {
                UnicornPose.JUMPING -> -5f
                UnicornPose.FALLING -> 2f - wave * 2.5f
                UnicornPose.CELEBRATING -> -6f + wave * 2f
                UnicornPose.OOPS -> -wave * 4f
            }
            drawLeg(x = -15f, yTop = -13f, angleOffset = -backLegOffset * 0.5f, bodyColor = body.bodyColor, strokeW = strokeW)
            drawLeg(x = 8f, yTop = -15f, angleOffset = frontLegLift, bodyColor = body.bodyColor, strokeW = strokeW)

            // 7. Neck Mane
            drawNeckMane(mane.colors, wave, strokeW)

            // 8. Cute Ear (back)
            drawEar(body.bodyColor, body.cheekColor, strokeW)

            // 9. Head & Snout
            // Head circle
            drawCircle(
                color = body.bodyColor,
                radius = 14.5f,
                center = Offset(7f, -39f)
            )
            // Snout
            drawOval(
                color = body.bellyColor,
                topLeft = Offset(11f, -39f),
                size = Size(14f, 11f)
            )
            drawOval(
                color = OutlineColor,
                topLeft = Offset(11f, -39f),
                size = Size(14f, 11f),
                style = Stroke(width = strokeW * 0.85f)
            )
            // Head outline
            drawCircle(
                color = OutlineColor,
                radius = 14.5f,
                center = Offset(7f, -39f),
                style = Stroke(width = strokeW)
            )
            // Re-fill snout front cleanly over head stroke
            drawOval(
                color = body.bellyColor,
                topLeft = Offset(12f, -38.3f),
                size = Size(12.2f, 9.6f)
            )

            // Nostril & Smile
            drawCircle(color = OutlineColor, radius = 1.05f, center = Offset(20.5f, -34.5f))
            if (pose == UnicornPose.OOPS) {
                drawCircle(
                    color = OutlineColor,
                    radius = 2.0f,
                    center = Offset(18.5f, -30.8f),
                    style = Stroke(width = 1.3f)
                )
            } else {
                val smilePath = Path().apply {
                    moveTo(15.5f, -31.8f)
                    quadraticTo(18.5f, -29.2f, 21.2f, -31.8f)
                }
                drawPath(
                    path = smilePath,
                    color = OutlineColor,
                    style = Stroke(width = 1.3f, cap = StrokeCap.Round)
                )
            }

            // 10. Rosy Cheek
            drawOval(
                color = body.cheekColor.copy(alpha = 0.65f),
                topLeft = Offset(8.5f, -34.8f),
                size = Size(6.5f, 4.2f)
            )

            // 11. Expressive Kawaii Eye
            drawEye(pose, strokeW)

            // 12. Forehead Mane Crest
            drawForeheadMane(mane.colors, strokeW)

            // 13. Golden Spiral Horn
            drawHorn(strokeW)

            // 14. Equipped Hat
            if (hat.style != HatStyle.NONE) {
                drawHat(hat.style, hat.primaryColor, hat.accentColor, strokeW)
            }
        }
    }

    private fun DrawScope.drawLeg(
        x: Float,
        yTop: Float,
        angleOffset: Float,
        bodyColor: Color,
        strokeW: Float
    ) {
        withTransform({
            translate(left = x, top = yTop)
            rotate(degrees = angleOffset * 4f, pivot = Offset.Zero)
        }) {
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(-3.5f, 0f),
                size = Size(7f, 12f),
                cornerRadius = CornerRadius(3.5f, 3.5f)
            )
            // Hoof
            drawRoundRect(
                color = Color(0xFFFFD166),
                topLeft = Offset(-3.6f, 8.5f),
                size = Size(7.2f, 4.5f),
                cornerRadius = CornerRadius(2.5f, 2.5f)
            )
            drawRoundRect(
                color = OutlineColor,
                topLeft = Offset(-3.5f, 0f),
                size = Size(7f, 13f),
                cornerRadius = CornerRadius(3.5f, 3.5f),
                style = Stroke(width = strokeW * 0.9f)
            )
        }
    }

    private fun DrawScope.drawTail(
        colors: List<Color>,
        wave: Float,
        strokeW: Float
    ) {
        val count = colors.size.coerceAtMost(4)
        for (i in 0 until count) {
            val color = colors[i % colors.size]
            val offsetY = i * 3.2f
            val tailPath = Path().apply {
                moveTo(-18f, -24f + offsetY * 0.4f)
                cubicTo(
                    -30f, -27f + offsetY + wave * 3f,
                    -34f, -15f + offsetY - wave * 2f,
                    -26f - (count - i) * 1.5f, -11f + offsetY + wave * 2f
                )
                cubicTo(
                    -22f, -14f + offsetY,
                    -21f, -19f + offsetY * 0.5f,
                    -17f, -20f + offsetY * 0.3f
                )
                close()
            }
            drawPath(tailPath, color = color)
            drawPath(
                tailPath,
                color = OutlineColor,
                style = Stroke(width = strokeW * 0.7f, join = StrokeJoin.Round)
            )
        }
    }

    private fun DrawScope.drawNeckMane(
        colors: List<Color>,
        wave: Float,
        strokeW: Float
    ) {
        val locks = 4
        for (i in 0 until locks) {
            val c = colors[i % colors.size]
            val cy = -44f + i * 5.2f
            val cx = -4f - i * 1.6f + wave * 0.8f
            drawOval(
                color = c,
                topLeft = Offset(cx - 6f, cy - 4f),
                size = Size(12f, 8.5f)
            )
            drawOval(
                color = OutlineColor,
                topLeft = Offset(cx - 6f, cy - 4f),
                size = Size(12f, 8.5f),
                style = Stroke(width = strokeW * 0.7f)
            )
        }
    }

    private fun DrawScope.drawForeheadMane(
        colors: List<Color>,
        strokeW: Float
    ) {
        val path1 = Path().apply {
            moveTo(2f, -52f)
            cubicTo(-3f, -53f, -4f, -45f, 3f, -44f)
            cubicTo(7f, -44f, 8f, -49f, 4f, -52f)
            close()
        }
        drawPath(path1, color = colors.first())
        drawPath(path1, color = OutlineColor, style = Stroke(width = strokeW * 0.75f))

        val path2 = Path().apply {
            moveTo(6f, -54f)
            cubicTo(12f, -55f, 16f, -50f, 12f, -46f)
            cubicTo(9f, -46f, 5f, -49f, 6f, -54f)
            close()
        }
        drawPath(path2, color = colors[1 % colors.size])
        drawPath(path2, color = OutlineColor, style = Stroke(width = strokeW * 0.75f))
    }

    private fun DrawScope.drawEar(
        bodyColor: Color,
        cheekColor: Color,
        strokeW: Float
    ) {
        val outerEar = Path().apply {
            moveTo(-2f, -49f)
            lineTo(-6f, -59f)
            lineTo(3f, -53f)
            close()
        }
        drawPath(outerEar, color = bodyColor)
        drawPath(outerEar, color = OutlineColor, style = Stroke(width = strokeW * 0.85f, join = StrokeJoin.Round))

        val innerEar = Path().apply {
            moveTo(-1.5f, -50.5f)
            lineTo(-4.2f, -56.2f)
            lineTo(1.5f, -52.5f)
            close()
        }
        drawPath(innerEar, color = cheekColor.copy(alpha = 0.7f))
    }

    private fun DrawScope.drawEye(pose: UnicornPose, strokeW: Float) {
        val ex = 10.5f
        val ey = -40.5f
        when (pose) {
            UnicornPose.CELEBRATING -> {
                val happyEye = Path().apply {
                    moveTo(ex - 3.2f, ey + 0.8f)
                    quadraticTo(ex, ey - 3.8f, ex + 3.4f, ey + 0.8f)
                }
                drawPath(
                    happyEye,
                    color = OutlineColor,
                    style = Stroke(width = 2.0f, cap = StrokeCap.Round)
                )
            }
            UnicornPose.OOPS -> {
                drawLine(
                    color = OutlineColor,
                    start = Offset(ex - 2.8f, ey - 2.8f),
                    end = Offset(ex + 2.8f, ey + 2.8f),
                    strokeWidth = 1.9f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = OutlineColor,
                    start = Offset(ex + 2.8f, ey - 2.8f),
                    end = Offset(ex - 2.8f, ey + 2.8f),
                    strokeWidth = 1.9f,
                    cap = StrokeCap.Round
                )
            }
            UnicornPose.JUMPING, UnicornPose.FALLING -> {
                drawCircle(color = OutlineColor, radius = 3.8f, center = Offset(ex, ey))
                // Big catchlight
                drawCircle(color = Color.White, radius = 1.45f, center = Offset(ex + 1.1f, ey - 1.2f))
                // Tiny secondary sparkle
                drawCircle(color = Color.White, radius = 0.7f, center = Offset(ex - 1.1f, ey + 1.2f))
                // Cute lash
                drawLine(
                    color = OutlineColor,
                    start = Offset(ex - 3.2f, ey - 2.5f),
                    end = Offset(ex - 5.0f, ey - 4.0f),
                    strokeWidth = strokeW * 0.7f,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    private fun DrawScope.drawHorn(strokeW: Float) {
        val hornPath = Path().apply {
            moveTo(9.5f, -52.5f)
            lineTo(17.5f, -66.5f)
            lineTo(15.5f, -50.5f)
            close()
        }
        drawPath(
            hornPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF3B0), Color(0xFFFFC93C), Color(0xFFE09F3E)),
                start = Offset(10f, -52f),
                end = Offset(17f, -66f)
            )
        )
        drawPath(
            hornPath,
            color = OutlineColor,
            style = Stroke(width = strokeW * 0.85f, join = StrokeJoin.Round)
        )
        // Spiral ridges
        drawLine(
            color = Color(0xFFD97706),
            start = Offset(11.3f, -55.5f),
            end = Offset(15.6f, -54.2f),
            strokeWidth = 1.1f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFD97706),
            start = Offset(13.2f, -59.5f),
            end = Offset(16.2f, -58.5f),
            strokeWidth = 1.1f,
            cap = StrokeCap.Round
        )
    }

    private fun DrawScope.drawWings(
        style: WingStyle,
        primary: Color,
        secondary: Color,
        flapOffset: Float,
        strokeW: Float
    ) {
        withTransform({
            translate(left = -6f, top = -27f)
            rotate(degrees = flapOffset * 2.5f, pivot = Offset.Zero)
        }) {
            when (style) {
                WingStyle.ANGEL -> {
                    val wing = Path().apply {
                        moveTo(0f, 0f)
                        cubicTo(-16f, -14f, -22f, -4f, -14f, 4f)
                        cubicTo(-18f, 6f, -14f, 11f, -6f, 8f)
                        cubicTo(-3f, 9f, 2f, 5f, 0f, 0f)
                        close()
                    }
                    drawPath(wing, color = primary)
                    drawPath(wing, color = secondary.copy(alpha = 0.7f), style = Stroke(width = 2.0f))
                    drawPath(wing, color = OutlineColor, style = Stroke(width = strokeW * 0.8f, join = StrokeJoin.Round))
                }
                WingStyle.BUTTERFLY -> {
                    val upper = Path().apply {
                        moveTo(0f, 0f)
                        cubicTo(-15f, -18f, -24f, -8f, -13f, 2f)
                        close()
                    }
                    val lower = Path().apply {
                        moveTo(0f, 2f)
                        cubicTo(-15f, 2f, -18f, 12f, -5f, 10f)
                        close()
                    }
                    drawPath(upper, color = primary)
                    drawPath(lower, color = secondary)
                    drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 2.2f, center = Offset(-12f, -7f))
                    drawPath(upper, color = OutlineColor, style = Stroke(width = strokeW * 0.75f))
                    drawPath(lower, color = OutlineColor, style = Stroke(width = strokeW * 0.75f))
                }
                WingStyle.COSMIC -> {
                    val wing = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(-20f, -14f)
                        lineTo(-14f, -2f)
                        lineTo(-22f, 5f)
                        lineTo(-8f, 8f)
                        close()
                    }
                    drawPath(
                        wing,
                        brush = Brush.linearGradient(listOf(primary, secondary))
                    )
                    drawCircle(color = Color(0xFFFFE066), radius = 1.6f, center = Offset(-13f, -5f))
                    drawPath(wing, color = OutlineColor, style = Stroke(width = strokeW * 0.8f, join = StrokeJoin.Round))
                }
                WingStyle.NONE -> Unit
            }
        }
    }

    private fun DrawScope.drawHat(
        style: HatStyle,
        primary: Color,
        accent: Color,
        strokeW: Float
    ) {
        when (style) {
            HatStyle.CROWN -> {
                val crown = Path().apply {
                    moveTo(-2f, -52f)
                    lineTo(-4f, -61f)
                    lineTo(1f, -57f)
                    lineTo(4f, -63f)
                    lineTo(7f, -57f)
                    lineTo(11f, -60f)
                    lineTo(9f, -52f)
                    close()
                }
                drawPath(crown, color = primary)
                drawPath(crown, color = OutlineColor, style = Stroke(width = strokeW * 0.75f, join = StrokeJoin.Round))
                drawCircle(color = accent, radius = 1.5f, center = Offset(4f, -55.5f))
            }
            HatStyle.WIZARD -> {
                val cone = Path().apply {
                    moveTo(-5f, -51f)
                    lineTo(2f, -69f)
                    lineTo(11f, -52f)
                    close()
                }
                drawPath(cone, color = primary)
                drawPath(cone, color = OutlineColor, style = Stroke(width = strokeW * 0.75f, join = StrokeJoin.Round))
                // Brim
                drawOval(
                    color = primary,
                    topLeft = Offset(-7f, -54f),
                    size = Size(20f, 5.5f)
                )
                drawOval(
                    color = OutlineColor,
                    topLeft = Offset(-7f, -54f),
                    size = Size(20f, 5.5f),
                    style = Stroke(width = strokeW * 0.7f)
                )
                drawStarShape(Offset(3.5f, -59f), 2.8f, accent)
            }
            HatStyle.STAR_BOW -> {
                val leftLoop = Path().apply {
                    moveTo(2f, -53f)
                    cubicTo(-5f, -59f, -7f, -50f, 2f, -52f)
                    close()
                }
                val rightLoop = Path().apply {
                    moveTo(2f, -53f)
                    cubicTo(8f, -60f, 10f, -51f, 2f, -52f)
                    close()
                }
                drawPath(leftLoop, color = primary)
                drawPath(rightLoop, color = primary)
                drawPath(leftLoop, color = OutlineColor, style = Stroke(width = strokeW * 0.7f))
                drawPath(rightLoop, color = OutlineColor, style = Stroke(width = strokeW * 0.7f))
                drawStarShape(Offset(2f, -53f), 3.0f, accent)
            }
            HatStyle.HALO -> {
                drawOval(
                    color = primary.copy(alpha = 0.45f),
                    topLeft = Offset(-2f, -72f),
                    size = Size(18f, 6.5f),
                    style = Stroke(width = 4.5f)
                )
                drawOval(
                    color = primary,
                    topLeft = Offset(-2f, -72f),
                    size = Size(18f, 6.5f),
                    style = Stroke(width = 2.2f)
                )
            }
            HatStyle.NONE -> Unit
        }
    }

    fun DrawScope.drawStarShape(center: Offset, outerRadius: Float, color: Color) {
        val innerRadius = outerRadius * 0.46f
        val path = Path()
        for (i in 0 until 10) {
            val angle = -PI / 2.0 + i * PI / 5.0
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val x = center.x + (cos(angle) * r).toFloat()
            val y = center.y + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = color)
    }
}
