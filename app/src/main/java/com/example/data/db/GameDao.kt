package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
  @Query("SELECT * FROM player_profile WHERE id = 1")
  fun observeProfile(): Flow<PlayerProfileEntity?>

  @Query("SELECT * FROM player_profile WHERE id = 1")
  suspend fun getProfileOnce(): PlayerProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun saveProfile(profile: PlayerProfileEntity)

  @Query("SELECT * FROM game_settings WHERE id = 1")
  fun observeSettings(): Flow<GameSettingsEntity?>

  @Query("SELECT * FROM game_settings WHERE id = 1")
  suspend fun getSettingsOnce(): GameSettingsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun saveSettings(settings: GameSettingsEntity)

  @Query("SELECT * FROM save_slots")
  fun observeAllSaves(): Flow<List<SaveSlotEntity>>

  @Query("SELECT * FROM save_slots WHERE slotKey = :slotKey")
  suspend fun getSaveOnce(slotKey: String): SaveSlotEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun saveSlot(slot: SaveSlotEntity)

  @Query("DELETE FROM save_slots WHERE slotKey = :slotKey")
  suspend fun deleteSave(slotKey: String)

  @Query("SELECT * FROM match_history ORDER BY timestamp DESC LIMIT 30")
  fun observeMatchHistory(): Flow<List<MatchHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMatchHistory(entry: MatchHistoryEntity)

  @Query("DELETE FROM match_history")
  suspend fun clearMatchHistory()

  @Query("DELETE FROM save_slots")
  suspend fun clearAllSaves()
}
