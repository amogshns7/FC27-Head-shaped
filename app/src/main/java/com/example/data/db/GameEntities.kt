package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
  @PrimaryKey val id: Int = 1,
  val managerName: String = "Alex Rivera",
  val xp: Int = 0,
  val coins: Int = 2500,
  val matchesPlayed: Int = 0,
  val matchesWon: Int = 0,
  val matchesDrawn: Int = 0,
  val matchesLost: Int = 0,
  val goalsScored: Int = 0,
  val goalsConceded: Int = 0,
  val specialGoals: Int = 0,
  val headerGoals: Int = 0,
  val cleanSheets: Int = 0,
  val bestTrainingScore: Int = 0,
  val unlockedStadiumIds: String = "bernabeu,campnova,etihad,anfield,ucl_final,world_arena",
  val unlockedKitStyles: String = "HOME,AWAY,THIRD",
  val unlockedAchievements: String = "",
  val trophiesJson: String = "[]",
)

@Entity(tableName = "game_settings")
data class GameSettingsEntity(
  @PrimaryKey val id: Int = 1,
  val sfxEnabled: Boolean = true,
  val crowdEnabled: Boolean = true,
  val commentaryEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val sfxVolume: Float = 0.85f,
  val defaultDifficulty: String = "PRO",
  val defaultDurationSec: Int = 90,
  val defaultWeather: String = "NIGHT",
  val controlsScale: Float = 1.0f,
  val matchFormat: String = "TWO_V_TWO",
)

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
  @PrimaryKey val slotKey: String, // "career", "tournament", "league", "ucl", "world_cup"
  val jsonPayload: String,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val modeName: String,
  val homeTeamId: String,
  val awayTeamId: String,
  val homeScore: Int,
  val awayScore: Int,
  val stadiumId: String,
  val timestamp: Long = System.currentTimeMillis(),
)
