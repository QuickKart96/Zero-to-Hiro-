package com.example.kalchakra.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "personal_events")
data class PersonalEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val note: String = "",
    val eventType: String = "PERSONAL", // BIRTHDAY, ANNIVERSARY, PUJA, PERSONAL
    val gregYear: Int,
    val gregMonth: Int, // 1..12
    val gregDay: Int,
    val reminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_preferences")
data class AppPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val languageCode: String = "bn",
    val locationId: String = "kolkata",
    val dailyPanchangNotif: Boolean = true,
    val festivalNotif: Boolean = true,
    val ekadashiNotif: Boolean = true,
    val birthdayNotif: Boolean = true,
    val notifHour: Int = 7,
    val notifMinute: Int = 0,
    val isPremiumAdFree: Boolean = false
)

@Entity(tableName = "custom_announcements")
data class CustomAnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val category: String = "NOTICE", // NOTICE, FESTIVAL, QUOTE
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface KalchakraDao {
    @Query("SELECT * FROM personal_events ORDER BY gregMonth ASC, gregDay ASC")
    fun observeEvents(): Flow<List<PersonalEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: PersonalEventEntity)

    @Delete
    suspend fun deleteEvent(event: PersonalEventEntity)

    @Query("SELECT * FROM app_preferences WHERE id = 1 LIMIT 1")
    fun observePreferences(): Flow<AppPreferencesEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: AppPreferencesEntity)

    @Query("SELECT * FROM custom_announcements ORDER BY createdAt DESC")
    fun observeAnnouncements(): Flow<List<CustomAnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(item: CustomAnnouncementEntity)

    @Delete
    suspend fun deleteAnnouncement(item: CustomAnnouncementEntity)
}

@Database(
    entities = [
        PersonalEventEntity::class,
        AppPreferencesEntity::class,
        CustomAnnouncementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KalchakraDatabase : RoomDatabase() {
    abstract fun dao(): KalchakraDao

    companion object {
        @Volatile
        private var INSTANCE: KalchakraDatabase? = null

        fun getInstance(context: Context): KalchakraDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    KalchakraDatabase::class.java,
                    "kalchakra_local_db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class KalchakraRepository(private val dao: KalchakraDao) {
    val events: Flow<List<PersonalEventEntity>> = dao.observeEvents()
    val preferences: Flow<AppPreferencesEntity?> = dao.observePreferences()
    val announcements: Flow<List<CustomAnnouncementEntity>> = dao.observeAnnouncements()

    suspend fun addEvent(event: PersonalEventEntity) = dao.insertEvent(event)
    suspend fun removeEvent(event: PersonalEventEntity) = dao.deleteEvent(event)
    suspend fun savePreferences(prefs: AppPreferencesEntity) = dao.upsertPreferences(prefs)
    suspend fun addAnnouncement(item: CustomAnnouncementEntity) = dao.insertAnnouncement(item)
    suspend fun removeAnnouncement(item: CustomAnnouncementEntity) = dao.deleteAnnouncement(item)
}
