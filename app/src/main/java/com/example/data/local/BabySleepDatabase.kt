package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.converter.RoomConverters
import com.example.data.local.dao.CategoryDao
import com.example.data.local.dao.FavoriteDao
import com.example.data.local.dao.PlayHistoryDao
import com.example.data.local.dao.TrackDao
import com.example.data.local.dao.UserSettingsDao
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.PlayHistoryEntity
import com.example.data.local.entity.TrackEntity
import com.example.data.local.entity.UserSettingsEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        CategoryEntity::class,
        TrackEntity::class,
        FavoriteEntity::class,
        PlayHistoryEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class BabySleepDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun trackDao(): TrackDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun playHistoryDao(): PlayHistoryDao
    abstract fun userSettingsDao(): UserSettingsDao

    companion object {
        private const val DATABASE_NAME = "baby_sleep_yaar.db"

        @Volatile
        private var INSTANCE: BabySleepDatabase? = null

        fun getInstance(context: Context): BabySleepDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { instance ->
                    INSTANCE = instance
                }
            }
        }

        private fun buildDatabase(appContext: Context): BabySleepDatabase {
            return Room.databaseBuilder(
                appContext,
                BabySleepDatabase::class.java,
                DATABASE_NAME
            )
                .addCallback(DatabaseCallback())
                .build()
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val instance = INSTANCE ?: return
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    instance.categoryDao().insertCategories(DatabaseSeeder.defaultCategories)
                    instance.trackDao().upsertCatalogTracks(DatabaseSeeder.defaultTracks)
                    instance.userSettingsDao().upsertSettings(DatabaseSeeder.defaultUserSettings)
                }
            }
        }
    }
}
