package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class Position(val label: String) {
  GK("GK"),
  DEF("DEF"),
  MID("MID"),
  FWD("FWD"),
}

enum class HairStyle {
  SHORT,
  FADE,
  CURLY,
  MESSY,
  SPIKY,
  BRAIDS,
  AFRO,
  BUZZ,
  BALD,
  PONYTAIL,
  SLICK,
  HEADBAND,
  BLONDE_LONG,
}

enum class FacialHair {
  NONE,
  STUBBLE,
  BEARD,
  MUSTACHE,
  GOATEE,
}

enum class SpecialAbility(
  val title: String,
  val shortName: String,
  val description: String,
  val colorHex: Long,
) {
  POWER_ROCKET(
    "Power Rocket",
    "ROCKET",
    "Blazing straight-line cannon shot at extreme velocity",
    0xFFFF4D2E,
  ),
  CURVE_WIZARD(
    "Curve Wizard",
    "CURVE",
    "Extreme Magnus spin bends shots around keepers",
    0xFF00E5FF,
  ),
  LIGHTNING_DASH(
    "Lightning Dash",
    "DASH",
    "Instant burst sprint with glowing speed trail",
    0xFFB8FF2C,
  ),
  SUPER_HEADER(
    "Super Header",
    "METEOR",
    "Rocket jump with booming downward meteor header",
    0xFFFFB800,
  ),
  ICE_FREEZE(
    "Frost Strike",
    "FROST",
    "Chills the opposing keeper briefly on impact",
    0xFF66E0FF,
  ),
  TORNADO_VOLLEY(
    "Tornado Volley",
    "TORNADO",
    "Whips the ball into a swirling rising volley",
    0xFFD966FF,
  ),
  IRON_WALL(
    "Iron Wall",
    "WALL",
    "Boosts size & block power for unbeatable defense",
    0xFF90A4AE,
  ),
  MAGNET_TRAP(
    "Velvet Control",
    "MAGNET",
    "Deadens the ball and snaps a precision chip shot",
    0xFF4DFF88,
  ),
}

data class PlayerAppearance(
  val skinToneHex: Long,
  val hairStyle: HairStyle,
  val hairColorHex: Long,
  val facialHair: FacialHair = FacialHair.NONE,
  val bootColorHex: Long = 0xFFB8FF2C,
  val eyebrowThick: Boolean = false,
  val headScale: Float = 1.0f,
)

data class Player(
  val id: String,
  val name: String,
  val shortName: String,
  val nationality: String,
  val flag: String,
  val position: Position,
  val number: Int,
  val ovr: Int,
  val speed: Int,
  val shooting: Int,
  val passing: Int,
  val dribbling: Int,
  val defense: Int,
  val physical: Int,
  val valueM: Int,
  val wageK: Int,
  val contractYears: Int = 3,
  val clubId: String,
  val nationalTeamId: String = "",
  val specialAbility: SpecialAbility,
  val appearance: PlayerAppearance,
)

enum class KitPattern {
  SOLID,
  STRIPES,
  HOOPS,
  SASH,
  HALF_SPLIT,
  CHEVRON,
}

data class Kit(
  val name: String,
  val primaryHex: Long,
  val secondaryHex: Long,
  val accentHex: Long,
  val shortsHex: Long,
  val socksHex: Long,
  val pattern: KitPattern = KitPattern.SOLID,
) {
  val primaryColor: Color get() = Color(primaryHex)
  val secondaryColor: Color get() = Color(secondaryHex)
  val accentColor: Color get() = Color(accentHex)
  val shortsColor: Color get() = Color(shortsHex)
  val socksColor: Color get() = Color(socksHex)
}

enum class KitType(val label: String) {
  HOME("Home"),
  AWAY("Away"),
  THIRD("Third"),
}

enum class CrestShape {
  SHIELD,
  CIRCLE,
  DIAMOND,
  HEX,
  BANNER,
}

data class Team(
  val id: String,
  val name: String,
  val shortCode: String,
  val country: String,
  val isNational: Boolean,
  val league: String,
  val attack: Int,
  val midfield: Int,
  val defense: Int,
  val ovr: Int,
  val budgetM: Int,
  val crestShape: CrestShape,
  val crestPrimaryHex: Long,
  val crestSecondaryHex: Long,
  val crestAccentHex: Long,
  val homeKit: Kit,
  val awayKit: Kit,
  val thirdKit: Kit,
  val defaultStadiumId: String,
  val rosterIds: List<String>,
  val stars: Int = 0,
) {
  fun kitFor(type: KitType): Kit =
    when (type) {
      KitType.HOME -> homeKit
      KitType.AWAY -> awayKit
      KitType.THIRD -> thirdKit
    }
}

data class Stadium(
  val id: String,
  val name: String,
  val city: String,
  val capacity: String,
  val skyTopHex: Long,
  val skyBottomHex: Long,
  val grassLightHex: Long,
  val grassDarkHex: Long,
  val crowdPrimaryHex: Long,
  val crowdSecondaryHex: Long,
  val boardHex: Long,
  val accentHex: Long,
  val unlockCost: Int = 0,
  val bannerText: String = "PUPPET FC 27",
  val useSunsetArt: Boolean = false,
)

enum class Difficulty(
  val label: String,
  val aiSpeedFactor: Float,
  val aiReactionSec: Float,
  val aiAccuracy: Float,
  val xpMultiplier: Float,
) {
  ROOKIE("Rookie", 0.72f, 0.34f, 0.55f, 0.8f),
  PRO("Pro", 0.90f, 0.20f, 0.74f, 1.0f),
  WORLD_CLASS("World Class", 1.03f, 0.11f, 0.87f, 1.35f),
  LEGEND("Legend", 1.14f, 0.05f, 0.96f, 1.75f),
}

enum class Weather(val label: String) {
  NIGHT("Night"),
  CLEAR("Clear"),
  SUNSET("Sunset"),
  RAIN("Rain"),
  SNOW("Snow"),
}

enum class MatchRule(val label: String, val desc: String) {
  STANDARD("Standard", "Balanced physics & special meter"),
  GOLDEN_GOAL("Golden Goal", "Next goal wins after full time"),
  UNLIMITED_SPECIAL("Power Fever", "Super-fast special ability charge"),
  LOW_GRAVITY("Moon Pitch", "Floaty air duels & massive jumps"),
  BIG_BALL("Mega Ball", "Oversized chaotic cartoon football"),
  SUPER_SPEED("Turbo Mode", "Hyper-fast frantic arcade action"),
}

enum class Formation(val label: String, val attackBias: Float, val defenseBias: Float) {
  BALANCED("1-1 Balanced", 1.0f, 1.0f),
  ATTACKING("2-0 Blitz", 1.12f, 0.88f),
  DEFENSIVE("0-2 Fortress", 0.90f, 1.14f),
  HIGH_PRESS("1-1 Press", 1.08f, 0.95f),
}

enum class MatchFormat(val label: String) {
  ONE_V_ONE("1v1 Classic"),
  TWO_V_TWO("2v2 Striker+GK"),
}

enum class TrainingDrill(val title: String, val subtitle: String, val durationSec: Int) {
  FREE_PRACTICE("Free Practice", "Dribble, juggle, test curved & special shots", 90),
  SHOOTING_TARGETS("Target Sniper", "Hit glowing corner targets for combo points", 60),
  HEADER_VOLLEY("Header Volley", "Time jumps to bury incoming high crosses", 60),
  FREE_KICK("Curve Master", "Bend shots around cartoon wall dummies", 60),
  PENALTY_SHOOTOUT("Penalty Duel", "Best of 5 penalties vs diving keeper", 60),
}

enum class CompetitionType(
  val id: String,
  val title: String,
  val shortTitle: String,
  val subtitle: String,
  val accentHex: Long,
  val usesNationalTeams: Boolean,
  val teamCount: Int,
  val isLeagueOnly: Boolean = false,
) {
  CHAMPIONS_LEAGUE(
    "ucl",
    "Champions Cup",
    "UCL",
    "Europe's elite clubs • Group & Knockout",
    0xFF00D2FF,
    false,
    8,
  ),
  EUROPA_LEAGUE(
    "uel",
    "Europa Cup",
    "UEL",
    "European challengers • Knockout Glory",
    0xFFFF7A00,
    false,
    8,
  ),
  CONFERENCE_LEAGUE(
    "uecl",
    "Conference Cup",
    "UECL",
    "Rising stars • Fast-paced bracket",
    0xFF00E676,
    false,
    8,
  ),
  WORLD_CUP(
    "wc",
    "World Cup",
    "WC",
    "International nations • Groups & Final",
    0xFFFFB800,
    true,
    8,
  ),
  EURO_CHAMPIONSHIP(
    "euro",
    "Euro Championship",
    "EURO",
    "Top European nations clash",
    0xFF3D7CFF,
    true,
    8,
  ),
  COPA_AMERICA(
    "copa",
    "Copa Championship",
    "COPA",
    "Americas & invited legends",
    0xFFFFD54F,
    true,
    4,
  ),
  NATIONAL_LEAGUE(
    "league",
    "National League",
    "LEAGUE",
    "Full round-robin points table",
    0xFFB8FF2C,
    false,
    8,
    isLeagueOnly = true,
  ),
  CUSTOM_TOURNAMENT(
    "custom",
    "Custom Cup",
    "CUSTOM",
    "Pick your format, size & teams",
    0xFFD966FF,
    false,
    4,
  ),
}

enum class MatchModeContext {
  KICK_OFF,
  CAREER,
  TOURNAMENT,
  CHAMPIONS_LEAGUE,
  LEAGUE,
  WORLD_CUP,
  CUSTOM,
  TRAINING,
  PLAYER_CAREER,
}

data class MatchConfig(
  val mode: MatchModeContext = MatchModeContext.KICK_OFF,
  val modeTitle: String = "KICK OFF",
  val homeTeamId: String = "real_madrid",
  val awayTeamId: String = "barcelona",
  val homeKitType: KitType = KitType.HOME,
  val awayKitType: KitType = KitType.AWAY,
  val homeStrikerId: String? = null,
  val homeKeeperId: String? = null,
  val homeSubId: String? = null,
  val awayStrikerId: String? = null,
  val awayKeeperId: String? = null,
  val stadiumId: String = "bernabeu",
  val durationSec: Int = 90,
  val difficulty: Difficulty = Difficulty.PRO,
  val weather: Weather = Weather.NIGHT,
  val rule: MatchRule = MatchRule.STANDARD,
  val format: MatchFormat = MatchFormat.TWO_V_TWO,
  val formation: Formation = Formation.BALANCED,
  val trainingDrill: TrainingDrill? = null,
  val ballScale: Float = 1.0f,
  val goalScale: Float = 1.0f,
  val speedScale: Float = 1.0f,
  val trophyRewardName: String? = null,
  val competitionId: String? = null,
  val matchRefId: String? = null,
  val isKnockout: Boolean = false,
  val careerPlayer: Player? = null,
)

data class MatchStats(
  val homeScore: Int = 0,
  val awayScore: Int = 0,
  val homeShots: Int = 0,
  val awayShots: Int = 0,
  val homeOnTarget: Int = 0,
  val awayOnTarget: Int = 0,
  val homeSaves: Int = 0,
  val awaySaves: Int = 0,
  val homePossessionTicks: Int = 1,
  val awayPossessionTicks: Int = 1,
  val homeSpecials: Int = 0,
  val awaySpecials: Int = 0,
  val homeHeaderGoals: Int = 0,
  val homeSpecialGoals: Int = 0,
  val fastestShotKmh: Int = 0,
  val homeScorers: List<String> = emptyList(),
  val awayScorers: List<String> = emptyList(),
  val trainingScore: Int = 0,
  val trainingHits: Int = 0,
) {
  val homePossessionPct: Int
    get() {
      val total = (homePossessionTicks + awayPossessionTicks).coerceAtLeast(1)
      return ((homePossessionTicks * 100f) / total).toInt().coerceIn(10, 90)
    }
}

data class Achievement(
  val id: String,
  val title: String,
  val desc: String,
  val rewardCoins: Int,
  val iconKey: String,
)

data class TrophyRecord(
  val id: String,
  val title: String,
  val teamName: String,
  val seasonOrDate: String,
  val accentHex: Long,
)

// Career Mode Models (serializable via Moshi)
data class CareerStanding(
  val teamId: String,
  val played: Int = 0,
  val won: Int = 0,
  val drawn: Int = 0,
  val lost: Int = 0,
  val gf: Int = 0,
  val ga: Int = 0,
) {
  val gd: Int get() = gf - ga
  val points: Int get() = won * 3 + drawn
}

data class CareerFixture(
  val id: String,
  val week: Int,
  val homeTeamId: String,
  val awayTeamId: String,
  val played: Boolean = false,
  val homeScore: Int = 0,
  val awayScore: Int = 0,
)

data class CareerTransferRecord(
  val id: String,
  val playerName: String,
  val type: String, // "BOUGHT" or "SOLD"
  val amountM: Int,
  val otherClubName: String,
  val week: Int,
)

data class CareerState(
  val managerName: String,
  val managerNation: String,
  val managerAvatarHex: Long,
  val clubId: String,
  val season: Int = 1,
  val week: Int = 1,
  val budgetM: Int,
  val squadIds: List<String>,
  val startingStrikerId: String,
  val startingKeeperId: String,
  val subId: String,
  val formation: String = Formation.BALANCED.name,
  val playerBoosts: Map<String, Int> = emptyMap(), // playerId -> +OVR bonus
  val playerContracts: Map<String, Int> = emptyMap(), // playerId -> years left
  val standings: List<CareerStanding> = emptyList(),
  val fixtures: List<CareerFixture> = emptyList(),
  val transfers: List<CareerTransferRecord> = emptyList(),
  val trophiesWon: Int = 0,
  val objectivePoints: Int = 18,
  val trainingSessionsLeft: Int = 3,
  val morale: Int = 82,
  val seasonComplete: Boolean = false,
)

// Tournament Mode Models
data class TournamentMatch(
  val id: String,
  val roundName: String, // "Group A", "QF", "SF", "Final", "Matchday 1"
  val homeTeamId: String,
  val awayTeamId: String,
  val played: Boolean = false,
  val homeScore: Int = 0,
  val awayScore: Int = 0,
  val groupIndex: Int = -1,
  val winnerTeamId: String? = null,
)

data class TournamentState(
  val competitionType: String,
  val title: String,
  val userTeamId: String,
  val teamIds: List<String>,
  val stage: String, // "GROUP", "QF", "SF", "FINAL", "LEAGUE", "COMPLETE"
  val matches: List<TournamentMatch>,
  val championTeamId: String? = null,
  val accentHex: Long = 0xFF00D2FF,
  val isLeagueOnly: Boolean = false,
)
