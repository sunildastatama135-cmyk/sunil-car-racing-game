package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.audio.RaceAudioPlayer
import com.example.data.CarSkin
import com.example.data.LevelSpec
import com.example.data.RaceResult
import com.example.data.RoadTheme
import com.example.data.SpeedMode
import com.example.game.RaceCanvas
import com.example.game.RaceEngine
import com.example.game.RacePhase
import com.example.ui.components.SoundToggleButton
import com.example.ui.components.formatRaceTime
import com.example.ui.components.positionSuffix
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CarbonOutline
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.RacingCrimson
import com.example.ui.theme.RivalBlue
import com.example.ui.theme.RivalGreen
import com.example.ui.theme.RivalYellow
import com.example.ui.theme.SpeedEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold

@Composable
fun RaceScreen(
    levelNumber: Int,
    road: RoadTheme,
    speedMode: SpeedMode,
    playerSkin: CarSkin,
    unlockedRounds: Int,
    soundEnabled: Boolean,
    audioPlayer: RaceAudioPlayer,
    lastRaceResult: RaceResult?,
    onToggleSound: () -> Unit,
    onRaceFinished: (position: Int, raceTimeMs: Long, topSpeedKmh: Int, roadCoinsCollected: Int) -> Unit,
    onNextLevel: (Int) -> Unit,
    onExitHome: () -> Unit,
    onRestartClearResult: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val levelSpec = remember(levelNumber, road) {
        LevelSpec.build(level = levelNumber, overrideRoad = road)
    }

    val engine = remember(levelSpec, speedMode, playerSkin) {
        RaceEngine(
            levelSpec = levelSpec,
            speedMode = speedMode,
            playerSkin = playerSkin,
            onCountdownTick = { audioPlayer.playCountdownTick() },
            onGo = {
                audioPlayer.playGo()
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onBoost = {
                audioPlayer.playBoostPad()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            onCoin = {
                audioPlayer.playCoinPickup()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            onBump = {
                audioPlayer.playBump()
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onFinish = { pos, timeMs, topKmh, roadCoins ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onRaceFinished(pos, timeMs, topKmh, roadCoins)
            }
        )
    }

    var frameTick by remember { mutableLongStateOf(0L) }
    var snapshot by remember(engine) { mutableStateOf(engine.snapshot()) }
    var leftHeld by remember { mutableStateOf(false) }
    var rightHeld by remember { mutableStateOf(false) }
    var trophyAnimTarget by remember { mutableStateOf(0.3f) }

    LaunchedEffect(snapshot.phase) {
        trophyAnimTarget = if (snapshot.phase == RacePhase.FINISHED) 1f else 0.3f
    }

    DisposableEffect(lifecycleOwner, engine) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                engine.pauseIfActive()
                snapshot = engine.snapshot()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler {
        when (engine.phase) {
            RacePhase.RACING -> {
                engine.pauseIfActive()
                snapshot = engine.snapshot()
            }
            else -> onExitHome()
        }
    }

    LaunchedEffect(engine) {
        var lastFrameNs = 0L
        while (true) {
            withFrameNanos { nowNs ->
                if (lastFrameNs != 0L) {
                    val dt = (nowNs - lastFrameNs) / 1_000_000_000f
                    engine.step(dt)
                    snapshot = engine.snapshot()
                }
                lastFrameNs = nowNs
                frameTick++
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBg)
    ) {
        RaceCanvas(
            engine = engine,
            frameTick = frameTick,
            modifier = Modifier.fillMaxSize()
        )

        // Top Racing HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Position + Live Collected Coins
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isFirst = snapshot.playerPosition == 1
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isFirst) TrophyGold else CarbonSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.5.dp, if (isFirst) Color.White else CarbonOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = positionSuffix(snapshot.playerPosition),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isFirst) AsphaltBg else TextPrimary
                            )
                            Text(
                                text = "/4",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFirst) AsphaltBg.copy(alpha = 0.75f) else TextSecondary,
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                        }
                    }

                    // Live Coin Pickup Counter
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CarbonSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = stringResource(R.string.label_coins),
                                tint = TrophyGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${snapshot.roadCoinsCollected}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TrophyGold
                            )
                        }
                    }
                }

                // Center Pill: Level, Round & Road
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CarbonSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, road.badgeColor.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "L$levelNumber • R${road.roadNumber} • ${speedMode.displayLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = speedMode.accentColor
                        )
                        Text(
                            text = road.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }

                // Right Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SoundToggleButton(soundEnabled = soundEnabled, onToggle = onToggleSound)
                    IconButton(
                        onClick = {
                            engine.togglePause()
                            snapshot = engine.snapshot()
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CarbonSurfaceElevated.copy(alpha = 0.88f))
                            .testTag("pause_race_button")
                    ) {
                        Icon(
                            imageVector = if (snapshot.phase == RacePhase.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = stringResource(R.string.btn_pause),
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // 500 km Highway Progress Strip & Live Speedometer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CarbonSurface.copy(alpha = 0.84f))
                    .border(1.dp, CarbonOutline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Live KM/H readout
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.width(72.dp)
                ) {
                    Text(
                        text = snapshot.playerSpeedKmh.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (snapshot.nitroActive) NitroCyan else TextPrimary
                    )
                    Text(
                        text = "km/h",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 1.dp)
                    )
                }

                // 1v3 Mini Linear 500 km Track Map
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(18.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF334155))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(snapshot.progressFraction.coerceIn(0f, 1f))
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (snapshot.nitroActive) NitroCyan else playerSkin.bodyColor)
                    )
                    val rivalColors = listOf(RivalBlue, RivalGreen, RivalYellow)
                    snapshot.rivalProgresses.forEachIndexed { idx, frac ->
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val xDp = (maxWidth.value - 9f) * frac.coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .offset { IntOffset(xDp.dp.roundToPx(), 0) }
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(rivalColors.getOrElse(idx) { RivalBlue })
                                    .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                            )
                        }
                    }
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val xDp = (maxWidth.value - 13f) * snapshot.progressFraction.coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset { IntOffset(xDp.dp.roundToPx(), 0) }
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(playerSkin.bodyColor)
                                .border(2.dp, TrophyGold, CircleShape)
                        )
                    }
                }

                // 500 km Odometer
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "${snapshot.distanceKm.toInt()}/500km",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = TrophyGold
                    )
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = TrophyGold,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // Floating Event Banner
        AnimatedVisibility(
            visible = snapshot.bannerText != null && snapshot.phase == RacePhase.RACING,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 122.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = AsphaltBg.copy(alpha = 0.86f),
                border = BorderStroke(1.5.dp, NitroCyan)
            ) {
                Text(
                    text = snapshot.bannerText ?: "",
                    style = MaterialTheme.typography.titleLarge,
                    color = NitroCyan,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }

        // Countdown Overlay
        if (snapshot.phase == RacePhase.COUNTDOWN) {
            val label = if (snapshot.countdownValue > 0) snapshot.countdownValue.toString() else "GO!"
            val color = when (snapshot.countdownValue) {
                3 -> RacingCrimson
                2 -> Color(0xFFFF9800)
                1 -> TrophyGold
                else -> SpeedEmerald
            }
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = AsphaltBg.copy(alpha = 0.82f),
                    border = BorderStroke(4.dp, color),
                    modifier = Modifier.size(132.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp),
                            color = color
                        )
                    }
                }
            }
        }

        // Bottom Controls
        if (snapshot.phase == RacePhase.RACING || snapshot.phase == RacePhase.COUNTDOWN) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SteerControlButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.btn_steer_left),
                    pressed = leftHeld,
                    onPressChanged = { held ->
                        leftHeld = held
                        engine.steerLeftHeld = held
                    },
                    testTag = "steer_left_button"
                )

                Box(
                    modifier = Modifier
                        .width(126.dp)
                        .height(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (snapshot.nitroActive) {
                                Brush.horizontalGradient(listOf(NitroCyan, Color(0xFF0091EA)))
                            } else {
                                Brush.horizontalGradient(
                                    listOf(CarbonSurfaceElevated.copy(alpha = 0.92f), CarbonSurface.copy(alpha = 0.92f))
                                )
                            }
                        )
                        .border(
                            width = 2.dp,
                            color = if (snapshot.nitroCharge >= 0.28f || snapshot.nitroActive) NitroCyan else CarbonOutline,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .pointerInput(engine) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                engine.setNitroHeld(true)
                                waitForUpOrCancellation()
                                engine.setNitroHeld(false)
                            }
                        }
                        .testTag("nitro_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(snapshot.nitroCharge.coerceIn(0f, 1f))
                            .height(6.dp)
                            .background(NitroCyan)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = stringResource(R.string.btn_nitro),
                            tint = if (snapshot.nitroActive) AsphaltBg else NitroCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.btn_nitro),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (snapshot.nitroActive) AsphaltBg else TextPrimary
                        )
                    }
                }

                SteerControlButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.btn_steer_right),
                    pressed = rightHeld,
                    onPressChanged = { held ->
                        rightHeld = held
                        engine.steerRightHeld = held
                    },
                    testTag = "steer_right_button"
                )
            }
        }

        // PAUSE Overlay
        if (snapshot.phase == RacePhase.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB0B0E14)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 360.dp)
                        .padding(24.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = CarbonSurface,
                    border = BorderStroke(1.5.dp, TrophyGold.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.label_pause),
                            style = MaterialTheme.typography.displayMedium,
                            color = TrophyGold
                        )
                        Text(
                            text = "L$levelNumber • ${road.title} • ${snapshot.distanceKm.toInt()}/500 km",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Button(
                            onClick = {
                                engine.resume()
                                snapshot = engine.snapshot()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("resume_race_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SpeedEmerald, contentColor = AsphaltBg)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = {
                                onRestartClearResult()
                                engine.resetRace()
                                snapshot = engine.snapshot()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("restart_race_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, TrophyGold)
                        ) {
                            Icon(Icons.Rounded.Replay, null, tint = TrophyGold)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_restart), style = MaterialTheme.typography.labelLarge, color = TrophyGold)
                        }
                        OutlinedButton(
                            onClick = onExitHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("exit_home_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CarbonOutline)
                        ) {
                            Icon(Icons.Rounded.Home, null, tint = TextPrimary)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_exit_home), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // FINISH / VICTORY TROPHY & COIN BREAKDOWN OVERLAY
        if (snapshot.phase == RacePhase.FINISHED) {
            val won = snapshot.playerPosition == 1
            val completedAll = won && levelNumber >= LevelSpec.TOTAL_LEVELS
            val roadCoins = lastRaceResult?.roadCoinsCollected ?: snapshot.roadCoinsCollected
            val winBonus = if (won) LevelSpec.WIN_REWARD_COINS else 0
            val totalEarned = roadCoins + winBonus
            val nextLevel = levelNumber + 1
            val nextRoundForLevel = if (nextLevel <= LevelSpec.TOTAL_LEVELS) RoadTheme.forLevel(nextLevel).roadNumber else 10
            val canGoNext = won && nextLevel <= LevelSpec.TOTAL_LEVELS && nextRoundForLevel <= unlockedRounds

            val trophyScale by animateFloatAsState(
                targetValue = trophyAnimTarget,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "trophy_pop"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA0B0E14)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 390.dp)
                        .padding(20.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = CarbonSurface,
                    border = BorderStroke(2.dp, if (won) TrophyGold else road.badgeColor)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .scale(trophyScale)
                                .clip(CircleShape)
                                .background(if (won) TrophyGold.copy(alpha = 0.22f) else CarbonSurfaceElevated)
                                .border(2.dp, if (won) TrophyGold else CarbonOutline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (won) Icons.Rounded.EmojiEvents else Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = if (won) TrophyGold else TextSecondary,
                                modifier = Modifier.size(46.dp)
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = when {
                                completedAll -> stringResource(R.string.champ_headline)
                                won -> stringResource(R.string.win_headline)
                                else -> stringResource(R.string.lose_headline)
                            },
                            style = MaterialTheme.typography.displayMedium,
                            color = if (won) TrophyGold else TextPrimary
                        )

                        Text(
                            text = when {
                                completedAll -> stringResource(R.string.champ_subtitle)
                                won -> stringResource(R.string.win_subtitle)
                                else -> "${positionSuffix(snapshot.playerPosition)} Place • ${stringResource(R.string.lose_subtitle)}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(12.dp))

                        // Total Coins Earned Breakdown Card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = TrophyGold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.MonetizationOn, null, tint = TrophyGold, modifier = Modifier.size(22.dp))
                                    Text(
                                        text = stringResource(R.string.win_coins_earned, totalEarned),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = TrophyGold
                                    )
                                }
                                Text(
                                    text = if (won) "Road: +$roadCoins  •  1st Win Bonus: +$winBonus"
                                    else "Collected on 500 km road: +$roadCoins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                            }
                        }

                        lastRaceResult?.nextRoundUnlocked?.let { newRound ->
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SpeedEmerald.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, SpeedEmerald)
                            ) {
                                Text(
                                    text = "ROUND $newRound UNLOCKED! (5 WINS)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SpeedEmerald,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CarbonSurfaceElevated)
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ResultStat("PLACE", "${positionSuffix(snapshot.playerPosition)}/4", if (won) TrophyGold else TextPrimary)
                            ResultStat("TIME", formatRaceTime(snapshot.raceTimeMs), TextPrimary)
                            ResultStat("TOP", "${lastRaceResult?.topSpeedKmh ?: snapshot.topSpeedKmh} km/h", NitroCyan)
                        }

                        Spacer(Modifier.height(14.dp))

                        if (canGoNext) {
                            Button(
                                onClick = { onNextLevel(nextLevel) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("next_level_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = AsphaltBg)
                            ) {
                                Text(stringResource(R.string.btn_next_level), style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Rounded.SkipNext, null)
                            }
                            Spacer(Modifier.height(8.dp))
                        }

                        Button(
                            onClick = {
                                onRestartClearResult()
                                engine.resetRace()
                                snapshot = engine.snapshot()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("race_again_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canGoNext) CarbonSurfaceElevated else RacingCrimson,
                                contentColor = TextPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.Replay, null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_race_again), style = MaterialTheme.typography.labelLarge)
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = onExitHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("finish_home_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CarbonOutline)
                        ) {
                            Icon(Icons.Rounded.Home, null, tint = TextPrimary)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_exit_home), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SteerControlButton(
    icon: ImageVector,
    contentDescription: String,
    pressed: Boolean,
    onPressChanged: (Boolean) -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(82.dp)
            .clip(CircleShape)
            .background(
                if (pressed) TrophyGold.copy(alpha = 0.9f)
                else CarbonSurfaceElevated.copy(alpha = 0.80f)
            )
            .border(
                width = 2.dp,
                color = if (pressed) Color.White else TrophyGold.copy(alpha = 0.65f),
                shape = CircleShape
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressChanged(true)
                    waitForUpOrCancellation()
                    onPressChanged(false)
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (pressed) AsphaltBg else TextPrimary,
            modifier = Modifier.size(44.dp)
        )
    }
}

@Composable
private fun ResultStat(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = valueColor)
    }
}
