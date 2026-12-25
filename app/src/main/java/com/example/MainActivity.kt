package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.RaceAudioPlayer
import com.example.data.AppScreen
import com.example.data.GameDatabase
import com.example.data.GameRepository
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.RaceScreen
import com.example.ui.screens.RoadSelectScreen
import com.example.ui.theme.SunilRacingTheme
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val database = GameDatabase.getInstance(applicationContext)
        val repository = GameRepository(database.gameDao())
        val audioPlayer = RaceAudioPlayer()

        setContent {
            SunilRacingTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.Factory(repository, audioPlayer)
                )
                SunilRacingApp(gameViewModel)
            }
        }
    }
}

@Composable
private fun SunilRacingApp(viewModel: GameViewModel) {
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val records by viewModel.levelRecords.collectAsStateWithLifecycle()
    val lastRaceResult by viewModel.lastRaceResult.collectAsStateWithLifecycle()
    val garageMessage by viewModel.garageMessage.collectAsStateWithLifecycle()

    val trophyCount = records.values.count { it.trophyEarned }

    when (val current = screen) {
        is AppScreen.Home -> {
            HomeScreen(
                progress = progress,
                trophyCount = trophyCount,
                onQuickRace = { viewModel.startQuickRace() },
                onOpenLevels = { viewModel.navigateTo(AppScreen.Levels) },
                onOpenRoads = { viewModel.navigateTo(AppScreen.Roads) },
                onOpenGarage = { viewModel.navigateTo(AppScreen.Garage) },
                onSelectSpeedMode = { viewModel.selectSpeedMode(it) },
                onSelectAndRaceRoad = { viewModel.startRoadRace(it) },
                onToggleSound = { viewModel.toggleSound() }
            )
        }
        is AppScreen.Levels -> {
            LevelSelectScreen(
                progress = progress,
                records = records,
                onBack = { viewModel.goHome() },
                onSelectSpeedMode = { viewModel.selectSpeedMode(it) },
                onStartLevel = { viewModel.startLevel(it) },
                onToggleSound = { viewModel.toggleSound() }
            )
        }
        is AppScreen.Roads -> {
            RoadSelectScreen(
                progress = progress,
                onBack = { viewModel.goHome() },
                onSelectSpeedMode = { viewModel.selectSpeedMode(it) },
                onRaceRoad = { viewModel.startRoadRace(it) },
                onToggleSound = { viewModel.toggleSound() }
            )
        }
        is AppScreen.Garage -> {
            GarageScreen(
                progress = progress,
                statusMessage = garageMessage,
                onBack = { viewModel.goHome() },
                onSelectOrUnlockSkin = { viewModel.selectOrUnlockSkin(it) },
                onToggleSound = { viewModel.toggleSound() }
            )
        }
        is AppScreen.Race -> {
            RaceScreen(
                levelNumber = current.levelNumber,
                road = current.road,
                speedMode = current.speedMode,
                playerSkin = progress.selectedSkin,
                unlockedRounds = progress.unlockedRounds,
                soundEnabled = progress.soundEnabled,
                audioPlayer = viewModel.audioPlayer,
                lastRaceResult = lastRaceResult,
                onToggleSound = { viewModel.toggleSound() },
                onRaceFinished = { pos, timeMs, topKmh, roadCoins ->
                    viewModel.onRaceFinished(
                        levelNumber = current.levelNumber,
                        road = current.road,
                        speedMode = current.speedMode,
                        position = pos,
                        raceTimeMs = timeMs,
                        topSpeedKmh = topKmh,
                        roadCoinsCollected = roadCoins
                    )
                },
                onNextLevel = { nextLevel -> viewModel.startLevel(nextLevel) },
                onExitHome = { viewModel.goHome() },
                onRestartClearResult = { viewModel.clearLastRaceResult() }
            )
        }
    }
}
