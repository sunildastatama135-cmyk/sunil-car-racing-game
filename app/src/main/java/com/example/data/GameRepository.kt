package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: GameDao) {

    val playerProgress: Flow<PlayerProgress> = dao.observeProgress().map { entity ->
        entity?.toDomain() ?: PlayerProgress()
    }

    val levelRecords: Flow<Map<Int, LevelRecord>> = dao.observeLevelRecords().map { list ->
        list.associate { it.levelNumber to it.toDomain() }
    }

    suspend fun ensureInitialized() {
        if (dao.getProgressOnce() == null) {
            dao.upsertProgress(ProgressEntity(unlockedLevel = LevelSpec.LEVELS_PER_ROAD))
        }
    }

    suspend fun setSpeedMode(mode: SpeedMode) {
        val current = dao.getProgressOnce() ?: ProgressEntity()
        dao.upsertProgress(current.copy(speedModeName = mode.name))
    }

    suspend fun setSelectedRoad(road: RoadTheme) {
        val current = dao.getProgressOnce() ?: ProgressEntity()
        dao.upsertProgress(current.copy(selectedRoadNumber = road.roadNumber))
    }

    suspend fun toggleSound(): Boolean {
        val current = dao.getProgressOnce() ?: ProgressEntity()
        val next = !current.soundEnabled
        dao.upsertProgress(current.copy(soundEnabled = next))
        return next
    }

    /**
     * Returns true if equipped or unlocked successfully, false if insufficient coins.
     */
    suspend fun selectOrUnlockSkin(skin: CarSkin): Boolean {
        val current = dao.getProgressOnce() ?: ProgressEntity()
        val unlocked = parseSkins(current.unlockedSkinsCsv).toMutableSet()
        if (skin.id in unlocked) {
            dao.upsertProgress(current.copy(selectedSkinId = skin.id))
            return true
        }
        if (current.coins >= skin.costCoins) {
            unlocked.add(skin.id)
            dao.upsertProgress(
                current.copy(
                    coins = current.coins - skin.costCoins,
                    selectedSkinId = skin.id,
                    unlockedSkinsCsv = unlocked.joinToString(",")
                )
            )
            return true
        }
        return false
    }

    suspend fun recordRaceResult(
        levelNumber: Int,
        road: RoadTheme,
        speedMode: SpeedMode,
        position: Int,
        raceTimeMs: Long,
        topSpeedKmh: Int,
        roadCoinsCollected: Int
    ): RaceResult {
        val current = dao.getProgressOnce() ?: ProgressEntity()
        val existingRecord = dao.getLevelRecordOnce(levelNumber)
        val wonFirstPlace = position == 1
        val winBonusCoins = if (wonFirstPlace) LevelSpec.WIN_REWARD_COINS else 0
        val totalCoinsEarned = roadCoinsCollected.coerceAtLeast(0) + winBonusCoins

        val previousRounds = RoadTheme.unlockedRoundCount(current.totalWins)
        val updatedTotalWins = current.totalWins + if (wonFirstPlace) 1 else 0
        val updatedRounds = RoadTheme.unlockedRoundCount(updatedTotalWins)
        val unlockedNewRound = if (updatedRounds > previousRounds) updatedRounds else null
        val newUnlockedLevel = (updatedRounds * LevelSpec.LEVELS_PER_ROAD).coerceIn(1, LevelSpec.TOTAL_LEVELS)

        dao.upsertProgress(
            current.copy(
                coins = current.coins + totalCoinsEarned,
                unlockedLevel = maxOf(current.unlockedLevel, newUnlockedLevel),
                selectedRoadNumber = road.roadNumber,
                speedModeName = speedMode.name,
                totalWins = updatedTotalWins
            )
        )

        val updatedBestPos = minOf(existingRecord?.bestPosition ?: 4, position)
        val updatedBestTime = when {
            existingRecord == null || existingRecord.bestTimeMs == 0L -> raceTimeMs
            position < existingRecord.bestPosition -> raceTimeMs
            position == existingRecord.bestPosition && raceTimeMs < existingRecord.bestTimeMs -> raceTimeMs
            else -> existingRecord.bestTimeMs
        }
        val updatedRecord = LevelRecordEntity(
            levelNumber = levelNumber,
            bestPosition = updatedBestPos,
            bestTimeMs = updatedBestTime,
            winsCount = (existingRecord?.winsCount ?: 0) + if (wonFirstPlace) 1 else 0,
            trophyEarned = (existingRecord?.trophyEarned ?: false) || wonFirstPlace
        )
        dao.upsertLevelRecord(updatedRecord)

        return RaceResult(
            levelNumber = levelNumber,
            road = road,
            speedMode = speedMode,
            position = position,
            raceTimeMs = raceTimeMs,
            roadCoinsCollected = roadCoinsCollected,
            winBonusCoins = winBonusCoins,
            coinsAwarded = totalCoinsEarned,
            trophyAwarded = wonFirstPlace,
            topSpeedKmh = topSpeedKmh,
            nextRoundUnlocked = unlockedNewRound,
            totalWinsAfter = updatedTotalWins
        )
    }

    private fun ProgressEntity.toDomain(): PlayerProgress {
        val mode = SpeedMode.entries.firstOrNull { it.name == speedModeName } ?: SpeedMode.MEDIUM
        val road = RoadTheme.fromNumber(selectedRoadNumber)
        val skins = parseSkins(unlockedSkinsCsv)
        val unlockedRoundCount = RoadTheme.unlockedRoundCount(totalWins)
        val effectiveUnlockedLevel = maxOf(
            unlockedLevel,
            unlockedRoundCount * LevelSpec.LEVELS_PER_ROAD
        ).coerceIn(LevelSpec.LEVELS_PER_ROAD, LevelSpec.TOTAL_LEVELS)

        return PlayerProgress(
            coins = coins,
            unlockedLevel = effectiveUnlockedLevel,
            speedMode = mode,
            selectedRoad = road,
            selectedSkinId = if (selectedSkinId in skins) selectedSkinId else CarSkin.CRIMSON_GT.id,
            unlockedSkins = skins,
            soundEnabled = soundEnabled,
            totalWins = totalWins
        )
    }

    private fun LevelRecordEntity.toDomain(): LevelRecord = LevelRecord(
        levelNumber = levelNumber,
        bestPosition = bestPosition,
        bestTimeMs = bestTimeMs,
        winsCount = winsCount,
        trophyEarned = trophyEarned
    )

    private fun parseSkins(csv: String): Set<String> {
        val parsed = csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        return if (parsed.isEmpty()) setOf(CarSkin.CRIMSON_GT.id) else parsed + CarSkin.CRIMSON_GT.id
    }
}
