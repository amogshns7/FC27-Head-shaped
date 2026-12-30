package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.CompetitionType
import com.example.ui.AppRoute
import com.example.ui.GameViewModel
import com.example.ui.screens.CareerHubScreen
import com.example.ui.screens.CareerSetupScreen
import com.example.ui.screens.FullTimeResultScreen
import com.example.ui.screens.KickOffSetupScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MatchPlayScreen
import com.example.ui.screens.PreMatchScreen
import com.example.ui.screens.PlayerCareerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TournamentHubScreen
import com.example.ui.screens.TrainingHubScreen
import com.example.ui.screens.TrophyRoomScreen
import com.example.multiplayer.OnlineRoom
import com.example.ui.theme.BroadcastWhite
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.PitchVoid
import com.example.ui.theme.PitchVolt
import com.example.ui.theme.PuppetFC27Theme
import com.example.ui.theme.StadiumCardHigh
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    // Immersive sticky landscape gameplay chrome
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller.hide(WindowInsetsCompat.Type.statusBars())

    setContent {
      PuppetFC27Theme {
        PuppetFC27App()
      }
    }
  }
}

@Composable
fun PuppetFC27App(vm: GameViewModel = viewModel()) {
  val routeStack by vm.routeStack.collectAsStateWithLifecycle()
  val profile by vm.profile.collectAsStateWithLifecycle()
  val settings by vm.settings.collectAsStateWithLifecycle()
  val history by vm.matchHistory.collectAsStateWithLifecycle()
  val saves by vm.savedSlotKeys.collectAsStateWithLifecycle()
  val pendingConfig by vm.pendingMatchConfig.collectAsStateWithLifecycle()
  val career by vm.careerState.collectAsStateWithLifecycle()
  val playerCareer by vm.playerCareerState.collectAsStateWithLifecycle()
  val activeTournament by vm.activeTournament.collectAsStateWithLifecycle()
  val toast by vm.toastMessage.collectAsStateWithLifecycle()

  val current = routeStack.lastOrNull() ?: AppRoute.MainMenu
  val unlockedStadiumIds = profile.unlockedStadiumIds.split(",").filter { it.isNotBlank() }.toSet()

  // Consistent system Back handling across all secondary screens
  BackHandler(enabled = routeStack.size > 1 && current != AppRoute.PlayingMatch) {
    vm.popBack()
  }

  LaunchedEffect(toast) {
    if (toast != null) {
      delay(2600L)
      vm.clearToast()
    }
  }

  Box(modifier = Modifier.fillMaxSize().background(PitchVoid)) {
    AnimatedContent(
      targetState = current,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      label = "route_transition",
    ) { route ->
      when (route) {
        AppRoute.MainMenu ->
          MainMenuScreen(
            profile = profile,
            hasCareerSave = saves.contains("career"),
            onKickOff = { vm.openKickOff(custom = false) },
            onCareer = { vm.openCareerMode() },
            onPlayerCareer = { vm.openPlayerCareerMode() },
            onTournament = { vm.openTournamentMode(preset = null) },
            onChampionsLeague = { vm.openTournamentMode(preset = CompetitionType.CHAMPIONS_LEAGUE) },
            onLeagueMode = { vm.openTournamentMode(preset = CompetitionType.NATIONAL_LEAGUE) },
            onWorldCup = { vm.openTournamentMode(preset = CompetitionType.WORLD_CUP) },
            onTraining = { vm.navigate(AppRoute.TrainingHub) },
            onCustomMatch = { vm.openKickOff(custom = true) },
            onSettings = { vm.navigate(AppRoute.Settings) },
            onTrophyRoom = { vm.navigate(AppRoute.TrophyRoom) },
            onOnlineMatchReady = { vm.openOnlineMatch(it) },
          )

        is AppRoute.KickOffSetup ->
          KickOffSetupScreen(
            config = pendingConfig,
            isCustomMode = route.isCustomMode,
            unlockedStadiumIds = unlockedStadiumIds,
            coins = profile.coins,
            onUpdate = { vm.updatePendingConfig(it) },
            onUnlockStadium = { vm.unlockStadium(it) },
            onBack = { vm.popBack() },
            onProceedToPreMatch = { vm.launchPreMatch() },
          )

        AppRoute.PreMatch ->
          PreMatchScreen(
            config = pendingConfig,
            onBack = { vm.popBack() },
            onKickOff = { vm.startMatchNow() },
          )

        is AppRoute.OnlineMatch ->
          MatchPlayScreen(
            config = pendingConfig,
            controlsScale = settings.controlsScale,
            soundEngine = vm.soundEngine,
            onlineRoom = route.room,
            onMatchFinished = { stats -> vm.handleMatchFinished(stats) },
            onExitMatch = { vm.returnHome() },
          )

        AppRoute.PlayingMatch ->
          MatchPlayScreen(
            config = pendingConfig,
            controlsScale = settings.controlsScale,
            soundEngine = vm.soundEngine,
            onMatchFinished = { stats -> vm.handleMatchFinished(stats) },
            onExitMatch = { vm.popBack() },
          )

        is AppRoute.FullTimeResult ->
          FullTimeResultScreen(
            config = pendingConfig,
            stats = route.stats,
            xpGained = route.xpGained,
            coinsGained = route.coinsGained,
            wonTrophy = route.wonTrophy,
            onRematch = { vm.replaceTop(AppRoute.PlayingMatch) },
            onContinue = { vm.popBack() },
          )

        AppRoute.PlayerCareer ->
          PlayerCareerScreen(
            career = playerCareer,
            onBack = { vm.returnHome() },
            onCreate = { name, nation, position, clubId, shirt, height, weight, foot, archetype, face, hairstyle ->
              vm.createPlayerCareer(name, nation, position, clubId, shirt, height, weight, foot, archetype, face, hairstyle)
            },
            onPlayMatch = { vm.playPlayerCareerMatch() },
            onSimSeasonMatch = { vm.simulatePlayerCareerFixture() },
            onTrain = { vm.trainPlayerCareer() },
            onTransfer = { vm.acceptPlayerCareerTransfer(it) },
          )

        AppRoute.CareerSetup ->
          CareerSetupScreen(
            onBack = { vm.popBack() },
            onCreateCareer = { name, nation, avatar, clubId ->
              vm.startNewCareer(name, nation, avatar, clubId)
            },
          )

        AppRoute.CareerHub -> {
          val cs = career
          if (cs != null) {
            CareerHubScreen(
              career = cs,
              onBack = { vm.returnHome() },
              onPlayMatch = { vm.playNextCareerMatch() },
              onSimMatch = { vm.simNextCareerMatch() },
              onNextSeason = { vm.startNextCareerSeason() },
              onResetCareer = { vm.resetCareer() },
              onTrainPlayer = { vm.trainCareerPlayer(it) },
              onRenewContract = { vm.renewCareerContract(it) },
              onSetStarter = { st, gk, sub -> vm.setCareerLineup(st, gk, sub) },
              onBuyPlayer = { vm.buyPlayer(it) },
              onSellPlayer = { vm.sellPlayer(it) },
            )
          } else {
            CareerSetupScreen(
              onBack = { vm.popBack() },
              onCreateCareer = { name, nation, avatar, clubId ->
                vm.startNewCareer(name, nation, avatar, clubId)
              },
            )
          }
        }

        is AppRoute.TournamentHub ->
          TournamentHubScreen(
            presetType = route.presetType,
            activeTournament = activeTournament,
            computeTable = { m, t -> vm.computeTournamentTable(m, t) },
            onBack = { vm.returnHome() },
            onStartCompetition = { type, teamId -> vm.startCompetition(type, teamId) },
            onPlayNextMatch = { vm.playNextTournamentMatch() },
            onSimNextMatch = { vm.simNextTournamentMatch() },
            onNewTournament = { vm.clearTournament() },
          )

        AppRoute.TrainingHub ->
          TrainingHubScreen(
            bestScore = profile.bestTrainingScore,
            onBack = { vm.popBack() },
            onStartDrill = { drill -> vm.startTrainingDrill(drill) },
          )

        AppRoute.TrophyRoom ->
          TrophyRoomScreen(
            profile = profile,
            trophies = vm.repository.parseTrophiesSync(profile.trophiesJson),
            history = history,
            onBack = { vm.popBack() },
            onUnlockStadium = { vm.unlockStadium(it) },
          )

        AppRoute.Settings ->
          SettingsScreen(
            settings = settings,
            onUpdate = { vm.updateSettings(it) },
            onBack = { vm.popBack() },
            onResetAll = { vm.resetAllProgress() },
          )
      }
    }

    // Crisp Broadcast Toast Notification
    if (toast != null) {
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .padding(bottom = 18.dp)
            .clip(RoundedCornerShape(50))
            .background(StadiumCardHigh.copy(alpha = 0.96f))
            .border(1.5.dp, PitchVolt, RoundedCornerShape(50))
            .padding(horizontal = 18.dp, vertical = 8.dp)
      ) {
        Text(
          text = toast ?: "",
          fontFamily = DisplayFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = BroadcastWhite,
        )
      }
    }
  }
}
