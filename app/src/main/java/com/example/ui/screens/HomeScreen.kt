package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PersistedProgress
import com.example.model.UnicornPose
import com.example.ui.canvas.GameCanvasRenderer
import com.example.ui.canvas.UnicornPainter
import com.example.ui.canvas.UnicornPainter.drawStarShape
import com.example.ui.theme.CandyPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.LavenderDream
import com.example.ui.theme.MutedPlum
import com.example.ui.theme.SunnyGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun HomeScreen(
    progress: PersistedProgress,
    onPlayClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onToggleSound: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "home_anim")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "unicorn_bounce"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated sky canvas background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val unitScale = size.width / 420f
            GameCanvasRenderer.drawBiomeSky(
                scope = this,
                w = size.width,
                h = size.height,
                camY = animPhase * 12f,
                time = animPhase,
                score = 0,
                unitScale = unitScale
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Best Score & Coins
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatPill(
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = stringResource(R.string.label_best_score),
                            tint = Color(0xFFE68A00),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = "Recorde",
                    value = progress.bestScore.toString(),
                    modifier = Modifier.testTag("home_best_score")
                )

                StatPill(
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = stringResource(R.string.label_coins),
                            tint = Color(0xFFE68A00),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = "Moedas",
                    value = progress.totalCoins.toString(),
                    modifier = Modifier.testTag("home_coins")
                )
            }

            // Title Logo Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White.copy(alpha = 0.88f),
                    shadowElevation = 10.dp,
                    border = BorderStroke(3.dp, Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = SunnyGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.game_title),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = DeepPlum,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = CandyPink,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.game_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedPlum,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Live animated jumping unicorn on a fluffy cloud
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val unitScale = (minOf(size.width, size.height) / 145f).coerceIn(0.85f, 2.8f)
                    val cx = size.width / 2f
                    val cloudY = size.height * 0.78f
                    val jumpArc = abs(sin(animPhase))
                    val unicornY = cloudY - jumpArc * 40f * unitScale
                    val squashY = if (jumpArc < 0.14f) 0.92f else 1.04f
                    val squashX = 2f - squashY

                    // Fluffy decorative home cloud
                    val hw = 58f * unitScale
                    drawRoundRect(
                        color = Color(0xFFD6EEFF),
                        topLeft = Offset(cx - hw, cloudY + 4f * unitScale),
                        size = Size(hw * 2f, 20f * unitScale),
                        cornerRadius = CornerRadius(10f * unitScale, 10f * unitScale)
                    )
                    drawCircle(Color.White, hw * 0.38f, Offset(cx - hw * 0.52f, cloudY + 4f * unitScale))
                    drawCircle(Color.White, hw * 0.48f, Offset(cx, cloudY))
                    drawCircle(Color.White, hw * 0.36f, Offset(cx + hw * 0.52f, cloudY + 4f * unitScale))
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(cx - hw * 0.95f, cloudY),
                        size = Size(hw * 1.9f, 16f * unitScale),
                        cornerRadius = CornerRadius(8f * unitScale, 8f * unitScale)
                    )

                    // Sparkles around unicorn
                    drawStarShape(
                        center = Offset(cx - 56f * unitScale, unicornY - 40f * unitScale),
                        outerRadius = (4f + 2f * sin(animPhase * 2f)) * unitScale,
                        color = SunnyGold
                    )
                    drawStarShape(
                        center = Offset(cx + 58f * unitScale, unicornY - 52f * unitScale),
                        outerRadius = (4.5f + 2f * sin(animPhase * 2f + 1.5f)) * unitScale,
                        color = CandyPink
                    )

                    UnicornPainter.drawUnicorn(
                        scope = this,
                        centerX = cx,
                        feetY = unicornY,
                        unitScale = unitScale,
                        facingRight = true,
                        squashX = squashX,
                        squashY = squashY,
                        pose = if (jumpArc > 0.35f) UnicornPose.CELEBRATING else UnicornPose.JUMPING,
                        animTime = animPhase,
                        loadout = progress.loadout
                    )
                }
            }

            // Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .shadow(12.dp, RoundedCornerShape(32.dp))
                        .testTag("play_button"),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CandyPink,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_play),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCustomizeClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("customize_button"),
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(2.dp, LavenderDream),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.92f),
                            contentColor = DeepPlum
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = LavenderDream,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_customize),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("sound_toggle_button"),
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(
                            2.dp,
                            if (progress.soundEnabled) Color(0xFF38BDF8) else Color(0xFFCBD5E1)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.92f),
                            contentColor = DeepPlum
                        )
                    ) {
                        Icon(
                            imageVector = if (progress.soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = null,
                            tint = if (progress.soundEnabled) Color(0xFF0284C7) else MutedPlum,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (progress.soundEnabled) R.string.btn_sound_on else R.string.btn_sound_off
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: @Composable () -> Unit,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.9f),
        shadowElevation = 4.dp,
        border = BorderStroke(1.5.dp, Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon()
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    color = MutedPlum
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DeepPlum
                )
            }
        }
    }
}
