package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.GameEngine
import com.example.model.GameHudState
import com.example.model.UnicornLoadout
import com.example.model.UnicornPose
import com.example.ui.GameViewModel
import com.example.ui.canvas.GameCanvasRenderer
import com.example.ui.canvas.UnicornPainter
import com.example.ui.theme.CandyPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.LavenderDream
import com.example.ui.theme.MutedPlum
import com.example.ui.theme.SunnyGold
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    hud: GameHudState,
    loadout: UnicornLoadout,
    soundEnabled: Boolean,
    totalCoins: Int
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var frameTick by remember { mutableIntStateOf(0) }
    var leftKeyHeld by remember { mutableStateOf(false) }
    var rightKeyHeld by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    BackHandler {
        when {
            hud.isGameOver -> viewModel.returnToMenu()
            hud.isPaused -> viewModel.resumeGame()
            else -> viewModel.pauseGame()
        }
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    // 60+ fps frame-independent physics loop
    LaunchedEffect(hud.isPaused, hud.isGameOver, canvasSize) {
        if (hud.isPaused || hud.isGameOver || canvasSize.width <= 0 || canvasSize.height <= 0) {
            return@LaunchedEffect
        }
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    val unitScale = canvasSize.width / GameEngine.WORLD_WIDTH
                    val visibleWorldHeight = canvasSize.height / unitScale
                    val moveDir = (if (rightKeyHeld) 1 else 0) - (if (leftKeyHeld) 1 else 0)
                    viewModel.stepFrame(dt, moveDir, visibleWorldHeight)
                    frameTick++
                }
                lastNanos = frameNanos
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                val isDown = keyEvent.type == KeyEventType.KeyDown
                val isUp = keyEvent.type == KeyEventType.KeyUp
                when (keyEvent.key) {
                    Key.DirectionLeft, Key.A -> {
                        if (isDown) leftKeyHeld = true else if (isUp) leftKeyHeld = false
                        true
                    }
                    Key.DirectionRight, Key.D -> {
                        if (isDown) rightKeyHeld = true else if (isUp) rightKeyHeld = false
                        true
                    }
                    Key.Escape, Key.P -> {
                        if (isDown && !hud.isGameOver) {
                            if (hud.isPaused) viewModel.resumeGame() else viewModel.pauseGame()
                        }
                        true
                    }
                    else -> false
                }
            }
    ) {
        // Main 2D Game Canvas with direct zero-lag horizontal drag tracking
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var activePointerId = down.id
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == activePointerId }
                                ?: event.changes.firstOrNull()
                                ?: break
                            if (!change.pressed) break
                            val deltaPx = change.positionChange().x
                            if (deltaPx != 0f && size.width > 0) {
                                val deltaWorld = deltaPx * (GameEngine.WORLD_WIDTH / size.width.toFloat())
                                viewModel.onHorizontalDrag(deltaWorld)
                                change.consume()
                            }
                            activePointerId = change.id
                        }
                    }
                }
        ) {
            // Read frameTick so Compose invalidates draw on each physics tick
            @Suppress("UNUSED_EXPRESSION")
            frameTick
            GameCanvasRenderer.drawWorld(
                scope = this,
                engine = viewModel.engine,
                loadout = loadout
            )
        }

        // Discreet Top HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Score & Height compact pill
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.82f),
                border = BorderStroke(1.5.dp, Color.White),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_score),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                            color = MutedPlum
                        )
                        Text(
                            text = hud.score.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = DeepPlum,
                            modifier = Modifier.testTag("hud_score")
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Height,
                            contentDescription = stringResource(R.string.label_height),
                            tint = LavenderDream,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${hud.heightMeters}m",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepPlum
                        )
                    }
                }
            }

            // Stars, Coins & Pause button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.82f),
                    border = BorderStroke(1.5.dp, Color.White),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = stringResource(R.string.label_stars),
                                tint = SunnyGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = hud.starsThisRun.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepPlum
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = stringResource(R.string.label_coins),
                                tint = Color(0xFFE68A00),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = hud.coinsThisRun.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepPlum
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.88f),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.5.dp, Color.White)
                ) {
                    IconButton(
                        onClick = { viewModel.pauseGame() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = stringResource(R.string.btn_pause),
                            tint = DeepPlum
                        )
                    }
                }
            }
        }

        // Biome transition banner
        AnimatedVisibility(
            visible = hud.biomeBannerText != null && !hud.isPaused && !hud.isGameOver,
            enter = fadeIn() + scaleIn(initialScale = 0.88f),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 74.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 6.dp,
                border = BorderStroke(2.dp, hud.biome.accentColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = hud.biome.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = hud.biomeBannerText.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepPlum
                    )
                }
            }
        }

        // Gentle drag hint at start of run
        AnimatedVisibility(
            visible = hud.showDragHint && !hud.isPaused && !hud.isGameOver,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.85f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = CandyPink,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.drag_hint),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = DeepPlum
                    )
                }
            }
        }

        // Pause Overlay
        if (hud.isPaused && !hud.isGameOver) {
            PauseOverlay(
                soundEnabled = soundEnabled,
                onResume = { viewModel.resumeGame() },
                onRestart = { viewModel.startNewGame() },
                onToggleSound = { viewModel.toggleSound() },
                onMenu = { viewModel.returnToMenu() }
            )
        }

        // Game Over Overlay
        if (hud.isGameOver) {
            GameOverOverlay(
                hud = hud,
                totalCoins = totalCoins,
                loadout = loadout,
                onPlayAgain = { viewModel.startNewGame() },
                onMenu = { viewModel.returnToMenu() }
            )
        }
    }
}

@Composable
private fun PauseOverlay(
    soundEnabled: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onToggleSound: () -> Unit,
    onMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x882D1E4B))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = Color.White,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.pause_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepPlum
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("resume_button"),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CandyPink)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("restart_button"),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(2.dp, LavenderDream)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = LavenderDream)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.btn_restart),
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepPlum
                    )
                }

                OutlinedButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_sound_button"),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF9ACCF8))
                ) {
                    Icon(
                        imageVector = if (soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = null,
                        tint = Color(0xFF0284C7)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(if (soundEnabled) R.string.btn_sound_on else R.string.btn_sound_off),
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepPlum
                    )
                }

                OutlinedButton(
                    onClick = onMenu,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_menu_button"),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.5.dp, Color(0xFFE2D9F3))
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = MutedPlum)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.btn_main_menu),
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedPlum
                    )
                }
            }
        }
    }
}

@Composable
private fun GameOverOverlay(
    hud: GameHudState,
    totalCoins: Int,
    loadout: UnicornLoadout,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "gameover_anim")
    val animTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gameover_unicorn"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x992D1E4B))
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
            shape = RoundedCornerShape(34.dp),
            color = Color.White,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (hud.isNewRecord) {
                    Surface(
                        shape = CircleShape,
                        color = SunnyGold
                    ) {
                        Text(
                            text = stringResource(R.string.game_over_new_record),
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepPlum,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                // Animated unicorn character on Game Over screen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val unitScale = (size.height / 82f).coerceIn(1.1f, 2.0f)
                        val bob = sin(animTime * 2f) * 5f * unitScale
                        UnicornPainter.drawUnicorn(
                            scope = this,
                            centerX = size.width / 2f,
                            feetY = size.height * 0.85f + bob,
                            unitScale = unitScale,
                            facingRight = true,
                            pose = if (hud.isNewRecord) UnicornPose.CELEBRATING else UnicornPose.OOPS,
                            animTime = animTime,
                            loadout = loadout
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.game_over_prompt),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = DeepPlum,
                    textAlign = TextAlign.Center
                )

                // Stats Summary Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFFF6F2FF)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SummaryStat(label = "Pontuação", value = hud.score.toString())
                            SummaryStat(
                                label = "Melhor Recorde",
                                value = hud.bestScore.toString(),
                                icon = {
                                    Icon(
                                        Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = Color(0xFFE68A00),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SummaryStat(
                                label = "Moedas Ganhas",
                                value = "+${hud.coinsThisRun} (Total: $totalCoins)",
                                icon = {
                                    Icon(
                                        Icons.Rounded.MonetizationOn,
                                        contentDescription = null,
                                        tint = Color(0xFFE68A00),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                            SummaryStat(
                                label = "Estrelas",
                                value = hud.starsThisRun.toString(),
                                icon = {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SunnyGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("play_again_button"),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CandyPink)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_play_again),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 18.sp)
                    )
                }

                OutlinedButton(
                    onClick = onMenu,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("game_over_menu_button"),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(2.dp, LavenderDream)
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = LavenderDream)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_menu_principal),
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepPlum
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    icon: (@Composable () -> Unit)? = null
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MutedPlum
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            icon?.invoke()
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = DeepPlum
            )
        }
    }
}
