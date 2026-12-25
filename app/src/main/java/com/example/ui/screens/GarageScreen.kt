package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CarClass
import com.example.data.CarSkin
import com.example.data.PlayerProgress
import com.example.ui.components.CarShowcaseCanvas
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CarbonOutline
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.SpeedEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold

@Composable
fun GarageScreen(
    progress: PlayerProgress,
    statusMessage: String?,
    onBack: () -> Unit,
    onSelectOrUnlockSkin: (CarSkin) -> Unit,
    onToggleSound: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedClass by remember { mutableStateOf<CarClass?>(null) }
    val filteredCars = remember(selectedClass) {
        if (selectedClass == null) CarSkin.entries
        else CarSkin.entries.filter { it.carClass == selectedClass }
    }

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
                    title = "${stringResource(R.string.btn_garage)} (${progress.unlockedSkins.size}/${CarSkin.TOTAL_CARS})",
                    coins = progress.coins,
                    soundEnabled = progress.soundEnabled,
                    onBack = onBack,
                    onToggleSound = onToggleSound
                )

                // Class Filter Strip: ALL | STREET | SPORT | SUPER | HYPER
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterPill(
                            label = "ALL (20)",
                            selected = selectedClass == null,
                            accent = TrophyGold,
                            onClick = { selectedClass = null }
                        )
                    }
                    items(CarClass.entries) { carClass ->
                        val count = CarSkin.entries.count { it.carClass == carClass }
                        FilterPill(
                            label = "${carClass.label} ($count)",
                            selected = selectedClass == carClass,
                            accent = carClass.accent,
                            onClick = { selectedClass = carClass }
                        )
                    }
                }

                AnimatedVisibility(visible = statusMessage != null) {
                    statusMessage?.let { msg ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = TrophyGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelMedium,
                                color = TrophyGold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCars, key = { it.id }) { skin ->
                        val isUnlocked = skin.id in progress.unlockedSkins
                        val isEquipped = skin.id == progress.selectedSkinId
                        val canAfford = progress.coins >= skin.costCoins
                        val speedBarFrac = (0.28f + (skin.speedBonusKmh / 56f) * 0.72f).coerceIn(0f, 1f)

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = CarbonSurface,
                            border = BorderStroke(
                                if (isEquipped) 2.dp else 1.dp,
                                if (isEquipped) TrophyGold else skin.carClass.accent.copy(alpha = 0.35f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CarShowcaseCanvas(
                                    skin = skin,
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CarbonSurfaceElevated)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = skin.carClass.accent.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = skin.carClass.label,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = skin.carClass.accent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = if (skin.costCoins == 0) "STARTER" else "${skin.costCoins} COINS",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = TrophyGold
                                        )
                                    }
                                    Text(
                                        text = skin.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (isEquipped) TrophyGold else TextPrimary
                                    )
                                    Text(
                                        text = skin.tagline,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    // Speed bonus stat bar
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Speed,
                                            contentDescription = null,
                                            tint = skin.carClass.accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(CarbonSurfaceElevated)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(speedBarFrac)
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(skin.carClass.accent)
                                            )
                                        }
                                        Text(
                                            text = "+${skin.speedBonusKmh}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextPrimary
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    when {
                                        isEquipped -> Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = SpeedEmerald.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, SpeedEmerald)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = SpeedEmerald,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = stringResource(R.string.garage_equipped),
                                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                                    color = SpeedEmerald
                                                )
                                            }
                                        }
                                        isUnlocked -> Button(
                                            onClick = { onSelectOrUnlockSkin(skin) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = TrophyGold,
                                                contentColor = AsphaltBg
                                            ),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("equip_skin_${skin.id}")
                                        ) {
                                            Text(
                                                text = stringResource(R.string.garage_equip),
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                        else -> Button(
                                            onClick = { onSelectOrUnlockSkin(skin) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (canAfford) TrophyGold else CarbonSurfaceElevated,
                                                contentColor = if (canAfford) AsphaltBg else TextSecondary
                                            ),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("buy_skin_${skin.id}")
                                        ) {
                                            Icon(Icons.Rounded.MonetizationOn, null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.garage_buy_format, skin.costCoins),
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = stringResource(R.string.garage_need_coins),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(40.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accent else CarbonSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) accent else CarbonOutline)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = if (selected) AsphaltBg else TextPrimary
            )
        }
    }
}
