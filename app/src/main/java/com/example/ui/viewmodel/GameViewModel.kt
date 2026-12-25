package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.RaceAudioPlayer
import com.example.data.AppScreen
import com.example.data.CarSkin
import com.example.data.GameRepository
import com.example.data.LevelRecord
import com.example.data.LevelSpec
import com.example.data.PlayerProgress
import com.example.data.RaceResult
import com.example.data.RoadTheme
import com.example.data.SpeedMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: GameRepository,
    val audioPlayer: RaceAudioPlayer
) : ViewModel() {

    val progress: StateFlow<PlayerProgress> = repository.playerProgress
        .onEach { audioPlayer.setEnabled(it.soundEnabled) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerProgress()
        )

    val levelRecords: StateFlow<Map<Int, LevelRecord>> = repository.levelRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _lastRaceResult = MutableStateFlow<RaceResult?>(null)
    val lastRaceResult: StateFlow<RaceResult?> = _lastRaceResult.asStateFlow()

    private val _garageMessage = MutableStateFlow<String?>(null)
    val garageMessage: StateFlow<String?> = _garageMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen is AppScreen.Race) {
            _lastRaceResult.value = null
        }
        _garageMessage.value = null
        _currentScreen.value = screen
    }

    fun goHome() {
        _lastRaceResult.value = null
        _garageMessage.value = null
        _currentScreen.value = AppScreen.Home
    }

    fun startQuickRace() {
        val p = progress.value
        val activeRound = p.unlockedRounds.coerceIn(1, RoadTheme.TOTAL_ROADS)
        val roundStart = (activeRound - 1) * LevelSpec.LEVELS_PER_ROAD + 1
        val roundEnd = activeRound * LevelSpec.LEVELS_PER_ROAD
        val nextUnwon = (roundStart..roundEnd).firstOrNull { levelRecords.value[it]?.trophyEarned != true } ?: roundStart
        val road = RoadTheme.forLevel(nextUnwon)
        _lastRaceResult.value = null
        _currentScreen.value = AppScreen.Race(
            levelNumber = nextUnwon,
            road = road,
            speedMode = p.speedMode
        )
    }

    fun startLevel(levelNumber: Int) {
        val p = progress.value
        val safeLevel = levelNumber.coerceIn(1, LevelSpec.TOTAL_LEVELS)
        val road = RoadTheme.forLevel(safeLevel)
        if (road.roadNumber > p.unlockedRounds) return
        _lastRaceResult.value = null
        _currentScreen.value = AppScreen.Race(
            levelNumber = safeLevel,
            road = road,
            speedMode = p.speedMode
        )
    }

    fun startRoadRace(road: RoadTheme) {
        val p = progress.value
        if (road.roadNumber > p.unlockedRounds) return
        val baseLevel = (road.roadNumber - 1) * LevelSpec.LEVELS_PER_ROAD + 1
        _lastRaceResult.value = null
        _currentScreen.value = AppScreen.Race(
            levelNumber = baseLevel,
            road = road,
            speedMode = p.speedMode
        )
    }

    fun selectSpeedMode(mode: SpeedMode) {
        viewModelScope.launch {
            repository.setSpeedMode(mode)
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val enabled = repository.toggleSound()
            audioPlayer.setEnabled(enabled)
            if (enabled) audioPlayer.playCountdownTick()
        }
    }

    fun selectOrUnlockSkin(skin: CarSkin) {
        viewModelScope.launch {
            val ok = repository.selectOrUnlockSkin(skin)
            if (ok) {
                audioPlayer.playBoostPad()
                _garageMessage.value = "${skin.displayName} (+${skin.speedBonusKmh} km/h) equipped!"
            } else {
                audioPlayer.playBump()
                _garageMessage.value = "Need ${skin.costCoins} coins for ${skin.displayName}!"
            }
        }
    }

    fun onRaceFinished(
        levelNumber: Int,
        road: RoadTheme,
        speedMode: SpeedMode,
        position: Int,
        raceTimeMs: Long,
        topSpeedKmh: Int,
        roadCoinsCollected: Int
    ) {
        if (position == 1) {
            audioPlayer.playVictory()
        } else {
            audioPlayer.playFinish()
        }
        viewModelScope.launch {
            val result = repository.recordRaceResult(
                levelNumber = levelNumber,
                road = road,
                speedMode = speedMode,
                position = position,
                raceTimeMs = raceTimeMs,
                topSpeedKmh = topSpeedKmh,
                roadCoinsCollected = roadCoinsCollected
            )
            _lastRaceResult.value = result
        }
    }

    fun clearLastRaceResult() {
        _lastRaceResult.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }

    class Factory(
        private val repository: GameRepository,
        private val audioPlayer: RaceAudioPlayer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository, audioPlayer) as T
        }
    }
}
