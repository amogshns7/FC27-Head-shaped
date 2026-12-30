package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.PlayerCatalog
import com.example.data.catalog.TeamCatalog
import com.example.data.db.PlayerProfileEntity
import com.example.data.model.CompetitionType
import com.example.ui.AppStrings
import com.example.ui.components.CoinBadge
import com.example.ui.components.LevelBadge
import com.example.ui.components.PuppetPortrait
import com.example.ui.theme.BroadcastMuted
import com.example.ui.theme.BroadcastWhite
import com.example.ui.theme.ChampionsCyan
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GoalCrimson
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PitchVoid
import com.example.ui.theme.PitchVolt
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.TrophyGold

private data class MenuModeItem(
  val tag: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val accent: Color,
  val badge: String? = null,
  val onClick: () -> Unit,
)

@Composable
fun MainMenuScreen(
  profile: PlayerProfileEntity,
  hasCareerSave: Boolean,
  onKickOff: () -> Unit,
  onCareer: () -> Unit,
  onTournament: () -> Unit,
  onChampionsLeague: () -> Unit,
  onLeagueMode: () -> Unit,
  onWorldCup: () -> Unit,
  onTraining: () -> Unit,
  onCustomMatch: () -> Unit,
  onSettings: () -> Unit,
  onTrophyRoom: () -> Unit,
  onStore: () -> Unit,
) {
  val context = LocalContext.current
  fun tr(key: String, fallback: String) = AppStrings.text(context, key, fallback)
  val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_menu_hero_1798575733968) else null
  val heroTeam = TeamCatalog.getById("real_madrid")
  val heroPlayer = PlayerCatalog.getById("mbappe")
  val rivalTeam = TeamCatalog.getById("barcelona")
  val rivalPlayer = PlayerCatalog.getById("messi")

  val modes =
    listOf(
      MenuModeItem("mode_kickoff", tr("kick_off", "KICK OFF"), tr("quick_match", "Quick Match • 1v1 / 2v2"), Icons.Filled.SportsSoccer, PitchVolt, "PLAY", onKickOff),
      MenuModeItem("mode_career", tr("career", "CAREER MODE"), if (hasCareerSave) tr("continue_season", "Continue Season") else tr("manage_club", "Manage a Club"), Icons.Filled.Work, Color(0xFF4DFF88), if (hasCareerSave) "LIVE" else "NEW", onCareer),
      MenuModeItem("mode_tournament", tr("tournament", "TOURNAMENT"), tr("global_competitions", "8 Global Competitions"), Icons.Filled.EmojiEvents, TrophyGold, null, onTournament),
      MenuModeItem("mode_ucl", tr("champions_league", "CHAMPIONS LEAGUE"), tr("elite_cup", "Europe's Elite Cup"), Icons.Filled.Star, ChampionsCyan, "UCL", onChampionsLeague),
      MenuModeItem("mode_league", tr("league_mode", "LEAGUE MODE"), tr("full_season", "Full Season Table"), Icons.Filled.TableChart, Color(0xFFA78BFA), null, onLeagueMode),
      MenuModeItem("mode_worldcup", tr("world_cup", "WORLD CUP"), tr("national_teams", "16 National Teams"), Icons.Filled.Public, Color(0xFFFFD54F), "INTL", onWorldCup),
      MenuModeItem("mode_training", tr("training", "TRAINING MODE"), tr("training_subtitle", "Drills, Targets & PKs"), Icons.Filled.FitnessCenter, Color(0xFF38BDF8), "5 DRILLS", onTraining),
      MenuModeItem("mode_custom", tr("custom_match", "CUSTOM MATCH"), tr("physics_lab", "Physics & Rules Lab"), Icons.Filled.Tune, GoalCrimson, "SANDBOX", onCustomMatch),
      MenuModeItem("mode_settings", tr("settings", "SETTINGS"), tr("audio_controls_saves", "Audio, Controls & Saves"), Icons.Filled.Settings, Color(0xFF94A3B8), null, onSettings),
      MenuModeItem("mode_store", tr("store", "COIN STORE"), tr("store_subtitle", "Kits, items & online purchases"), Icons.Filled.ShoppingCart, TrophyGold, "ONLINE", onStore),
    )

  Box(modifier = Modifier.fillMaxSize().background(PitchVoid)) {
    // Full-bleed stadium hero art loaded asynchronously
    AsyncImage(
      model = R.drawable.img_menu_hero_1798575733968,
      contentDescription = "Stadium background",
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Broadcast dark vignette scrim
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                PitchVoid.copy(alpha = 0.88f),
                PitchVoid.copy(alpha = 0.62f),
                PitchVoid.copy(alpha = 0.82f),
              )
            )
          )
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
      // Top Broadcast Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Brand Lockup
        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
              .background(StadiumCard.copy(alpha = 0.88f))
              .border(1.dp, PitchVolt.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
              .padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "FC 27",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            color = PitchVolt,
          )
          Spacer(Modifier.width(8.dp))
          Box(modifier = Modifier.width(1.5.dp).height(20.dp).background(StadiumBorder))
          Spacer(Modifier.width(8.dp))
          Text(
            text = "PUPPET SOCCER EDITION",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = BroadcastWhite,
            letterSpacing = 1.sp,
          )
        }

        Spacer(Modifier.weight(1f))

        LevelBadge(xp = profile.xp)
        Spacer(Modifier.width(8.dp))
        CoinBadge(coins = profile.coins)
        Spacer(Modifier.width(8.dp))
        // Trophy Room quick shortcut
        Surface(
          onClick = onTrophyRoom,
          shape = RoundedCornerShape(50),
          color = StadiumCard.copy(alpha = 0.9f),
          modifier = Modifier.testTag("trophy_room_button"),
        ) {
          Row(
            modifier = Modifier.border(1.dp, TrophyGold.copy(alpha = 0.6f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Filled.MilitaryTech, contentDescription = "Trophy Room", tint = TrophyGold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(tr("trophies", "TROPHIES"), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TrophyGold)
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      // Main Content Split: Left Featured Puppet Showdown Card + Right 3x3 All 9 Modes Grid
      Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // Left Spotlight Card
        Column(
          modifier =
            Modifier.weight(0.34f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(16.dp))
              .background(
                Brush.verticalGradient(
                  listOf(StadiumCard.copy(alpha = 0.88f), Color(0xFF0A1220).copy(alpha = 0.94f))
                )
              )
              .border(1.dp, PitchVolt.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
              .clickable(onClick = onKickOff)
              .padding(12.dp)
              .testTag("hero_play_card"),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(PitchVolt).padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text("FEATURED", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = PitchVoid)
            }
            Spacer(Modifier.width(6.dp))
            Text("${profile.matchesWon}W • ${profile.goalsScored} GOALS", fontFamily = MonoFontFamily, fontSize = 10.sp, color = BroadcastMuted)
          }

          // Two expressive big-headed rivals facing off!
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            PuppetPortrait(heroPlayer, heroTeam.homeKit, size = 68.dp, facingRight = true, expression = 2)
            Text("VS", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 26.sp, color = PitchVolt)
            PuppetPortrait(rivalPlayer, rivalTeam.homeKit, size = 68.dp, facingRight = false, expression = 1)
          }

          Column {
            Text(
              "EL CLÁSICO DUEL",
              fontFamily = DisplayFontFamily,
              fontWeight = FontWeight.Black,
              fontSize = 22.sp,
              color = BroadcastWhite,
            )
            Text(
              "Tap to jump straight into Kick Off setup",
              fontSize = 11.sp,
              color = BroadcastMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Right 3x3 Grid containing ALL 9 working modes
        LazyVerticalGrid(
          columns = GridCells.Fixed(3),
          modifier = Modifier.weight(0.66f).fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(bottom = 2.dp),
        ) {
          items(modes, key = { it.tag }) { item ->
            ModeTileCard(item = item, modifier = Modifier.fillMaxWidth())
          }
        }
      }
    }
  }
}

@Composable
private fun ModeTileCard(item: MenuModeItem, modifier: Modifier = Modifier) {
  Column(
    modifier =
      modifier
        .height(82.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(
          Brush.linearGradient(
            listOf(item.accent.copy(alpha = 0.22f), StadiumCard.copy(alpha = 0.92f))
          )
        )
        .border(1.dp, item.accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        .clickable(onClick = item.onClick)
        .padding(horizontal = 10.dp, vertical = 8.dp)
        .testTag(item.tag),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Icon(item.icon, contentDescription = item.title, tint = item.accent, modifier = Modifier.size(20.dp))
      if (item.badge != null) {
        Box(
          modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(item.accent.copy(alpha = 0.24f)).padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
          Text(item.badge, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = item.accent)
        }
      }
    }
    Column {
      Text(
        text = item.title,
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 15.sp,
        color = BroadcastWhite,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = item.subtitle,
        fontSize = 10.sp,
        color = BroadcastMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
