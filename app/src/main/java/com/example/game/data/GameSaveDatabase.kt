package com.example.game.data

import android.content.Context
import androidx.room.*
import com.example.game.model.GameSaveData
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "game_save")
data class GameSaveEntity(
    @PrimaryKey val slotId: Int = 1,
    val jsonState: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface GameSaveDao {
    @Query("SELECT * FROM game_save WHERE slotId = 1 LIMIT 1")
    fun observeSave(): Flow<GameSaveEntity?>

    @Query("SELECT * FROM game_save WHERE slotId = 1 LIMIT 1")
    suspend fun getSaveOnce(): GameSaveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(entity: GameSaveEntity)

    @Query("DELETE FROM game_save WHERE slotId = 1")
    suspend fun deleteSave()
}

@Database(entities = [GameSaveEntity::class], version = 1, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun saveDao(): GameSaveDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "zero_to_hero_db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class GameRepository(private val dao: GameSaveDao) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val adapter = moshi.adapter(GameSaveData::class.java)

    suspend fun loadGame(): GameSaveData? {
        val entity = dao.getSaveOnce() ?: return null
        return runCatching { adapter.fromJson(entity.jsonState) }.getOrNull()
    }

    suspend fun saveGame(data: GameSaveData) {
        val json = adapter.toJson(data)
        dao.upsertSave(GameSaveEntity(slotId = 1, jsonState = json, updatedAt = System.currentTimeMillis()))
    }

    suspend fun clearSave() {
        dao.deleteSave()
    }
}
