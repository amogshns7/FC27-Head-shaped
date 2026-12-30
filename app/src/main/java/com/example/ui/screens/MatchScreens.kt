package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.SoundEngine
import com.example.multiplayer.OnlineMatchService
import com.example.multiplayer.OnlineRoom
import com.example.multiplayer.RemoteControlBuffer
import org.json.JSONObject
import com.example.data.catalog.PlayerCatalog
import com.example.data.catalog.StadiumCatalog
import com.example.data.catalog.TeamCatalog
import com.example.data.model.MatchConfig
import com.example.data.model.MatchFormat
import com.example.data.model.MatchStats
import com.example.data.model.SpecialAbility
import com.example.game.ControlInput
import com.example.game.MatchCanvas
import com.example.game.MatchEngine
import com.example.game.MatchEventCallbacks
import com.example.game.MatchPhase
import com.example.ui.components.BroadcastTopBar
import com.example.ui.components.FcPrimaryButton
import com.example.ui.components.PuppetPortrait
import com.example.ui.components.RatingPill
import com.example.ui.components.TeamCrest
import com.example.ui.theme.BroadcastMuted
import com.example.ui.theme.BroadcastSilver
import com.example.ui.theme.BroadcastWhite
import com.example.ui.theme.ChampionsCyan
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GoalCrimson
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PitchVoid
import com.example.ui.theme.PitchVolt
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardHigh
import com.example.ui.theme.TrophyGold
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

@Composable
fun PreMatchScreen(
  config: MatchConfig,
  onBack: () -> Unit,
  onKickOff: () -> Unit,
) {
  val home = TeamCatalog.getById(config.homeTeamId)
  val away = TeamCatalog.getById(config.awayTeamId)
  val stadium = StadiumCatalog.getById(config.stadiumId)
  val hStriker = PlayerCatalog.getOrNull(config.homeStrikerId) ?: TeamCatalog.defaultStriker(home)
  val aStriker = PlayerCatalog.getOrNull(config.awayStrikerId) ?: TeamCatalog.defaultStriker(away)
  val bgRes = if (stadium.useSunsetArt) R.drawable.img_stadium_sunset_1798575735560 else R.drawable.img_stadium_night_1798575734415
  val previewPainter = if (LocalInspectionMode.current) painterResource(bgRes) else null

  Box(modifier = Modifier.fillMaxSize().background(PitchVoid)) {
    AsyncImage(
      model = bgRes,
      contentDescription = null,
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier.fillMaxSize().background(PitchVoid.copy(alpha = 0.72f))
    )

    Column(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      BroadcastTopBar(
        title = config.modeTitle,
        subtitle = "${stadium.name} • ${stadium.city} • ${config.weather.label} • ${config.difficulty.label}",
        onBack = onBack,
      )

      // Epic Broadcast Versus Card
      Row(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Home side
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
          TeamCrest(home, size = 56.dp)
          Spacer(Modifier.height(6.dp))
          PuppetPortrait(hStriker, home.kitFor(config.homeKitType), size = 90.dp, facingRight = true, expression = 2)
          Text(home.name.uppercase(), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 24.sp, color = BroadcastWhite)
          Text("${hStriker.shortName} • ${hStriker.specialAbility.title}", fontSize = 11.sp, color = Color(hStriker.specialAbility.colorHex))
          Spacer(Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RatingPill(home.attack, "ATT", PitchVolt)
            RatingPill(home.defense, "DEF", ChampionsCyan)
          }
        }

        // Center Match Info
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("VS", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 52.sp, color = PitchVolt)
          Box(
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(StadiumCard.copy(alpha = 0.9f)).border(1.dp, StadiumBorder, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(config.format.label.uppercase(), fontFamily = MonoFontFamily, fontSize = 10.sp, color = ChampionsCyan, fontWeight = FontWeight.Bold)
              Text("${config.durationSec} SEC • ${config.rule.label}", fontSize = 11.sp, color = BroadcastSilver)
            }
          }
          Spacer(Modifier.height(14.dp))
          FcPrimaryButton(
            text = "KICK OFF",
            icon = Icons.Filled.SportsSoccer,
            onClick = onKickOff,
            modifier = Modifier.testTag("prematch_kickoff_button"),
          )
        }

        // Away side
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
          TeamCrest(away, size = 56.dp)
          Spacer(Modifier.height(6.dp))
          PuppetPortrait(aStriker, away.kitFor(config.awayKitType), size = 90.dp, facingRight = false, expression = 2)
          Text(away.name.uppercase(), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 24.sp, color = BroadcastWhite)
          Text("${aStriker.shortName} • ${aStriker.specialAbility.title}", fontSize = 11.sp, color = Color(aStriker.specialAbility.colorHex))
          Spacer(Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RatingPill(away.attack, "ATT", TrophyGold)
            RatingPill(away.defense, "DEF", GoalCrimson)
          }
        }
      }
    }
  }
}

@Composable
fun MatchPlayScreen(
  config: MatchConfig,
  controlsScale: Float,
  soundEngine: SoundEngine,
  onlineRoom: OnlineRoom? = null,
  onMatchFinished: (MatchStats) -> Unit,
  onExitMatch: () -> Unit,
) {
  val stadium = remember(config.stadiumId) { StadiumCatalog.getById(config.stadiumId) }
  var frameTick by remember { mutableLongStateOf(0L) }
  var hud by remember { mutableStateOf<com.example.game.MatchHudSnapshot?>(null) }
  var showSubSheet by remember { mutableStateOf(false) }

  // Multi-touch safe input flags
  val leftPressed = remember { AtomicBoolean(false) }
  val rightPressed = remember { AtomicBoolean(false) }
  val jumpPressed = remember { AtomicBoolean(false) }
  val shootHeld = remember { AtomicBoolean(false) }
  val shootTapQueued = remember { AtomicBoolean(false) }
  val specialQueued = remember { AtomicBoolean(false) }
  val switchQueued = remember { AtomicBoolean(false) }
  val remoteInput = remember { RemoteControlBuffer() }
  val outgoingSequence = remember { AtomicLong(0L) }
  var onlineStatus by remember(onlineRoom?.channelId) { mutableStateOf("Connecting to opponent…") }
  val onlineService = remember(onlineRoom?.channelId) {
    if (onlineRoom == null) null else OnlineMatchService()
  }
  androidx.compose.runtime.DisposableEffect(onlineService, onlineRoom) {
    if (onlineService != null && onlineRoom != null) {
      onlineService.listener = object : OnlineMatchService.Listener {
        override fun onStatus(text: String) { onlineStatus = text }
        override fun onPeerConnected() { onlineStatus = "Opponent connected • LIVE" }
        override fun onPeerMessage(payload: JSONObject) {
          if (payload.optString("type") == "control") {
            remoteInput.offer(
              sequence = payload.optLong("seq", -1L),
              input = ControlInput(
                left = payload.optBoolean("left"),
                right = payload.optBoolean("right"),
                jump = payload.optBoolean("jump"),
                shootHeld = payload.optBoolean("shootHeld"),
                shootTriggered = payload.optBoolean("shootTriggered"),
                specialTriggered = payload.optBoolean("specialTriggered"),
                switchPlayerTriggered = payload.optBoolean("switchPlayerTriggered"),
              ),
              receivedAtNanos = System.nanoTime(),
            )
          }
        }
        override fun onError(text: String) { onlineStatus = "Network: $text" }
      }
      onlineService.connect(onlineRoom)
    }
    onDispose { onlineService?.close() }
  }

  val engine =
    remember(config) {
      MatchEngine(
        config = config,
        randomSeed = onlineRoom?.roomCode?.toLongOrNull() ?: onlineRoom?.roomCode?.hashCode()?.toLong(),
        callbacks =
          object : MatchEventCallbacks {
            override fun onKick(power: Float) = soundEngine.playKick(power)
            override fun onHeader() = soundEngine.playHeader()
            override fun onPost() = soundEngine.playPost()
            override fun onWhistle() = soundEngine.playWhistle()
            override fun onGoal(isHome: Boolean, scorerName: String, commentary: String) {
              soundEngine.playGoalRoar()
              soundEngine.speakCommentary(commentary, force = true)
            }
            override fun onSpecial(ability: SpecialAbility) = soundEngine.playSpecial()
            override fun onCommentary(text: String) {
              if (text.startsWith("SECOND") || text.startsWith("GOLDEN")) {
                soundEngine.speakCommentary(text, force = false)
              }
            }
            override fun onMatchFinished(stats: MatchStats) = onMatchFinished(stats)
          },
      )
    }

  BackHandler {
    engine.isPaused = !engine.isPaused
    hud = engine.hudSnapshot()
  }

  // Smooth 60fps simulation loop tied to display refresh
  LaunchedEffect(engine, onlineService, onlineRoom) {
    var lastNanos = 0L
    var lastNetworkSend = 0L
    while (true) {
      withFrameNanos { now ->
        if (lastNanos == 0L) lastNanos = now
        val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.033f)
        lastNanos = now

        val input =
          ControlInput(
            left = leftPressed.get(),
            right = rightPressed.get(),
            jump = jumpPressed.getAndSet(false),
            shootHeld = shootHeld.get(),
            shootTriggered = shootTapQueued.getAndSet(false),
            specialTriggered = specialQueued.getAndSet(false),
            switchPlayerTriggered = switchQueued.getAndSet(false),
          )
        if (onlineService != null && onlineRoom != null && now - lastNetworkSend >= 33_000_000L) {
          lastNetworkSend = now
          onlineService.sendPeerMessage(JSONObject()
            .put("type", "control")
            .put("seq", outgoingSequence.incrementAndGet())
            .put("left", input.left)
            .put("right", input.right)
            .put("jump", input.jump)
            .put("shootHeld", input.shootHeld)
            .put("shootTriggered", input.shootTriggered)
            .put("specialTriggered", input.specialTriggered)
            .put("switchPlayerTriggered", input.switchPlayerTriggered))
        }
        val peerInput = remoteInput.consume(now)
        val localIsHost = onlineRoom?.role?.equals("host", ignoreCase = true) == true ||
          onlineRoom?.role?.equals("creator", ignoreCase = true) == true
        if (onlineService == null || onlineRoom == null) {
          engine.update(dt, input)
        } else if (localIsHost) {
          engine.update(dt, input, peerInput)
        } else {
          engine.update(dt, peerInput, input)
        }
        frameTick = now
        hud = engine.hudSnapshot()
      }
    }
  }

  val curHud = hud ?: engine.hudSnapshot()
  val homeTeam = engine.homeTeam
  val awayTeam = engine.awayTeam
  val btnSize = (64f * controlsScale.coerceIn(0.8f, 1.3f)).dp

  Box(modifier = Modifier.fillMaxSize().background(PitchVoid)) {
    if (onlineRoom != null) {
      Text(onlineStatus, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
        .clip(RoundedCornerShape(8.dp)).background(StadiumCardHigh.copy(alpha = 0.9f)).padding(horizontal = 12.dp, vertical = 6.dp),
        color = BroadcastWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
    // Full-screen animated 2D Puppet Soccer world
    MatchCanvas(engine = engine, stadium = stadium, frameTick = frameTick, modifier = Modifier.fillMaxSize())

    // Top Broadcast HUD Scoreboard
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.TopCenter)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        // Left: Active player special meter badge
        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
              .background(StadiumCard.copy(alpha = 0.88f))
              .border(1.dp, StadiumBorder, RoundedCornerShape(10.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.width(86.dp)) {
            Text(curHud.activeHomePlayerName, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = BroadcastWhite, maxLines = 1)
            LinearProgressIndicator(
              progress = { curHud.homeSpecialCharge },
              modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
              color = if (curHud.homeSpecialCharge >= 1f) Color(curHud.activeHomeSpecial.colorHex) else PitchVolt,
              trackColor = StadiumBorder,
            )
          }
          if (engine.homeKeeper != null) {
            IconButton(onClick = { switchQueued.set(true) }, modifier = Modifier.testTag("switch_player_btn")) {
              Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch player", tint = ChampionsCyan, modifier = Modifier.size(18.dp))
            }
          }
        }

        // Center Scoreboard Bar (or Training Score HUD!)
        if (config.trainingDrill != null) {
          Row(
            modifier =
              Modifier.clip(RoundedCornerShape(12.dp))
                .background(StadiumCard.copy(alpha = 0.92f))
                .border(1.5.dp, ChampionsCyan, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(config.trainingDrill.title.uppercase(), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ChampionsCyan)
            Text("SCORE ${curHud.trainingScore}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PitchVolt)
            if (curHud.trainingCombo > 1) {
              Text("x${curHud.trainingCombo}", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = TrophyGold)
            }
            Text("${curHud.clockSecondsRemaining}s", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastWhite)
          }
        } else {
          Row(
            modifier =
              Modifier.clip(RoundedCornerShape(12.dp))
                .background(StadiumCard.copy(alpha = 0.94f))
                .border(1.5.dp, PitchVolt.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            TeamCrest(homeTeam, size = 26.dp)
            Spacer(Modifier.width(6.dp))
            Text(homeTeam.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = BroadcastWhite)
            Spacer(Modifier.width(8.dp))
            Box(
              modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(PitchVoid).padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
              Text(
                "${curHud.homeScore}  -  ${curHud.awayScore}",
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = PitchVolt,
              )
            }
            Spacer(Modifier.width(8.dp))
            Text(awayTeam.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = BroadcastWhite)
            Spacer(Modifier.width(6.dp))
            TeamCrest(awayTeam, size = 26.dp)
            Spacer(Modifier.width(10.dp))
            Box(
              modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(if (curHud.isGoldenGoal) GoalCrimson else StadiumCardHigh).padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
              Text(
                if (curHud.isGoldenGoal) "GG" else "${curHud.matchMinute}'",
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = BroadcastWhite,
              )
            }
          }
        }

        // Right: Pause & Sub buttons
        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
              .background(StadiumCard.copy(alpha = 0.88f))
              .border(1.dp, StadiumBorder, RoundedCornerShape(10.dp)),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = { showSubSheet = true; engine.isPaused = true }, modifier = Modifier.testTag("sub_button")) {
            Icon(Icons.Filled.SwapHoriz, contentDescription = "Substitution", tint = TrophyGold)
          }
          IconButton(
            onClick = { engine.isPaused = !engine.isPaused; hud = engine.hudSnapshot() },
            modifier = Modifier.testTag("pause_button"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = BroadcastWhite)
          }
        }
      }

      Spacer(Modifier.height(4.dp))
      // Compact Broadcast Commentary Ticker
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(50))
            .background(PitchVoid.copy(alpha = 0.72f))
            .border(1.dp, StadiumBorder.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 2.dp)
      ) {
        Text(
          text = curHud.commentary,
          fontSize = 11.sp,
          color = BroadcastSilver,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    // Bottom Touch Controls (Large, Responsive, Multi-Touch Safe!)
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 18.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom,
    ) {
      // Movement Pad: Left & Right
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TouchPadButton(
          icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          label = "LEFT",
          size = btnSize,
          accent = BroadcastWhite,
          tag = "ctrl_left",
          onDown = { leftPressed.set(true) },
          onUp = { leftPressed.set(false) },
        )
        TouchPadButton(
          icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          label = "RIGHT",
          size = btnSize,
          accent = BroadcastWhite,
          tag = "ctrl_right",
          onDown = { rightPressed.set(true) },
          onUp = { rightPressed.set(false) },
        )
      }

      // Action Pad: Special, Jump, Shoot (chargeable!)
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
        val spReady = curHud.homeSpecialCharge >= 1f
        TouchPadButton(
          icon = Icons.Filled.Bolt,
          label = if (spReady) curHud.activeHomeSpecial.shortName else "${(curHud.homeSpecialCharge * 100).toInt()}%",
          size = btnSize * 0.92f,
          accent = if (spReady) Color(curHud.activeHomeSpecial.colorHex) else BroadcastMuted,
          filled = spReady,
          tag = "ctrl_special",
          onDown = { if (spReady) specialQueued.set(true) },
          onUp = {},
        )
        TouchPadButton(
          icon = Icons.Filled.KeyboardArrowUp,
          label = "JUMP",
          size = btnSize,
          accent = ChampionsCyan,
          tag = "ctrl_jump",
          onDown = { jumpPressed.set(true) },
          onUp = {},
        )
        TouchPadButton(
          icon = Icons.Filled.SportsSoccer,
          label = if (curHud.chargePower > 0.1f) "POWER!" else "SHOOT",
          size = btnSize * 1.12f,
          accent = if (curHud.chargePower > 0.6f) GoalCrimson else PitchVolt,
          filled = true,
          tag = "ctrl_shoot",
          onDown = {
            shootHeld.set(true)
          },
          onUp = {
            if (shootHeld.getAndSet(false)) {
              shootTapQueued.set(true)
            }
          },
        )
      }
    }

    // GOAL CELEBRATION Overlay
    AnimatedVisibility(
      visible = curHud.phase == MatchPhase.GOAL_CELEBRATION,
      enter = scaleIn() + fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.Center),
    ) {
      val goalPlayer = PlayerCatalog.getOrNull(curHud.lastGoalPlayerId) ?: engine.homeStriker.player
      val goalTeam = if (curHud.lastScorerIsHome) homeTeam else awayTeam
      val goalAccent = if (curHud.lastScorerIsHome) PitchVolt else GoalCrimson
      Row(
        modifier =
          Modifier.clip(RoundedCornerShape(20.dp))
            .background(
              Brush.horizontalGradient(listOf(PitchVoid.copy(alpha = 0.94f), goalAccent.copy(alpha = 0.28f), PitchVoid.copy(alpha = 0.94f)))
            )
            .border(2.dp, goalAccent, RoundedCornerShape(20.dp))
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        PuppetPortrait(goalPlayer, goalTeam.kitFor(if (curHud.lastScorerIsHome) config.homeKitType else config.awayKitType), size = 72.dp, expression = 1)
        Column {
          Text(
            if (curHud.lastGoalSpecial) "SUPER GOAL!!" else "GOOOAL!!",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 38.sp,
            color = goalAccent,
          )
          Text(
            "${curHud.lastScorerName} • ${curHud.lastGoalSpeedKmh} KM/H",
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = BroadcastWhite,
          )
        }
      }
    }

    // HALFTIME Overlay
    if (curHud.phase == MatchPhase.HALFTIME) {
      Box(
        modifier = Modifier.fillMaxSize().background(PitchVoid.copy(alpha = 0.84f)),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier.width(440.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(StadiumCard)
              .border(2.dp, PitchVolt, RoundedCornerShape(20.dp))
              .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text("HALF TIME", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 32.sp, color = PitchVolt)
          Text(
            "${homeTeam.shortCode}  ${curHud.homeScore}  -  ${curHud.awayScore}  ${awayTeam.shortCode}",
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = BroadcastWhite,
          )
          Spacer(Modifier.height(10.dp))
          StatCompareRow("SHOTS", curHud.stats.homeShots, curHud.stats.awayShots)
          StatCompareRow("POSSESSION", curHud.stats.homePossessionPct, 100 - curHud.stats.homePossessionPct, "%")
          StatCompareRow("SAVES", curHud.stats.homeSaves, curHud.stats.awaySaves)
          Spacer(Modifier.height(14.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FcPrimaryButton(
              text = "SUB PLAYER",
              containerColor = StadiumCardHigh,
              contentColor = TrophyGold,
              icon = Icons.Filled.SwapHoriz,
              onClick = { showSubSheet = true },
            )
            FcPrimaryButton(
              text = "2ND HALF",
              icon = Icons.Filled.PlayArrow,
              onClick = { engine.resumeFromHalftime() },
              modifier = Modifier.testTag("start_second_half_btn"),
            )
          }
        }
      }
    }

    // PAUSE Overlay
    if (curHud.isPaused && !showSubSheet) {
      Box(
        modifier = Modifier.fillMaxSize().background(PitchVoid.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier.width(340.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(StadiumCard)
              .border(1.5.dp, StadiumBorder, RoundedCornerShape(18.dp))
              .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text("PAUSED", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 30.sp, color = BroadcastWhite)
          FcPrimaryButton("RESUME", { engine.isPaused = false }, Modifier.fillMaxWidth(), icon = Icons.Filled.PlayArrow)
          FcPrimaryButton("RESTART", { engine.isPaused = false; engine.restartMatch() }, Modifier.fillMaxWidth(), icon = Icons.Filled.Replay, containerColor = StadiumCardHigh, contentColor = ChampionsCyan)
          FcPrimaryButton("QUIT MATCH", onExitMatch, Modifier.fillMaxWidth(), containerColor = GoalCrimson, contentColor = BroadcastWhite)
        }
      }
    }

    // Quick Substitution Sheet
    if (showSubSheet) {
      val bench = PlayerCatalog.playersForIds(homeTeam.rosterIds).filter { it.id != engine.homeStriker.player.id }
      Box(
        modifier = Modifier.fillMaxSize().background(PitchVoid.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier.width(420.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(StadiumCard)
              .border(1.5.dp, TrophyGold, RoundedCornerShape(18.dp))
              .padding(16.dp),
        ) {
          Text("SUBSTITUTIONS", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, color = TrophyGold)
          Spacer(Modifier.height(8.dp))
          bench.take(4).forEach { p ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(vertical = 3.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(StadiumCardHigh)
                  .padding(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              PuppetPortrait(p, homeTeam.kitFor(config.homeKitType), size = 38.dp)
              Spacer(Modifier.width(8.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(p.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BroadcastWhite)
                Text("${p.position.label} • ${p.specialAbility.title}", fontSize = 10.sp, color = Color(p.specialAbility.colorHex))
              }
              RatingPill(p.ovr, "OVR", PitchVolt)
              Spacer(Modifier.width(8.dp))
              Surface(
                onClick = {
                  engine.substituteHomePlayer(p)
                  showSubSheet = false
                  engine.isPaused = false
                },
                shape = RoundedCornerShape(8.dp),
                color = PitchVolt,
              ) {
                Text("SUB IN", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = PitchVoid, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
              }
            }
          }
          Spacer(Modifier.height(8.dp))
          FcPrimaryButton("CLOSE", { showSubSheet = false; engine.isPaused = false }, Modifier.fillMaxWidth(), containerColor = StadiumCardHigh, contentColor = BroadcastWhite)
        }
      }
    }
  }
}

@Composable
private fun TouchPadButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  size: Dp,
  accent: Color,
  filled: Boolean = false,
  tag: String,
  onDown: () -> Unit,
  onUp: () -> Unit,
) {
  var pressed by remember { mutableStateOf(false) }
  Box(
    modifier =
      Modifier.size(size)
        .clip(CircleShape)
        .background(
          when {
            pressed -> accent.copy(alpha = 0.65f)
            filled -> accent.copy(alpha = 0.32f)
            else -> PitchVoid.copy(alpha = 0.56f)
          }
        )
        .border(width = if (pressed) 3.dp else 2.dp, color = accent.copy(alpha = 0.85f), shape = CircleShape)
        .pointerInput(Unit) {
          awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            pressed = true
            onDown()
            waitForUpOrCancellation()
            pressed = false
            onUp()
          }
        }
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(icon, contentDescription = label, tint = if (pressed) PitchVoid else BroadcastWhite, modifier = Modifier.size(size * 0.42f))
      Text(label, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 10.sp, color = if (pressed) PitchVoid else accent)
    }
  }
}

@Composable
fun FullTimeResultScreen(
  config: MatchConfig,
  stats: MatchStats,
  xpGained: Int,
  coinsGained: Int,
  wonTrophy: String?,
  onRematch: () -> Unit,
  onContinue: () -> Unit,
) {
  val home = TeamCatalog.getById(config.homeTeamId)
  val away = TeamCatalog.getById(config.awayTeamId)
  val isTraining = config.trainingDrill != null
  val won = stats.homeScore > stats.awayScore
  val titleColor = if (won || isTraining) PitchVolt else if (stats.homeScore == stats.awayScore) TrophyGold else GoalCrimson

  Box(
    modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(StadiumCardHigh, PitchVoid))).windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.width(560.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(StadiumCard)
          .border(2.dp, titleColor.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
          .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        when {
          wonTrophy != null -> "CHAMPIONS!!"
          isTraining -> "DRILL COMPLETE"
          won -> "VICTORY!"
          stats.homeScore == stats.awayScore -> "DRAW"
          else -> "FULL TIME"
        },
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 36.sp,
        color = titleColor,
      )
      if (wonTrophy != null) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
          Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(6.dp))
          Text(wonTrophy, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TrophyGold)
        }
      }

      Spacer(Modifier.height(10.dp))
      if (isTraining) {
        Text("SCORE: ${stats.trainingScore}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = PitchVolt)
        Text("Targets / Goals Hit: ${stats.trainingHits}", fontSize = 13.sp, color = BroadcastSilver)
      } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TeamCrest(home, size = 48.dp)
            Text(home.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BroadcastWhite)
          }
          Text("${stats.homeScore}  -  ${stats.awayScore}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 40.sp, color = BroadcastWhite)
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TeamCrest(away, size = 48.dp)
            Text(away.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BroadcastWhite)
          }
        }
        Spacer(Modifier.height(10.dp))
        StatCompareRow("SHOTS", stats.homeShots, stats.awayShots)
        StatCompareRow("POSSESSION", stats.homePossessionPct, 100 - stats.homePossessionPct, "%")
        StatCompareRow("SAVES", stats.homeSaves, stats.awaySaves)
        StatCompareRow("SPECIALS", stats.homeSpecials, stats.awaySpecials)
      }

      Spacer(Modifier.height(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
          modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(PitchVolt.copy(alpha = 0.16f)).padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Text("+$xpGained XP", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PitchVolt)
        }
        Box(
          modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(TrophyGold.copy(alpha = 0.16f)).padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Text("+$coinsGained COINS", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TrophyGold)
        }
      }

      Spacer(Modifier.height(16.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FcPrimaryButton(
          text = "REMATCH",
          icon = Icons.Filled.Replay,
          containerColor = StadiumCardHigh,
          contentColor = BroadcastWhite,
          onClick = onRematch,
        )
        FcPrimaryButton(
          text = "CONTINUE",
          icon = Icons.Filled.PlayArrow,
          onClick = onContinue,
          modifier = Modifier.testTag("fulltime_continue_btn"),
        )
      }
    }
  }
}

@Composable
private fun StatCompareRow(label: String, left: Int, right: Int, suffix: String = "") {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("$left$suffix", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PitchVolt, modifier = Modifier.width(50.dp))
    Text(label, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BroadcastMuted)
    Text("$right$suffix", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ChampionsCyan, modifier = Modifier.width(50.dp))
  }
}
