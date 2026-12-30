package com.example.data

import com.example.data.catalog.AchievementCatalog
import com.example.data.db.GameDao
import com.example.data.db.GameSettingsEntity
import com.example.data.db.MatchHistoryEntity
import com.example.data.db.PlayerProfileEntity
import com.example.data.db.SaveSlotEntity
import com.example.data.model.PlayerCareerState
import com.example.data.model.CareerState
import com.example.data.model.MatchStats
import com.example.data.model.TournamentState
import com.example.data.model.TrophyRecord
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: GameDao) {
  private val moshi: Moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
  private val careerAdapter = moshi.adapter(CareerState::class.java)
  private val playerCareerAdapter = moshi.adapter(PlayerCareerState::class.java)
  private val tournamentAdapter = moshi.adapter(TournamentState::class.java)
  private val trophyListType =
    Types.newParameterizedType(List::class.java, TrophyRecord::class.java)
  private val trophyAdapter = moshi.adapter<List<TrophyRecord>>(trophyListType)

  val profileFlow: Flow<PlayerProfileEntity> =
    dao.observeProfile().map { it ?: PlayerProfileEntity() }

  val settingsFlow: Flow<GameSettingsEntity> =
    dao.observeSettings().map { it ?: GameSettingsEntity() }

  val matchHistoryFlow: Flow<List<MatchHistoryEntity>> = dao.observeMatchHistory()

  val allSaveKeysFlow: Flow<Set<String>> =
    dao.observeAllSaves().map { list -> list.map { it.slotKey }.toSet() }

  suspend fun ensureInitialized() {
    if (dao.getProfileOnce() == null) dao.saveProfile(PlayerProfileEntity())
    if (dao.getSettingsOnce() == null) dao.saveSettings(GameSettingsEntity())
  }

  suspend fun updateSettings(settings: GameSettingsEntity) {
    dao.saveSettings(settings)
  }

  suspend fun getProfile(): PlayerProfileEntity = dao.getProfileOnce() ?: PlayerProfileEntity()

  suspend fun saveProfile(profile: PlayerProfileEntity) {
    dao.saveProfile(profile)
  }

  suspend fun unlockStadium(stadiumId: String, cost: Int): Boolean {
    val cur = getProfile()
    val unlocked = cur.unlockedStadiumIds.split(",").filter { it.isNotBlank() }.toMutableSet()
    if (unlocked.contains(stadiumId)) return true
    if (cur.coins < cost) return false
    unlocked.add(stadiumId)
    dao.saveProfile(
      cur.copy(coins = cur.coins - cost, unlockedStadiumIds = unlocked.joinToString(","))
    )
    return true
  }

  suspend fun parseTrophies(json: String): List<TrophyRecord> =
    try {
      trophyAdapter.fromJson(json) ?: emptyList()
    } catch (_: Exception) {
      emptyList()
    }

  fun parseTrophiesSync(json: String): List<TrophyRecord> =
    try {
      trophyAdapter.fromJson(json) ?: emptyList()
    } catch (_: Exception) {
      emptyList()
    }

  suspend fun addTrophy(trophy: TrophyRecord) {
    val cur = getProfile()
    val list = parseTrophies(cur.trophiesJson).toMutableList()
    list.add(0, trophy)
    val unlockedAch = cur.unlockedAchievements.split(",").filter { it.isNotBlank() }.toMutableSet()
    var bonusCoins = 500
    if (unlockedAch.add("champion")) {
      bonusCoins += AchievementCatalog.all.find { it.id == "champion" }?.rewardCoins ?: 0
    }
    dao.saveProfile(
      cur.copy(
        trophiesJson = trophyAdapter.toJson(list),
        coins = cur.coins + bonusCoins,
        xp = cur.xp + 450,
        unlockedAchievements = unlockedAch.joinToString(","),
      )
    )
  }

  suspend fun recordMatchResult(
    modeName: String,
    homeTeamId: String,
    awayTeamId: String,
    stats: MatchStats,
    stadiumId: String,
    xpMult: Float,
    isTraining: Boolean,
  ): Pair<Int, Int> { // returns (xpGained, coinsGained)
    val cur = getProfile()
    if (isTraining) {
      val xpGain = (60 + stats.trainingScore / 10).coerceIn(60, 400)
      val coinGain = (80 + stats.trainingScore / 8).coerceIn(80, 500)
      val unlocked = cur.unlockedAchievements.split(",").filter { it.isNotBlank() }.toMutableSet()
      var extra = 0
      if (stats.trainingScore >= 500 && unlocked.add("sharpshooter")) extra += 400
      dao.saveProfile(
        cur.copy(
          xp = cur.xp + xpGain,
          coins = cur.coins + coinGain + extra,
          bestTrainingScore = maxOf(cur.bestTrainingScore, stats.trainingScore),
          unlockedAchievements = unlocked.joinToString(","),
        )
      )
      return xpGain to (coinGain + extra)
    }

    val won = stats.homeScore > stats.awayScore
    val drawn = stats.homeScore == stats.awayScore
    val baseXp = if (won) 200 else if (drawn) 110 else 65
    val xpGain = ((baseXp + stats.homeScore * 25) * xpMult).toInt()
    val coinGain = (((if (won) 280 else if (drawn) 140 else 75) + stats.homeScore * 30) * xpMult).toInt()

    val unlocked = cur.unlockedAchievements.split(",").filter { it.isNotBlank() }.toMutableSet()
    var achCoins = 0
    fun tryUnlock(id: String, cond: Boolean) {
      if (cond && unlocked.add(id)) {
        achCoins += AchievementCatalog.all.find { it.id == id }?.rewardCoins ?: 0
      }
    }

    val newPlayed = cur.matchesPlayed + 1
    val newGoals = cur.goalsScored + stats.homeScore
    val newClean = cur.cleanSheets + if (won && stats.awayScore == 0) 1 else 0
    val newSpecial = cur.specialGoals + stats.homeSpecialGoals
    val newHeader = cur.headerGoals + stats.homeHeaderGoals

    tryUnlock("first_win", won)
    tryUnlock("goal_machine", newGoals >= 10)
    tryUnlock("hat_trick", stats.homeScore >= 3)
    tryUnlock("clean_sheet", won && stats.awayScore == 0)
    tryUnlock("special_master", stats.homeSpecialGoals > 0)
    tryUnlock("header_king", stats.homeHeaderGoals > 0)
    tryUnlock("veteran", newPlayed >= 15)

    dao.saveProfile(
      cur.copy(
        xp = cur.xp + xpGain,
        coins = cur.coins + coinGain + achCoins,
        matchesPlayed = newPlayed,
        matchesWon = cur.matchesWon + if (won) 1 else 0,
        matchesDrawn = cur.matchesDrawn + if (drawn) 1 else 0,
        matchesLost = cur.matchesLost + if (!won && !drawn) 1 else 0,
        goalsScored = newGoals,
        goalsConceded = cur.goalsConceded + stats.awayScore,
        specialGoals = newSpecial,
        headerGoals = newHeader,
        cleanSheets = newClean,
        unlockedAchievements = unlocked.joinToString(","),
      )
    )

    dao.insertMatchHistory(
      MatchHistoryEntity(
        modeName = modeName,
        homeTeamId = homeTeamId,
        awayTeamId = awayTeamId,
        homeScore = stats.homeScore,
        awayScore = stats.awayScore,
        stadiumId = stadiumId,
      )
    )
    return xpGain to (coinGain + achCoins)
  }

  suspend fun saveCareer(state: CareerState) {
    dao.saveSlot(SaveSlotEntity("career", careerAdapter.toJson(state)))
  }

  suspend fun loadCareer(): CareerState? =
    try {
      dao.getSaveOnce("career")?.jsonPayload?.let { careerAdapter.fromJson(it) }
    } catch (_: Exception) {
      null
    }

  suspend fun deleteCareer() = dao.deleteSave("career")

  suspend fun savePlayerCareer(state: PlayerCareerState) { dao.saveSlot(SaveSlotEntity("player_career", playerCareerAdapter.toJson(state))) }
  suspend fun loadPlayerCareer(): PlayerCareerState? = try { dao.getSaveOnce("player_career")?.jsonPayload?.let { playerCareerAdapter.fromJson(it) } } catch (_: Exception) { null }
  suspend fun deletePlayerCareer() = dao.deleteSave("player_career")

  suspend fun saveTournament(slotKey: String, state: TournamentState) {
    dao.saveSlot(SaveSlotEntity(slotKey, tournamentAdapter.toJson(state)))
  }

  suspend fun loadTournament(slotKey: String): TournamentState? =
    try {
      dao.getSaveOnce(slotKey)?.jsonPayload?.let { tournamentAdapter.fromJson(it) }
    } catch (_: Exception) {
      null
    }

  suspend fun deleteTournament(slotKey: String) = dao.deleteSave(slotKey)

  suspend fun resetAllData() {
    dao.clearAllSaves()
    dao.clearMatchHistory()
    dao.saveProfile(PlayerProfileEntity())
    dao.saveSettings(GameSettingsEntity())
  }
}
