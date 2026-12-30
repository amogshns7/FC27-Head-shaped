package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.multiplayer.OnlineRoom
import com.example.data.GameRepository
import com.example.data.catalog.PlayerCatalog
import com.example.data.catalog.StadiumCatalog
import com.example.data.catalog.TeamCatalog
import com.example.data.db.GameDatabase
import com.example.data.db.GameSettingsEntity
import com.example.data.db.MatchHistoryEntity
import com.example.data.db.PlayerProfileEntity
import com.example.data.model.CareerFixture
import com.example.data.model.CareerStanding
import com.example.data.model.CareerState
import com.example.data.model.PlayerCareerState
import com.example.data.model.Player
import com.example.data.model.PlayerAppearance
import com.example.data.model.HairStyle
import com.example.data.model.FacialHair
import com.example.data.model.SpecialAbility
import com.example.data.model.CareerTransferRecord
import com.example.data.model.CompetitionType
import com.example.data.model.Difficulty
import com.example.data.model.Formation
import com.example.data.model.KitType
import com.example.data.model.MatchConfig
import com.example.data.model.MatchFormat
import com.example.data.model.MatchModeContext
import com.example.data.model.MatchRule
import com.example.data.model.MatchStats
import com.example.data.model.Position
import com.example.data.model.Team
import com.example.data.model.TournamentMatch
import com.example.data.model.TournamentState
import com.example.data.model.TrainingDrill
import com.example.data.model.TrophyRecord
import com.example.data.model.Weather
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

sealed class AppRoute {
  data object MainMenu : AppRoute()
  data class KickOffSetup(val isCustomMode: Boolean = false) : AppRoute()
  data object PreMatch : AppRoute()
  data object PlayingMatch : AppRoute()
  data class OnlineMatch(val room: OnlineRoom) : AppRoute()
  data class FullTimeResult(
    val stats: MatchStats,
    val xpGained: Int,
    val coinsGained: Int,
    val wonTrophy: String? = null,
  ) : AppRoute()
  data object CareerSetup : AppRoute()
  data object CareerHub : AppRoute()
  data object PlayerCareer : AppRoute()
  data class TournamentHub(val presetType: CompetitionType? = null) : AppRoute()
  data object TrainingHub : AppRoute()
  data object TrophyRoom : AppRoute()
  data object Settings : AppRoute()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
  private val db = GameDatabase.getInstance(application)
  val repository = GameRepository(db.gameDao())
  val soundEngine = SoundEngine(application)

  private val _routeStack = MutableStateFlow<List<AppRoute>>(listOf(AppRoute.MainMenu))
  val routeStack: StateFlow<List<AppRoute>> = _routeStack.asStateFlow()

  val profile: StateFlow<PlayerProfileEntity> =
    repository.profileFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfileEntity())

  val settings: StateFlow<GameSettingsEntity> =
    repository.settingsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameSettingsEntity())

  val matchHistory: StateFlow<List<MatchHistoryEntity>> =
    repository.matchHistoryFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val savedSlotKeys: StateFlow<Set<String>> =
    repository.allSaveKeysFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  private val _pendingMatchConfig = MutableStateFlow(MatchConfig())
  val pendingMatchConfig: StateFlow<MatchConfig> = _pendingMatchConfig.asStateFlow()

  private val _careerState = MutableStateFlow<CareerState?>(null)
  private val _playerCareerState = MutableStateFlow<PlayerCareerState?>(null)
  val playerCareerState: StateFlow<PlayerCareerState?> = _playerCareerState.asStateFlow()
  val careerState: StateFlow<CareerState?> = _careerState.asStateFlow()

  private val _activeTournament = MutableStateFlow<TournamentState?>(null)
  val activeTournament: StateFlow<TournamentState?> = _activeTournament.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  private var activeTournamentSlotKey: String = "tournament"

  init {
    viewModelScope.launch {
      repository.ensureInitialized()
      _careerState.value = repository.loadCareer()
      _playerCareerState.value = repository.loadPlayerCareer()
      repository.settingsFlow.collect { s ->
        soundEngine.sfxEnabled = s.sfxEnabled
        soundEngine.crowdEnabled = s.crowdEnabled
        soundEngine.commentaryEnabled = s.commentaryEnabled
        soundEngine.hapticsEnabled = s.hapticsEnabled
        soundEngine.sfxVolume = s.sfxVolume
      }
    }
  }

  override fun onCleared() {
    soundEngine.release()
    super.onCleared()
  }

  fun currentRoute(): AppRoute = _routeStack.value.lastOrNull() ?: AppRoute.MainMenu

  fun navigate(route: AppRoute) {
    soundEngine.playUiClick()
    _routeStack.update { it + route }
  }

  fun replaceTop(route: AppRoute) {
    _routeStack.update { list -> if (list.size <= 1) listOf(route) else list.dropLast(1) + route }
  }

  fun popBack() {
    soundEngine.playUiClick()
    _routeStack.update { list -> if (list.size > 1) list.dropLast(1) else listOf(AppRoute.MainMenu) }
  }

  fun returnHome() {
    soundEngine.playUiClick()
    _routeStack.value = listOf(AppRoute.MainMenu)
  }

  fun clearToast() {
    _toastMessage.value = null
  }

  private fun showToast(msg: String) {
    _toastMessage.value = msg
  }

  // --- Kick Off / Custom Match ---
  fun openOnlineMatch(room: OnlineRoom) {
    val s = settings.value
    val home = TeamCatalog.getById("real_madrid")
    val away = TeamCatalog.getById("barcelona")
    _pendingMatchConfig.value = MatchConfig(
      mode = MatchModeContext.KICK_OFF,
      modeTitle = "ONLINE 1V1",
      homeTeamId = home.id,
      awayTeamId = away.id,
      homeKitType = KitType.HOME,
      awayKitType = KitType.AWAY,
      homeStrikerId = TeamCatalog.defaultStriker(home).id,
      homeKeeperId = TeamCatalog.defaultKeeper(home).id,
      homeSubId = TeamCatalog.defaultSub(home).id,
      awayStrikerId = TeamCatalog.defaultStriker(away).id,
      awayKeeperId = TeamCatalog.defaultKeeper(away).id,
      stadiumId = home.defaultStadiumId,
      durationSec = s.defaultDurationSec,
      difficulty = runCatching { Difficulty.valueOf(s.defaultDifficulty) }.getOrDefault(Difficulty.PRO),
      weather = runCatching { Weather.valueOf(s.defaultWeather) }.getOrDefault(Weather.NIGHT),
      format = MatchFormat.TWO_V_TWO,
    )
    navigate(AppRoute.OnlineMatch(room))
  }

  fun openKickOff(custom: Boolean) {
    val s = settings.value
    val home = TeamCatalog.getById("real_madrid")
    val away = TeamCatalog.getById("barcelona")
    _pendingMatchConfig.value =
      MatchConfig(
        mode = if (custom) MatchModeContext.CUSTOM else MatchModeContext.KICK_OFF,
        modeTitle = if (custom) "CUSTOM MATCH" else "KICK OFF",
        homeTeamId = home.id,
        awayTeamId = away.id,
        homeKitType = KitType.HOME,
        awayKitType = KitType.AWAY,
        homeStrikerId = TeamCatalog.defaultStriker(home).id,
        homeKeeperId = TeamCatalog.defaultKeeper(home).id,
        homeSubId = TeamCatalog.defaultSub(home).id,
        awayStrikerId = TeamCatalog.defaultStriker(away).id,
        awayKeeperId = TeamCatalog.defaultKeeper(away).id,
        stadiumId = home.defaultStadiumId,
        durationSec = s.defaultDurationSec,
        difficulty = runCatching { Difficulty.valueOf(s.defaultDifficulty) }.getOrDefault(Difficulty.PRO),
        weather = runCatching { Weather.valueOf(s.defaultWeather) }.getOrDefault(Weather.NIGHT),
        format = runCatching { MatchFormat.valueOf(s.matchFormat) }.getOrDefault(MatchFormat.TWO_V_TWO),
      )
    navigate(AppRoute.KickOffSetup(isCustomMode = custom))
  }

  fun updatePendingConfig(transform: (MatchConfig) -> MatchConfig) {
    _pendingMatchConfig.update(transform)
  }

  fun launchPreMatch(config: MatchConfig = _pendingMatchConfig.value) {
    _pendingMatchConfig.value = config
    navigate(AppRoute.PreMatch)
  }

  fun startMatchNow() {
    soundEngine.playUiClick()
    replaceTop(AppRoute.PlayingMatch)
  }

  // --- Training Mode ---
  fun startTrainingDrill(drill: TrainingDrill) {
    val home = TeamCatalog.getById("real_madrid")
    _pendingMatchConfig.value =
      MatchConfig(
        mode = MatchModeContext.TRAINING,
        modeTitle = drill.title.uppercase(),
        homeTeamId = home.id,
        awayTeamId = "barcelona",
        stadiumId = "bernabeu",
        durationSec = drill.durationSec,
        difficulty = Difficulty.PRO,
        weather = Weather.CLEAR,
        trainingDrill = drill,
        format = MatchFormat.ONE_V_ONE,
      )
    navigate(AppRoute.PlayingMatch)
  }

  // --- Match Finished Hook (updates Profile, Career, or Tournament!) ---
  fun handleMatchFinished(stats: MatchStats) {
    val cfg = _pendingMatchConfig.value
    viewModelScope.launch {
      val (xp, coins) =
        repository.recordMatchResult(
          modeName = cfg.modeTitle,
          homeTeamId = cfg.homeTeamId,
          awayTeamId = cfg.awayTeamId,
          stats = stats,
          stadiumId = cfg.stadiumId,
          xpMult = cfg.difficulty.xpMultiplier,
          isTraining = cfg.trainingDrill != null,
        )

      var trophyWon: String? = null
      when (cfg.mode) {
        MatchModeContext.PLAYER_CAREER -> {
          val pc = _playerCareerState.value
          if (pc != null) {
            val scored = if (pc.position == "GK") 0 else stats.homeScore
            val assists = if (pc.position == "GK" || stats.homeScore == 0) 0 else (stats.homeScore - 1).coerceAtLeast(0)
            val improved = pc.copy(appearances = pc.appearances + 1, goals = pc.goals + scored, assists = pc.assists + assists,
              cleanSheets = pc.cleanSheets + if (stats.awayScore == 0) 1 else 0,
              overall = (pc.overall + if (stats.homeScore > stats.awayScore) 1 else 0).coerceAtMost(99),
              transferOffers = if (pc.overall >= 72 && pc.appearances % 3 == 2) (pc.transferOffers + listOf("${TeamCatalog.clubs.firstOrNull { it.id != pc.clubId }?.name ?: "New Club"} • Contract offer")).distinct() else pc.transferOffers)
            _playerCareerState.value = improved
            repository.savePlayerCareer(improved)
            showToast("Player match recorded • +${scored} goals")
          }
        }
        MatchModeContext.CAREER -> {
          cfg.matchRefId?.let { fixtureId ->
            trophyWon = advanceCareerAfterMatch(fixtureId, stats.homeScore, stats.awayScore)
          }
        }
        MatchModeContext.TOURNAMENT,
        MatchModeContext.CHAMPIONS_LEAGUE,
        MatchModeContext.LEAGUE,
        MatchModeContext.WORLD_CUP -> {
          cfg.matchRefId?.let { matchId ->
            trophyWon = advanceTournamentAfterMatch(matchId, stats.homeScore, stats.awayScore)
          }
        }
        else -> Unit
      }

      val earnedTrophy = trophyWon
      if (earnedTrophy != null) {
        val team = TeamCatalog.getById(cfg.homeTeamId)
        repository.addTrophy(
          TrophyRecord(
            id = UUID.randomUUID().toString(),
            title = earnedTrophy,
            teamName = team.name,
            seasonOrDate = "Season ${_careerState.value?.season ?: 1} • 2027",
            accentHex = 0xFFFFB800,
          )
        )
      }

      replaceTop(AppRoute.FullTimeResult(stats, xp, coins, trophyWon))
    }
  }

  // =========================================================================
  // PLAYER CAREER MODE
  // =========================================================================
  fun openPlayerCareerMode() {
    viewModelScope.launch { _playerCareerState.value = repository.loadPlayerCareer(); navigate(AppRoute.PlayerCareer) }
  }
  fun createPlayerCareer(
    name: String, nation: String, position: String, clubId: String,
    shirtNumber: Int, heightCm: Int, weightKg: Int, preferredFoot: String, archetype: String, faceStyle: String, hairstyle: String,
  ) {
    val basePace = when (archetype) { "Speedster" -> 74; "Defender" -> 58; else -> if (position == "FWD") 70 else 64 }
    val baseShooting = when (archetype) { "Finisher" -> 74; "Playmaker" -> 62; "Defender" -> 54; else -> if (position == "FWD") 70 else 62 }
    val basePassing = when (archetype) { "Playmaker" -> 74; "Finisher" -> 60; else -> if (position == "MID") 70 else 64 }
    val state = PlayerCareerState(
      playerName = name.ifBlank { "Alex Player" }, nationality = nation.ifBlank { "Germany" },
      position = position, clubId = clubId, overall = 65,
      pace = basePace, shooting = baseShooting, passing = basePassing,
      age = 17, shirtNumber = shirtNumber.coerceIn(1, 99),
      heightCm = heightCm.coerceIn(150, 210), weightKg = weightKg.coerceIn(45, 120),
      preferredFoot = preferredFoot, archetype = archetype, faceStyle = faceStyle, hairstyle = hairstyle,
    )
    _playerCareerState.value = state
    viewModelScope.launch { repository.savePlayerCareer(state); showToast("Player career started at ${TeamCatalog.getById(clubId).name}") }
  }

  fun trainPlayerCareer() {
    val pc = _playerCareerState.value ?: return
    if (pc.trainingPoints <= 0) { showToast("No training points left this week."); return }
    val next = pc.copy(
      overall = (pc.overall + 1).coerceAtMost(99),
      pace = (pc.pace + if (pc.archetype == "Speedster" || pc.position == "FWD") 1 else 0).coerceAtMost(99),
      shooting = (pc.shooting + if (pc.archetype == "Finisher") 1 else 0).coerceAtMost(99),
      passing = (pc.passing + if (pc.archetype == "Playmaker" || pc.position == "MID") 1 else 0).coerceAtMost(99),
      trainingPoints = pc.trainingPoints - 1,
      fitness = (pc.fitness - 3).coerceAtLeast(55),
    )
    _playerCareerState.value = next
    viewModelScope.launch { repository.savePlayerCareer(next); showToast("Training complete • OVR ${next.overall}") }
  }

  fun simulatePlayerCareerFixture() {
    val pc = _playerCareerState.value ?: return
    val opponents = TeamCatalog.clubs.filter { it.id != pc.clubId && !it.isNational }
    val opponent = opponents.getOrNull(pc.simulatedMatches % opponents.size.coerceAtLeast(1))
    val opponentName = opponent?.name ?: "Rival FC"
    val playerContribution = if (pc.position == "GK") 0 else Random.nextInt(0, 3)
    val teamGoals = (playerContribution + Random.nextInt(0, 3)).coerceAtMost(5)
    val opponentGoals = Random.nextInt(0, 4)
    val points = if (teamGoals > opponentGoals) 3 else if (teamGoals == opponentGoals) 1 else 0
    val scored = if (pc.position == "GK") 0 else minOf(playerContribution, teamGoals)
    val assists = if (scored > 0 && pc.position != "FWD") 1 else if (scored > 1) 1 else 0
    val played = pc.simulatedMatches + 1
    val finished = played >= 10
    val next = pc.copy(
      appearances = pc.appearances + 1,
      goals = pc.goals + scored,
      assists = pc.assists + assists,
      overall = (pc.overall + if (points == 3 && played % 3 == 0) 1 else 0).coerceAtMost(99),
      form = (pc.form + if (points == 3) 5 else if (points == 1) 1 else -4).coerceIn(25, 99),
      morale = (pc.morale + if (points == 3) 4 else if (points == 1) 1 else -3).coerceIn(20, 100),
      fitness = (pc.fitness - 6).coerceAtLeast(45),
      managerTrust = (pc.managerTrust + if (points == 3) 3 else if (points == 1) 1 else -1).coerceIn(0, 100),
      calendarWeek = if (finished) 1 else played + 1,
      simulatedMatches = if (finished) 0 else played,
      leaguePoints = pc.leaguePoints + points,
      leaguePosition = (11 - ((pc.leaguePoints + points) / 3)).coerceIn(1, 20),
      trainingPoints = if (finished) 3 else pc.trainingPoints,
      transferOffers = if (finished && pc.managerTrust >= 50) {
        TeamCatalog.clubs.filter { !it.isNational && it.id != pc.clubId && it.ovr >= TeamCatalog.getById(pc.clubId).ovr + 3 }
          .sortedBy { it.ovr }.take(4).map { "Offer from ${it.name}" }
      } else pc.transferOffers,
      age = if (finished) pc.age + 1 else pc.age,
      season = if (finished) pc.season + 1 else pc.season,
      lastMatchSummary = "Week ${pc.calendarWeek}: ${TeamCatalog.getById(pc.clubId).name} ${teamGoals}–${opponentGoals} ${opponentName}. ${if (points == 3) "Victory" else if (points == 1) "Draw" else "Defeat"} • +${points} league points.",
    )
    _playerCareerState.value = next
    viewModelScope.launch {
      repository.savePlayerCareer(next)
      showToast(if (finished) "Season completed • Season ${next.season} begins" else "Fixture simulated • ${points} league points")
    }
  }

  fun playPlayerCareerMatch() {
    val pc = _playerCareerState.value ?: return
    val club = TeamCatalog.getById(pc.clubId)
    val opponent = TeamCatalog.clubs.firstOrNull { it.id != pc.clubId } ?: TeamCatalog.getById("barcelona")
    val s = settings.value
    val playerPosition = runCatching { Position.valueOf(pc.position) }.getOrDefault(Position.FWD)
    val playerHair = when (pc.hairstyle.lowercase()) {
      "curly", "long wavy" -> HairStyle.CURLY
      "braids" -> HairStyle.BRAIDS
      "fade" -> HairStyle.FADE
      "long straight" -> HairStyle.PONYTAIL
      else -> HairStyle.SHORT
    }
    val playerAbility = when (pc.archetype) {
      "Playmaker" -> SpecialAbility.CURVE_WIZARD
      "Speedster" -> SpecialAbility.LIGHTNING_DASH
      "Defender" -> SpecialAbility.SUPER_HEADER
      "Goalkeeper" -> SpecialAbility.IRON_WALL
      else -> SpecialAbility.POWER_ROCKET
    }
    val careerPlayer = Player(
      id = "career_player",
      name = pc.playerName,
      shortName = pc.playerName.take(12).uppercase(),
      nationality = pc.nationality,
      flag = "",
      position = playerPosition,
      number = pc.shirtNumber,
      ovr = pc.overall,
      speed = pc.pace,
      shooting = pc.shooting,
      passing = pc.passing,
      dribbling = pc.passing,
      defense = if (playerPosition == Position.DEF || playerPosition == Position.GK) 68 else 42,
      physical = (pc.weightKg * 0.75f).toInt().coerceIn(45, 95),
      valueM = 1,
      wageK = pc.salaryK,
      clubId = club.id,
      specialAbility = playerAbility,
      appearance = PlayerAppearance(
        skinToneHex = 0xFFE2B592,
        hairStyle = playerHair,
        hairColorHex = 0xFF211A16,
        facialHair = FacialHair.NONE,
        bootColorHex = 0xFFB8FF2C,
      ),
    )
    launchPreMatch(MatchConfig(mode = MatchModeContext.PLAYER_CAREER, modeTitle = "PLAYER CAREER",
      homeTeamId = club.id, awayTeamId = opponent.id,
      homeStrikerId = TeamCatalog.defaultStriker(club).id, homeKeeperId = TeamCatalog.defaultKeeper(club).id,
      homeSubId = TeamCatalog.defaultSub(club).id, awayStrikerId = TeamCatalog.defaultStriker(opponent).id,
      awayKeeperId = TeamCatalog.defaultKeeper(opponent).id, stadiumId = club.defaultStadiumId,
      durationSec = s.defaultDurationSec, difficulty = runCatching { Difficulty.valueOf(s.defaultDifficulty) }.getOrDefault(Difficulty.PRO),
      weather = Weather.CLEAR, format = MatchFormat.ONE_V_ONE, careerPlayer = careerPlayer))
  }
  fun acceptPlayerCareerTransfer(offer: String) {
    val pc = _playerCareerState.value ?: return
    val destination = TeamCatalog.clubs.firstOrNull { it.name in offer && it.id != pc.clubId } ?: return
    val next = pc.copy(clubId = destination.id, salaryK = pc.salaryK + 5, transferOffers = pc.transferOffers - offer)
    _playerCareerState.value = next
    viewModelScope.launch { repository.savePlayerCareer(next); showToast("Transfer completed: ${destination.name}") }
  }

  // =========================================================================
  // CAREER MODE
  // =========================================================================
  fun openCareerMode() {
    viewModelScope.launch {
      val existing = repository.loadCareer()
      if (existing != null) {
        _careerState.value = existing
        navigate(AppRoute.CareerHub)
      } else {
        navigate(AppRoute.CareerSetup)
      }
    }
  }

  fun startNewCareer(
    managerName: String,
    managerNation: String,
    avatarHex: Long,
    clubId: String,
  ) {
    val club = TeamCatalog.getById(clubId)
    val leagueClubs = TeamCatalog.clubs
    val fixtures = generateRoundRobinFixtures(leagueClubs.map { it.id })
    val standings = leagueClubs.map { CareerStanding(teamId = it.id) }
    val contracts = club.rosterIds.associateWith { PlayerCatalog.getById(it).contractYears }
    val state =
      CareerState(
        managerName = managerName.ifBlank { "Coach Rivera" },
        managerNation = managerNation.ifBlank { "Spain" },
        managerAvatarHex = avatarHex,
        clubId = club.id,
        season = 1,
        week = 1,
        budgetM = club.budgetM,
        squadIds = club.rosterIds,
        startingStrikerId = TeamCatalog.defaultStriker(club).id,
        startingKeeperId = TeamCatalog.defaultKeeper(club).id,
        subId = TeamCatalog.defaultSub(club).id,
        standings = standings,
        fixtures = fixtures,
        playerContracts = contracts,
        objectivePoints = if (club.ovr >= 88) 24 else 16,
      )
    _careerState.value = state
    viewModelScope.launch {
      repository.saveCareer(state)
      val curProf = repository.getProfile()
      repository.saveProfile(curProf.copy(managerName = state.managerName))
      replaceTop(AppRoute.CareerHub)
      showToast("Welcome to ${club.name}, Coach ${state.managerName}!")
    }
  }

  fun resetCareer() {
    viewModelScope.launch {
      repository.deleteCareer()
      _careerState.value = null
      replaceTop(AppRoute.CareerSetup)
    }
  }

  fun playNextCareerMatch() {
    val cs = _careerState.value ?: return
    val nextFixture = cs.fixtures.firstOrNull { !it.played && (it.homeTeamId == cs.clubId || it.awayTeamId == cs.clubId) }
    if (nextFixture == null) {
      startNextCareerSeason()
      return
    }
    val userIsHome = nextFixture.homeTeamId == cs.clubId
    val oppId = if (userIsHome) nextFixture.awayTeamId else nextFixture.homeTeamId
    val opp = TeamCatalog.getById(oppId)
    val myClub = TeamCatalog.getById(cs.clubId)
    val s = settings.value

    launchPreMatch(
      MatchConfig(
        mode = MatchModeContext.CAREER,
        modeTitle = "CAREER • WK ${nextFixture.week}",
        homeTeamId = myClub.id,
        awayTeamId = opp.id,
        homeKitType = if (userIsHome) KitType.HOME else KitType.AWAY,
        awayKitType = if (userIsHome) KitType.AWAY else KitType.HOME,
        homeStrikerId = cs.startingStrikerId,
        homeKeeperId = cs.startingKeeperId,
        homeSubId = cs.subId,
        awayStrikerId = TeamCatalog.defaultStriker(opp).id,
        awayKeeperId = TeamCatalog.defaultKeeper(opp).id,
        stadiumId = if (userIsHome) myClub.defaultStadiumId else opp.defaultStadiumId,
        durationSec = s.defaultDurationSec,
        difficulty = runCatching { Difficulty.valueOf(s.defaultDifficulty) }.getOrDefault(Difficulty.PRO),
        weather = Weather.entries[(nextFixture.week) % Weather.entries.size],
        formation = runCatching { Formation.valueOf(cs.formation) }.getOrDefault(Formation.BALANCED),
        matchRefId = nextFixture.id,
        trophyRewardName = "European Elite League Title",
      )
    )
  }

  fun simNextCareerMatch() {
    val cs = _careerState.value ?: return
    val nextFixture = cs.fixtures.firstOrNull { !it.played && (it.homeTeamId == cs.clubId || it.awayTeamId == cs.clubId) } ?: return
    val hTeam = TeamCatalog.getById(nextFixture.homeTeamId)
    val aTeam = TeamCatalog.getById(nextFixture.awayTeamId)
    val (hs, aScore) = simScore(hTeam, aTeam)
    viewModelScope.launch {
      val trophy = advanceCareerAfterMatch(nextFixture.id, hs, aScore)
      showToast("Simulated: ${hTeam.shortCode} $hs - $aScore ${aTeam.shortCode}" + (if (trophy != null) " • CHAMPIONS!" else ""))
    }
  }

  private suspend fun advanceCareerAfterMatch(fixtureId: String, scoreA: Int, scoreB: Int): String? {
    val cs = _careerState.value ?: return null
    val fx = cs.fixtures.find { it.id == fixtureId } ?: return null
    val userIsHome = fx.homeTeamId == cs.clubId
    val hScore = if (userIsHome) scoreA else scoreB
    val aScore = if (userIsHome) scoreB else scoreA

    val updatedFixtures = cs.fixtures.toMutableList()
    val standingMap = cs.standings.associateBy { it.teamId }.toMutableMap()

    fun applyResult(fixture: CareerFixture, hs: Int, aws: Int) {
      val idx = updatedFixtures.indexOfFirst { it.id == fixture.id }
      if (idx >= 0) updatedFixtures[idx] = fixture.copy(played = true, homeScore = hs, awayScore = aws)
      val h = standingMap[fixture.homeTeamId] ?: CareerStanding(fixture.homeTeamId)
      val a = standingMap[fixture.awayTeamId] ?: CareerStanding(fixture.awayTeamId)
      standingMap[fixture.homeTeamId] =
        h.copy(
          played = h.played + 1,
          won = h.won + if (hs > aws) 1 else 0,
          drawn = h.drawn + if (hs == aws) 1 else 0,
          lost = h.lost + if (hs < aws) 1 else 0,
          gf = h.gf + hs,
          ga = h.ga + aws,
        )
      standingMap[fixture.awayTeamId] =
        a.copy(
          played = a.played + 1,
          won = a.won + if (aws > hs) 1 else 0,
          drawn = a.drawn + if (aws == hs) 1 else 0,
          lost = a.lost + if (aws < hs) 1 else 0,
          gf = a.gf + aws,
          ga = a.ga + hs,
        )
    }

    applyResult(fx, hScore, aScore)
    // Simulate all other matches in the same week
    updatedFixtures.filter { !it.played && it.week == fx.week && it.id != fx.id }.forEach { other ->
      val (hs, aws) = simScore(TeamCatalog.getById(other.homeTeamId), TeamCatalog.getById(other.awayTeamId))
      applyResult(other, hs, aws)
    }

    val sortedStandings =
      standingMap.values.sortedWith(compareByDescending<CareerStanding> { it.points }.thenByDescending { it.gd }.thenByDescending { it.gf })
    val allPlayed = updatedFixtures.none { !it.played && (it.homeTeamId == cs.clubId || it.awayTeamId == cs.clubId) }
    val userWon = (userIsHome && hScore > aScore) || (!userIsHome && aScore > hScore)
    val wonTitle = allPlayed && sortedStandings.firstOrNull()?.teamId == cs.clubId

    val nextState =
      cs.copy(
        week = fx.week + 1,
        standings = sortedStandings,
        fixtures = updatedFixtures,
        budgetM = cs.budgetM + if (userWon) 8 else 3,
        morale = (cs.morale + if (userWon) 5 else -3).coerceIn(45, 100),
        trainingSessionsLeft = 3,
        seasonComplete = allPlayed,
        trophiesWon = cs.trophiesWon + if (wonTitle) 1 else 0,
      )
    _careerState.value = nextState
    repository.saveCareer(nextState)
    return if (wonTitle) "European Elite League Champion" else null
  }

  fun startNextCareerSeason() {
    val cs = _careerState.value ?: return
    val clubs = TeamCatalog.clubs
    val next =
      cs.copy(
        season = cs.season + 1,
        week = 1,
        budgetM = cs.budgetM + 45,
        standings = clubs.map { CareerStanding(it.id) },
        fixtures = generateRoundRobinFixtures(clubs.map { it.id }),
        seasonComplete = false,
        trainingSessionsLeft = 3,
      )
    _careerState.value = next
    viewModelScope.launch {
      repository.saveCareer(next)
      showToast("Season ${next.season} kicked off! +€45M board budget.")
    }
  }

  fun setCareerLineup(strikerId: String? = null, keeperId: String? = null, subId: String? = null, formation: Formation? = null) {
    val cs = _careerState.value ?: return
    val next =
      cs.copy(
        startingStrikerId = strikerId ?: cs.startingStrikerId,
        startingKeeperId = keeperId ?: cs.startingKeeperId,
        subId = subId ?: cs.subId,
        formation = formation?.name ?: cs.formation,
      )
    _careerState.value = next
    viewModelScope.launch { repository.saveCareer(next) }
  }

  fun trainCareerPlayer(playerId: String) {
    val cs = _careerState.value ?: return
    if (cs.trainingSessionsLeft <= 0) {
      showToast("No training drills left this week! Play a match to recharge.")
      return
    }
    val curBoost = cs.playerBoosts[playerId] ?: 0
    if (curBoost >= 10) {
      showToast("Player already reached max development (+10 OVR)!")
      return
    }
    val boosts = cs.playerBoosts.toMutableMap().apply { put(playerId, curBoost + 1) }
    val next = cs.copy(playerBoosts = boosts, trainingSessionsLeft = cs.trainingSessionsLeft - 1, morale = (cs.morale + 2).coerceAtMost(100))
    _careerState.value = next
    viewModelScope.launch {
      repository.saveCareer(next)
      soundEngine.playUiClick()
      showToast("${PlayerCatalog.getById(playerId).shortName} improved to +${curBoost + 1} OVR!")
    }
  }

  fun renewCareerContract(playerId: String) {
    val cs = _careerState.value ?: return
    val cost = 4
    if (cs.budgetM < cost) {
      showToast("Need €$cost M budget to renew contract.")
      return
    }
    val curYears = cs.playerContracts[playerId] ?: 2
    val map = cs.playerContracts.toMutableMap().apply { put(playerId, (curYears + 2).coerceAtMost(6)) }
    val next = cs.copy(playerContracts = map, budgetM = cs.budgetM - cost)
    _careerState.value = next
    viewModelScope.launch {
      repository.saveCareer(next)
      showToast("Contract renewed for ${PlayerCatalog.getById(playerId).shortName}!")
    }
  }

  fun buyPlayer(playerId: String) {
    val cs = _careerState.value ?: return
    if (cs.squadIds.contains(playerId)) return
    val p = PlayerCatalog.getById(playerId)
    if (cs.budgetM < p.valueM) {
      showToast("Not enough budget! Need €${p.valueM}M.")
      return
    }
    val sellerClub = TeamCatalog.getById(p.clubId)
    val log =
      CareerTransferRecord(
        id = UUID.randomUUID().toString(),
        playerName = p.name,
        type = "BOUGHT",
        amountM = p.valueM,
        otherClubName = sellerClub.name,
        week = cs.week,
      )
    val contracts = cs.playerContracts.toMutableMap().apply { put(playerId, 4) }
    val next =
      cs.copy(
        budgetM = cs.budgetM - p.valueM,
        squadIds = cs.squadIds + playerId,
        playerContracts = contracts,
        transfers = listOf(log) + cs.transfers,
        morale = (cs.morale + 4).coerceAtMost(100),
      )
    _careerState.value = next
    viewModelScope.launch {
      repository.saveCareer(next)
      soundEngine.playGoalRoar()
      showToast("SIGNED ${p.shortName} for €${p.valueM}M!")
    }
  }

  fun sellPlayer(playerId: String) {
    val cs = _careerState.value ?: return
    if (cs.squadIds.size <= 3) {
      showToast("You must keep at least 3 players in your squad.")
      return
    }
    val p = PlayerCatalog.getById(playerId)
    val remaining = cs.squadIds - playerId
    val newStriker = if (cs.startingStrikerId == playerId) remaining.firstOrNull { PlayerCatalog.getById(it).position != Position.GK } ?: remaining.first() else cs.startingStrikerId
    val newKeeper = if (cs.startingKeeperId == playerId) remaining.firstOrNull { PlayerCatalog.getById(it).position == Position.GK } ?: remaining.first() else cs.startingKeeperId
    val newSub = if (cs.subId == playerId) remaining.firstOrNull { it != newStriker && it != newKeeper } ?: remaining.first() else cs.subId
    val sellVal = (p.valueM * 0.9f).toInt().coerceAtLeast(5)
    val log =
      CareerTransferRecord(
        id = UUID.randomUUID().toString(),
        playerName = p.name,
        type = "SOLD",
        amountM = sellVal,
        otherClubName = "Transfer Market",
        week = cs.week,
      )
    val next =
      cs.copy(
        budgetM = cs.budgetM + sellVal,
        squadIds = remaining,
        startingStrikerId = newStriker,
        startingKeeperId = newKeeper,
        subId = newSub,
        transfers = listOf(log) + cs.transfers,
      )
    _careerState.value = next
    viewModelScope.launch {
      repository.saveCareer(next)
      showToast("Sold ${p.shortName} for €$sellVal M.")
    }
  }

  private fun generateRoundRobinFixtures(teamIds: List<String>): List<CareerFixture> {
    val fixtures = mutableListOf<CareerFixture>()
    val list = teamIds.toMutableList()
    if (list.size % 2 != 0) list.add("BYE")
    val rounds = list.size - 1
    val half = list.size / 2
    for (r in 0 until rounds) {
      for (i in 0 until half) {
        val t1 = list[i]
        val t2 = list[list.size - 1 - i]
        if (t1 != "BYE" && t2 != "BYE") {
          fixtures.add(
            CareerFixture(
              id = "fx_${r}_${i}",
              week = r + 1,
              homeTeamId = if (r % 2 == 0) t1 else t2,
              awayTeamId = if (r % 2 == 0) t2 else t1,
            )
          )
        }
      }
      val last = list.removeAt(list.size - 1)
      list.add(1, last)
    }
    return fixtures
  }

  // =========================================================================
  // TOURNAMENT / CHAMPIONS LEAGUE / WORLD CUP / LEAGUE MODE
  // =========================================================================
  fun openTournamentMode(preset: CompetitionType? = null) {
    activeTournamentSlotKey = preset?.id ?: "tournament"
    viewModelScope.launch {
      val saved = repository.loadTournament(activeTournamentSlotKey)
      _activeTournament.value = saved
      navigate(AppRoute.TournamentHub(presetType = preset))
    }
  }

  fun startCompetition(type: CompetitionType, userTeamId: String, customTeamIds: List<String>? = null) {
    activeTournamentSlotKey = type.id
    val pool =
      when {
        customTeamIds != null && customTeamIds.size >= 4 -> customTeamIds
        type.usesNationalTeams -> TeamCatalog.nationalTeams.map { it.id }
        else -> TeamCatalog.clubs.map { it.id }
      }
    val selected =
      (listOf(userTeamId) + pool.filter { it != userTeamId }.shuffled())
        .take(type.teamCount.coerceAtMost(pool.size))
        .shuffled()

    val matches = mutableListOf<TournamentMatch>()
    val initialStage: String
    if (type.isLeagueOnly) {
      initialStage = "LEAGUE"
      val rr = generateRoundRobinFixtures(selected)
      rr.forEach {
        matches.add(
          TournamentMatch(
            id = "tm_${it.id}",
            roundName = "Matchday ${it.week}",
            homeTeamId = it.homeTeamId,
            awayTeamId = it.awayTeamId,
            groupIndex = 0,
          )
        )
      }
    } else if (selected.size == 4) {
      initialStage = "SF"
      matches.add(TournamentMatch("sf_1", "Semi-Final 1", selected[0], selected[1]))
      matches.add(TournamentMatch("sf_2", "Semi-Final 2", selected[2], selected[3]))
    } else {
      initialStage = "QF"
      for (i in 0 until selected.size step 2) {
        if (i + 1 < selected.size) {
          matches.add(TournamentMatch("qf_${i / 2}", "Quarter-Final ${i / 2 + 1}", selected[i], selected[i + 1]))
        }
      }
    }

    val state =
      TournamentState(
        competitionType = type.id,
        title = type.title,
        userTeamId = userTeamId,
        teamIds = selected,
        stage = initialStage,
        matches = matches,
        accentHex = type.accentHex,
        isLeagueOnly = type.isLeagueOnly,
      )
    _activeTournament.value = state
    viewModelScope.launch {
      repository.saveTournament(activeTournamentSlotKey, state)
      showToast("${type.title} bracket generated!")
    }
  }

  fun clearTournament() {
    viewModelScope.launch {
      repository.deleteTournament(activeTournamentSlotKey)
      _activeTournament.value = null
    }
  }

  fun playNextTournamentMatch() {
    val ts = _activeTournament.value ?: return
    val m = ts.matches.firstOrNull { !it.played && (it.homeTeamId == ts.userTeamId || it.awayTeamId == ts.userTeamId) } ?: return
    val userIsHome = m.homeTeamId == ts.userTeamId
    val oppId = if (userIsHome) m.awayTeamId else m.homeTeamId
    val myTeam = TeamCatalog.getById(ts.userTeamId)
    val opp = TeamCatalog.getById(oppId)
    val s = settings.value
    val modeCtx =
      when (ts.competitionType) {
        CompetitionType.CHAMPIONS_LEAGUE.id -> MatchModeContext.CHAMPIONS_LEAGUE
        CompetitionType.WORLD_CUP.id -> MatchModeContext.WORLD_CUP
        CompetitionType.NATIONAL_LEAGUE.id -> MatchModeContext.LEAGUE
        else -> MatchModeContext.TOURNAMENT
      }

    launchPreMatch(
      MatchConfig(
        mode = modeCtx,
        modeTitle = "${ts.title.uppercase()} • ${m.roundName.uppercase()}",
        homeTeamId = myTeam.id,
        awayTeamId = opp.id,
        homeKitType = if (userIsHome) KitType.HOME else KitType.AWAY,
        awayKitType = if (userIsHome) KitType.AWAY else KitType.HOME,
        stadiumId = if (ts.stage == "FINAL") "ucl_final" else myTeam.defaultStadiumId,
        durationSec = s.defaultDurationSec,
        difficulty = runCatching { Difficulty.valueOf(s.defaultDifficulty) }.getOrDefault(Difficulty.PRO),
        weather = if (ts.stage == "FINAL") Weather.NIGHT else Weather.entries[ts.matches.count { it.played } % Weather.entries.size],
        rule = if (!ts.isLeagueOnly) MatchRule.GOLDEN_GOAL else MatchRule.STANDARD,
        isKnockout = !ts.isLeagueOnly,
        matchRefId = m.id,
        competitionId = ts.competitionType,
        trophyRewardName = ts.title,
      )
    )
  }

  fun simNextTournamentMatch() {
    val ts = _activeTournament.value ?: return
    val m = ts.matches.firstOrNull { !it.played && (it.homeTeamId == ts.userTeamId || it.awayTeamId == ts.userTeamId) } ?: return
    val hTeam = TeamCatalog.getById(m.homeTeamId)
    val aTeam = TeamCatalog.getById(m.awayTeamId)
    var (hs, aws) = simScore(hTeam, aTeam)
    if (!ts.isLeagueOnly && hs == aws) hs += 1
    viewModelScope.launch {
      val trophy = advanceTournamentAfterMatch(m.id, hs, aws)
      showToast("Simulated: ${hTeam.shortCode} $hs - $aws ${aTeam.shortCode}" + (if (trophy != null) " • WINNER!" else ""))
    }
  }

  private suspend fun advanceTournamentAfterMatch(matchId: String, scoreA: Int, scoreB: Int): String? {
    val ts = _activeTournament.value ?: return null
    val target = ts.matches.find { it.id == matchId } ?: return null
    val userIsHome = target.homeTeamId == ts.userTeamId
    val hScore = if (userIsHome) scoreA else scoreB
    var aScore = if (userIsHome) scoreB else scoreA
    if (!ts.isLeagueOnly && hScore == aScore) aScore += 0 // handle draw by slight tiebreak
    val winnerId = if (hScore >= aScore) target.homeTeamId else target.awayTeamId

    val updated = ts.matches.toMutableList()
    val idx = updated.indexOfFirst { it.id == matchId }
    updated[idx] = target.copy(played = true, homeScore = hScore, awayScore = aScore, winnerTeamId = winnerId)

    // Simulate remaining matches in the SAME round
    updated.forEachIndexed { i, m ->
      if (!m.played && (if (ts.isLeagueOnly) m.roundName == target.roundName else m.roundName.startsWith(target.roundName.substringBefore(" ")))) {
        val (sh, sa) = simScore(TeamCatalog.getById(m.homeTeamId), TeamCatalog.getById(m.awayTeamId))
        val fh = if (!ts.isLeagueOnly && sh == sa) sh + 1 else sh
        updated[i] = m.copy(played = true, homeScore = fh, awayScore = sa, winnerTeamId = if (fh >= sa) m.homeTeamId else m.awayTeamId)
      }
    }

    var nextStage = ts.stage
    var champion: String? = null
    if (ts.isLeagueOnly) {
      if (updated.all { it.played }) {
        nextStage = "COMPLETE"
        val table = computeTournamentTable(updated, ts.teamIds)
        champion = table.firstOrNull()?.teamId
      }
    } else {
      val currentRoundMatches =
        when (ts.stage) {
          "QF" -> updated.filter { it.id.startsWith("qf_") }
          "SF" -> updated.filter { it.id.startsWith("sf_") }
          "FINAL" -> updated.filter { it.id == "final" }
          else -> emptyList()
        }
      if (currentRoundMatches.isNotEmpty() && currentRoundMatches.all { it.played }) {
        val winners = currentRoundMatches.mapNotNull { it.winnerTeamId }
        when (ts.stage) {
          "QF" -> {
            nextStage = "SF"
            if (winners.size >= 4) {
              updated.add(TournamentMatch("sf_1", "Semi-Final 1", winners[0], winners[1]))
              updated.add(TournamentMatch("sf_2", "Semi-Final 2", winners[2], winners[3]))
            }
          }
          "SF" -> {
            nextStage = "FINAL"
            if (winners.size >= 2) {
              updated.add(TournamentMatch("final", "Final", winners[0], winners[1]))
            }
          }
          "FINAL" -> {
            nextStage = "COMPLETE"
            champion = winners.firstOrNull()
          }
        }
      }
    }

    val next = ts.copy(stage = nextStage, matches = updated, championTeamId = champion)
    _activeTournament.value = next
    repository.saveTournament(activeTournamentSlotKey, next)
    return if (champion == ts.userTeamId) "${ts.title} Champion" else null
  }

  fun computeTournamentTable(matches: List<TournamentMatch>, teamIds: List<String>): List<CareerStanding> {
    val map = teamIds.associateWith { CareerStanding(it) }.toMutableMap()
    matches.filter { it.played }.forEach { m ->
      val h = map[m.homeTeamId] ?: return@forEach
      val a = map[m.awayTeamId] ?: return@forEach
      map[m.homeTeamId] = h.copy(
        played = h.played + 1,
        won = h.won + if (m.homeScore > m.awayScore) 1 else 0,
        drawn = h.drawn + if (m.homeScore == m.awayScore) 1 else 0,
        lost = h.lost + if (m.homeScore < m.awayScore) 1 else 0,
        gf = h.gf + m.homeScore, ga = h.ga + m.awayScore,
      )
      map[m.awayTeamId] = a.copy(
        played = a.played + 1,
        won = a.won + if (m.awayScore > m.homeScore) 1 else 0,
        drawn = a.drawn + if (m.homeScore == m.awayScore) 1 else 0,
        lost = a.lost + if (m.awayScore < m.homeScore) 1 else 0,
        gf = a.gf + m.awayScore, ga = a.ga + m.homeScore,
      )
    }
    return map.values.sortedWith(compareByDescending<CareerStanding> { it.points }.thenByDescending { it.gd }.thenByDescending { it.gf })
  }

  // =========================================================================
  // SETTINGS & UNLOCKS
  // =========================================================================
  fun updateSettings(transform: (GameSettingsEntity) -> GameSettingsEntity) {
    viewModelScope.launch {
      val updated = transform(settings.value)
      repository.updateSettings(updated)
    }
  }

  fun unlockStadium(stadiumId: String) {
    val stadium = StadiumCatalog.getById(stadiumId)
    viewModelScope.launch {
      val ok = repository.unlockStadium(stadiumId, stadium.unlockCost)
      if (ok) {
        soundEngine.playGoalRoar()
        showToast("Unlocked ${stadium.name}!")
      } else {
        showToast("Need ${stadium.unlockCost} FC Coins to unlock.")
      }
    }
  }

  fun resetAllProgress() {
    viewModelScope.launch {
      repository.resetAllData()
      _careerState.value = null
      _activeTournament.value = null
      showToast("All game data reset.")
    }
  }

  private fun simScore(home: Team, away: Team): Pair<Int, Int> {
    val diff = (home.ovr - away.ovr) * 0.09f
    val hs = (Random.nextInt(0, 4) + if (diff > 0.25f) 1 else 0).coerceIn(0, 6)
    val aScore = (Random.nextInt(0, 4) + if (diff < -0.25f) 1 else 0).coerceIn(0, 5)
    return hs to aScore
  }
}
