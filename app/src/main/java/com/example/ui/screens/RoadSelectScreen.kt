package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerProgress
import com.example.data.RoadTheme
import com.example.data.SpeedMode
import com.example.ui.components.MiniRoadPreview
import com.example.ui.components.RoundUnlockBanner
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SpeedModeSelector
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CarbonOutline
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RoadSelectScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onSelectSpeedMode: (SpeedMode) -> Unit,
    onRaceRoad: (RoadTheme) -> Unit,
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
                    title = stringResource(R.string.btn_roads),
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(RoadTheme.entries) { road ->
                        val unlocked = road.roadNumber <= progress.unlockedRounds
                        val winsNeeded = (((road.roadNumber - 1) * RoadTheme.WINS_PER_ROUND) - progress.totalWins).coerceAtLeast(0)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (unlocked) 1f else 0.72f),
                            shape = RoundedCornerShape(18.dp),
                            color = CarbonSurface,
                            border = BorderStroke(1.dp, if (unlocked) road.badgeColor.copy(alpha = 0.55f) else CarbonOutline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MiniRoadPreview(
                                    road = road,
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(108.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ROUND ${road.roadNumber} • ${road.levelRangeLabel} • 500 KM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) road.badgeColor else TextSecondary
                                    )
                                    Text(
                                        text = road.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = road.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    if (unlocked) {
                                        Button(
                                            onClick = { onRaceRoad(road) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = road.badgeColor,
                                                contentColor = AsphaltBg
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("race_road_${road.roadNumber}")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("RACE 500 KM", style = MaterialTheme.typography.labelLarge)
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = CarbonSurfaceElevated,
                                            border = BorderStroke(1.dp, CarbonOutline)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = null,
                                                    tint = TextSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "WIN $winsNeeded MORE RACE${if (winsNeeded == 1) "" else "S"}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
