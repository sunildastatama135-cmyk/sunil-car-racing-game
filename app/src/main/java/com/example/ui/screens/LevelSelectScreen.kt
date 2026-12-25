package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LevelRecord
import com.example.data.LevelSpec
import com.example.data.PlayerProgress
import com.example.data.RoadTheme
import com.example.data.SpeedMode
import com.example.ui.components.RoundUnlockBanner
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SpeedModeSelector
import com.example.ui.components.formatRaceTime
import com.example.ui.components.positionSuffix
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CarbonOutline
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold

@Composable
fun LevelSelectScreen(
    progress: PlayerProgress,
    records: Map<Int, LevelRecord>,
    onBack: () -> Unit,
    onSelectSpeedMode: (SpeedMode) -> Unit,
    onStartLevel: (Int) -> Unit,
    onToggleSound: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF131926), AsphaltBg)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                ScreenTopBar(
                    title = stringResource(R.string.btn_levels),
                    coins = progress.coins,
                    soundEnabled = progress.soundEnabled,
                    onBack = onBack,
                    onToggleSound = onToggleSound
                )

                RoundUnlockBanner(
                    progress = progress,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                SpeedModeSelector(
                    selectedMode = progress.speedMode,
                    onSelect = onSelectSpeedMode,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(RoadTheme.entries) { road ->
                        val startLevel = (road.roadNumber - 1) * LevelSpec.LEVELS_PER_ROAD + 1
                        val roadLevels = (startLevel until (startLevel + LevelSpec.LEVELS_PER_ROAD)).toList()
                        val roundUnlocked = road.roadNumber <= progress.unlockedRounds
                        val winsNeeded = ((road.roadNumber - 1) * RoadTheme.WINS_PER_ROUND) - progress.totalWins

                        RoadLevelGroup(
                            road = road,
                            levels = roadLevels,
                            roundUnlocked = roundUnlocked,
                            winsNeeded = winsNeeded.coerceAtLeast(0),
                            records = records,
                            onStartLevel = onStartLevel
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun RoadLevelGroup(
    road: RoadTheme,
    levels: List<Int>,
    roundUnlocked: Boolean,
    winsNeeded: Int,
    records: Map<Int, LevelRecord>,
    onStartLevel: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (roundUnlocked) 1f else 0.72f),
        shape = RoundedCornerShape(18.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, if (roundUnlocked) road.badgeColor.copy(alpha = 0.5f) else CarbonOutline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "ROUND ${road.roadNumber} • ${road.levelRangeLabel} • 500 KM",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (roundUnlocked) road.badgeColor else TextSecondary
                    )
                    Text(
                        text = road.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
                if (roundUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CarbonSurfaceElevated
                    ) {
                        Text(
                            text = "OPEN",
                            style = MaterialTheme.typography.labelSmall,
                            color = road.badgeColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CarbonSurfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "$winsNeeded WINS",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                levels.forEach { level ->
                    val record = records[level]
                    LevelTile(
                        level = level,
                        unlocked = roundUnlocked,
                        accent = road.badgeColor,
                        record = record,
                        onClick = { if (roundUnlocked) onStartLevel(level) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelTile(
    level: Int,
    unlocked: Boolean,
    accent: Color,
    record: LevelRecord?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trophyEarned = record?.trophyEarned == true
    val borderColor = when {
        trophyEarned -> TrophyGold
        unlocked -> accent.copy(alpha = 0.65f)
        else -> Color(0xFF1E2530)
    }

    Surface(
        modifier = modifier
            .height(78.dp)
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("level_tile_$level"),
        shape = RoundedCornerShape(12.dp),
        color = CarbonSurfaceElevated,
        border = BorderStroke(if (trophyEarned) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "L$level",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = if (trophyEarned) TrophyGold else if (unlocked) TextPrimary else TextSecondary
            )
            when {
                !unlocked -> Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.level_locked),
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                trophyEarned -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = stringResource(R.string.label_trophies),
                        tint = TrophyGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formatRaceTime(record?.bestTimeMs ?: 0L),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = TrophyGold,
                        maxLines = 1
                    )
                }
                record != null -> Text(
                    text = positionSuffix(record.bestPosition),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = accent
                )
                else -> Text(
                    text = "PLAY",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = accent
                )
            }
        }
    }
}
