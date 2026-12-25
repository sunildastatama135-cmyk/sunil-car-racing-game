package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CarSkin
import com.example.data.PlayerProgress
import com.example.data.RoadTheme
import com.example.data.SpeedMode
import com.example.game.drawSportsCar
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CarbonOutline
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.SpeedEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold

@Composable
fun CoinBadge(
    coins: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = CarbonSurfaceElevated.copy(alpha = 0.92f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = stringResource(R.string.label_coins),
                tint = TrophyGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = coins.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = TrophyGold
            )
        }
    }
}

@Composable
fun TrophyBadge(
    trophies: Int,
    total: Int = 50,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = CarbonSurfaceElevated.copy(alpha = 0.92f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = stringResource(R.string.label_trophies),
                tint = TrophyGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "$trophies/$total",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun RoundUnlockBanner(
    progress: PlayerProgress,
    modifier: Modifier = Modifier
) {
    val allUnlocked = progress.unlockedRounds >= RoadTheme.TOTAL_ROADS
    val winsInRound = progress.winsTowardNextRound
    val barFrac = if (allUnlocked) 1f else (winsInRound / RoadTheme.WINS_PER_ROUND.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, if (allUnlocked) TrophyGold else SpeedEmerald.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (allUnlocked) "ALL 10 ROUNDS UNLOCKED!"
                    else "ROUND ${progress.unlockedRounds}/10 • NEXT IN ${progress.winsRemainingForNextRound} WIN${if (progress.winsRemainingForNextRound == 1) "" else "S"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (allUnlocked) TrophyGold else SpeedEmerald
                )
                Text(
                    text = if (allUnlocked) "${progress.totalWins} WINS" else "$winsInRound/5 WINS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(CarbonSurfaceElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFrac)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (allUnlocked) TrophyGold else SpeedEmerald
                        )
                )
            }
        }
    }
}

@Composable
fun SoundToggleButton(
    soundEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onToggle,
        modifier = modifier
            .clip(CircleShape)
            .background(CarbonSurfaceElevated.copy(alpha = 0.85f))
            .testTag("sound_toggle_button")
    ) {
        Icon(
            imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
            contentDescription = stringResource(R.string.btn_mute),
            tint = if (soundEnabled) TrophyGold else TextSecondary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    coins: Int,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .clip(CircleShape)
                .background(CarbonSurfaceElevated)
                .testTag("back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.btn_back),
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        CoinBadge(coins = coins)
        Spacer(Modifier.width(8.dp))
        SoundToggleButton(soundEnabled = soundEnabled, onToggle = onToggleSound)
    }
}

@Composable
fun SpeedModeSelector(
    selectedMode: SpeedMode,
    onSelect: (SpeedMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Speed,
                contentDescription = null,
                tint = selectedMode.accentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.label_speed_mode),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CarbonSurface)
                .border(1.dp, CarbonOutline, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SpeedMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) mode.accentColor else Color.Transparent,
                    label = "speed_bg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) AsphaltBg else TextSecondary,
                    label = "speed_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor)
                        .clickable { onSelect(mode) }
                        .testTag("speed_mode_${mode.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = mode.displayLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = textColor,
                            maxLines = 1
                        )
                        Text(
                            text = mode.subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            color = textColor.copy(alpha = if (isSelected) 0.85f else 0.65f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniRoadPreview(
    road: RoadTheme,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val roadW = w * 0.66f
        val roadLeft = (w - roadW) * 0.5f

        drawRect(color = road.shoulderColor, size = size)

        when (road) {
            RoadTheme.CITY_HIGHWAY -> {
                drawCircle(Color(0x55FFD54F), w * 0.08f, Offset(roadLeft * 0.5f, h * 0.35f))
                drawCircle(Color(0x55FFD54F), w * 0.08f, Offset(w - roadLeft * 0.5f, h * 0.7f))
            }
            RoadTheme.DESERT_CANYON -> {
                drawCircle(road.shoulderAccent, w * 0.12f, Offset(roadLeft * 0.4f, h * 0.3f))
                drawCircle(Color(0xFF2E7D32), w * 0.045f, Offset(w - roadLeft * 0.45f, h * 0.65f))
            }
            RoadTheme.COASTAL_BRIDGE -> {
                drawRoundRect(Color(0x88FFFFFF), Offset(w * 0.03f, h * 0.25f), Size(w * 0.10f, 3f), CornerRadius(2f, 2f))
                drawRoundRect(Color(0x88FFFFFF), Offset(w * 0.86f, h * 0.68f), Size(w * 0.10f, 3f), CornerRadius(2f, 2f))
            }
            RoadTheme.PINE_FOREST -> {
                drawCircle(Color(0xFF2E7D4F), w * 0.09f, Offset(roadLeft * 0.45f, h * 0.28f))
                drawCircle(Color(0xFF4CAF76), w * 0.05f, Offset(roadLeft * 0.45f, h * 0.26f))
                drawCircle(Color(0xFF2E7D4F), w * 0.085f, Offset(w - roadLeft * 0.45f, h * 0.72f))
            }
            RoadTheme.NEON_NIGHTWAY -> {
                drawLine(Color(0x8800E5FF), Offset(0f, h * 0.3f), Offset(roadLeft, h * 0.3f), strokeWidth = 2f)
                drawLine(Color(0x88FF00A8), Offset(w - roadLeft, h * 0.7f), Offset(w, h * 0.7f), strokeWidth = 2f)
            }
            RoadTheme.ARCTIC_GLACIER -> {
                drawCircle(Color.White.copy(alpha = 0.8f), w * 0.09f, Offset(roadLeft * 0.45f, h * 0.35f))
                drawCircle(Color(0xFF7DD3FC), w * 0.07f, Offset(w - roadLeft * 0.45f, h * 0.68f))
            }
            RoadTheme.VOLCANIC_RIDGE -> {
                drawCircle(Color(0xFFFF5722), w * 0.08f, Offset(roadLeft * 0.45f, h * 0.32f))
                drawCircle(Color(0xFFFFD600), w * 0.04f, Offset(roadLeft * 0.45f, h * 0.32f))
                drawCircle(Color(0xFFFF3D00), w * 0.07f, Offset(w - roadLeft * 0.45f, h * 0.7f))
            }
            RoadTheme.SAKURA_VALLEY -> {
                drawCircle(Color(0xFFF472B6), w * 0.09f, Offset(roadLeft * 0.45f, h * 0.3f))
                drawCircle(Color(0xFFFCE7F3), w * 0.05f, Offset(w - roadLeft * 0.45f, h * 0.68f))
            }
            RoadTheme.GOLDEN_OUTBACK -> {
                drawCircle(Color(0xFFF59E0B), w * 0.09f, Offset(roadLeft * 0.45f, h * 0.35f))
                drawCircle(Color(0xFFD97706), w * 0.08f, Offset(w - roadLeft * 0.45f, h * 0.65f))
            }
            RoadTheme.SOLAR_SKYWAY -> {
                drawCircle(Color(0x66FFFFFF), w * 0.11f, Offset(roadLeft * 0.42f, h * 0.32f))
                drawCircle(Color(0x66FFC107), w * 0.07f, Offset(w - roadLeft * 0.45f, h * 0.68f))
            }
        }

        drawRect(color = road.asphaltColor, topLeft = Offset(roadLeft, 0f), size = Size(roadW, h))

        val curbW = w * 0.035f
        val step = h / 6f
        for (i in 0..5) {
            val col = if (i % 2 == 0) road.curbPrimary else road.curbSecondary
            drawRect(col, Offset(roadLeft - curbW, i * step), Size(curbW, step))
            drawRect(col, Offset(roadLeft + roadW, i * step), Size(curbW, step))
        }

        val laneW = roadW / 4f
        for (l in 1..3) {
            val lx = roadLeft + laneW * l
            for (d in 0..3) {
                drawRect(
                    color = road.laneLineColor.copy(alpha = if (l == 2) 0.9f else 0.5f),
                    topLeft = Offset(lx - 1.5f, d * (h / 3.5f) + 6f),
                    size = Size(3f, h * 0.14f)
                )
            }
        }

        val carW = laneW * 0.76f
        val carH = carW * 1.9f
        drawSportsCar(
            cx = roadLeft + laneW * 1.5f,
            cy = h * 0.62f,
            carW = carW,
            carH = carH,
            bodyColor = Color(0xFFE52521),
            darkColor = Color(0xFF8E1614),
            stripeColor = TrophyGold,
            headlightGlow = road == RoadTheme.NEON_NIGHTWAY || road == RoadTheme.CITY_HIGHWAY || road == RoadTheme.SOLAR_SKYWAY,
            isNitro = road == RoadTheme.NEON_NIGHTWAY || road == RoadTheme.SOLAR_SKYWAY,
            isPlayer = true
        )
    }
}

@Composable
fun CarShowcaseCanvas(
    skin: CarSkin,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.radialGradient(
                    colors = listOf(skin.glowColor.copy(alpha = 0.25f), Color.Transparent)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val carH = size.height * 0.76f
            val carW = carH / 1.92f
            drawSportsCar(
                cx = size.width * 0.5f,
                cy = size.height * 0.5f,
                carW = carW,
                carH = carH,
                bodyColor = skin.bodyColor,
                darkColor = skin.bodyDarkColor,
                stripeColor = skin.stripeColor,
                headlightGlow = true,
                isNitro = true,
                isPlayer = true,
                glowColor = skin.glowColor
            )
        }
    }
}

fun formatRaceTime(timeMs: Long): String {
    if (timeMs <= 0L) return "--:--"
    val totalSeconds = timeMs / 1000L
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    val tenths = (timeMs % 1000L) / 100L
    return if (mins > 0L) {
        String.format("%d:%02d.%d", mins, secs, tenths)
    } else {
        String.format("%02d.%ds", secs, tenths)
    }
}

fun positionSuffix(pos: Int): String = when (pos) {
    1 -> "1ST"
    2 -> "2ND"
    3 -> "3RD"
    else -> "${pos}TH"
}
