package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_progress")
data class ProgressEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 0,
    val unlockedLevel: Int = 1,
    val speedModeName: String = SpeedMode.MEDIUM.name,
    val selectedRoadNumber: Int = RoadTheme.CITY_HIGHWAY.roadNumber,
    val selectedSkinId: String = CarSkin.CRIMSON_GT.id,
    val unlockedSkinsCsv: String = CarSkin.CRIMSON_GT.id,
    val soundEnabled: Boolean = true,
    val totalWins: Int = 0
)

@Entity(tableName = "level_records")
data class LevelRecordEntity(
    @PrimaryKey val levelNumber: Int,
    val bestPosition: Int = 4,
    val bestTimeMs: Long = 0L,
    val winsCount: Int = 0,
    val trophyEarned: Boolean = false
)

@Dao
interface GameDao {
    @Query("SELECT * FROM player_progress WHERE id = 1")
    fun observeProgress(): Flow<ProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getProgressOnce(): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: ProgressEntity)

    @Query("SELECT * FROM level_records ORDER BY levelNumber ASC")
    fun observeLevelRecords(): Flow<List<LevelRecordEntity>>

    @Query("SELECT * FROM level_records WHERE levelNumber = :levelNumber")
    suspend fun getLevelRecordOnce(levelNumber: Int): LevelRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelRecord(record: LevelRecordEntity)
}

@Database(
    entities = [ProgressEntity::class, LevelRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "sunil_car_racing.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
