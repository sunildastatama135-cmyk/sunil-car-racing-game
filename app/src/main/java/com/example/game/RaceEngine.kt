package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.CarSkin
import com.example.data.LevelSpec
import com.example.data.RoadTheme
import com.example.data.SpeedMode
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.RivalBlue
import com.example.ui.theme.RivalBlueDark
import com.example.ui.theme.RivalGreen
import com.example.ui.theme.RivalGreenDark
import com.example.ui.theme.RivalYellow
import com.example.ui.theme.RivalYellowDark
import com.example.ui.theme.TrophyGold
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

enum class RacePhase {
    COUNTDOWN,
    RACING,
    PAUSED,
    FINISHED
}

data class RivalCar(
    val id: Int,
    val label: String,
    val bodyColor: Color,
    val darkColor: Color,
    val stripeColor: Color,
    var laneX: Float,           // -1.5f .. 1.5f (lane centers: -1.5, -0.5, 0.5, 1.5)
    var targetLaneX: Float,
    var distance: Float,
    var speed: Float,
    val baseSpeedRatio: Float,
    var laneTimer: Float,
    var steeringTilt: Float = 0f,
    var bumpFlash: Float = 0f,
    var finishedTimeMs: Long? = null
)

data class BoostPad(
    val laneIndex: Int, // 0..3 -> mapped to laneX -1.5,-0.5,0.5,1.5
    val distance: Float,
    var used: Boolean = false
) {
    val laneX: Float get() = laneIndex - 1.5f
}

data class RoadCoin(
    val laneIndex: Int,
    val distance: Float,
    val value: Int = 1, // 1 for standard gold coin, 5 for super coin
    var collected: Boolean = false
) {
    val laneX: Float get() = laneIndex - 1.5f
}

data class TrackHazard(
    val laneIndex: Int,
    val distance: Float,
    var hit: Boolean = false
) {
    val laneX: Float get() = laneIndex - 1.5f
}

data class RaceParticle(
    var xNorm: Float, // relative to road center -2.2..2.2
    var yScreenOffset: Float, // px relative to player car or screen
    var vx: Float,
    var vy: Float,
    var life: Float,
    var maxLife: Float,
    var size: Float,
    var color: Color
)

data class ConfettiPiece(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var angle: Float,
    var spin: Float,
    var color: Color
)

data class RaceSnapshot(
    val phase: RacePhase,
    val countdownValue: Int, // 3, 2, 1, 0 (GO)
    val playerPosition: Int, // 1..4
    val playerSpeedKmh: Int,
    val distanceKm: Float, // 0..500 km
    val roadLengthKm: Float, // 500 km
    val progressFraction: Float, // 0..1
    val rivalProgresses: List<Float>, // 3 rivals
    val nitroCharge: Float, // 0..1
    val nitroActive: Boolean,
    val roadCoinsCollected: Int,
    val raceTimeMs: Long,
    val bannerText: String?,
    val levelNumber: Int,
    val road: RoadTheme,
    val speedMode: SpeedMode,
    val topSpeedKmh: Int
)

class RaceEngine(
    val levelSpec: LevelSpec,
    val speedMode: SpeedMode,
    val playerSkin: CarSkin,
    private val onCountdownTick: () -> Unit = {},
    private val onGo: () -> Unit = {},
    private val onBoost: () -> Unit = {},
    private val onCoin: () -> Unit = {},
    private val onBump: () -> Unit = {},
    private val onFinish: (position: Int, timeMs: Long, topSpeedKmh: Int, roadCoins: Int) -> Unit = { _, _, _, _ -> }
) {
    companion object {
        const val MIN_LANE_X = -1.62f
        const val MAX_LANE_X = 1.62f
        const val CAR_COLLISION_X = 0.72f
        const val CAR_COLLISION_DIST = 128f
        const val ROAD_VIEW_AHEAD = 1050f
        const val ROAD_VIEW_BEHIND = 260f
        val LANE_CENTERS = floatArrayOf(-1.5f, -0.5f, 0.5f, 1.5f)
        val MILESTONES_KM = listOf(100, 200, 300, 400, 450)
    }

    private val rng = Random(levelSpec.levelNumber * 9173 + levelSpec.road.roadNumber * 331)

    var phase: RacePhase = RacePhase.COUNTDOWN
        private set

    var countdownTimer: Float = 2.85f
        private set
    private var lastCountdownBeep: Int = 4

    // Player state
    var playerLaneX: Float = -0.5f
        private set
    var playerDistance: Float = 0f
        private set
    var playerSpeed: Float = 0f
        private set
    var playerTilt: Float = 0f
        private set
    var nitroCharge: Float = 0.70f
        private set
    var nitroActive: Boolean = false
        private set
    var roadCoinsCollected: Int = 0
        private set
    private var boostSurgeTimer: Float = 0f
    private var hazardSlowTimer: Float = 0f
    var bumpFlash: Float = 0f
        private set
    var shakeIntensity: Float = 0f
        private set
    var topSpeedKmhRecorded: Int = 0
        private set
    var playerFinishedTimeMs: Long? = null
        private set
    private var nextMilestoneIdx: Int = 0

    // Input flags
    var steerLeftHeld: Boolean = false
    var steerRightHeld: Boolean = false
    var dragTargetLaneX: Float? = null
    private var nitroRequested: Boolean = false

    // Time & Visual Feedback
    var elapsedRaceMs: Long = 0L
        private set
    var worldScrollOffset: Float = 0f
        private set
    var animationTime: Float = 0f
        private set
    var bannerText: String? = null
        private set
    private var bannerTimer: Float = 0f

    // Track Objects
    val rivals: MutableList<RivalCar> = mutableListOf()
    val boostPads: MutableList<BoostPad> = mutableListOf()
    val roadCoins: MutableList<RoadCoin> = mutableListOf()
    val hazards: MutableList<TrackHazard> = mutableListOf()
    val particles: MutableList<RaceParticle> = mutableListOf()
    val confetti: MutableList<ConfettiPiece> = mutableListOf()

    private var spawnParticleAccum = 0f
    private var finalRankReported = false
    var finalPosition: Int = 1
        private set

    init {
        resetRace()
    }

    fun resetRace() {
        phase = RacePhase.COUNTDOWN
        countdownTimer = 2.85f
        lastCountdownBeep = 4
        playerLaneX = -0.5f
        playerDistance = 0f
        playerSpeed = 0f
        playerTilt = 0f
        nitroCharge = 0.70f
        nitroActive = false
        roadCoinsCollected = 0
        boostSurgeTimer = 0f
        hazardSlowTimer = 0f
        bumpFlash = 0f
        shakeIntensity = 0f
        topSpeedKmhRecorded = 0
        playerFinishedTimeMs = null
        elapsedRaceMs = 0L
        worldScrollOffset = 0f
        bannerText = null
        bannerTimer = 0f
        nextMilestoneIdx = 0
        finalRankReported = false
        finalPosition = 1
        particles.clear()
        confetti.clear()
        dragTargetLaneX = null
        nitroRequested = false

        // 3 distinct AI rival cars lined up in 1 vs 3 formation!
        rivals.clear()
        val rivalConfigs = listOf(
            Triple("R1", RivalBlue to RivalBlueDark, Color(0xFF90CAF9)),
            Triple("R2", RivalGreen to RivalGreenDark, Color(0xFFB9F6CA)),
            Triple("R3", RivalYellow to RivalYellowDark, Color(0xFFFFF59D))
        )
        val startLanes = listOf(-1.5f, 0.5f, 1.5f)
        val startOffsets = listOf(120f, 185f, 70f)
        val baseRatios = listOf(0.95f, 1.01f, 0.90f)

        rivalConfigs.forEachIndexed { idx, (label, colors, stripe) ->
            rivals.add(
                RivalCar(
                    id = idx + 1,
                    label = label,
                    bodyColor = colors.first,
                    darkColor = colors.second,
                    stripeColor = stripe,
                    laneX = startLanes[idx],
                    targetLaneX = startLanes[idx],
                    distance = startOffsets[idx],
                    speed = 0f,
                    baseSpeedRatio = baseRatios[idx],
                    laneTimer = 1.4f + idx * 0.7f
                )
            )
        }

        // Generate Boost Pads evenly along the 500 km highway
        boostPads.clear()
        val padStep = (levelSpec.distanceMeters - 1000f) / levelSpec.boostPadCount.coerceAtLeast(1)
        for (i in 0 until levelSpec.boostPadCount) {
            val d = 640f + i * padStep + rng.nextFloat() * 140f
            val lane = rng.nextInt(4)
            boostPads.add(BoostPad(laneIndex = lane, distance = d))
        }

        // Generate Track Hazards avoiding boost pads
        hazards.clear()
        val activeHazards = (levelSpec.hazardCount * speedMode.hazardChance).toInt().coerceAtLeast(4)
        val hazStep = (levelSpec.distanceMeters - 1200f) / activeHazards.coerceAtLeast(1)
        for (i in 0 until activeHazards) {
            val d = 820f + i * hazStep + rng.nextFloat() * 180f
            var lane = rng.nextInt(4)
            val clashesBoost = boostPads.any { abs(it.distance - d) < 280f && it.laneIndex == lane }
            if (clashesBoost) lane = (lane + 2) % 4
            hazards.add(TrackHazard(laneIndex = lane, distance = d))
        }

        // Generate collectible spinning coins in fun racing lines & ribbons across the 500 km road!
        roadCoins.clear()
        val groupCount = (levelSpec.roadCoinCount / 3).coerceAtLeast(8)
        val coinGroupStep = (levelSpec.distanceMeters - 900f) / groupCount
        for (g in 0 until groupCount) {
            val baseDist = 420f + g * coinGroupStep + rng.nextFloat() * 110f
            var lane = rng.nextInt(4)
            val clashesHazard = hazards.any { abs(it.distance - baseDist) < 260f && it.laneIndex == lane }
            if (clashesHazard) lane = (lane + 1) % 4
            // Place a line of 3 coins (+ occasional 5-coin super coin!)
            val hasSuperCoin = g % 4 == 3
            for (k in 0..2) {
                val value = if (hasSuperCoin && k == 2) 5 else 1
                val d = baseDist + k * 95f
                if (d < levelSpec.distanceMeters - 300f) {
                    roadCoins.add(RoadCoin(laneIndex = lane, distance = d, value = value))
                }
            }
        }
    }

    fun setNitroHeld(held: Boolean) {
        if (held && phase == RacePhase.RACING && nitroCharge >= 0.2f && !nitroActive) {
            nitroActive = true
            showBanner("NITRO BOOST!", 0.8f)
            onBoost()
        }
        nitroRequested = held
    }

    fun togglePause() {
        phase = when (phase) {
            RacePhase.RACING -> RacePhase.PAUSED
            RacePhase.PAUSED -> RacePhase.RACING
            else -> phase
        }
    }

    fun pauseIfActive() {
        if (phase == RacePhase.RACING) {
            phase = RacePhase.PAUSED
        }
    }

    fun resume() {
        if (phase == RacePhase.PAUSED) {
            phase = RacePhase.RACING
        }
    }

    private fun showBanner(text: String, duration: Float) {
        bannerText = text
        bannerTimer = duration
    }

    private fun effectivePlayerMaxSpeed(): Float {
        return speedMode.playerMaxSpeed * playerSkin.speedMultiplier
    }

    fun currentDistanceKm(): Float {
        val frac = (playerDistance / levelSpec.distanceMeters).coerceIn(0f, 1f)
        return frac * levelSpec.roadLengthKm
    }

    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        animationTime += dt

        if (phase == RacePhase.PAUSED) return

        // Update confetti continuously during finish celebration
        if (phase == RacePhase.FINISHED) {
            updateParticles(dt)
            updateConfetti(dt)
            playerSpeed = (playerSpeed - 220f * dt).coerceAtLeast(80f)
            playerDistance += playerSpeed * dt * 0.35f
            worldScrollOffset += playerSpeed * dt * 0.35f
            return
        }

        if (phase == RacePhase.COUNTDOWN) {
            countdownTimer -= dt
            val countInt = when {
                countdownTimer > 2.0f -> 3
                countdownTimer > 1.0f -> 2
                countdownTimer > 0.15f -> 1
                else -> 0
            }
            if (countInt in 1..3 && countInt < lastCountdownBeep) {
                lastCountdownBeep = countInt
                onCountdownTick()
            }
            if (countdownTimer <= 0f) {
                phase = RacePhase.RACING
                playerSpeed = effectivePlayerMaxSpeed() * 0.25f
                showBanner("500 KM • GO!", 1.0f)
                onGo()
            }
            return
        }

        // ACTIVE RACING
        elapsedRaceMs += (dt * 1000f).toLong()
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) bannerText = null
        }
        if (bumpFlash > 0f) bumpFlash = (bumpFlash - dt * 3f).coerceAtLeast(0f)
        if (shakeIntensity > 0f) shakeIntensity = (shakeIntensity - dt * 28f).coerceAtLeast(0f)
        if (boostSurgeTimer > 0f) boostSurgeTimer = (boostSurgeTimer - dt).coerceAtLeast(0f)
        if (hazardSlowTimer > 0f) hazardSlowTimer = (hazardSlowTimer - dt).coerceAtLeast(0f)

        // Nitro update
        if (nitroActive) {
            nitroCharge = (nitroCharge - dt * 0.40f).coerceAtLeast(0f)
            if (nitroCharge <= 0.01f) {
                nitroActive = false
                nitroRequested = false
            }
        } else {
            nitroCharge = (nitroCharge + dt * 0.08f).coerceAtMost(1f)
            if (nitroRequested && nitroCharge >= 0.28f) {
                nitroActive = true
                onBoost()
            }
        }

        // Target player speed scaled by SpeedMode + CarSkin bonus + Nitro + Boost + Hazards
        val roadGripFactor = if (abs(playerLaneX) > 1.56f) 0.87f else 1.0f
        var targetMax = effectivePlayerMaxSpeed() * roadGripFactor
        if (nitroActive) targetMax *= 1.32f
        if (boostSurgeTimer > 0f) targetMax *= 1.24f
        if (hazardSlowTimer > 0f) targetMax *= 0.64f

        val accelRate = when {
            nitroActive || boostSurgeTimer > 0f -> speedMode.playerAccel * 2.15f
            playerSpeed < targetMax -> speedMode.playerAccel * playerSkin.speedMultiplier
            else -> speedMode.playerAccel * 0.9f
        }
        playerSpeed = if (playerSpeed < targetMax) {
            (playerSpeed + accelRate * dt).coerceAtMost(targetMax)
        } else {
            (playerSpeed - accelRate * dt).coerceAtLeast(targetMax)
        }

        val currentKmh = currentDisplaySpeedKmh()
        if (currentKmh > topSpeedKmhRecorded) topSpeedKmhRecorded = currentKmh

        // Steering input (touch buttons or direct drag)
        var steerInput = 0f
        if (steerLeftHeld) steerInput -= 1f
        if (steerRightHeld) steerInput += 1f

        val dragTarget = dragTargetLaneX
        if (steerInput != 0f) {
            dragTargetLaneX = null
            playerLaneX = (playerLaneX + steerInput * speedMode.steeringSpeed * dt)
                .coerceIn(MIN_LANE_X, MAX_LANE_X)
            playerTilt += ((steerInput * 11f) - playerTilt) * (dt * 10f).coerceAtMost(1f)
        } else if (dragTarget != null) {
            val delta = dragTarget - playerLaneX
            val maxMove = speedMode.steeringSpeed * 1.48f * dt
            val stepMove = delta.coerceIn(-maxMove, maxMove)
            playerLaneX = (playerLaneX + stepMove).coerceIn(MIN_LANE_X, MAX_LANE_X)
            val desiredTilt = (delta * 16f).coerceIn(-12f, 12f)
            playerTilt += (desiredTilt - playerTilt) * (dt * 11f).coerceAtMost(1f)
            if (abs(delta) < 0.03f) dragTargetLaneX = null
        } else {
            playerTilt += (0f - playerTilt) * (dt * 9f).coerceAtMost(1f)
        }

        // Move player forward
        playerDistance += playerSpeed * dt
        worldScrollOffset += playerSpeed * dt

        // 500 km Milestone banners!
        val kmNow = currentDistanceKm()
        if (nextMilestoneIdx < MILESTONES_KM.size && kmNow >= MILESTONES_KM[nextMilestoneIdx]) {
            val milestone = MILESTONES_KM[nextMilestoneIdx]
            val msg = if (milestone == 450) "FINAL 50 KM!" else "$milestone / 500 KM!"
            showBanner(msg, 0.9f)
            nextMilestoneIdx++
        }

        // Update 3 AI rival cars
        updateRivals(dt)

        // Check Collectible Road Coins!
        for (coin in roadCoins) {
            if (!coin.collected && abs(playerDistance - coin.distance) < 62f && abs(playerLaneX - coin.laneX) < 0.60f) {
                coin.collected = true
                roadCoinsCollected += coin.value
                nitroCharge = (nitroCharge + 0.04f).coerceAtMost(1f)
                onCoin()
                spawnSparkBurst(
                    coin.laneX,
                    if (coin.value >= 5) NitroCyan else TrophyGold,
                    if (coin.value >= 5) 14 else 7
                )
                if (coin.value >= 5) {
                    showBanner("+5 COINS!", 0.65f)
                }
            }
        }

        // Check Boost Pads
        for (pad in boostPads) {
            if (!pad.used && abs(playerDistance - pad.distance) < 62f && abs(playerLaneX - pad.laneX) < 0.56f) {
                pad.used = true
                boostSurgeTimer = 1.25f
                nitroCharge = (nitroCharge + 0.30f).coerceAtMost(1f)
                showBanner("SPEED PAD!", 0.7f)
                onBoost()
                spawnSparkBurst(playerLaneX, NitroCyan, 12)
            }
        }

        // Check Track Hazards
        for (hazard in hazards) {
            if (!hazard.hit && abs(playerDistance - hazard.distance) < 56f && abs(playerLaneX - hazard.laneX) < 0.50f) {
                hazard.hit = true
                hazardSlowTimer = 0.75f
                playerSpeed *= 0.66f
                bumpFlash = 1f
                shakeIntensity = 12f
                showBanner("WATCH OUT!", 0.6f)
                onBump()
                spawnSparkBurst(playerLaneX, Color(0xFFFF6D00), 14)
            }
        }

        // Check Player vs Rival Car collisions
        for (rival in rivals) {
            val dDiff = playerDistance - rival.distance
            val xDiff = playerLaneX - rival.laneX
            if (abs(dDiff) < CAR_COLLISION_DIST && abs(xDiff) < CAR_COLLISION_X) {
                val pushDir = if (xDiff >= 0f) 1f else -1f
                val overlapX = (CAR_COLLISION_X - abs(xDiff)) * 0.55f
                playerLaneX = (playerLaneX + pushDir * overlapX).coerceIn(MIN_LANE_X, MAX_LANE_X)
                rival.laneX = (rival.laneX - pushDir * overlapX * 0.8f).coerceIn(MIN_LANE_X, MAX_LANE_X)
                rival.targetLaneX = rival.laneX

                if (dDiff < 0f) {
                    playerSpeed *= 0.89f
                    rival.speed *= 1.04f
                }
                bumpFlash = 0.75f
                rival.bumpFlash = 0.8f
                shakeIntensity = 8f
                onBump()
                spawnSparkBurst((playerLaneX + rival.laneX) * 0.5f, TrophyGold, 9)
            }
        }

        // Exhaust particles while racing / nitro
        spawnParticleAccum += dt * (if (nitroActive || boostSurgeTimer > 0f) 50f else 14f)
        while (spawnParticleAccum >= 1f) {
            spawnParticleAccum -= 1f
            val color = if (nitroActive || boostSurgeTimer > 0f) {
                if (rng.nextBoolean()) NitroCyan else Color.White
            } else {
                Color(0xFFFFAB40)
            }
            particles.add(
                RaceParticle(
                    xNorm = playerLaneX + (rng.nextFloat() - 0.5f) * 0.18f,
                    yScreenOffset = 58f,
                    vx = (rng.nextFloat() - 0.5f) * 0.35f,
                    vy = if (nitroActive) 340f else 160f,
                    life = if (nitroActive) 0.32f else 0.18f,
                    maxLife = if (nitroActive) 0.32f else 0.18f,
                    size = if (nitroActive) 10f else 5f,
                    color = color
                )
            )
        }
        updateParticles(dt)

        // Check 500 km Finish Line!
        if (playerDistance >= levelSpec.distanceMeters && !finalRankReported) {
            playerFinishedTimeMs = elapsedRaceMs
            finalPosition = computeCurrentPosition()
            finalRankReported = true
            phase = RacePhase.FINISHED
            nitroActive = false
            if (finalPosition == 1) {
                spawnCelebrationConfetti()
            }
            onFinish(finalPosition, elapsedRaceMs, topSpeedKmhRecorded, roadCoinsCollected)
        }
    }

    private fun updateRivals(dt: Float) {
        val levelMult = levelSpec.rivalBaseMultiplier * speedMode.rivalSpeedFactor
        for (rival in rivals) {
            if (rival.bumpFlash > 0f) rival.bumpFlash = (rival.bumpFlash - dt * 3f).coerceAtLeast(0f)

            val gap = playerDistance - rival.distance
            val rubberBand = when {
                gap > 750f -> 1.13f
                gap > 280f -> 1.05f
                gap < -750f -> 0.87f
                gap < -300f -> 0.94f
                else -> 1.0f
            }
            val wave = 1f + sin((animationTime * 1.1f + rival.id * 2.1f).toDouble()).toFloat() * 0.03f
            val desiredSpeed = speedMode.playerMaxSpeed * levelMult * rival.baseSpeedRatio * rubberBand * wave

            rival.speed += (desiredSpeed - rival.speed) * (dt * 2.8f).coerceAtMost(1f)
            rival.distance += rival.speed * dt

            if (rival.distance >= levelSpec.distanceMeters && rival.finishedTimeMs == null) {
                rival.finishedTimeMs = elapsedRaceMs
            }

            // Smart AI lane changing & hazard dodging
            rival.laneTimer -= dt
            val dangerAhead = hazards.firstOrNull {
                !it.hit && it.distance > rival.distance && it.distance - rival.distance < 340f && abs(it.laneX - rival.laneX) < 0.55f
            }
            if (dangerAhead != null) {
                val safeLanes = LANE_CENTERS.filter { lane ->
                    abs(lane - dangerAhead.laneX) > 0.7f &&
                        rivals.none { other -> other.id != rival.id && abs(other.distance - rival.distance) < 160f && abs(other.laneX - lane) < 0.65f }
                }
                if (safeLanes.isNotEmpty()) {
                    rival.targetLaneX = safeLanes.minBy { abs(it - rival.laneX) }
                    rival.laneTimer = 1.2f
                }
            } else if (rival.laneTimer <= 0f) {
                rival.laneTimer = 1.5f + rng.nextFloat() * 2.0f
                val candidate = LANE_CENTERS[rng.nextInt(4)]
                val blocked = rivals.any { other ->
                    other.id != rival.id && abs(other.distance - rival.distance) < 190f && abs(other.laneX - candidate) < 0.7f
                }
                if (!blocked) rival.targetLaneX = candidate
            }

            val laneDiff = rival.targetLaneX - rival.laneX
            val maxMove = 1.65f * dt
            val move = laneDiff.coerceIn(-maxMove, maxMove)
            rival.laneX = (rival.laneX + move).coerceIn(MIN_LANE_X, MAX_LANE_X)
            val targetTilt = (laneDiff * 12f).coerceIn(-9f, 9f)
            rival.steeringTilt += (targetTilt - rival.steeringTilt) * (dt * 8f).coerceAtMost(1f)
        }
    }

    private fun spawnSparkBurst(laneX: Float, color: Color, count: Int) {
        repeat(count) {
            particles.add(
                RaceParticle(
                    xNorm = laneX + (rng.nextFloat() - 0.5f) * 0.25f,
                    yScreenOffset = (rng.nextFloat() - 0.5f) * 30f,
                    vx = (rng.nextFloat() - 0.5f) * 3.2f,
                    vy = (rng.nextFloat() - 0.5f) * 260f,
                    life = 0.28f + rng.nextFloat() * 0.22f,
                    maxLife = 0.50f,
                    size = 4f + rng.nextFloat() * 5f,
                    color = color
                )
            )
        }
    }

    private fun spawnCelebrationConfetti() {
        val colors = listOf(TrophyGold, Color(0xFFFF3B30), NitroCyan, Color(0xFF00E676), Color.White, Color(0xFFD500F9))
        repeat(60) {
            confetti.add(
                ConfettiPiece(
                    x = rng.nextFloat(),
                    y = -rng.nextFloat() * 0.4f,
                    vx = (rng.nextFloat() - 0.5f) * 0.25f,
                    vy = 0.30f + rng.nextFloat() * 0.45f,
                    size = 6f + rng.nextFloat() * 8f,
                    angle = rng.nextFloat() * 360f,
                    spin = (rng.nextFloat() - 0.5f) * 260f,
                    color = colors[rng.nextInt(colors.size)]
                )
            )
        }
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.life -= dt
            if (p.life <= 0f) {
                iter.remove()
            } else {
                p.xNorm += p.vx * dt
                p.yScreenOffset += p.vy * dt
            }
        }
    }

    private fun updateConfetti(dt: Float) {
        for (c in confetti) {
            c.x += c.vx * dt
            c.y += c.vy * dt
            c.angle += c.spin * dt
            if (c.y > 1.1f) {
                c.y = -0.05f
                c.x = rng.nextFloat()
            }
        }
    }

    fun computeCurrentPosition(): Int {
        var ahead = 0
        for (r in rivals) {
            if (r.distance > playerDistance) ahead++
        }
        return (ahead + 1).coerceIn(1, 4)
    }

    fun currentDisplaySpeedKmh(): Int {
        val baseRatio = (playerSpeed / speedMode.playerMaxSpeed).coerceIn(0f, 1.65f)
        val bonus = (playerSkin.speedBonusKmh * (baseRatio.coerceAtMost(1f)))
        return (baseRatio * speedMode.displayMaxKmh + bonus).toInt().coerceAtLeast(0)
    }

    fun countdownDisplay(): Int = when {
        countdownTimer > 2.0f -> 3
        countdownTimer > 1.0f -> 2
        countdownTimer > 0.15f -> 1
        else -> 0
    }

    fun snapshot(): RaceSnapshot {
        val dist = levelSpec.distanceMeters
        return RaceSnapshot(
            phase = phase,
            countdownValue = countdownDisplay(),
            playerPosition = if (phase == RacePhase.FINISHED) finalPosition else computeCurrentPosition(),
            playerSpeedKmh = currentDisplaySpeedKmh(),
            distanceKm = currentDistanceKm(),
            roadLengthKm = levelSpec.roadLengthKm,
            progressFraction = (playerDistance / dist).coerceIn(0f, 1f),
            rivalProgresses = rivals.map { (it.distance / dist).coerceIn(0f, 1f) },
            nitroCharge = nitroCharge,
            nitroActive = nitroActive,
            roadCoinsCollected = roadCoinsCollected,
            raceTimeMs = elapsedRaceMs,
            bannerText = bannerText,
            levelNumber = levelSpec.levelNumber,
            road = levelSpec.road,
            speedMode = speedMode,
            topSpeedKmh = topSpeedKmhRecorded
        )
    }
}
