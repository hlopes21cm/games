package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.example.model.CustomizationCatalog
import com.example.model.CustomizationCategory
import com.example.model.CustomizationItem
import com.example.model.UnicornBodyOption
import com.example.model.UnicornHatOption
import com.example.model.UnicornManeOption
import com.example.model.UnicornPose
import com.example.model.UnicornTrailOption
import com.example.model.UnicornWingsOption
import com.example.ui.canvas.UnicornPainter
import com.example.ui.canvas.UnicornPainter.drawStarShape
import com.example.ui.theme.CandyPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.LavenderDream
import com.example.ui.theme.MutedPlum
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunnyGold
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun CustomizeScreen(
    progress: PersistedProgress,
    onSelectItem: (CustomizationItem) -> Boolean,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf(CustomizationCategory.BODY) }
    var insufficientCoinsHint by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(insufficientCoinsHint) {
        if (insufficientCoinsHint != null) {
            delay(1800)
            insufficientCoinsHint = null
        }
    }

    val infinite = rememberInfiniteTransition(label = "preview_anim")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "preview_unicorn"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFCDEEFF), SkyCream)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("customize_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                            tint = DeepPlum
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.customize_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepPlum
                )

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = stringResource(R.string.label_coins),
                            tint = Color(0xFFE68A00),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = progress.totalCoins.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DeepPlum,
                            modifier = Modifier.testTag("customize_coins")
                        )
                    }
                }
            }

            // Live Unicorn Preview Stage
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp),
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF8FD3FE),
                border = BorderStroke(3.dp, Color.White),
                shadowElevation = 8.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF6EC3FF), Color(0xFFE4F6FF))
                            )
                        )
                        val unitScale = (size.height / 92f).coerceIn(1.3f, 2.5f)
                        val cx = size.width / 2f
                        val hoverY = size.height * 0.78f + sin(animPhase * 2f) * 6f * unitScale

                        val trail = CustomizationCatalog.resolveTrail(progress.loadout.trailId)
                        trail.colors.forEachIndexed { idx, col ->
                            val angle = animPhase + idx * 1.4f
                            drawStarShape(
                                center = Offset(
                                    cx + kotlin.math.cos(angle) * 58f * unitScale,
                                    hoverY - 26f * unitScale + sin(angle * 2f) * 14f * unitScale
                                ),
                                outerRadius = 5.5f * unitScale,
                                color = col.copy(alpha = 0.85f)
                            )
                        }

                        UnicornPainter.drawUnicorn(
                            scope = this,
                            centerX = cx,
                            feetY = hoverY,
                            unitScale = unitScale,
                            facingRight = true,
                            pose = UnicornPose.CELEBRATING,
                            animTime = animPhase,
                            loadout = progress.loadout
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = insufficientCoinsHint != null,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xEE2D1E4B)
                        ) {
                            Text(
                                text = insufficientCoinsHint.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomizationCategory.entries.forEach { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CandyPink,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = DeepPlum
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = Color(0xFFE2D9F3)
                        ),
                        modifier = Modifier.testTag("category_${category.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Items Grid
            val items = CustomizationCatalog.itemsFor(selectedCategory)
            val equippedId = when (selectedCategory) {
                CustomizationCategory.BODY -> progress.loadout.bodyId
                CustomizationCategory.MANE -> progress.loadout.maneId
                CustomizationCategory.HAT -> progress.loadout.hatId
                CustomizationCategory.WINGS -> progress.loadout.wingsId
                CustomizationCategory.TRAIL -> progress.loadout.trailId
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 132.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { item ->
                    val unlocked = item.id in progress.unlockedIds
                    val equipped = item.id == equippedId
                    CustomizationItemCard(
                        item = item,
                        unlocked = unlocked,
                        equipped = equipped,
                        canAfford = progress.totalCoins >= item.price,
                        onClick = {
                            val ok = onSelectItem(item)
                            if (!ok) {
                                insufficientCoinsHint = "Precisa de ${item.price} moedas!"
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomizationItemCard(
    item: CustomizationItem,
    unlocked: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("item_${item.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (equipped) Color(0xFFFFF0F7) else Color.White
        ),
        border = BorderStroke(
            width = if (equipped) 2.5.dp else 1.5.dp,
            color = if (equipped) CandyPink else Color(0xFFE7DDFB)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ItemSwatch(item)

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                color = DeepPlum,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            when {
                equipped -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = CandyPink,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Equipado",
                            style = MaterialTheme.typography.labelMedium,
                            color = CandyPink
                        )
                    }
                }
                unlocked -> {
                    Surface(
                        shape = CircleShape,
                        color = LavenderDream.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "Usar",
                            style = MaterialTheme.typography.labelMedium,
                            color = LavenderDream,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                else -> {
                    Surface(
                        shape = CircleShape,
                        color = if (canAfford) SunnyGold.copy(alpha = 0.25f) else Color(0xFFF1F5F9)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (canAfford) Icons.Rounded.MonetizationOn else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (canAfford) Color(0xFFD97706) else MutedPlum,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${item.price}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (canAfford) DeepPlum else MutedPlum
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemSwatch(item: CustomizationItem) {
    when (item) {
        is UnicornBodyOption -> {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(item.bodyColor, item.shadeColor))
                    )
            )
        }
        is UnicornManeOption -> {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                item.colors.take(4).forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(14.dp, 34.dp)
                            .clip(CircleShape)
                            .background(c)
                    )
                }
            }
        }
        is UnicornHatOption -> {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF6F2FF)),
                contentAlignment = Alignment.Center
            ) {
                if (item.primaryColor == Color.Transparent) {
                    Text("—", color = MutedPlum, fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = item.primaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        is UnicornWingsOption -> {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.primaryColor == Color.Transparent) {
                            Brush.linearGradient(listOf(Color(0xFFF6F2FF), Color(0xFFEFE9FF)))
                        } else {
                            Brush.linearGradient(listOf(item.primaryColor, item.secondaryColor))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (item.primaryColor == Color.Transparent) {
                    Text("—", color = MutedPlum, fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        is UnicornTrailOption -> {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                item.colors.take(4).forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(c)
                    )
                }
            }
        }
    }
}
