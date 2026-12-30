package com.example.game

import com.example.data.catalog.PlayerCatalog
import com.example.data.catalog.TeamCatalog
import com.example.data.model.Difficulty
import com.example.data.model.MatchConfig
import com.example.data.model.MatchFormat
import com.example.data.model.MatchRule
import com.example.data.model.MatchStats
import com.example.data.model.Player
import com.example.data.model.SpecialAbility
import com.example.data.model.Team
import com.example.data.model.TrainingDrill
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** Normalized simulation space (rendered responsively to any landscape/portrait Canvas). */
object PitchWorld {
  const val WIDTH = 1000f
  const val HEIGHT = 560f
  const val GROUND_Y = 472f
  const val LEFT_POST_X = 68f
  const val RIGHT_POST_X = 932f
  const val BASE_GOAL_HEIGHT = 178f
  const val GOAL_DEPTH = 56f
  const val BALL_BASE_RADIUS = 19f
  const val GRAVITY = 1480f
}

enum class MatchPhase {
  INTRO,
  KICKOFF,
  PLAYING,
  GOAL_CELEBRATION,
  HALFTIME,
  FULLTIME,
}

data class ControlInput(
  val left: Boolean = false,
  val right: Boolean = false,
  val jump: Boolean = false,
  val shootHeld: Boolean = false,
  val shootTriggered: Boolean = false,
  val specialTriggered: Boolean = false,
  val switchPlayerTriggered: Boolean = false,
)

class PuppetActor(
  val isHome: Boolean,
  val isKeeper: Boolean,
  var player: Player,
  var x: Float,
  var y: Float = PitchWorld.GROUND_Y,
) {
  var vx: Float = 0f
  var vy: Float = 0f
  var facingRight: Boolean = isHome
  var onGround: Boolean = true
  var kickTimer: Float = 0f
  var kickPower: Float = 0f
  var stridePhase: Float = 0f
  var headTilt: Float = 0f
  var headBob: Float = 0f
  var expression: Int = 0 // 0=neutral, 1=happy, 2=determined, 3=surprised
  var expressionTimer: Float = 0f
  var freezeTimer: Float = 0f
  var wallBoostTimer: Float = 0f
  var dashTimer: Float = 0f
  var aiDecisionTimer: Float = 0f
  var aiTargetX: Float = x
  var coyoteTimer: Float = 0f
  var bodyScale: Float = if (isKeeper) 1.03f else 1.0f

  val headRadius: Float
    get() = 34f * player.appearance.headScale.coerceIn(0.92f, 1.1f) * bodyScale *
      if (wallBoostTimer > 0f) 1.24f else 1.0f

  val headCenterX: Float get() = x + (if (facingRight) 4f else -4f)
  val headCenterY: Float get() = y - 82f * bodyScale + headBob
  val footX: Float get() = x + (if (facingRight) 26f else -26f)
  val footY: Float get() = y - 16f
}

class BallState {
  var x: Float = PitchWorld.WIDTH / 2f
  var y: Float = 240f
  var vx: Float = 0f
  var vy: Float = 0f
  var spin: Float = 0f // Magnus curve effect
  var rotation: Float = 0f
  var radius: Float = PitchWorld.BALL_BASE_RADIUS
  var specialEffect: SpecialAbility? = null
  var specialTimer: Float = 0f
  var lastTouchHome: Boolean? = null
  var lastTouchName: String = ""
  var lastShotWasHeader: Boolean = false
  var lastShotWasSpecial: Boolean = false
  var lastShotSpeedKmh: Int = 0
  val trail: ArrayDeque<Pair<Float, Float>> = ArrayDeque()
}

data class Particle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var life: Float,
  var maxLife: Float,
  var size: Float,
  var colorHex: Long,
  var gravityFactor: Float = 0.5f,
)

data class GoalTarget(
  val id: Int,
  val x: Float,
  val y: Float,
  val radius: Float,
  var alive: Boolean = true,
)

data class MatchHudSnapshot(
  val phase: MatchPhase,
  val homeScore: Int,
  val awayScore: Int,
  val clockSecondsRemaining: Int,
  val matchMinute: Int,
  val isSecondHalf: Boolean,
  val isGoldenGoal: Boolean,
  val homeSpecialCharge: Float,
  val awaySpecialCharge: Float,
  val chargePower: Float,
  val commentary: String,
  val lastScorerName: String,
  val lastScorerIsHome: Boolean,
  val lastGoalPlayerId: String,
  val lastGoalSpeedKmh: Int,
  val lastGoalSpecial: Boolean,
  val activeHomePlayerId: String,
  val activeHomePlayerName: String,
  val activeHomeSpecial: SpecialAbility,
  val stats: MatchStats,
  val trainingScore: Int,
  val trainingCombo: Int,
  val penaltiesTaken: Int,
  val penaltiesScored: Int,
  val isPaused: Boolean,
)

interface MatchEventCallbacks {
  fun onKick(power: Float)
  fun onHeader()
  fun onPost()
  fun onWhistle()
  fun onGoal(isHome: Boolean, scorerName: String, commentary: String)
  fun onSpecial(ability: SpecialAbility)
  fun onCommentary(text: String)
  fun onMatchFinished(stats: MatchStats)
}

class MatchEngine(
  val config: MatchConfig,
  private val callbacks: MatchEventCallbacks,
  randomSeed: Long? = null,
) {
  val homeTeam: Team = TeamCatalog.getById(config.homeTeamId)
  val awayTeam: Team = TeamCatalog.getById(config.awayTeamId)

  val homeStriker: PuppetActor
  val homeKeeper: PuppetActor?
  val awayStriker: PuppetActor
  val awayKeeper: PuppetActor?
  val allActors: List<PuppetActor>

  val ball = BallState()
  val particles = mutableListOf<Particle>()
  val targets = mutableListOf<GoalTarget>()
  val wallDummies = mutableListOf<Float>() // x positions for FREE_KICK drill

  var phase: MatchPhase = MatchPhase.KICKOFF
    private set
  var isPaused: Boolean = false
  var timeElapsed: Float = 0f
  var totalMatchTime: Float = config.durationSec.toFloat()
  var isSecondHalf: Boolean = false
  var isGoldenGoal: Boolean = false
  private var halftoneShown = false

  var phaseTimer: Float = 1.4f
  var hitStopTimer: Float = 0f
  var shakeTimer: Float = 0f
  var shakeMagnitude: Float = 0f
  var worldClock: Float = 0f

  // Dynamic net wave ripple on left & right goal
  var leftNetRipple: Float = 0f
  var rightNetRipple: Float = 0f

  var stats = MatchStats()
    private set

  var homeSpecialCharge: Float = if (config.rule == MatchRule.UNLIMITED_SPECIAL) 1f else 0.45f
  var awaySpecialCharge: Float = 0.25f
  var shootCharge: Float = 0f
  private var wasShootHeld: Boolean = false
  private var controllingKeeper: Boolean = false
  private var controllingAwayKeeper: Boolean = false
  private var awayShootCharge: Float = 0f
  private var awayWasShootHeld: Boolean = false

  var commentary: String = "KICK OFF! Let's play Puppet FC 27!"
    private set
  var lastScorerName: String = ""
  var lastScorerIsHome: Boolean = true
  var lastGoalPlayerId: String = ""
  var lastGoalSpeedKmh: Int = 0
  var lastGoalSpecial: Boolean = false

  // Training state
  var trainingCombo: Int = 0
  private var volleyTimer: Float = 1.2f
  var penaltiesTaken: Int = 0
  var penaltiesScored: Int = 0
  private var penaltyShotActive = false

  val goalHeight: Float
    get() = PitchWorld.BASE_GOAL_HEIGHT * config.goalScale.coerceIn(0.75f, 1.35f)

  val goalTopY: Float
    get() = PitchWorld.GROUND_Y - goalHeight

  private val gravity: Float
    get() = PitchWorld.GRAVITY * if (config.rule == MatchRule.LOW_GRAVITY) 0.56f else 1.0f

  private val speedBoost: Float
    get() = config.speedScale * if (config.rule == MatchRule.SUPER_SPEED) 1.28f else 1.0f

  private val rng = Random(randomSeed ?: System.currentTimeMillis())

  init {
    val hStriker =
      config.careerPlayer ?: PlayerCatalog.getOrNull(config.homeStrikerId) ?: TeamCatalog.defaultStriker(homeTeam)
    val hKeeper =
      PlayerCatalog.getOrNull(config.homeKeeperId) ?: TeamCatalog.defaultKeeper(homeTeam)
    val aStriker =
      PlayerCatalog.getOrNull(config.awayStrikerId) ?: TeamCatalog.defaultStriker(awayTeam)
    val aKeeper =
      PlayerCatalog.getOrNull(config.awayKeeperId) ?: TeamCatalog.defaultKeeper(awayTeam)

    homeStriker = PuppetActor(true, false, hStriker, 315f)
    awayStriker = PuppetActor(false, false, aStriker, 685f)

    val useTwoVTwo = config.format == MatchFormat.TWO_V_TWO && config.trainingDrill == null
    homeKeeper = if (useTwoVTwo) PuppetActor(true, true, hKeeper, 132f) else null
    awayKeeper =
      if (useTwoVTwo || config.trainingDrill == TrainingDrill.FREE_KICK || config.trainingDrill == TrainingDrill.PENALTY_SHOOTOUT || config.trainingDrill == TrainingDrill.FREE_PRACTICE) {
        PuppetActor(false, true, aKeeper, 868f)
      } else {
        null
      }

    allActors = listOfNotNull(homeStriker, homeKeeper, awayStriker, awayKeeper)
    ball.radius =
      PitchWorld.BALL_BASE_RADIUS *
        config.ballScale *
        if (config.rule == MatchRule.BIG_BALL) 1.48f else 1.0f

    setupModePositions()
    callbacks.onWhistle()
  }

  private fun setupModePositions() {
    val drill = config.trainingDrill
    homeStriker.vx = 0f
    homeStriker.vy = 0f
    homeStriker.facingRight = true
    homeStriker.freezeTimer = 0f
    homeStriker.expression = 0

    awayStriker.vx = 0f
    awayStriker.vy = 0f
    awayStriker.facingRight = false
    awayStriker.freezeTimer = 0f
    awayStriker.expression = 0

    homeKeeper?.apply {
      x = 128f
      y = PitchWorld.GROUND_Y
      vx = 0f
      vy = 0f
      facingRight = true
    }
    awayKeeper?.apply {
      x = 872f
      y = PitchWorld.GROUND_Y
      vx = 0f
      vy = 0f
      facingRight = false
    }

    if (drill != null) {
      phase = MatchPhase.PLAYING
      awayStriker.x = -200f // Hide opponent striker in training drills
      when (drill) {
        TrainingDrill.FREE_PRACTICE -> {
          homeStriker.x = 320f
          ball.x = 420f
          ball.y = 320f
          ball.vx = 0f
          ball.vy = 0f
          setCommentary("Free Practice! Try holding SHOOT to curve or hit SPECIAL.")
        }
        TrainingDrill.SHOOTING_TARGETS -> {
          homeStriker.x = 360f
          ball.x = 450f
          ball.y = 360f
          ball.vx = 0f
          ball.vy = 0f
          spawnTargets()
          setCommentary("Hit the glowing targets inside the goal!")
        }
        TrainingDrill.HEADER_VOLLEY -> {
          homeStriker.x = 640f
          volleyTimer = 0.6f
          ball.x = 300f
          ball.y = 140f
          ball.vx = 290f
          ball.vy = -120f
          setCommentary("Jump and HEAD the high cross into the net!")
        }
        TrainingDrill.FREE_KICK -> {
          wallDummies.clear()
          wallDummies.add(640f)
          wallDummies.add(682f)
          homeStriker.x = 370f
          ball.x = 445f
          ball.y = PitchWorld.GROUND_Y - ball.radius
          ball.vx = 0f
          ball.vy = 0f
          setCommentary("Curve the free kick over or around the wall!")
        }
        TrainingDrill.PENALTY_SHOOTOUT -> {
          resetPenaltySpot()
          setCommentary("Penalty Duel! Aim your charge & shoot past the keeper!")
        }
      }
    } else {
      homeStriker.x = 330f
      awayStriker.x = 670f
      ball.x = PitchWorld.WIDTH / 2f
      ball.y = 200f
      ball.vx = 0f
      ball.vy = 0f
      ball.spin = 0f
      ball.specialEffect = null
      ball.specialTimer = 0f
      ball.trail.clear()
    }
  }

  private fun spawnTargets() {
    targets.clear()
    targets.add(GoalTarget(1, 908f, goalTopY + 42f, 26f))
    targets.add(GoalTarget(2, 908f, goalTopY + goalHeight * 0.56f, 28f))
    targets.add(GoalTarget(3, 908f, PitchWorld.GROUND_Y - 38f, 26f))
  }

  private fun resetPenaltySpot() {
    homeStriker.x = 610f
    homeStriker.y = PitchWorld.GROUND_Y
    homeStriker.vx = 0f
    homeStriker.vy = 0f
    ball.x = 675f
    ball.y = PitchWorld.GROUND_Y - ball.radius
    ball.vx = 0f
    ball.vy = 0f
    ball.spin = 0f
    awayKeeper?.x = 898f
    awayKeeper?.y = PitchWorld.GROUND_Y
    penaltyShotActive = false
  }

  fun substituteHomePlayer(newPlayer: Player) {
    homeStriker.player = newPlayer
    setCommentary("SUBSTITUTION! ${newPlayer.shortName} enters the pitch!")
    burstParticles(homeStriker.x, homeStriker.y - 50f, 18, 0xFFB8FF2C)
  }

  fun resumeFromHalftime() {
    if (phase == MatchPhase.HALFTIME) {
      isSecondHalf = true
      setupModePositions()
      phase = MatchPhase.KICKOFF
      phaseTimer = 1.2f
      callbacks.onWhistle()
      setCommentary("SECOND HALF begins! Everything to play for!")
    }
  }

  fun restartMatch() {
    timeElapsed = 0f
    isSecondHalf = false
    isGoldenGoal = false
    halftoneShown = false
    stats = MatchStats()
    trainingCombo = 0
    penaltiesTaken = 0
    penaltiesScored = 0
    homeSpecialCharge = if (config.rule == MatchRule.UNLIMITED_SPECIAL) 1f else 0.45f
    awaySpecialCharge = 0.25f
    particles.clear()
    setupModePositions()
    if (config.trainingDrill == null) {
      phase = MatchPhase.KICKOFF
      phaseTimer = 1.2f
      callbacks.onWhistle()
    }
  }

  fun update(rawDt: Float, input: ControlInput, opponentInput: ControlInput? = null) {
    if (isPaused || phase == MatchPhase.HALFTIME || phase == MatchPhase.FULLTIME) return
    val dt = rawDt.coerceIn(0f, 0.033f)
    worldClock += dt

    if (shakeTimer > 0f) shakeTimer = max(0f, shakeTimer - dt)
    leftNetRipple *= (1f - dt * 4.5f).coerceIn(0f, 1f)
    rightNetRipple *= (1f - dt * 4.5f).coerceIn(0f, 1f)
    updateParticles(dt)

    if (hitStopTimer > 0f) {
      hitStopTimer -= dt
      return
    }

    if (phase == MatchPhase.KICKOFF) {
      phaseTimer -= dt
      if (phaseTimer <= 0f) {
        phase = MatchPhase.PLAYING
        callbacks.onWhistle()
      }
      return
    }

    if (phase == MatchPhase.GOAL_CELEBRATION) {
      phaseTimer -= dt
      // Keep ball softly bouncing in the net & actors celebrating
      updateBallPhysics(dt, allowGoalCheck = false)
      allActors.forEach { a ->
        if (a.isHome == lastScorerIsHome) {
          if (a.onGround && rng.nextFloat() < dt * 3.2f) {
            a.vy = -420f
            a.onGround = false
          }
          a.expression = 1
        } else {
          a.expression = 3
        }
        updateActorVertical(a, dt)
      }
      if (phaseTimer <= 0f) {
        if (isGoldenGoal) {
          finishMatch()
        } else {
          setupModePositions()
          phase = MatchPhase.KICKOFF
          phaseTimer = 1.0f
          callbacks.onWhistle()
        }
      }
      return
    }

    // Active gameplay!
    timeElapsed += dt
    val chargeRate = if (config.rule == MatchRule.UNLIMITED_SPECIAL) 0.42f else 0.095f
    homeSpecialCharge = (homeSpecialCharge + dt * chargeRate).coerceAtMost(1f)
    awaySpecialCharge = (awaySpecialCharge + dt * chargeRate * 0.72f).coerceAtMost(1f)

    // Switch control between striker & keeper for each locally controlled side.
    if (opponentInput?.switchPlayerTriggered == true && awayKeeper != null) {
      controllingAwayKeeper = !controllingAwayKeeper
    }
    if (input.switchPlayerTriggered && homeKeeper != null) {
      controllingKeeper = !controllingKeeper
      setCommentary(
        if (controllingKeeper) "Controlling ${homeKeeper.player.shortName} (GK)"
        else "Controlling ${homeStriker.player.shortName}"
      )
    }

    // Shoot charge handling
    if (input.shootHeld) {
      shootCharge = (shootCharge + dt * 1.45f).coerceAtMost(1f)
    }
    val shootReleased = wasShootHeld && !input.shootHeld
    val shouldKick = input.shootTriggered || shootReleased
    val kickStrength = if (shouldKick) max(shootCharge, if (input.shootTriggered) 0.48f else 0.35f) else 0f
    if (shootReleased || input.shootTriggered) shootCharge = 0f
    wasShootHeld = input.shootHeld

    // Update user-controlled actor
    val userActor = if (controllingKeeper && homeKeeper != null) homeKeeper else homeStriker
    updateUserActor(userActor, dt, input, shouldKick, kickStrength)

    // Update AI actors
    if (controllingKeeper && homeKeeper != null) {
      updateAiActor(homeStriker, dt, isKeeper = false)
    } else {
      homeKeeper?.let { updateAiActor(it, dt, isKeeper = true) }
    }

    if (config.trainingDrill == null) {
      if (opponentInput == null) {
        updateAiActor(awayStriker, dt, isKeeper = false)
        awayKeeper?.let { updateAiActor(it, dt, isKeeper = true) }
      } else {
        if (opponentInput.shootHeld) awayShootCharge = (awayShootCharge + dt * 1.45f).coerceAtMost(1f)
        val awayReleased = awayWasShootHeld && !opponentInput.shootHeld
        val awayKick = opponentInput.shootTriggered || awayReleased
        val awayPower = if (awayKick) max(awayShootCharge, if (opponentInput.shootTriggered) 0.48f else 0.35f) else 0f
        if (awayReleased || opponentInput.shootTriggered) awayShootCharge = 0f
        awayWasShootHeld = opponentInput.shootHeld
        val awayUserActor = if (controllingAwayKeeper && awayKeeper != null) awayKeeper else awayStriker
        updateUserActor(awayUserActor, dt, opponentInput, awayKick, awayPower)
        if (controllingAwayKeeper && awayKeeper != null) updateAiActor(awayStriker, dt, isKeeper = false)
        else awayKeeper?.let { updateAiActor(it, dt, isKeeper = true) }
      }
    } else {
      awayKeeper?.let { updateAiActor(it, dt, isKeeper = true) }
    }

    // Actor-to-actor funny puppet bumps
    if (config.trainingDrill == null) {
      resolveActorCollision(homeStriker, awayStriker)
    }

    // Ball physics & interactions
    updateBallPhysics(dt, allowGoalCheck = config.trainingDrill == null || config.trainingDrill == TrainingDrill.FREE_PRACTICE || config.trainingDrill == TrainingDrill.FREE_KICK || config.trainingDrill == TrainingDrill.HEADER_VOLLEY || config.trainingDrill == TrainingDrill.PENALTY_SHOOTOUT)

    // Check training drill logic
    config.trainingDrill?.let { updateTrainingDrill(it, dt) }

    // Possession stat tracking
    if (ball.x < PitchWorld.WIDTH / 2f) {
      stats = stats.copy(homePossessionTicks = stats.homePossessionTicks + 1)
    } else {
      stats = stats.copy(awayPossessionTicks = stats.awayPossessionTicks + 1)
    }

    // Check halftime & full time
    if (config.trainingDrill == null) {
      if (!halftoneShown && !isSecondHalf && timeElapsed >= totalMatchTime * 0.5f) {
        halftoneShown = true
        phase = MatchPhase.HALFTIME
        callbacks.onWhistle()
        setCommentary("HALF TIME! Check tactics or make a substitution.")
      } else if (!isGoldenGoal && timeElapsed >= totalMatchTime) {
        if (config.rule == MatchRule.GOLDEN_GOAL || config.isKnockout) {
          if (stats.homeScore == stats.awayScore) {
            isGoldenGoal = true
            setCommentary("GOLDEN GOAL! Next goal wins the match!")
            callbacks.onWhistle()
          } else {
            finishMatch()
          }
        } else {
          finishMatch()
        }
      }
    } else if (timeElapsed >= totalMatchTime) {
      finishMatch()
    }
  }

  private fun updateUserActor(
    actor: PuppetActor,
    dt: Float,
    input: ControlInput,
    shouldKick: Boolean,
    kickStrength: Float,
  ) {
    tickActorTimers(actor, dt)
    if (actor.freezeTimer > 0f) {
      updateActorVertical(actor, dt)
      return
    }

    val moveSpeed = (290f + actor.player.speed * 1.45f) * speedBoost *
      if (actor.dashTimer > 0f) 1.55f else 1.0f
    var moveDir = 0f
    if (input.left) moveDir -= 1f
    if (input.right) moveDir += 1f

    if (moveDir != 0f) {
      actor.vx = actor.vx * 0.72f + (moveDir * moveSpeed) * 0.28f
      actor.facingRight = moveDir > 0f
      actor.stridePhase += dt * (abs(actor.vx) * 0.042f)
    } else {
      actor.vx *= if (actor.onGround) 0.76f else 0.94f
    }

    actor.x = (actor.x + actor.vx * dt).coerceIn(PitchWorld.LEFT_POST_X + 24f, PitchWorld.RIGHT_POST_X - 24f)

    if (actor.onGround) actor.coyoteTimer = 0.12f else actor.coyoteTimer = max(0f, actor.coyoteTimer - dt)
    if (input.jump && actor.coyoteTimer > 0f) {
      val jumpVel = (615f + actor.player.physical * 1.35f) * if (config.rule == MatchRule.LOW_GRAVITY) 1.15f else 1.0f
      actor.vy = -jumpVel
      actor.onGround = false
      actor.coyoteTimer = 0f
      burstParticles(actor.x, PitchWorld.GROUND_Y - 4f, 6, 0xFFDCFCE7, gravityFactor = 0.2f)
    }

    updateActorVertical(actor, dt)

    if (shouldKick) {
      actor.kickTimer = 0.22f
      actor.kickPower = kickStrength
      actor.expression = 2
      actor.expressionTimer = 0.35f
      tryKickBall(actor, kickStrength, specialAbility = null)
    }

    val specialCharge = if (actor.isHome) homeSpecialCharge else awaySpecialCharge
    if (input.specialTriggered && specialCharge >= 1f) {
      if (actor.isHome) homeSpecialCharge = 0f else awaySpecialCharge = 0f
      triggerSpecialAbility(actor)
    }
  }

  private fun updateAiActor(actor: PuppetActor, dt: Float, isKeeper: Boolean) {
    tickActorTimers(actor, dt)
    if (actor.freezeTimer > 0f) {
      updateActorVertical(actor, dt)
      return
    }

    val diff = if (actor.isHome) Difficulty.PRO else config.difficulty
    val baseSpeed =
      (255f + actor.player.speed * 1.3f) *
        speedBoost *
        diff.aiSpeedFactor *
        (if (actor.isHome) config.formation.attackBias else 1f) *
        (if (actor.dashTimer > 0f) 1.5f else 1f)

    actor.aiDecisionTimer -= dt
    if (actor.aiDecisionTimer <= 0f) {
      // Small reaction variation prevents robotic, perfectly periodic movement.
      actor.aiDecisionTimer = diff.aiReactionSec * (0.88f + rng.nextFloat() * 0.24f)
      val ballLead = (ball.vx * 0.16f).coerceIn(-72f, 72f)
      val predictedBallX = (ball.x + ballLead).coerceIn(48f, PitchWorld.WIDTH - 48f)
      if (isKeeper) {
        val homeZoneX = if (actor.isHome) 126f else 874f
        val chaseLimit = if (actor.isHome) 255f else 745f
        val ballComing = if (actor.isHome) ball.x < 420f else ball.x > 580f
        // Keepers track the projected ball lane but stay inside a sensible goal zone.
        actor.aiTargetX =
          if (ballComing) {
            if (actor.isHome) predictedBallX.coerceIn(88f, chaseLimit)
            else predictedBallX.coerceIn(chaseLimit, 912f)
          } else {
            homeZoneX + (predictedBallX - homeZoneX).coerceIn(-34f, 34f) * 0.22f
          }
      } else {
        val attackDir = if (actor.isHome) 1f else -1f
        // Approach the projected ball from behind instead of chasing its current position.
        actor.aiTargetX = (predictedBallX - attackDir * 42f).coerceIn(130f, 870f)
        // Defenders recover toward their own goal when play enters the danger area.
        if (!actor.isHome && ball.x > 790f && actor.x < ball.x) {
          actor.aiTargetX = 815f + (predictedBallX - 815f).coerceIn(-28f, 28f) * 0.2f
        }
      }
    }

    val dx = actor.aiTargetX - actor.x
    if (abs(dx) > 10f) {
      val dir = if (dx > 0f) 1f else -1f
      actor.vx = actor.vx * 0.72f + (dir * baseSpeed) * 0.28f
      actor.stridePhase += dt * (abs(actor.vx) * 0.04f)
    } else {
      actor.vx *= 0.78f
    }

    actor.facingRight = if (isKeeper) actor.isHome else (ball.x > actor.x - 16f)
    val minX = if (isKeeper && actor.isHome) 82f else if (isKeeper) 720f else 92f
    val maxX = if (isKeeper && actor.isHome) 280f else if (isKeeper) 918f else 908f
    actor.x = (actor.x + actor.vx * dt).coerceIn(minX, maxX)

    // AI Jumping for headers or keeper diving saves
    val distX = abs(ball.x - actor.x)
    val ballHigh = ball.y < PitchWorld.GROUND_Y - 95f && ball.y > PitchWorld.GROUND_Y - 260f
    if (actor.onGround && ballHigh && distX < (if (isKeeper) 88f else 66f)) {
      if (rng.nextFloat() < diff.aiAccuracy * 0.45f) {
        actor.vy = -605f
        actor.onGround = false
      }
    }

    updateActorVertical(actor, dt)

    // AI Kicking
    val distToBall = hypot(ball.x - actor.x, ball.y - (actor.y - 34f))
    if (distToBall < 74f && actor.kickTimer <= 0f) {
      if (!actor.isHome && !isKeeper && awaySpecialCharge >= 1f && ball.x < 680f && rng.nextFloat() < diff.aiAccuracy * 0.35f) {
        awaySpecialCharge = 0f
        triggerSpecialAbility(actor)
      } else {
        actor.kickTimer = 0.24f
        actor.kickPower = (0.58f + rng.nextFloat() * 0.36f) * diff.aiAccuracy.coerceAtLeast(0.6f)
        actor.expression = 2
        actor.expressionTimer = 0.25f
        tryKickBall(actor, actor.kickPower, specialAbility = null)
      }
    }
  }

  private fun tickActorTimers(actor: PuppetActor, dt: Float) {
    if (actor.kickTimer > 0f) actor.kickTimer = max(0f, actor.kickTimer - dt)
    if (actor.freezeTimer > 0f) actor.freezeTimer = max(0f, actor.freezeTimer - dt)
    if (actor.wallBoostTimer > 0f) actor.wallBoostTimer = max(0f, actor.wallBoostTimer - dt)
    if (actor.dashTimer > 0f) actor.dashTimer = max(0f, actor.dashTimer - dt)
    if (actor.expressionTimer > 0f) {
      actor.expressionTimer -= dt
      if (actor.expressionTimer <= 0f) actor.expression = 0
    }
    actor.headTilt = (actor.vx * 0.032f).coerceIn(-16f, 16f)
    actor.headBob = if (actor.onGround) sin(actor.stridePhase * 2f) * (abs(actor.vx) * 0.012f) else -3f
  }

  private fun updateActorVertical(actor: PuppetActor, dt: Float) {
    if (!actor.onGround || actor.vy < 0f) {
      actor.vy += gravity * dt
      actor.y += actor.vy * dt
      if (actor.y >= PitchWorld.GROUND_Y) {
        actor.y = PitchWorld.GROUND_Y
        actor.vy = 0f
        actor.onGround = true
      }
    }
  }

  private fun triggerSpecialAbility(actor: PuppetActor) {
    val ab = actor.player.specialAbility
    callbacks.onSpecial(ab)
    actor.expression = 2
    actor.expressionTimer = 0.7f
    if (actor.isHome) {
      stats = stats.copy(homeSpecials = stats.homeSpecials + 1)
    } else {
      stats = stats.copy(awaySpecials = stats.awaySpecials + 1)
    }
    setCommentary("${actor.player.shortName} unleashes ${ab.title.uppercase()}!")
    burstParticles(actor.x, actor.y - 60f, 22, ab.colorHex)

    when (ab) {
      SpecialAbility.LIGHTNING_DASH -> {
        actor.dashTimer = 2.6f
        actor.vx = (if (actor.isHome) 1f else -1f) * 650f
        tryKickBall(actor, 0.92f, ab)
      }
      SpecialAbility.IRON_WALL -> {
        actor.wallBoostTimer = 4.0f
        tryKickBall(actor, 0.85f, ab)
      }
      SpecialAbility.SUPER_HEADER -> {
        if (actor.onGround) {
          actor.vy = -680f
          actor.onGround = false
        }
        tryKickBall(actor, 1.0f, ab)
      }
      else -> {
        actor.kickTimer = 0.30f
        tryKickBall(actor, 1.0f, ab, bonusRange = 64f)
      }
    }
  }

  private fun tryKickBall(
    actor: PuppetActor,
    strength: Float,
    specialAbility: SpecialAbility?,
    bonusRange: Float = 0f,
  ) {
    val reach = 74f + bonusRange + if (actor.isKeeper) 16f else 0f
    val dist = hypot(ball.x - actor.footX, ball.y - actor.footY)
    val bodyDist = hypot(ball.x - actor.x, ball.y - (actor.y - 48f))
    if (dist > reach && bodyDist > reach + 12f) return

    val dir = if (actor.isHome) 1f else -1f
    val statFactor = 0.82f + (actor.player.shooting / 100f) * 0.35f
    var speed = (510f + strength * 470f) * statFactor
    var lift = -(175f + strength * 290f)
    var spin = 0f

    when (specialAbility) {
      SpecialAbility.POWER_ROCKET -> {
        speed *= 1.38f
        lift = -110f
        hitStopTimer = 0.045f
        shake(0.22f, 9f)
      }
      SpecialAbility.CURVE_WIZARD -> {
        speed *= 1.18f
        lift = -360f
        spin = dir * 1350f
        shake(0.14f, 5f)
      }
      SpecialAbility.SUPER_HEADER -> {
        speed *= 1.25f
        lift = 140f // blazing downward meteor header!
        shake(0.20f, 8f)
      }
      SpecialAbility.TORNADO_VOLLEY -> {
        speed *= 1.24f
        lift = -440f
        spin = -dir * 1100f
        shake(0.16f, 6f)
      }
      SpecialAbility.ICE_FREEZE -> {
        speed *= 1.16f
        lift = -220f
        val targetKeeper = if (actor.isHome) awayKeeper else homeKeeper
        targetKeeper?.freezeTimer = 1.6f
        val targetStriker = if (actor.isHome) awayStriker else homeStriker
        targetStriker.freezeTimer = 0.8f
        shake(0.15f, 6f)
      }
      SpecialAbility.MAGNET_TRAP -> {
        speed *= 1.04f
        lift = -390f
        spin = dir * 700f
      }
      else -> {
        if (strength > 0.78f) {
          spin = dir * 480f
          shake(0.08f, 3.5f)
        }
      }
    }

    ball.vx = dir * speed
    ball.vy = lift
    ball.spin = spin
    ball.lastTouchHome = actor.isHome
    ball.lastTouchName = actor.player.shortName
    ball.lastShotWasHeader = false
    ball.lastShotWasSpecial = specialAbility != null
    if (specialAbility != null) {
      ball.specialEffect = specialAbility
      ball.specialTimer = 1.4f
    }
    val kmh = (hypot(ball.vx, ball.vy) * 0.135f).toInt().coerceIn(45, 168)
    ball.lastShotSpeedKmh = kmh

    if (config.trainingDrill == TrainingDrill.PENALTY_SHOOTOUT && actor.isHome) {
      penaltyShotActive = true
      penaltiesTaken += 1
    }

    if (actor.isHome) {
      stats =
        stats.copy(
          homeShots = stats.homeShots + 1,
          homeOnTarget = stats.homeOnTarget + if (ball.vx > 380f) 1 else 0,
          fastestShotKmh = max(stats.fastestShotKmh, kmh),
        )
    } else {
      stats =
        stats.copy(
          awayShots = stats.awayShots + 1,
          awayOnTarget = stats.awayOnTarget + if (ball.vx < -380f) 1 else 0,
        )
    }

    burstParticles(ball.x, ball.y, if (specialAbility != null) 20 else 9, specialAbility?.colorHex ?: 0xFFF5F8FC)
    callbacks.onKick(strength)
  }

  private fun resolveActorCollision(a: PuppetActor, b: PuppetActor) {
    val dx = b.x - a.x
    val minDist = 48f
    if (abs(dx) < minDist && abs(a.y - b.y) < 70f) {
      val push = (minDist - abs(dx)) * 0.5f
      val sign = if (dx >= 0f) 1f else -1f
      a.x -= sign * push
      b.x += sign * push
      a.vx *= 0.85f
      b.vx *= 0.85f
    }
  }

  private fun updateBallPhysics(dt: Float, allowGoalCheck: Boolean) {
    // Magnus curve force (stronger when high & moving fast)
    if (abs(ball.spin) > 1f) {
      ball.vy += ball.spin * dt * 0.58f
      ball.spin *= (1f - dt * 1.15f).coerceIn(0f, 1f)
    }

    ball.vy += gravity * dt
    ball.vx *= (1f - dt * 0.14f).coerceIn(0f, 1f)

    ball.x += ball.vx * dt
    ball.y += ball.vy * dt
    ball.rotation += (ball.vx * 0.015f + ball.spin * 0.008f) * dt

    if (ball.specialTimer > 0f) {
      ball.specialTimer -= dt
      if (ball.specialTimer <= 0f) ball.specialEffect = null
    }

    // Trail history
    ball.trail.addLast(ball.x to ball.y)
    if (ball.trail.size > 14) ball.trail.removeFirst()

    // Grass ground bounce
    if (ball.y + ball.radius > PitchWorld.GROUND_Y) {
      ball.y = PitchWorld.GROUND_Y - ball.radius
      if (abs(ball.vy) > 90f) {
        ball.vy = -ball.vy * 0.71f
        ball.vx *= 0.90f
        if (abs(ball.vy) > 220f) {
          burstParticles(ball.x, PitchWorld.GROUND_Y - 2f, 5, 0xFF4ADE80, gravityFactor = 0.2f)
        }
      } else {
        ball.vy = 0f
        ball.vx *= 0.96f
      }
    }

    // Stadium ceiling bounce
    if (ball.y - ball.radius < 22f) {
      ball.y = 22f + ball.radius
      ball.vy = abs(ball.vy) * 0.65f
    }

    // Free kick dummy wall collisions
    for (wx in wallDummies) {
      if (ball.y > PitchWorld.GROUND_Y - 96f && abs(ball.x - wx) < ball.radius + 17f) {
        ball.vx = -ball.vx * 0.65f
        ball.vy = -abs(ball.vy) * 0.45f - 120f
        callbacks.onHeader()
        burstParticles(wx, ball.y, 10, 0xFFFFB800)
      }
    }

    // Collisions with cartoon big heads and bodies
    for (actor in allActors) {
      if (actor.x < -50f) continue
      // Big head collision
      val hdx = ball.x - actor.headCenterX
      val hdy = ball.y - actor.headCenterY
      val hDist = hypot(hdx, hdy)
      val minHeadDist = ball.radius + actor.headRadius
      if (hDist < minHeadDist && hDist > 0.001f) {
        val nx = hdx / hDist
        val ny = hdy / hDist
        ball.x = actor.headCenterX + nx * minHeadDist
        ball.y = actor.headCenterY + ny * minHeadDist
        val relSpeed = max(hypot(ball.vx, ball.vy), 360f)
        val dirBoost = if (!actor.onGround) 1.24f else 0.96f
        val targetNx = if (!actor.onGround) (if (actor.isHome) max(nx, 0.52f) else min(nx, -0.52f)) else nx
        val len = hypot(targetNx, ny).coerceAtLeast(0.01f)
        ball.vx = (targetNx / len) * relSpeed * dirBoost + actor.vx * 0.45f
        ball.vy = (ny / len) * relSpeed * dirBoost - (if (!actor.onGround) 80f else 180f)
        ball.lastTouchHome = actor.isHome
        ball.lastTouchName = actor.player.shortName
        ball.lastShotWasHeader = !actor.onGround
        ball.lastShotSpeedKmh = (hypot(ball.vx, ball.vy) * 0.135f).toInt().coerceIn(40, 155)
        actor.expression = 2
        actor.expressionTimer = 0.25f

        if (actor.isKeeper && abs(ball.vx) > 200f) {
          if (actor.isHome) stats = stats.copy(homeSaves = stats.homeSaves + 1)
          else stats = stats.copy(awaySaves = stats.awaySaves + 1)
          setCommentary("What a SAVE by ${actor.player.shortName}!")
        }
        callbacks.onHeader()
        burstParticles(ball.x, ball.y, 7, 0xFFFFFFFF)
        continue
      }

      // Torso/feet dribble bounce
      val bdx = ball.x - actor.x
      val bdy = ball.y - (actor.y - 30f)
      if (abs(bdx) < ball.radius + 22f && abs(bdy) < ball.radius + 30f) {
        val pushSign = if (bdx >= 0f) 1f else -1f
        ball.x = actor.x + pushSign * (ball.radius + 23f)
        ball.vx = actor.vx * 1.18f + pushSign * (110f + if (actor.isKeeper) 240f else 0f)
        if (ball.vy > -60f) ball.vy = -125f
        ball.lastTouchHome = actor.isHome
        ball.lastTouchName = actor.player.shortName
        if (actor.isKeeper) {
          if (actor.isHome) stats = stats.copy(homeSaves = stats.homeSaves + 1)
          else stats = stats.copy(awaySaves = stats.awaySaves + 1)
        }
      }
    }

    // Crossbars & posts
    val leftTopDist = hypot(ball.x - PitchWorld.LEFT_POST_X, ball.y - goalTopY)
    val rightTopDist = hypot(ball.x - PitchWorld.RIGHT_POST_X, ball.y - goalTopY)
    if (leftTopDist < ball.radius + 7f) {
      ball.vx = abs(ball.vx) * 0.85f + 160f
      ball.vy = -abs(ball.vy) * 0.72f - 80f
      callbacks.onPost()
      shake(0.14f, 6f)
      setCommentary("OFF THE CROSSBAR! So close!")
    } else if (rightTopDist < ball.radius + 7f) {
      ball.vx = -abs(ball.vx) * 0.85f - 160f
      ball.vy = -abs(ball.vy) * 0.72f - 80f
      callbacks.onPost()
      shake(0.14f, 6f)
      setCommentary("CLANG! Off the woodwork!")
    }

    // Side boundaries above crossbar
    if (ball.y < goalTopY) {
      if (ball.x - ball.radius < PitchWorld.LEFT_POST_X - 18f) {
        ball.x = PitchWorld.LEFT_POST_X - 18f + ball.radius
        ball.vx = abs(ball.vx) * 0.72f
      } else if (ball.x + ball.radius > PitchWorld.RIGHT_POST_X + 18f) {
        ball.x = PitchWorld.RIGHT_POST_X + 18f - ball.radius
        ball.vx = -abs(ball.vx) * 0.72f
      }
    } else {
      // Back of net bounce
      if (ball.x - ball.radius < PitchWorld.LEFT_POST_X - PitchWorld.GOAL_DEPTH) {
        ball.x = PitchWorld.LEFT_POST_X - PitchWorld.GOAL_DEPTH + ball.radius
        ball.vx = abs(ball.vx) * 0.35f
        leftNetRipple = 1f
      }
      if (ball.x + ball.radius > PitchWorld.RIGHT_POST_X + PitchWorld.GOAL_DEPTH) {
        ball.x = PitchWorld.RIGHT_POST_X + PitchWorld.GOAL_DEPTH - ball.radius
        ball.vx = -abs(ball.vx) * 0.35f
        rightNetRipple = 1f
      }
      // Roof of net
      if (ball.x < PitchWorld.LEFT_POST_X && ball.y - ball.radius < goalTopY) {
        ball.y = goalTopY + ball.radius
        ball.vy = abs(ball.vy) * 0.45f
      }
      if (ball.x > PitchWorld.RIGHT_POST_X && ball.y - ball.radius < goalTopY) {
        ball.y = goalTopY + ball.radius
        ball.vy = abs(ball.vy) * 0.45f
      }
    }

    // Goal detection!
    if (allowGoalCheck && ball.y > goalTopY + 8f) {
      if (ball.x > PitchWorld.RIGHT_POST_X + 14f) {
        rightNetRipple = 1f
        handleGoalScored(homeScored = true)
      } else if (ball.x < PitchWorld.LEFT_POST_X - 14f) {
        leftNetRipple = 1f
        handleGoalScored(homeScored = false)
      }
    }
  }

  private fun updateTrainingDrill(drill: TrainingDrill, dt: Float) {
    when (drill) {
      TrainingDrill.SHOOTING_TARGETS -> {
        for (t in targets) {
          if (t.alive && hypot(ball.x - t.x, ball.y - t.y) < t.radius + ball.radius + 8f) {
            t.alive = false
            trainingCombo += 1
            val pts = 100 * trainingCombo
            stats = stats.copy(trainingScore = stats.trainingScore + pts, trainingHits = stats.trainingHits + 1)
            burstParticles(t.x, t.y, 26, 0xFFB8FF2C)
            callbacks.onGoal(true, homeStriker.player.shortName, "BULLSEYE! +$pts pts (x$trainingCombo)")
            setCommentary("BULLSEYE! +$pts pts!")
          }
        }
        if (targets.none { it.alive }) {
          spawnTargets()
          setCommentary("Targets cleared! Next wave incoming!")
        }
        if (ball.x > 940f || (abs(ball.vx) < 25f && ball.x > 700f)) {
          ball.x = 430f
          ball.y = 320f
          ball.vx = 0f
          ball.vy = 0f
        }
      }
      TrainingDrill.HEADER_VOLLEY -> {
        volleyTimer -= dt
        if (volleyTimer <= 0f) {
          volleyTimer = 2.9f
          ball.x = 240f
          ball.y = 140f
          ball.vx = 360f + rng.nextFloat() * 140f
          ball.vy = -120f - rng.nextFloat() * 140f
          ball.spin = 0f
          setCommentary("High cross incoming! Jump & head it!")
        }
      }
      TrainingDrill.PENALTY_SHOOTOUT -> {
        if (penaltyShotActive && (abs(ball.vx) < 40f && ball.x > 720f || ball.x < 500f)) {
          if (penaltiesTaken >= 5) {
            finishMatch()
          } else {
            resetPenaltySpot()
            setCommentary("Shot ${penaltiesTaken + 1} of 5 — pick your spot!")
          }
        }
      }
      else -> Unit
    }
  }

  private fun handleGoalScored(homeScored: Boolean) {
    val drill = config.trainingDrill
    if (drill != null) {
      if (homeScored) {
        trainingCombo += 1
        val pts = (if (ball.lastShotWasHeader) 180 else 120) + if (ball.lastShotWasSpecial) 80 else 0
        stats = stats.copy(trainingScore = stats.trainingScore + pts, trainingHits = stats.trainingHits + 1)
        if (drill == TrainingDrill.PENALTY_SHOOTOUT) penaltiesScored += 1
        burstParticles(PitchWorld.RIGHT_POST_X, goalTopY + 60f, 34, 0xFFFFB800)
        callbacks.onGoal(true, homeStriker.player.shortName, "GREAT FINISH! +$pts pts!")
        setCommentary("WHAT A HIT! +$pts pts!")
      }
      if (drill == TrainingDrill.PENALTY_SHOOTOUT && penaltiesTaken >= 5) {
        finishMatch()
      } else if (drill == TrainingDrill.PENALTY_SHOOTOUT) {
        resetPenaltySpot()
      } else if (drill == TrainingDrill.FREE_KICK) {
        setupModePositions()
      } else {
        ball.x = 420f
        ball.y = 260f
        ball.vx = 0f
        ball.vy = 0f
      }
      return
    }

    val scorer =
      if (homeScored) {
        if (ball.lastTouchHome == true && ball.lastTouchName.isNotEmpty()) ball.lastTouchName
        else homeStriker.player.shortName
      } else {
        if (ball.lastTouchHome == false && ball.lastTouchName.isNotEmpty()) ball.lastTouchName
        else awayStriker.player.shortName
      }

    val scorerId = if (homeScored) homeStriker.player.id else awayStriker.player.id
    val minute = currentMatchMinute()

    stats =
      if (homeScored) {
        stats.copy(
          homeScore = stats.homeScore + 1,
          homeScorers = stats.homeScorers + "$scorer $minute'",
          homeHeaderGoals = stats.homeHeaderGoals + if (ball.lastShotWasHeader) 1 else 0,
          homeSpecialGoals = stats.homeSpecialGoals + if (ball.lastShotWasSpecial) 1 else 0,
        )
      } else {
        stats.copy(
          awayScore = stats.awayScore + 1,
          awayScorers = stats.awayScorers + "$scorer $minute'",
        )
      }

    lastScorerName = scorer
    lastScorerIsHome = homeScored
    lastGoalPlayerId = scorerId
    lastGoalSpeedKmh = ball.lastShotSpeedKmh.coerceAtLeast(78)
    lastGoalSpecial = ball.lastShotWasSpecial

    val goalLine =
      when {
        ball.lastShotWasSpecial -> "UNSTOPPABLE! $scorer rockets a special stunner!"
        ball.lastShotWasHeader -> "BOOM! Towering header from $scorer!"
        lastGoalSpeedKmh > 125 -> "THUNDERBOLT! $scorer smashes it at $lastGoalSpeedKmh km/h!"
        else -> "GOOOAL! $scorer finds the back of the net!"
      }

    setCommentary(goalLine)
    phase = MatchPhase.GOAL_CELEBRATION
    phaseTimer = 2.0f
    hitStopTimer = 0.08f
    shake(0.35f, 12f)
    burstParticles(
      if (homeScored) PitchWorld.RIGHT_POST_X else PitchWorld.LEFT_POST_X,
      goalTopY + goalHeight * 0.45f,
      46,
      if (homeScored) 0xFFB8FF2C else 0xFFFF3358,
      gravityFactor = 0.35f,
    )
    burstParticles(
      if (homeScored) PitchWorld.RIGHT_POST_X - 20f else PitchWorld.LEFT_POST_X + 20f,
      goalTopY + goalHeight * 0.35f,
      28,
      0xFFFFB800,
      gravityFactor = 0.25f,
    )
    callbacks.onGoal(homeScored, scorer, goalLine)
  }

  private fun finishMatch() {
    phase = MatchPhase.FULLTIME
    callbacks.onWhistle()
    val summary =
      if (config.trainingDrill != null) "Session complete! Score: ${stats.trainingScore}"
      else if (stats.homeScore > stats.awayScore) "FULL TIME! Brilliant victory for ${homeTeam.shortCode}!"
      else if (stats.homeScore < stats.awayScore) "FULL TIME! ${awayTeam.shortCode} take the win."
      else "FULL TIME! A thrilling draw!"
    setCommentary(summary)
    callbacks.onMatchFinished(stats)
  }

  private fun setCommentary(text: String) {
    commentary = text
    callbacks.onCommentary(text)
  }

  private fun shake(duration: Float, magnitude: Float) {
    shakeTimer = max(shakeTimer, duration)
    shakeMagnitude = max(shakeMagnitude, magnitude)
  }

  private fun burstParticles(
    x: Float,
    y: Float,
    count: Int,
    colorHex: Long,
    gravityFactor: Float = 0.45f,
  ) {
    repeat(count) {
      val angle = rng.nextFloat() * 2f * PI.toFloat()
      val spd = 80f + rng.nextFloat() * 340f
      particles.add(
        Particle(
          x = x,
          y = y,
          vx = cos(angle) * spd,
          vy = sin(angle) * spd - 90f,
          life = 0.45f + rng.nextFloat() * 0.65f,
          maxLife = 1.1f,
          size = 4f + rng.nextFloat() * 7f,
          colorHex = colorHex,
          gravityFactor = gravityFactor,
        )
      )
    }
    if (particles.size > 160) {
      repeat(particles.size - 160) { particles.removeAt(0) }
    }
  }

  private fun updateParticles(dt: Float) {
    val iter = particles.iterator()
    while (iter.hasNext()) {
      val p = iter.next()
      p.life -= dt
      if (p.life <= 0f) {
        iter.remove()
      } else {
        p.vy += PitchWorld.GRAVITY * p.gravityFactor * dt
        p.x += p.vx * dt
        p.y += p.vy * dt
      }
    }
  }

  fun currentMatchMinute(): Int {
    if (config.trainingDrill != null) return 0
    return ((timeElapsed / totalMatchTime.coerceAtLeast(1f)) * 90f).toInt().coerceIn(0, 90)
  }

  fun hudSnapshot(): MatchHudSnapshot {
    val active = if (controllingKeeper && homeKeeper != null) homeKeeper else homeStriker
    return MatchHudSnapshot(
      phase = phase,
      homeScore = stats.homeScore,
      awayScore = stats.awayScore,
      clockSecondsRemaining = (totalMatchTime - timeElapsed).toInt().coerceAtLeast(0),
      matchMinute = currentMatchMinute(),
      isSecondHalf = isSecondHalf,
      isGoldenGoal = isGoldenGoal,
      homeSpecialCharge = homeSpecialCharge,
      awaySpecialCharge = awaySpecialCharge,
      chargePower = shootCharge,
      commentary = commentary,
      lastScorerName = lastScorerName,
      lastScorerIsHome = lastScorerIsHome,
      lastGoalPlayerId = lastGoalPlayerId,
      lastGoalSpeedKmh = lastGoalSpeedKmh,
      lastGoalSpecial = lastGoalSpecial,
      activeHomePlayerId = active.player.id,
      activeHomePlayerName = active.player.shortName,
      activeHomeSpecial = active.player.specialAbility,
      stats = stats,
      trainingScore = stats.trainingScore,
      trainingCombo = trainingCombo,
      penaltiesTaken = penaltiesTaken,
      penaltiesScored = penaltiesScored,
      isPaused = isPaused,
    )
  }
}
