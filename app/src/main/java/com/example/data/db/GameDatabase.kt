package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    PlayerProfileEntity::class,
    GameSettingsEntity::class,
    SaveSlotEntity::class,
    MatchHistoryEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class GameDatabase : RoomDatabase() {
  abstract fun gameDao(): GameDao

  companion object {
    @Volatile private var instance: GameDatabase? = null

    fun getInstance(context: Context): GameDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                GameDatabase::class.java,
                "puppet_fc27.db",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { instance = it }
        }
  }
}
