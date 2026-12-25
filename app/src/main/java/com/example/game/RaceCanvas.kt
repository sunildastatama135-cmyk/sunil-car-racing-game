package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.RoadTheme
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.TrophyGold
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

@Composable
fun RaceCanvas(
    engine: RaceEngine,
    frameTick: Long,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(engine) {
                detectTapGestures { offset ->
                    val roadW = size.width * 0.78f
                    val roadLeft = (size.width - roadW) * 0.5f
                    val norm = ((offset.x - roadLeft) / roadW) * 4f - 2f
                    engine.dragTargetLaneX = norm.coerceIn(RaceEngine.MIN_LANE_X, RaceEngine.MAX_LANE_X)
                }
            }
            .pointerInput(engine) {
                detectDragGestures(
                    onDrag = { change, _ ->
                        change.consume()
                        val roadW = size.width * 0.78f
                        val roadLeft = (size.width - roadW) * 0.5f
                        val norm = ((change.position.x - roadLeft) / roadW) * 4f - 2f
                        engine.dragTargetLaneX = norm.coerceIn(RaceEngine.MIN_LANE_X, RaceEngine.MAX_LANE_X)
                    },
                    onDragEnd = { engine.dragTargetLaneX = null },
                    onDragCancel = { engine.dragTargetLaneX = null }
                )
            }
    ) {
        if (frameTick < 0L) return@Canvas

        val w = size.width
        val h = size.height
        val road = engine.levelSpec.road

        val shakeX = if (engine.shakeIntensity > 0f) {
            sin((engine.animationTime * 75f).toDouble()).toFloat() * engine.shakeIntensity
        } else 0f
        val shakeY = if (engine.shakeIntensity > 0f) {
            sin((engine.animationTime * 61f).toDouble()).toFloat() * engine.shakeIntensity * 0.6f
        } else 0f

        val roadWidth = w * 0.78f
        val roadLeft = (w - roadWidth) * 0.5f + shakeX
        val roadRight = roadLeft + roadWidth
        val laneWidth = roadWidth / 4f
        val playerScreenY = h * 0.69f + shakeY
        val pxPerUnit = h / (RaceEngine.ROAD_VIEW_AHEAD + RaceEngine.ROAD_VIEW_BEHIND)

        // 1. Scenic shoulders for all 10 Roads
        drawRoadShoulders(
            road = road,
            scrollOffset = engine.worldScrollOffset,
            pxPerUnit = pxPerUnit,
            roadLeft = roadLeft,
            roadRight = roadRight,
            w = w,
            h = h,
            animTime = engine.animationTime
        )

        // 2. Road asphalt base & speed banding
        drawRect(
            color = road.asphaltColor,
            topLeft = Offset(roadLeft, 0f),
            size = Size(roadWidth, h)
        )
        val bandSpacing = 120f
        val bandScroll = (engine.worldScrollOffset % (bandSpacing * 2f))
        var bandDist = -bandSpacing * 2f + bandScroll
        while (bandDist < h + bandSpacing) {
            drawRect(
                color = road.asphaltAltColor.copy(alpha = 0.6f),
                topLeft = Offset(roadLeft, bandDist),
                size = Size(roadWidth, bandSpacing * 0.55f)
            )
            bandDist += bandSpacing * 2f
        }

        // Special ambient sheen for night/volcanic/solar roads
        when (road) {
            RoadTheme.NEON_NIGHTWAY -> {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0x33FF00A8), Color.Transparent, Color(0x2200E5FF), Color.Transparent, Color(0x33FF00A8)),
                        startX = roadLeft,
                        endX = roadRight
                    ),
                    topLeft = Offset(roadLeft, 0f),
                    size = Size(roadWidth, h)
                )
            }
            RoadTheme.SOLAR_SKYWAY -> {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0x28FFC107), Color.Transparent, Color(0x2200E5FF), Color.Transparent, Color(0x28FFC107)),
                        startX = roadLeft,
                        endX = roadRight
                    ),
                    topLeft = Offset(roadLeft, 0f),
                    size = Size(roadWidth, h)
                )
            }
            RoadTheme.VOLCANIC_RIDGE -> {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0x2AFF5722), Color.Transparent, Color.Transparent, Color(0x2AFF5722)),
                        startX = roadLeft,
                        endX = roadRight
                    ),
                    topLeft = Offset(roadLeft, 0f),
                    size = Size(roadWidth, h)
                )
            }
            else -> {}
        }

        // 3. Alternating racing curbs
        val curbWidth = w * 0.032f
        val curbStepPx = 56f
        val curbOffset = (engine.worldScrollOffset * pxPerUnit) % (curbStepPx * 2f)
        var cy = -curbStepPx * 2f + curbOffset
        var idx = 0
        while (cy < h + curbStepPx) {
            val col = if (idx % 2 == 0) road.curbPrimary else road.curbSecondary
            drawRect(color = col, topLeft = Offset(roadLeft - curbWidth, cy), size = Size(curbWidth, curbStepPx))
            drawRect(color = col, topLeft = Offset(roadRight, cy), size = Size(curbWidth, curbStepPx))
            cy += curbStepPx
            idx++
        }

        // Guardrails
        val railW = 4f
        drawRect(color = road.borderColor, topLeft = Offset(roadLeft - curbWidth - railW, 0f), size = Size(railW, h))
        drawRect(color = road.borderColor, topLeft = Offset(roadRight + curbWidth, 0f), size = Size(railW, h))

        // 4. Lane dividers (4 lanes)
        val dashLen = 46f
        val dashGap = 44f
        val cycle = dashLen + dashGap
        val dashOffset = (engine.worldScrollOffset * pxPerUnit) % cycle
        for (laneIdx in 1..3) {
            val x = roadLeft + laneWidth * laneIdx
            val isCenter = laneIdx == 2
            var dy = -cycle + dashOffset
            while (dy < h + cycle) {
                drawRoundRect(
                    color = if (isCenter && road == RoadTheme.CITY_HIGHWAY) Color(0xFFFFD54F)
                    else road.laneLineColor.copy(alpha = if (isCenter) 0.9f else 0.55f),
                    topLeft = Offset(x - (if (isCenter) 4f else 2.5f), dy),
                    size = Size(if (isCenter) 8f else 5f, dashLen),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                dy += cycle
            }
        }

        // 5. Checkered Finish Line (500 km mark!)
        val finishY = playerScreenY - (engine.levelSpec.distanceMeters - engine.playerDistance) * pxPerUnit
        if (finishY > -120f && finishY < h + 120f) {
            drawFinishLine(roadLeft, roadWidth, finishY, curbWidth)
        }

        // Start line decal at 0 km
        val startY = playerScreenY + engine.playerDistance * pxPerUnit
        if (startY > -60f && startY < h + 60f) {
            drawRect(
                color = Color.White.copy(alpha = 0.7f),
                topLeft = Offset(roadLeft, startY),
                size = Size(roadWidth, 10f)
            )
        }

        // 6. Track Boost Pads
        for (pad in engine.boostPads) {
            val padY = playerScreenY - (pad.distance - engine.playerDistance) * pxPerUnit
            if (padY > -90f && padY < h + 90f) {
                val padX = roadLeft + (pad.laneX + 2f) * laneWidth
                drawBoostPad(padX, padY, laneWidth * 0.64f, engine.animationTime, pad.used)
            }
        }

        // 7. Spinning Collectible Coins along the road!
        for (coin in engine.roadCoins) {
            if (coin.collected) continue
            val coinY = playerScreenY - (coin.distance - engine.playerDistance) * pxPerUnit
            if (coinY > -60f && coinY < h + 60f) {
                val coinX = roadLeft + (coin.laneX + 2f) * laneWidth
                drawRoadCoin(coinX, coinY, laneWidth * 0.25f, engine.animationTime, coin.distance, coin.value >= 5)
            }
        }

        // 8. Track Hazards
        for (hazard in engine.hazards) {
            if (hazard.hit) continue
            val hy = playerScreenY - (hazard.distance - engine.playerDistance) * pxPerUnit
            if (hy > -90f && hy < h + 90f) {
                val hx = roadLeft + (hazard.laneX + 2f) * laneWidth
                drawHazardBarrier(hx, hy, laneWidth * 0.56f)
            }
        }

        val carWidth = laneWidth * 0.62f
        val carHeight = carWidth * 1.92f

        // 9. Exhaust & Spark Particles
        for (p in engine.particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            val px = roadLeft + (p.xNorm + 2f) * laneWidth
            val py = playerScreenY + p.yScreenOffset
            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.size * (0.5f + alpha * 0.6f),
                center = Offset(px, py)
            )
        }

        val darkRoad = road == RoadTheme.NEON_NIGHTWAY ||
            road == RoadTheme.CITY_HIGHWAY ||
            road == RoadTheme.VOLCANIC_RIDGE ||
            road == RoadTheme.SOLAR_SKYWAY

        // 10. Draw 3 AI Rival Cars
        for (rival in engine.rivals) {
            val ry = playerScreenY - (rival.distance - engine.playerDistance) * pxPerUnit
            if (ry > -carHeight - 60f && ry < h + carHeight + 60f) {
                val rx = roadLeft + (rival.laneX + 2f) * laneWidth
                drawSportsCar(
                    cx = rx,
                    cy = ry,
                    carW = carWidth,
                    carH = carHeight,
                    bodyColor = if (rival.bumpFlash > 0.25f) Color.White else rival.bodyColor,
                    darkColor = rival.darkColor,
                    stripeColor = rival.stripeColor,
                    tiltDeg = rival.steeringTilt,
                    headlightGlow = darkRoad,
                    isNitro = false,
                    isPlayer = false,
                    glowColor = rival.bodyColor
                )
            }
        }

        // 11. Draw Player's Car
        val playerX = roadLeft + (engine.playerLaneX + 2f) * laneWidth
        val skin = engine.playerSkin
        drawSportsCar(
            cx = playerX,
            cy = playerScreenY,
            carW = carWidth * 1.05f,
            carH = carHeight * 1.05f,
            bodyColor = if (engine.bumpFlash > 0.3f) Color.White else skin.bodyColor,
            darkColor = skin.bodyDarkColor,
            stripeColor = skin.stripeColor,
            tiltDeg = engine.playerTilt,
            headlightGlow = darkRoad,
            isNitro = engine.nitroActive,
            isPlayer = true,
            glowColor = if (engine.nitroActive) NitroCyan else skin.glowColor
        )

        // 12. Overhead light arches on Neon Nightway & Solar Skyway
        if (road == RoadTheme.NEON_NIGHTWAY || road == RoadTheme.SOLAR_SKYWAY) {
            val archSpacing = 440f
            val archScroll = (engine.worldScrollOffset * pxPerUnit) % archSpacing
            val primaryArch = if (road == RoadTheme.SOLAR_SKYWAY) Color(0x66FFC107) else Color(0x55FF00A8)
            var ay = -archSpacing + archScroll
            while (ay < h + archSpacing) {
                drawLine(primaryArch, Offset(roadLeft - curbWidth, ay), Offset(roadRight + curbWidth, ay), strokeWidth = 6f)
                drawLine(Color(0x7700E5FF), Offset(roadLeft - curbWidth, ay + 6f), Offset(roadRight + curbWidth, ay + 6f), strokeWidth = 2.5f)
                ay += archSpacing
            }
        }

        // 13. Speed lines
        val showLines = engine.nitroActive || engine.playerSpeed > 440f
        if (showLines) {
            val lineAlpha = if (engine.nitroActive) 0.55f else 0.22f
            val lineColor = if (engine.nitroActive) NitroCyan else Color.White
            val lineCount = if (engine.nitroActive) 12 else 6
            for (i in 0 until lineCount) {
                val sideLeft = i % 2 == 0
                val xPos = if (sideLeft) w * (0.02f + (i * 0.015f)) else w * (0.98f - ((i - 1) * 0.015f))
                val yOffset = ((engine.animationTime * 1900f + i * 213f) % (h + 240f)) - 120f
                drawLine(
                    color = lineColor.copy(alpha = lineAlpha),
                    start = Offset(xPos, yOffset),
                    end = Offset(xPos, yOffset + (if (engine.nitroActive) 110f else 60f)),
                    strokeWidth = if (engine.nitroActive) 4f else 2.5f
                )
            }
        }

        // 14. Victory Confetti Rain
        if (engine.confetti.isNotEmpty()) {
            for (c in engine.confetti) {
                rotate(degrees = c.angle, pivot = Offset(c.x * w, c.y * h)) {
                    drawRect(
                        color = c.color,
                        topLeft = Offset(c.x * w - c.size * 0.5f, c.y * h - c.size * 0.3f),
                        size = Size(c.size, c.size * 0.6f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawRoadCoin(
    cx: Float,
    cy: Float,
    baseRadius: Float,
    animTime: Float,
    seed: Float,
    isSuperCoin: Boolean
) {
    val spinScale = abs(cos((animTime * 4.5f + seed * 0.01f).toDouble())).toFloat().coerceAtLeast(0.28f)
    val r = if (isSuperCoin) baseRadius * 1.25f else baseRadius
    val glowColor = if (isSuperCoin) NitroCyan else TrophyGold
    val outerColor = if (isSuperCoin) Color(0xFFFFD700) else Color(0xFFFFB300)
    val innerColor = if (isSuperCoin) Color(0xFFFFFDE7) else Color(0xFFFFE082)

    // Soft halo glow
    drawCircle(
        color = glowColor.copy(alpha = 0.28f),
        radius = r * 1.48f,
        center = Offset(cx, cy)
    )
    // Spinning 3D coin ellipse
    drawOval(
        color = Color(0xFF996300),
        topLeft = Offset(cx - r * spinScale + 2f, cy - r + 2f),
        size = Size(r * 2f * spinScale, r * 2f)
    )
    drawOval(
        color = outerColor,
        topLeft = Offset(cx - r * spinScale, cy - r),
        size = Size(r * 2f * spinScale, r * 2f)
    )
    drawOval(
        color = innerColor,
        topLeft = Offset(cx - r * 0.65f * spinScale, cy - r * 0.65f),
        size = Size(r * 1.3f * spinScale, r * 1.3f)
    )
    if (isSuperCoin) {
        drawCircle(
            color = NitroCyan.copy(alpha = 0.85f),
            radius = r * 0.26f,
            center = Offset(cx, cy)
        )
    }
}

private fun DrawScope.drawRoadShoulders(
    road: RoadTheme,
    scrollOffset: Float,
    pxPerUnit: Float,
    roadLeft: Float,
    roadRight: Float,
    w: Float,
    h: Float,
    animTime: Float
) {
    drawRect(color = road.shoulderColor, topLeft = Offset.Zero, size = Size(w, h))

    val propSpacing = 170f
    val scrollPx = scrollOffset * pxPerUnit
    val firstIndex = floor(scrollPx / propSpacing).toInt()
    val startOffset = (scrollPx % propSpacing) - propSpacing

    var y = startOffset
    var idx = firstIndex
    while (y < h + propSpacing) {
        val leftX = (roadLeft * 0.42f).coerceAtLeast(16f)
        val rightX = roadRight + ((w - roadRight) * 0.58f)
        when (road) {
            RoadTheme.CITY_HIGHWAY -> {
                drawRoundRect(road.shoulderAccent, Offset(leftX - 22f, y - 34f), Size(34f, 68f), CornerRadius(6f, 6f))
                drawRoundRect(road.shoulderAccent, Offset(rightX - 12f, y - 34f), Size(34f, 68f), CornerRadius(6f, 6f))
                if (abs(idx) % 2 == 0) {
                    drawCircle(Color(0x33FFD54F), 30f, Offset(roadLeft - 10f, y))
                    drawCircle(Color(0x33FFD54F), 30f, Offset(roadRight + 10f, y))
                }
            }
            RoadTheme.DESERT_CANYON -> {
                drawCircle(road.shoulderAccent, 26f, Offset(leftX - 8f, y + 20f))
                drawCircle(Color(0xFF8D4019), 16f, Offset(rightX + 8f, y - 10f))
                if (abs(idx) % 2 == 1) {
                    drawCircle(Color(0xFF2E7D32), 10f, Offset(leftX + 10f, y - 12f))
                    drawCircle(Color(0xFF388E3C), 8f, Offset(rightX - 12f, y + 26f))
                }
            }
            RoadTheme.COASTAL_BRIDGE -> {
                val waveShift = sin((animTime * 2.5f + idx).toDouble()).toFloat() * 8f
                drawRoundRect(Color(0x66FFFFFF), Offset(leftX - 20f + waveShift, y), Size(32f, 5f), CornerRadius(3f, 3f))
                drawRoundRect(Color(0x66FFFFFF), Offset(rightX - 14f - waveShift, y + 30f), Size(32f, 5f), CornerRadius(3f, 3f))
                drawRect(Color(0xFFCBD5E1), Offset(roadLeft - 22f, y), Size(10f, 18f))
                drawRect(Color(0xFFCBD5E1), Offset(roadRight + 12f, y), Size(10f, 18f))
            }
            RoadTheme.PINE_FOREST -> {
                val r = if (abs(idx) % 2 == 0) 24f else 19f
                drawCircle(Color(0xFF0E2F1F), r + 3f, Offset(leftX + 3f, y + 4f))
                drawCircle(Color(0xFF2E7D4F), r, Offset(leftX, y))
                drawCircle(Color(0xFF4CAF76), r * 0.55f, Offset(leftX - 3f, y - 3f))
                drawCircle(Color(0xFF0E2F1F), r + 3f, Offset(rightX + 3f, y + 44f))
                drawCircle(Color(0xFF2E7D4F), r, Offset(rightX, y + 40f))
                drawCircle(Color(0xFF4CAF76), r * 0.55f, Offset(rightX - 3f, y + 37f))
            }
            RoadTheme.NEON_NIGHTWAY -> {
                drawLine(Color(0x4400E5FF), Offset(0f, y), Offset(roadLeft - 14f, y), strokeWidth = 2f)
                drawLine(Color(0x44FF00A8), Offset(roadRight + 14f, y), Offset(w, y), strokeWidth = 2f)
                drawCircle(if (abs(idx) % 2 == 0) Color(0xCC00E5FF) else Color(0xCCFF00A8), 7f, Offset(leftX, y))
                drawCircle(if (abs(idx) % 2 == 0) Color(0xCCFF00A8) else Color(0xCC00E5FF), 7f, Offset(rightX, y))
            }
            RoadTheme.ARCTIC_GLACIER -> {
                drawCircle(Color.White.copy(alpha = 0.78f), 22f, Offset(leftX, y))
                drawCircle(Color(0xFF93C5FD).copy(alpha = 0.55f), 14f, Offset(leftX + 8f, y + 26f))
                drawCircle(Color.White.copy(alpha = 0.78f), 20f, Offset(rightX, y + 34f))
                drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.5f), 12f, Offset(rightX - 8f, y - 4f))
            }
            RoadTheme.VOLCANIC_RIDGE -> {
                val glow = 0.55f + 0.35f * sin((animTime * 4f + idx).toDouble()).toFloat()
                drawCircle(Color(0xFFFF5722).copy(alpha = glow), 18f, Offset(leftX - 4f, y + 10f))
                drawCircle(Color(0xFFFFD600).copy(alpha = glow * 0.8f), 8f, Offset(leftX - 4f, y + 10f))
                drawCircle(Color(0xFFFF3D00).copy(alpha = glow), 16f, Offset(rightX + 4f, y + 32f))
                drawCircle(Color(0xFF1F1210), 12f, Offset(rightX - 6f, y - 8f))
            }
            RoadTheme.SAKURA_VALLEY -> {
                drawCircle(Color(0xFFF472B6), 21f, Offset(leftX, y))
                drawCircle(Color(0xFFFCE7F3), 12f, Offset(leftX - 5f, y - 4f))
                drawCircle(Color(0xFFEC4899), 20f, Offset(rightX, y + 38f))
                drawCircle(Color(0xFFFBCFE8), 11f, Offset(rightX + 4f, y + 34f))
            }
            RoadTheme.GOLDEN_OUTBACK -> {
                drawRoundRect(Color(0xFFB45309), Offset(leftX - 18f, y), Size(32f, 20f), CornerRadius(8f, 8f))
                drawCircle(Color(0xFFF59E0B), 10f, Offset(roadLeft - 14f, y + 40f))
                drawRoundRect(Color(0xFF92400E), Offset(rightX - 14f, y + 26f), Size(32f, 20f), CornerRadius(8f, 8f))
                drawCircle(Color(0xFFFBBF24), 9f, Offset(roadRight + 14f, y + 4f))
            }
            RoadTheme.SOLAR_SKYWAY -> {
                drawCircle(Color(0x55FFFFFF), 26f, Offset(leftX, y))
                drawCircle(Color(0x44FFC107), 10f, Offset(roadLeft - 12f, y + 12f))
                drawCircle(Color(0x55FFFFFF), 24f, Offset(rightX, y + 34f))
                drawCircle(Color(0x4400E5FF), 10f, Offset(roadRight + 12f, y + 22f))
            }
        }
        y += propSpacing
        idx--
    }
}

private fun DrawScope.drawFinishLine(roadLeft: Float, roadWidth: Float, y: Float, curbWidth: Float) {
    val rows = 3
    val cols = 12
    val cellW = roadWidth / cols
    val cellH = 14f
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val isWhite = (r + c) % 2 == 0
            drawRect(
                color = if (isWhite) Color.White else Color(0xFF111827),
                topLeft = Offset(roadLeft + c * cellW, y + (r - 1) * cellH),
                size = Size(cellW + 0.5f, cellH + 0.5f)
            )
        }
    }
    drawRect(TrophyGold, Offset(roadLeft - curbWidth, y - cellH - 6f), Size(roadWidth + curbWidth * 2f, 6f))
    drawRect(TrophyGold, Offset(roadLeft - curbWidth, y + cellH * 2f), Size(roadWidth + curbWidth * 2f, 6f))
}

private fun DrawScope.drawBoostPad(cx: Float, cy: Float, padW: Float, animTime: Float, used: Boolean) {
    val padH = padW * 1.15f
    val alpha = if (used) 0.28f else 0.9f
    drawRoundRect(
        color = Color(0xFF062A36).copy(alpha = alpha),
        topLeft = Offset(cx - padW * 0.5f, cy - padH * 0.5f),
        size = Size(padW, padH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    val pulse = (sin((animTime * 10f).toDouble()).toFloat() + 1f) * 0.5f
    for (i in 0..2) {
        val chevronY = cy + padH * 0.26f - i * (padH * 0.24f)
        val chevronPath = Path().apply {
            moveTo(cx - padW * 0.30f, chevronY + 9f)
            lineTo(cx, chevronY - 9f)
            lineTo(cx + padW * 0.30f, chevronY + 9f)
            lineTo(cx + padW * 0.16f, chevronY + 9f)
            lineTo(cx, chevronY - 1f)
            lineTo(cx - padW * 0.16f, chevronY + 9f)
            close()
        }
        drawPath(chevronPath, NitroCyan.copy(alpha = alpha * (0.45f + pulse * 0.55f)))
    }
}

private fun DrawScope.drawHazardBarrier(cx: Float, cy: Float, width: Float) {
    val height = width * 0.42f
    drawRoundRect(Color.Black.copy(alpha = 0.4f), Offset(cx - width * 0.5f + 4f, cy - height * 0.5f + 6f), Size(width, height), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFFFF5722), Offset(cx - width * 0.5f, cy - height * 0.5f), Size(width, height), CornerRadius(8f, 8f))
    val stripeW = width * 0.18f
    drawRect(Color.White, Offset(cx - width * 0.28f, cy - height * 0.5f), Size(stripeW, height))
    drawRect(Color.White, Offset(cx + width * 0.10f, cy - height * 0.5f), Size(stripeW, height))
}

fun DrawScope.drawSportsCar(
    cx: Float,
    cy: Float,
    carW: Float,
    carH: Float,
    bodyColor: Color,
    darkColor: Color,
    stripeColor: Color,
    tiltDeg: Float = 0f,
    headlightGlow: Boolean = true,
    isNitro: Boolean = false,
    isPlayer: Boolean = false,
    glowColor: Color = bodyColor
) {
    rotate(degrees = tiltDeg, pivot = Offset(cx, cy)) {
        val left = cx - carW * 0.5f
        val top = cy - carH * 0.5f

        if (headlightGlow) {
            val beamPath = Path().apply {
                moveTo(left + carW * 0.14f, top + 6f)
                lineTo(left - carW * 0.22f, top - carH * 0.82f)
                lineTo(left + carW * 1.22f, top - carH * 0.82f)
                lineTo(left + carW * 0.86f, top + 6f)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x38FFFDE7), Color.Transparent),
                    startY = top + 6f,
                    endY = top - carH * 0.82f
                )
            )
        }

        if (isPlayer) {
            drawRoundRect(
                color = glowColor.copy(alpha = if (isNitro) 0.42f else 0.18f),
                topLeft = Offset(left - 6f, top - 6f),
                size = Size(carW + 12f, carH + 12f),
                cornerRadius = CornerRadius(carW * 0.42f, carW * 0.42f)
            )
        }

        drawRoundRect(Color.Black.copy(alpha = 0.48f), Offset(left + 5f, top + 8f), Size(carW, carH), CornerRadius(carW * 0.34f, carW * 0.34f))

        if (isNitro) {
            val flameH = carH * 0.42f
            drawOval(NitroCyan.copy(alpha = 0.9f), Offset(cx - carW * 0.32f, top + carH - 4f), Size(carW * 0.22f, flameH))
            drawOval(NitroCyan.copy(alpha = 0.9f), Offset(cx + carW * 0.10f, top + carH - 4f), Size(carW * 0.22f, flameH))
            drawOval(Color.White, Offset(cx - carW * 0.26f, top + carH - 2f), Size(carW * 0.10f, flameH * 0.55f))
            drawOval(Color.White, Offset(cx + carW * 0.16f, top + carH - 2f), Size(carW * 0.10f, flameH * 0.55f))
        }

        val tireW = carW * 0.16f
        val tireH = carH * 0.20f
        val tireColor = Color(0xFF0F172A)
        drawRoundRect(tireColor, Offset(left - tireW * 0.35f, top + carH * 0.15f), Size(tireW, tireH), CornerRadius(4f, 4f))
        drawRoundRect(tireColor, Offset(left + carW - tireW * 0.65f, top + carH * 0.15f), Size(tireW, tireH), CornerRadius(4f, 4f))
        drawRoundRect(tireColor, Offset(left - tireW * 0.35f, top + carH * 0.67f), Size(tireW, tireH), CornerRadius(4f, 4f))
        drawRoundRect(tireColor, Offset(left + carW - tireW * 0.65f, top + carH * 0.67f), Size(tireW, tireH), CornerRadius(4f, 4f))

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(bodyColor, darkColor), top, top + carH),
            topLeft = Offset(left, top),
            size = Size(carW, carH),
            cornerRadius = CornerRadius(carW * 0.36f, carW * 0.36f)
        )

        val stripeW = carW * 0.085f
        drawRect(stripeColor, Offset(cx - stripeW * 1.35f, top + 3f), Size(stripeW, carH - 6f))
        drawRect(stripeColor, Offset(cx + stripeW * 0.35f, top + 3f), Size(stripeW, carH - 6f))

        drawRoundRect(Color(0xFF0F172A), Offset(left + carW * 0.14f, top + carH * 0.25f), Size(carW * 0.72f, carH * 0.44f), CornerRadius(carW * 0.20f, carW * 0.20f))
        drawRoundRect(bodyColor.copy(alpha = 0.92f), Offset(left + carW * 0.20f, top + carH * 0.38f), Size(carW * 0.60f, carH * 0.20f), CornerRadius(carW * 0.12f, carW * 0.12f))
        drawLine(Color.White.copy(alpha = 0.38f), Offset(left + carW * 0.24f, top + carH * 0.30f), Offset(left + carW * 0.56f, top + carH * 0.30f), strokeWidth = 3f)

        drawRoundRect(Color(0xFF111827), Offset(left - 2f, top + carH * 0.87f), Size(carW + 4f, carH * 0.08f), CornerRadius(4f, 4f))
        drawRect(stripeColor.copy(alpha = 0.9f), Offset(left + 2f, top + carH * 0.885f), Size(carW - 4f, carH * 0.025f))

        drawRoundRect(Color(0xFFFFF9C4), Offset(left + carW * 0.14f, top + 3f), Size(carW * 0.20f, 6f), CornerRadius(3f, 3f))
        drawRoundRect(Color(0xFFFFF9C4), Offset(left + carW * 0.66f, top + 3f), Size(carW * 0.20f, 6f), CornerRadius(3f, 3f))
        drawRoundRect(Color(0xFFFF1744), Offset(left + carW * 0.12f, top + carH - 8f), Size(carW * 0.24f, 5f), CornerRadius(3f, 3f))
        drawRoundRect(Color(0xFFFF1744), Offset(left + carW * 0.64f, top + carH - 8f), Size(carW * 0.24f, 5f), CornerRadius(3f, 3f))
    }
}
