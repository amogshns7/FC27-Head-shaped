package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.PlayerCatalog
import com.example.data.catalog.StadiumCatalog
import com.example.data.catalog.TeamCatalog
import com.example.data.model.Difficulty
import com.example.data.model.Formation
import com.example.data.model.KitType
import com.example.data.model.MatchConfig
import com.example.data.model.MatchFormat
import com.example.data.model.MatchRule
import com.example.data.model.Position
import com.example.data.model.Weather
import com.example.ui.components.BroadcastTopBar
import com.example.ui.components.FcChip
import com.example.ui.components.FcPrimaryButton
import com.example.ui.components.KitJerseySwatch
import com.example.ui.components.PuppetPortrait
import com.example.ui.components.RatingPill
import com.example.ui.components.TeamCrest
import com.example.ui.theme.BroadcastMuted
import com.example.ui.theme.BroadcastSilver
import com.example.ui.theme.BroadcastWhite
import com.example.ui.theme.ChampionsCyan
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PitchVoid
import com.example.ui.theme.PitchVolt
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardHigh
import com.example.ui.theme.TrophyGold

@Composable
fun KickOffSetupScreen(
  config: MatchConfig,
  isCustomMode: Boolean,
  unlockedStadiumIds: Set<String>,
  coins: Int,
  onUpdate: ((MatchConfig) -> MatchConfig) -> Unit,
  onUnlockStadium: (String) -> Unit,
  onBack: () -> Unit,
  onProceedToPreMatch: () -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0=Teams, 1=Lineup, 2=Stadium & Rules
  var showNationalTeams by remember { mutableIntStateOf(0) } // 0=Clubs, 1=National
  var pickingHomeTeam by remember { mutableIntStateOf(1) } // 1=Home, 0=Away

  val homeTeam = TeamCatalog.getById(config.homeTeamId)
  var selectedLeague by remember { mutableStateOf(homeTeam.league) }
  val awayTeam = TeamCatalog.getById(config.awayTeamId)
  val stadium = StadiumCatalog.getById(config.stadiumId)
  val tabs = listOf("TEAMS & KITS", "LINEUP", if (isCustomMode) "RULES & PHYSICS" else "STADIUM & RULES")

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(PitchVoid)
        .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    BroadcastTopBar(
      title = if (isCustomMode) "Custom Match Lab" else "Kick Off Match",
      subtitle = "${homeTeam.shortCode} vs ${awayTeam.shortCode} • ${stadium.name}",
      coins = coins,
      onBack = onBack,
      trailing = {
        FcPrimaryButton(
          text = "NEXT",
          icon = Icons.Filled.PlayArrow,
          onClick = onProceedToPreMatch,
          modifier = Modifier.testTag("kickoff_proceed_button"),
        )
      },
    )

    // Tab bar
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      tabs.forEachIndexed { idx, label ->
        FcChip(label = label, selected = selectedTab == idx, onClick = { selectedTab = idx })
      }
    }

    when (selectedTab) {
      0 -> {
        Row(
          modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Left: Current Matchup & Kit Selectors
          Column(
            modifier =
              Modifier.weight(0.42f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(StadiumCard)
                .border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              // Home Team Box
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (pickingHomeTeam == 1) PitchVolt.copy(alpha = 0.14f) else StadiumCardHigh)
                    .border(1.dp, if (pickingHomeTeam == 1) PitchVolt else StadiumBorder, RoundedCornerShape(10.dp))
                    .clickable { pickingHomeTeam = 1 }
                    .padding(8.dp),
              ) {
                Text("HOME", fontFamily = MonoFontFamily, fontSize = 9.sp, color = PitchVolt, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                TeamCrest(homeTeam, size = 48.dp)
                Spacer(Modifier.height(4.dp))
                Text(homeTeam.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                RatingPill(homeTeam.ovr, "OVR", PitchVolt)
              }

              Icon(
                Icons.Filled.SwapHoriz,
                contentDescription = "Swap",
                tint = BroadcastMuted,
                modifier =
                  Modifier.padding(horizontal = 6.dp)
                    .size(28.dp)
                    .clickable {
                      onUpdate {
                        it.copy(
                          homeTeamId = it.awayTeamId,
                          awayTeamId = it.homeTeamId,
                          homeStrikerId = it.awayStrikerId,
                          awayStrikerId = it.homeStrikerId,
                        )
                      }
                    },
              )

              // Away Team Box
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (pickingHomeTeam == 0) ChampionsCyan.copy(alpha = 0.14f) else StadiumCardHigh)
                    .border(1.dp, if (pickingHomeTeam == 0) ChampionsCyan else StadiumBorder, RoundedCornerShape(10.dp))
                    .clickable { pickingHomeTeam = 0 }
                    .padding(8.dp),
              ) {
                Text("AWAY", fontFamily = MonoFontFamily, fontSize = 9.sp, color = ChampionsCyan, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                TeamCrest(awayTeam, size = 48.dp)
                Spacer(Modifier.height(4.dp))
                Text(awayTeam.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                RatingPill(awayTeam.ovr, "OVR", ChampionsCyan)
              }
            }

            // Kit selector for whichever side is selected
            val activeTeam = if (pickingHomeTeam == 1) homeTeam else awayTeam
            val activeKitType = if (pickingHomeTeam == 1) config.homeKitType else config.awayKitType
            Column {
              Text(
                "${activeTeam.shortCode} KIT (${activeKitType.label.uppercase()})",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = BroadcastSilver,
              )
              Spacer(Modifier.height(6.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KitType.entries.forEach { kt ->
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier =
                      Modifier.clickable {
                        onUpdate {
                          if (pickingHomeTeam == 1) it.copy(homeKitType = kt) else it.copy(awayKitType = kt)
                        }
                      },
                  ) {
                    KitJerseySwatch(activeTeam.kitFor(kt), size = 46.dp, selected = activeKitType == kt)
                    Text(kt.label, fontSize = 10.sp, color = if (activeKitType == kt) TrophyGold else BroadcastMuted)
                  }
                }
              }
            }

            // ATT / MID / DEF comparison bars
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              RatingPill(activeTeam.attack, "ATT", PitchVolt)
              RatingPill(activeTeam.midfield, "MID", ChampionsCyan)
              RatingPill(activeTeam.defense, "DEF", TrophyGold)
            }
          }

          // Right: Club / National Teams List
          Column(modifier = Modifier.weight(0.58f).fillMaxHeight()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FcChip("10 LEAGUES", showNationalTeams == 0, { showNationalTeams = 0 }, PitchVolt)
              FcChip("NATIONAL (${TeamCatalog.nationalTeams.size})", showNationalTeams == 1, { showNationalTeams = 1 }, TrophyGold)
            }
            Spacer(Modifier.height(6.dp))
            if (showNationalTeams == 0) {
              val leagues = TeamCatalog.clubs.map { it.league }.distinct().sorted()
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(leagues) { league ->
                  FcChip("$league • ${TeamCatalog.clubs.count { it.league == league }}", selectedLeague == league, { selectedLeague = league }, PitchVolt)
                }
              }
            }
            Spacer(Modifier.height(6.dp))
            val list = (if (showNationalTeams == 0) TeamCatalog.clubs.filter { it.league == selectedLeague } else TeamCatalog.nationalTeams).sortedBy { it.name }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              items(list, key = { it.id }) { team ->
                val isSelected = if (pickingHomeTeam == 1) config.homeTeamId == team.id else config.awayTeamId == team.id
                val accent = if (pickingHomeTeam == 1) PitchVolt else ChampionsCyan
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (isSelected) accent.copy(alpha = 0.16f) else StadiumCard)
                      .border(1.dp, if (isSelected) accent else StadiumBorder, RoundedCornerShape(10.dp))
                      .clickable {
                        onUpdate {
                          if (pickingHomeTeam == 1) {
                            it.copy(
                              homeTeamId = team.id,
                              homeStrikerId = TeamCatalog.defaultStriker(team).id,
                              homeKeeperId = TeamCatalog.defaultKeeper(team).id,
                              homeSubId = TeamCatalog.defaultSub(team).id,
                              stadiumId = team.defaultStadiumId,
                            )
                          } else {
                            it.copy(
                              awayTeamId = team.id,
                              awayStrikerId = TeamCatalog.defaultStriker(team).id,
                              awayKeeperId = TeamCatalog.defaultKeeper(team).id,
                            )
                          }
                        }
                      }
                      .padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  TeamCrest(team, size = 36.dp)
                  Spacer(Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(team.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BroadcastWhite)
                    Text("${team.league} • ${team.country} • ${team.rosterIds.size} players", fontSize = 10.sp, color = BroadcastMuted)
                  }
                  RatingPill(team.attack, "A", PitchVolt)
                  Spacer(Modifier.width(4.dp))
                  RatingPill(team.ovr, "OVR", TrophyGold)
                }
              }
            }
          }
        }
      }

      1 -> {
        // Lineup & Player Selection (supports Custom Match ANY player picker!)
        val roster =
          if (isCustomMode) PlayerCatalog.allPlayers
          else PlayerCatalog.playersForIds(homeTeam.rosterIds)
        Column(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp, vertical = 4.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("FORMATION:", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastSilver)
            Formation.entries.forEach { f ->
              FcChip(f.label, config.formation == f, { onUpdate { it.copy(formation = f) } }, ChampionsCyan)
            }
          }
          Spacer(Modifier.height(8.dp))
          LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(roster, key = { it.id }) { player ->
              val isStriker = config.homeStrikerId == player.id
              val isKeeper = config.homeKeeperId == player.id
              val isSub = config.homeSubId == player.id
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isStriker || isKeeper) StadiumCardHigh else StadiumCard)
                    .border(1.dp, if (isStriker) PitchVolt else if (isKeeper) ChampionsCyan else StadiumBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                PuppetPortrait(player, homeTeam.kitFor(config.homeKitType), size = 44.dp, facingRight = true)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text("#${player.number} ${player.name}", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BroadcastWhite)
                  Text("${player.position.label} • ${player.flag} • Special: ${player.specialAbility.title}", fontSize = 10.sp, color = Color(player.specialAbility.colorHex))
                }
                RatingPill(player.speed, "SPD", PitchVolt)
                Spacer(Modifier.width(4.dp))
                RatingPill(player.shooting, "SHO", TrophyGold)
                Spacer(Modifier.width(6.dp))
                FcChip("ST", isStriker, { onUpdate { it.copy(homeStrikerId = player.id) } }, PitchVolt)
                Spacer(Modifier.width(4.dp))
                FcChip("GK", isKeeper, { onUpdate { it.copy(homeKeeperId = player.id) } }, ChampionsCyan)
                Spacer(Modifier.width(4.dp))
                FcChip("SUB", isSub, { onUpdate { it.copy(homeSubId = player.id) } }, TrophyGold)
              }
            }
          }
        }
      }

      2 -> {
        // Stadium, Weather, Difficulty, Duration, Rules & Custom Physics Sliders
        LazyColumn(
          modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          item {
            Text("SELECT STADIUM", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PitchVolt)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(StadiumCatalog.allStadiums, key = { it.id }) { st ->
                val unlocked = unlockedStadiumIds.contains(st.id) || st.unlockCost == 0
                val selected = config.stadiumId == st.id
                Column(
                  modifier =
                    Modifier.width(148.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(if (selected) Color(st.accentHex).copy(alpha = 0.2f) else StadiumCard)
                      .border(1.5.dp, if (selected) Color(st.accentHex) else StadiumBorder, RoundedCornerShape(12.dp))
                      .clickable {
                        if (unlocked) onUpdate { it.copy(stadiumId = st.id) }
                        else onUnlockStadium(st.id)
                      }
                      .padding(10.dp),
                ) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(st.city.uppercase(), fontFamily = MonoFontFamily, fontSize = 9.sp, color = Color(st.accentHex))
                    if (!unlocked) Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TrophyGold, modifier = Modifier.size(14.dp))
                  }
                  Text(st.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = BroadcastWhite, maxLines = 1)
                  Text(
                    if (unlocked) "${st.capacity} seats" else "Unlock: ${st.unlockCost} Coins",
                    fontSize = 10.sp,
                    color = if (unlocked) BroadcastMuted else TrophyGold,
                  )
                }
              }
            }
          }

          item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Column(modifier = Modifier.weight(1f)) {
                Text("DIFFICULTY", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastSilver)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Difficulty.entries.forEach { d ->
                    FcChip(d.label, config.difficulty == d, { onUpdate { it.copy(difficulty = d) } }, TrophyGold)
                  }
                }
              }
              Column(modifier = Modifier.weight(1f)) {
                Text("FORMAT & DURATION", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastSilver)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  MatchFormat.entries.forEach { mf ->
                    FcChip(mf.label, config.format == mf, { onUpdate { it.copy(format = mf) } }, ChampionsCyan)
                  }
                  listOf(60, 90, 120).forEach { sec ->
                    FcChip("${sec}s", config.durationSec == sec, { onUpdate { it.copy(durationSec = sec) } }, PitchVolt)
                  }
                }
              }
            }
          }

          item {
            Text("WEATHER", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastSilver)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Weather.entries.forEach { w ->
                FcChip(w.label, config.weather == w, { onUpdate { it.copy(weather = w) } }, ChampionsCyan)
              }
            }
          }

          item {
            Text("GAME RULES", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastSilver)
            Spacer(Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(MatchRule.entries) { r ->
                FcChip(r.label, config.rule == r, { onUpdate { it.copy(rule = r) } }, PitchVolt)
              }
            }
          }

          if (isCustomMode) {
            item {
              Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(StadiumCard).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Ball Size: ${(config.ballScale * 100).toInt()}%", fontFamily = MonoFontFamily, fontSize = 11.sp, color = PitchVolt)
                  Slider(
                    value = config.ballScale,
                    onValueChange = { v -> onUpdate { it.copy(ballScale = v) } },
                    valueRange = 0.7f..1.7f,
                    colors = SliderDefaults.colors(thumbColor = PitchVolt, activeTrackColor = PitchVolt),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text("Goal Size: ${(config.goalScale * 100).toInt()}%", fontFamily = MonoFontFamily, fontSize = 11.sp, color = ChampionsCyan)
                  Slider(
                    value = config.goalScale,
                    onValueChange = { v -> onUpdate { it.copy(goalScale = v) } },
                    valueRange = 0.75f..1.35f,
                    colors = SliderDefaults.colors(thumbColor = ChampionsCyan, activeTrackColor = ChampionsCyan),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text("Speed: ${(config.speedScale * 100).toInt()}%", fontFamily = MonoFontFamily, fontSize = 11.sp, color = TrophyGold)
                  Slider(
                    value = config.speedScale,
                    onValueChange = { v -> onUpdate { it.copy(speedScale = v) } },
                    valueRange = 0.75f..1.45f,
                    colors = SliderDefaults.colors(thumbColor = TrophyGold, activeTrackColor = TrophyGold),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
