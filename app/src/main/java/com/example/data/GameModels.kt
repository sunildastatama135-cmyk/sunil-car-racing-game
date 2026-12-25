package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.RacingCrimson
import com.example.ui.theme.SkinAzurePrimary
import com.example.ui.theme.SkinAzureStripe
import com.example.ui.theme.SkinCrimsonPrimary
import com.example.ui.theme.SkinCrimsonStripe
import com.example.ui.theme.SkinGoldPrimary
import com.example.ui.theme.SkinGoldStripe
import com.example.ui.theme.SkinNeonPrimary
import com.example.ui.theme.SkinNeonStripe
import com.example.ui.theme.SpeedEmerald
import com.example.ui.theme.TrophyGold

enum class SpeedMode(
    val displayLabel: String,
    val subtitle: String,
    val playerMaxSpeed: Float,       // road units per second
    val playerAccel: Float,
    val rivalSpeedFactor: Float,
    val steeringSpeed: Float,
    val hazardChance: Float,
    val displayMaxKmh: Int,
    val accentColor: Color
) {
    LOW(
        displayLabel = "LOW",
        subtitle = "Cruiser",
        playerMaxSpeed = 430f,
        playerAccel = 270f,
        rivalSpeedFactor = 0.84f,
        steeringSpeed = 2.75f,
        hazardChance = 0.35f,
        displayMaxKmh = 190,
        accentColor = SpeedEmerald
    ),
    MEDIUM(
        displayLabel = "MEDIUM",
        subtitle = "Pro",
        playerMaxSpeed = 560f,
        playerAccel = 360f,
        rivalSpeedFactor = 0.94f,
        steeringSpeed = 3.2f,
        hazardChance = 0.58f,
        displayMaxKmh = 270,
        accentColor = TrophyGold
    ),
    HIGH(
        displayLabel = "HIGH",
        subtitle = "Turbo",
        playerMaxSpeed = 700f,
        playerAccel = 450f,
        rivalSpeedFactor = 1.03f,
        steeringSpeed = 3.65f,
        hazardChance = 0.82f,
        displayMaxKmh = 360,
        accentColor = RacingCrimson
    )
}

enum class RoadTheme(
    val roadNumber: Int,
    val title: String,
    val subtitle: String,
    val levelRangeLabel: String,
    val asphaltColor: Color,
    val asphaltAltColor: Color,
    val shoulderColor: Color,
    val shoulderAccent: Color,
    val laneLineColor: Color,
    val curbPrimary: Color,
    val curbSecondary: Color,
    val borderColor: Color,
    val badgeColor: Color
) {
    CITY_HIGHWAY(
        roadNumber = 1,
        title = "City Highway",
        subtitle = "Twilight metro expressway",
        levelRangeLabel = "LVL 1–5",
        asphaltColor = Color(0xFF262C36),
        asphaltAltColor = Color(0xFF222730),
        shoulderColor = Color(0xFF1A2029),
        shoulderAccent = Color(0xFF3A4556),
        laneLineColor = Color(0xFFF1F5F9),
        curbPrimary = Color(0xFFE53935),
        curbSecondary = Color(0xFFF8FAFC),
        borderColor = Color(0xFFFFB300),
        badgeColor = Color(0xFF3B82F6)
    ),
    DESERT_CANYON(
        roadNumber = 2,
        title = "Desert Canyon",
        subtitle = "Sun-baked red rock run",
        levelRangeLabel = "LVL 6–10",
        asphaltColor = Color(0xFF3A3532),
        asphaltAltColor = Color(0xFF342F2C),
        shoulderColor = Color(0xFFC26D3A),
        shoulderAccent = Color(0xFFA25225),
        laneLineColor = Color(0xFFFFE082),
        curbPrimary = Color(0xFFD84315),
        curbSecondary = Color(0xFFFFECB3),
        borderColor = Color(0xFFFF8F00),
        badgeColor = Color(0xFFF97316)
    ),
    COASTAL_BRIDGE(
        roadNumber = 3,
        title = "Coastal Bridge",
        subtitle = "Ocean skyway & sea breeze",
        levelRangeLabel = "LVL 11–15",
        asphaltColor = Color(0xFF2E3845),
        asphaltAltColor = Color(0xFF29323E),
        shoulderColor = Color(0xFF026AA2),
        shoulderAccent = Color(0xFF0EA5E9),
        laneLineColor = Color(0xFFE0F2FE),
        curbPrimary = Color(0xFF0EA5E9),
        curbSecondary = Color(0xFFF8FAFC),
        borderColor = Color(0xFF38BDF8),
        badgeColor = Color(0xFF06B6D4)
    ),
    PINE_FOREST(
        roadNumber = 4,
        title = "Pine Forest",
        subtitle = "Alpine woodland rally",
        levelRangeLabel = "LVL 16–20",
        asphaltColor = Color(0xFF282F2E),
        asphaltAltColor = Color(0xFF232A29),
        shoulderColor = Color(0xFF1A4731),
        shoulderAccent = Color(0xFF266345),
        laneLineColor = Color(0xFFE2E8F0),
        curbPrimary = Color(0xFF10B981),
        curbSecondary = Color(0xFFF1F5F9),
        borderColor = Color(0xFF34D399),
        badgeColor = Color(0xFF10B981)
    ),
    NEON_NIGHTWAY(
        roadNumber = 5,
        title = "Neon Nightway",
        subtitle = "Midnight cyber circuit",
        levelRangeLabel = "LVL 21–25",
        asphaltColor = Color(0xFF121226),
        asphaltAltColor = Color(0xFF0F0F20),
        shoulderColor = Color(0xFF1C1033),
        shoulderAccent = Color(0xFF311B54),
        laneLineColor = Color(0xFF00E5FF),
        curbPrimary = Color(0xFFFF00A8),
        curbSecondary = Color(0xFF00E5FF),
        borderColor = Color(0xFFD500F9),
        badgeColor = Color(0xFFD500F9)
    ),
    ARCTIC_GLACIER(
        roadNumber = 6,
        title = "Arctic Glacier",
        subtitle = "Frozen aurora pass",
        levelRangeLabel = "LVL 26–30",
        asphaltColor = Color(0xFF334155),
        asphaltAltColor = Color(0xFF293548),
        shoulderColor = Color(0xFFCBD5E1),
        shoulderAccent = Color(0xFF93C5FD),
        laneLineColor = Color(0xFFE0F2FE),
        curbPrimary = Color(0xFF38BDF8),
        curbSecondary = Color(0xFFFFFFFF),
        borderColor = Color(0xFF7DD3FC),
        badgeColor = Color(0xFF38BDF8)
    ),
    VOLCANIC_RIDGE(
        roadNumber = 7,
        title = "Volcanic Ridge",
        subtitle = "Molten lava canyon",
        levelRangeLabel = "LVL 31–35",
        asphaltColor = Color(0xFF231C1B),
        asphaltAltColor = Color(0xFF1C1615),
        shoulderColor = Color(0xFF3B1A12),
        shoulderAccent = Color(0xFFFF5722),
        laneLineColor = Color(0xFFFFAB40),
        curbPrimary = Color(0xFFFF3D00),
        curbSecondary = Color(0xFF212121),
        borderColor = Color(0xFFFF6D00),
        badgeColor = Color(0xFFEF4444)
    ),
    SAKURA_VALLEY(
        roadNumber = 8,
        title = "Sakura Valley",
        subtitle = "Cherry blossom sprint",
        levelRangeLabel = "LVL 36–40",
        asphaltColor = Color(0xFF2F2D38),
        asphaltAltColor = Color(0xFF282631),
        shoulderColor = Color(0xFF4A2538),
        shoulderAccent = Color(0xFFF472B6),
        laneLineColor = Color(0xFFFCE7F3),
        curbPrimary = Color(0xFFEC4899),
        curbSecondary = Color(0xFFFDF2F8),
        borderColor = Color(0xFFF472B6),
        badgeColor = Color(0xFFEC4899)
    ),
    GOLDEN_OUTBACK(
        roadNumber = 9,
        title = "Golden Outback",
        subtitle = "Amber dust endurance",
        levelRangeLabel = "LVL 41–45",
        asphaltColor = Color(0xFF3B3228),
        asphaltAltColor = Color(0xFF332B22),
        shoulderColor = Color(0xFF9E6B24),
        shoulderAccent = Color(0xFFD99B26),
        laneLineColor = Color(0xFFFEF3C7),
        curbPrimary = Color(0xFFF59E0B),
        curbSecondary = Color(0xFFFFFBEB),
        borderColor = Color(0xFFFBBF24),
        badgeColor = Color(0xFFF59E0B)
    ),
    SOLAR_SKYWAY(
        roadNumber = 10,
        title = "Solar Skyway",
        subtitle = "Grand champion cloudway",
        levelRangeLabel = "LVL 46–50",
        asphaltColor = Color(0xFF192038),
        asphaltAltColor = Color(0xFF141A2E),
        shoulderColor = Color(0xFF28355E),
        shoulderAccent = Color(0xFFFFC107),
        laneLineColor = Color(0xFFFFE082),
        curbPrimary = Color(0xFFFFC107),
        curbSecondary = Color(0xFF00E5FF),
        borderColor = Color(0xFFFFC107),
        badgeColor = Color(0xFFEAB308)
    );

    companion object {
        const val TOTAL_ROADS = 10
        const val WINS_PER_ROUND = 5
        const val ROAD_LENGTH_KM = 500f

        fun fromNumber(num: Int): RoadTheme =
            entries.firstOrNull { it.roadNumber == num } ?: CITY_HIGHWAY

        fun forLevel(level: Int): RoadTheme {
            val idx = ((level - 1).coerceIn(0, LevelSpec.TOTAL_LEVELS - 1)) / LevelSpec.LEVELS_PER_ROAD
            return entries[idx]
        }

        fun unlockedRoundCount(totalWins: Int): Int =
            (1 + (totalWins / WINS_PER_ROUND)).coerceIn(1, TOTAL_ROADS)

        fun winsTowardNextRound(totalWins: Int): Int =
            if (unlockedRoundCount(totalWins) >= TOTAL_ROADS) WINS_PER_ROUND else totalWins % WINS_PER_ROUND
    }
}

enum class CarClass(val label: String, val accent: Color) {
    STREET("STREET", SpeedEmerald),
    SPORT("SPORT", Color(0xFF38BDF8)),
    SUPER("SUPER", TrophyGold),
    HYPER("HYPER", Color(0xFFE879F9))
}

enum class CarSkin(
    val id: String,
    val displayName: String,
    val carClass: CarClass,
    val tagline: String,
    val costCoins: Int,
    val speedBonusKmh: Int,
    val speedMultiplier: Float,
    val bodyColor: Color,
    val bodyDarkColor: Color,
    val stripeColor: Color,
    val glowColor: Color
) {
    // 1. Starter
    CRIMSON_GT("crimson_gt", "Crimson GT", CarClass.STREET, "Sunil's starter racer", 0, 0, 1.00f, SkinCrimsonPrimary, Color(0xFF8E1614), SkinCrimsonStripe, Color(0xFFFF5252)),
    // 2-5. Street Class
    SILVER_DART("silver_dart", "Silver Dart", CarClass.STREET, "Light alloy street coupe", 20, 4, 1.015f, Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFF0F172A), Color(0xFFE2E8F0)),
    MINT_CRUISER("mint_cruiser", "Mint Cruiser", CarClass.STREET, "Agile highway sprinter", 30, 6, 1.022f, Color(0xFF34D399), Color(0xFF065F46), Color(0xFFFFFFFF), Color(0xFF6EE7B7)),
    AMBER_SPRINT("amber_sprint", "Amber Sprint", CarClass.STREET, "Warm sunset runner", 40, 8, 1.030f, Color(0xFFFB923C), Color(0xFF9A3412), Color(0xFFFEF3C7), Color(0xFFFDBA74)),
    AZURE_AERO("azure_aero", "Azure Aero", CarClass.STREET, "Razor-sharp wind cutter", 55, 10, 1.038f, SkinAzurePrimary, Color(0xFF005C99), SkinAzureStripe, Color(0xFF40C4FF)),
    // 6-10. Sport Class
    COBALT_R8("cobalt_r8", "Cobalt R8", CarClass.SPORT, "Twin-turbo corner king", 80, 14, 1.050f, Color(0xFF2563EB), Color(0xFF1E3A8A), Color(0xFF93C5FD), Color(0xFF60A5FA)),
    EMERALD_VIPER("emerald_viper", "Emerald Viper", CarClass.SPORT, "Venomous straight-line grip", 100, 16, 1.058f, Color(0xFF16A34A), Color(0xFF14532D), Color(0xFFBBF7D0), Color(0xFF4ADE80)),
    TANGERINE_RS("tangerine_rs", "Tangerine RS", CarClass.SPORT, "Track-tuned canyon missile", 120, 18, 1.066f, Color(0xFFF97316), Color(0xFF7C2D12), Color(0xFF111827), Color(0xFFFB923C)),
    OBSIDIAN_Z("obsidian_z", "Obsidian Z", CarClass.SPORT, "Stealth carbon interceptor", 140, 20, 1.074f, Color(0xFF374151), Color(0xFF111827), Color(0xFFFF3B30), Color(0xFF9CA3AF)),
    RUBY_COUPE("ruby_coupe", "Ruby Coupe", CarClass.SPORT, "Balanced apex hunter", 160, 22, 1.082f, Color(0xFFE11D48), Color(0xFF881337), Color(0xFFFDA4AF), Color(0xFFFB7185)),
    // 11-15. Super Class
    SUNSET_TURBO("sunset_turbo", "Sunset Turbo", CarClass.SUPER, "Widebody dusk dominator", 200, 26, 1.095f, Color(0xFFEC4899), Color(0xFF831843), Color(0xFFFDE047), Color(0xFFF472B6)),
    GLACIER_F1("glacier_f1", "Glacier F1", CarClass.SUPER, "Cryo-cooled downforce beast", 240, 28, 1.104f, Color(0xFF38BDF8), Color(0xFF0C4A6E), Color(0xFFF8FAFC), Color(0xFF7DD3FC)),
    GOLDEN_FURY("golden_fury", "Golden Fury", CarClass.SUPER, "Champion's gold edition", 280, 30, 1.112f, SkinGoldPrimary, Color(0xFF996300), SkinGoldStripe, TrophyGold),
    TITANIUM_X("titanium_x", "Titanium X", CarClass.SUPER, "Reinforced hyper-chassis", 320, 32, 1.120f, Color(0xFF94A3B8), Color(0xFF334155), Color(0xFF00E5FF), Color(0xFF38BDF8)),
    MAGMA_BLADE("magma_blade", "Magma Blade", CarClass.SUPER, "Volcanic exhaust screamer", 360, 34, 1.128f, Color(0xFFFF3D00), Color(0xFF7F1D1D), Color(0xFFFFD600), Color(0xFFFF6D00)),
    // 16-20. Hyper Class
    SAKURA_DRIFT("sakura_drift", "Sakura Drift", CarClass.HYPER, "Petal-fast mountain legend", 420, 38, 1.140f, Color(0xFFF472B6), Color(0xFF9D174D), Color(0xFFFFFFFF), Color(0xFFFBCFE8)),
    VOLT_PHANTOM("volt_phantom", "Volt Phantom", CarClass.HYPER, "Electric torque monster", 500, 42, 1.152f, Color(0xFF00E5FF), Color(0xFF006064), Color(0xFF0F172A), Color(0xFF18FFFF)),
    NEON_PHANTOM("neon_phantom", "Neon Phantom", CarClass.HYPER, "Midnight hyperdrive machine", 600, 46, 1.164f, SkinNeonPrimary, Color(0xFF6A0080), SkinNeonStripe, NitroCyan),
    AURORA_APEX("aurora_apex", "Aurora Apex", CarClass.HYPER, "Northern lights prototype", 720, 50, 1.176f, Color(0xFF2DD4BF), Color(0xFF115E59), Color(0xFFA855F7), Color(0xFF5EEAD4)),
    SOLAR_MONARCH("solar_monarch", "Solar Monarch", CarClass.HYPER, "Ultimate 500 km crown car", 850, 56, 1.195f, Color(0xFFFFD700), Color(0xFFB45309), Color(0xFF00E5FF), Color(0xFFFFEA00));

    companion object {
        const val TOTAL_CARS = 20
        fun fromId(id: String): CarSkin = entries.firstOrNull { it.id == id } ?: CRIMSON_GT
    }
}

data class LevelSpec(
    val levelNumber: Int,
    val roundNumber: Int,
    val road: RoadTheme,
    val distanceMeters: Float,      // internal simulation units mapped to 500.0 km!
    val roadLengthKm: Float = RoadTheme.ROAD_LENGTH_KM,
    val rivalBaseMultiplier: Float,
    val hazardCount: Int,
    val boostPadCount: Int,
    val roadCoinCount: Int,
    val rewardCoins: Int = WIN_REWARD_COINS
) {
    companion object {
        const val TOTAL_LEVELS = 50
        const val LEVELS_PER_ROAD = 5
        const val WIN_REWARD_COINS = 10

        fun build(level: Int, overrideRoad: RoadTheme? = null): LevelSpec {
            val safeLevel = level.coerceIn(1, TOTAL_LEVELS)
            val road = overrideRoad ?: RoadTheme.forLevel(safeLevel)
            // Snappy 26–42s playable race representing the full 500 km highway!
            val distance = 11500f + (safeLevel - 1) * 260f
            val rivalMult = 0.80f + (safeLevel - 1) * 0.0068f
            val hazards = 8 + (safeLevel / 2)
            val boostPads = 6 + (safeLevel / 6)
            val roadCoins = 28 + (safeLevel / 3)
            return LevelSpec(
                levelNumber = safeLevel,
                roundNumber = road.roadNumber,
                road = road,
                distanceMeters = distance,
                roadLengthKm = RoadTheme.ROAD_LENGTH_KM,
                rivalBaseMultiplier = rivalMult,
                hazardCount = hazards,
                boostPadCount = boostPads,
                roadCoinCount = roadCoins,
                rewardCoins = WIN_REWARD_COINS
            )
        }
    }
}

data class PlayerProgress(
    val coins: Int = 0,
    val unlockedLevel: Int = 5,
    val speedMode: SpeedMode = SpeedMode.MEDIUM,
    val selectedRoad: RoadTheme = RoadTheme.CITY_HIGHWAY,
    val selectedSkinId: String = CarSkin.CRIMSON_GT.id,
    val unlockedSkins: Set<String> = setOf(CarSkin.CRIMSON_GT.id),
    val soundEnabled: Boolean = true,
    val totalWins: Int = 0
) {
    val selectedSkin: CarSkin get() = CarSkin.fromId(selectedSkinId)
    val unlockedRounds: Int get() = RoadTheme.unlockedRoundCount(totalWins)
    val winsTowardNextRound: Int get() = RoadTheme.winsTowardNextRound(totalWins)
    val winsRemainingForNextRound: Int get() =
        if (unlockedRounds >= RoadTheme.TOTAL_ROADS) 0 else RoadTheme.WINS_PER_ROUND - winsTowardNextRound
}

data class LevelRecord(
    val levelNumber: Int,
    val bestPosition: Int = 4,
    val bestTimeMs: Long = 0L,
    val winsCount: Int = 0,
    val trophyEarned: Boolean = false
)

data class RaceResult(
    val levelNumber: Int,
    val road: RoadTheme,
    val speedMode: SpeedMode,
    val position: Int,
    val raceTimeMs: Long,
    val roadCoinsCollected: Int,
    val winBonusCoins: Int,
    val coinsAwarded: Int,
    val trophyAwarded: Boolean,
    val topSpeedKmh: Int,
    val nextRoundUnlocked: Int?,      // non-null when the 5th win unlocked a new round!
    val totalWinsAfter: Int
)

sealed interface AppScreen {
    data object Home : AppScreen
    data object Levels : AppScreen
    data object Roads : AppScreen
    data object Garage : AppScreen
    data class Race(val levelNumber: Int, val road: RoadTheme, val speedMode: SpeedMode) : AppScreen
}
