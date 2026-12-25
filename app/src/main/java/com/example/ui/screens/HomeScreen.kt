package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CarSkin
import com.example.data.LevelSpec
import com.example.data.PlayerProgress
import com.example.data.RoadTheme
import com.example.data.SpeedMode
import com.example.ui.components.CoinBadge
import com.example.ui.components.MiniRoadPreview
import com.example.ui.components.RoundUnlockBanner
import com.example.ui.components.SoundToggleButton
import com.example.ui.components.SpeedModeSelector
import com.example.ui.components.TrophyBadge
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CarbonOutline
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.RacingCrimson
import com.example.ui.theme.RacingCrimsonDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    trophyCount: Int,
    onQuickRace: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenRoads: () -> Unit,
    onOpenGarage: () -> Unit,
    onSelectSpeedMode: (SpeedMode) -> Unit,
    onSelectAndRaceRoad: (RoadTheme) -> Unit,
    onToggleSound: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "cta_pulse")
    val ctaScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.022f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cta_scale"
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner_1798179151405)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF131926), AsphaltBg, AsphaltBg)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                // Top Telemetry Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CoinBadge(coins = progress.coins)
                        TrophyBadge(trophies = trophyCount, total = LevelSpec.TOTAL_LEVELS)
                    }
                    SoundToggleButton(
                        soundEnabled = progress.soundEnabled,
                        onToggle = onToggleSound
                    )
                }

                // Hero Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, TrophyGold.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_hero_banner_1798179151405,
                        contentDescription = stringResource(R.string.hero_banner_desc),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0x440B0E14), Color(0xF00B0E14))
                                )
                            )
                    )
                    Surface(
                        color = Color(0xDD0B0E14),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = TrophyGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_win_reward),
                                style = MaterialTheme.typography.labelSmall,
                                color = TrophyGold
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.game_title),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 27.sp),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.game_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = TrophyGold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // 5-Win Round Unlock Progress Bar
                RoundUnlockBanner(
                    progress = progress,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(14.dp))

                // Speed Mode Selector: LOW | MEDIUM | HIGH
                SpeedModeSelector(
                    selectedMode = progress.speedMode,
                    onSelect = onSelectSpeedMode,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(16.dp))

                // Primary CTA
                val activeRoad = RoadTheme.fromNumber(progress.unlockedRounds)
                Button(
                    onClick = onQuickRace,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(62.dp)
                        .scale(ctaScale)
                        .testTag("race_now_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = TextPrimary
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(RacingCrimson, RacingCrimsonDark, Color(0xFFFF6D00))
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(1.5.dp, TrophyGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                            Column {
                                Text(
                                    text = "${stringResource(R.string.btn_race_now)} • ROUND ${activeRoad.roadNumber}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${activeRoad.title} • 500 KM • ${progress.speedMode.displayLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFF3E0)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Quick Navigation Tiles: 50 LEVELS | 10 ROADS | 20 CARS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeNavTile(
                        icon = Icons.Rounded.GridView,
                        label = stringResource(R.string.btn_levels),
                        sublabel = "${progress.unlockedRounds * 5}/50 Open",
                        accent = TrophyGold,
                        onClick = onOpenLevels,
                        testTag = "open_levels_button",
                        modifier = Modifier.weight(1f)
                    )
                    HomeNavTile(
                        icon = Icons.Rounded.Map,
                        label = stringResource(R.string.btn_roads),
                        sublabel = "${progress.unlockedRounds}/10 Rounds",
                        accent = Color(0xFF00E5FF),
                        onClick = onOpenRoads,
                        testTag = "open_roads_button",
                        modifier = Modifier.weight(1f)
                    )
                    HomeNavTile(
                        icon = Icons.Rounded.DirectionsCar,
                        label = stringResource(R.string.btn_garage),
                        sublabel = "${progress.unlockedSkins.size}/${CarSkin.TOTAL_CARS} Owned",
                        accent = RacingCrimson,
                        onClick = onOpenGarage,
                        testTag = "open_garage_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(20.dp))

                // 10 Roads Carousel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.label_select_road),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "VIEW ALL →",
                        style = MaterialTheme.typography.labelSmall,
                        color = TrophyGold,
                        modifier = Modifier
                            .clickable(onClick = onOpenRoads)
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(RoadTheme.entries) { road ->
                        val unlocked = road.roadNumber <= progress.unlockedRounds
                        Surface(
                            modifier = Modifier
                                .width(156.dp)
                                .alpha(if (unlocked) 1f else 0.58f)
                                .clickable(enabled = unlocked) { onSelectAndRaceRoad(road) }
                                .testTag("home_road_${road.roadNumber}"),
                            shape = RoundedCornerShape(16.dp),
                            color = CarbonSurface,
                            border = BorderStroke(
                                1.dp,
                                if (unlocked) road.badgeColor.copy(alpha = 0.6f) else CarbonOutline
                            )
                        ) {
                            Box {
                                Column {
                                    MiniRoadPreview(
                                        road = road,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(86.dp)
                                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    )
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "R${road.roadNumber} • ${road.levelRangeLabel} • 500 km",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (unlocked) road.badgeColor else TextSecondary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = road.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (!unlocked) {
                                    Surface(
                                        color = AsphaltBg.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = stringResource(R.string.level_locked),
                                            tint = TextSecondary,
                                            modifier = Modifier
                                                .padding(5.dp)
                                                .size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeNavTile(
    icon: ImageVector,
    label: String,
    sublabel: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(82.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = CarbonSurfaceElevated,
        border = BorderStroke(1.dp, CarbonOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = TextPrimary,
                maxLines = 1
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}
