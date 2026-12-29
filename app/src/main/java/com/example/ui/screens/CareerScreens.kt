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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.data.catalog.TeamCatalog
import com.example.data.model.CareerState
import com.example.data.model.Position
import com.example.ui.components.BroadcastTopBar
import com.example.ui.components.FcChip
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

@Composable
fun CareerSetupScreen(
  onBack: () -> Unit,
  onCreateCareer: (managerName: String, nation: String, avatarHex: Long, clubId: String) -> Unit,
) {
  var managerName by remember { mutableStateOf("Alex Rivera") }
  var nation by remember { mutableStateOf("Spain") }
  var selectedClubId by remember { mutableStateOf("real_madrid") }
  val clubs = TeamCatalog.clubs
  val selectedClub = TeamCatalog.getById(selectedClubId)

  Column(
    modifier = Modifier.fillMaxSize().background(PitchVoid).windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    BroadcastTopBar(
      title = "Create Manager Career",
      subtitle = "Build your dynasty across multiple seasons",
      onBack = onBack,
      trailing = {
        FcPrimaryButton(
          text = "SIGN CONTRACT",
          icon = Icons.Filled.PlayArrow,
          onClick = { onCreateCareer(managerName, nation, 0xFFB8FF2C, selectedClubId) },
          modifier = Modifier.testTag("start_career_btn"),
        )
      },
    )

    Row(
      modifier = Modifier.fillMaxWidth().weight(1f).padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(
        modifier =
          Modifier.weight(0.42f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .background(StadiumCard)
            .border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("MANAGER PROFILE", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = PitchVolt)
        OutlinedTextField(
          value = managerName,
          onValueChange = { managerName = it },
          label = { Text("Manager Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = nation,
          onValueChange = { nation = it },
          label = { Text("Nationality") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(4.dp))
        Row(
          modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(StadiumCardHigh).padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TeamCrest(selectedClub, size = 48.dp)
          Spacer(Modifier.width(10.dp))
          Column {
            Text(selectedClub.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = BroadcastWhite)
            Text("Transfer Budget: €${selectedClub.budgetM}M", fontFamily = MonoFontFamily, fontSize = 12.sp, color = PitchVolt)
            Text("Club OVR ${selectedClub.ovr} • ${selectedClub.stars}★ History", fontSize = 11.sp, color = TrophyGold)
          }
        }
      }

      Column(modifier = Modifier.weight(0.58f).fillMaxHeight()) {
        Text("SELECT YOUR CLUB", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = BroadcastSilver)
        Spacer(Modifier.height(6.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          items(clubs, key = { it.id }) { club ->
            val sel = club.id == selectedClubId
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (sel) PitchVolt.copy(alpha = 0.16f) else StadiumCard)
                  .border(1.dp, if (sel) PitchVolt else StadiumBorder, RoundedCornerShape(10.dp))
                  .clickable { selectedClubId = club.id }
                  .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              TeamCrest(club, size = 38.dp)
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(club.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BroadcastWhite)
                Text("Budget €${club.budgetM}M • ${club.country}", fontSize = 11.sp, color = BroadcastMuted)
              }
              RatingPill(club.ovr, "OVR", PitchVolt)
            }
          }
        }
      }
    }
  }
}

@Composable
fun CareerHubScreen(
  career: CareerState,
  onBack: () -> Unit,
  onPlayMatch: () -> Unit,
  onSimMatch: () -> Unit,
  onNextSeason: () -> Unit,
  onResetCareer: () -> Unit,
  onTrainPlayer: (String) -> Unit,
  onRenewContract: (String) -> Unit,
  onSetStarter: (strikerId: String?, keeperId: String?, subId: String?) -> Unit,
  onBuyPlayer: (String) -> Unit,
  onSellPlayer: (String) -> Unit,
) {
  var tab by remember { mutableIntStateOf(0) } // 0=Hub, 1=Squad & Training, 2=Transfers, 3=Table & Fixtures
  val myClub = TeamCatalog.getById(career.clubId)
  val nextFx = career.fixtures.firstOrNull { !it.played && (it.homeTeamId == career.clubId || it.awayTeamId == career.clubId) }
  val rank = career.standings.indexOfFirst { it.teamId == career.clubId }.takeIf { it >= 0 }?.plus(1) ?: 1
  val myStanding = career.standings.find { it.teamId == career.clubId }

  Column(
    modifier = Modifier.fillMaxSize().background(PitchVoid).windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    BroadcastTopBar(
      title = "${myClub.name} • S${career.season}",
      subtitle = "Coach ${career.managerName} • Budget €${career.budgetM}M • Rank #$rank • Morale ${career.morale}%",
      onBack = onBack,
      trailing = {
        Surface(onClick = onResetCareer, shape = RoundedCornerShape(8.dp), color = StadiumCardHigh) {
          Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Refresh, contentDescription = "New Career", tint = BroadcastMuted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("NEW", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BroadcastMuted)
          }
        }
      },
    )

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      listOf("CLUB HUB", "SQUAD & TRAINING", "TRANSFERS", "STANDINGS").forEachIndexed { idx, label ->
        FcChip(label, tab == idx, { tab = idx }, PitchVolt)
      }
    }

    when (tab) {
      0 -> {
        Row(
          modifier = Modifier.fillMaxWidth().weight(1f).padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Next Match Card
          Column(
            modifier =
              Modifier.weight(0.55f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(StadiumCard)
                .border(1.dp, PitchVolt.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            if (career.seasonComplete || nextFx == null) {
              Text("SEASON ${career.season} COMPLETE!", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 26.sp, color = TrophyGold)
              Text("Finished #$rank with ${myStanding?.points ?: 0} pts • Trophies: ${career.trophiesWon}", fontSize = 13.sp, color = BroadcastSilver)
              FcPrimaryButton("START SEASON ${career.season + 1}", onNextSeason, icon = Icons.Filled.EmojiEvents)
            } else {
              val isHome = nextFx.homeTeamId == career.clubId
              val opp = TeamCatalog.getById(if (isHome) nextFx.awayTeamId else nextFx.homeTeamId)
              Text("NEXT FIXTURE • WEEK ${nextFx.week}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PitchVolt)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  TeamCrest(myClub, size = 54.dp)
                  Text(myClub.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = BroadcastWhite)
                }
                Text("VS", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 30.sp, color = PitchVolt)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  TeamCrest(opp, size = 54.dp)
                  Text(opp.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = BroadcastWhite)
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FcPrimaryButton("PLAY MATCH", onPlayMatch, Modifier.weight(1f).testTag("career_play_match_btn"), icon = Icons.Filled.PlayArrow)
                FcPrimaryButton("QUICK SIM", onSimMatch, Modifier.weight(0.65f), icon = Icons.Filled.FastForward, containerColor = StadiumCardHigh, contentColor = ChampionsCyan)
              }
            }
          }

          // Objectives, Finance & Recent Transfers
          Column(modifier = Modifier.weight(0.45f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              StatTile("BUDGET", "€${career.budgetM}M", PitchVolt, Modifier.weight(1f))
              StatTile("RANK", "#$rank", TrophyGold, Modifier.weight(1f))
              StatTile("TROPHIES", "${career.trophiesWon}", ChampionsCyan, Modifier.weight(1f))
            }
            Column(
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(StadiumCard).border(1.dp, StadiumBorder, RoundedCornerShape(12.dp)).padding(12.dp)
            ) {
              Text("BOARD OBJECTIVE", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TrophyGold)
              val pts = myStanding?.points ?: 0
              Text("Reach ${career.objectivePoints} pts this season ($pts / ${career.objectivePoints})", fontSize = 12.sp, color = BroadcastWhite)
              Text("Weekly Training Drills Left: ${career.trainingSessionsLeft}", fontSize = 11.sp, color = PitchVolt)
            }
            Column(
              modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(12.dp)).background(StadiumCard).border(1.dp, StadiumBorder, RoundedCornerShape(12.dp)).padding(12.dp)
            ) {
              Text("TRANSFER ACTIVITY", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ChampionsCyan)
              Spacer(Modifier.height(4.dp))
              if (career.transfers.isEmpty()) {
                Text("No transfers yet. Visit the Transfers tab!", fontSize = 11.sp, color = BroadcastMuted)
              } else {
                career.transfers.take(3).forEach { tr ->
                  Text(
                    "${tr.type}: ${tr.playerName} (€${tr.amountM}M)",
                    fontSize = 11.sp,
                    color = if (tr.type == "BOUGHT") PitchVolt else TrophyGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      1 -> {
        // Squad, Development Training, Contracts & Starting Lineup
        val squad = PlayerCatalog.playersForIds(career.squadIds)
        Column(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp, vertical = 4.dp)) {
          Text(
            "TRAINING DRILLS LEFT THIS WEEK: ${career.trainingSessionsLeft}  •  Tap TRAIN to permanently boost +1 OVR",
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            color = PitchVolt,
          )
          Spacer(Modifier.height(6.dp))
          LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(squad, key = { it.id }) { p ->
              val boost = career.playerBoosts[p.id] ?: 0
              val years = career.playerContracts[p.id] ?: p.contractYears
              val isSt = career.startingStrikerId == p.id
              val isGk = career.startingKeeperId == p.id
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StadiumCard)
                    .border(1.dp, if (isSt) PitchVolt else if (isGk) ChampionsCyan else StadiumBorder, RoundedCornerShape(10.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                PuppetPortrait(p, myClub.homeKit, size = 40.dp)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text("${p.name} (${p.position.label})", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BroadcastWhite)
                  Text("Contract: ${years}y • Value: €${p.valueM}M", fontSize = 10.sp, color = BroadcastMuted)
                }
                RatingPill(p.ovr + boost, if (boost > 0) "+$boost" else "OVR", PitchVolt)
                Spacer(Modifier.width(6.dp))
                FcChip("ST", isSt, { onSetStarter(p.id, null, null) }, PitchVolt)
                Spacer(Modifier.width(4.dp))
                FcChip("GK", isGk, { onSetStarter(null, p.id, null) }, ChampionsCyan)
                Spacer(Modifier.width(6.dp))
                Surface(onClick = { onTrainPlayer(p.id) }, shape = RoundedCornerShape(8.dp), color = PitchVolt.copy(alpha = 0.2f)) {
                  Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.FitnessCenter, contentDescription = "Train", tint = PitchVolt, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("TRAIN", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PitchVolt)
                  }
                }
                Spacer(Modifier.width(4.dp))
                Surface(onClick = { onRenewContract(p.id) }, shape = RoundedCornerShape(8.dp), color = StadiumCardHigh) {
                  Text("RENEW", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TrophyGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                }
              }
            }
          }
        }
      }

      2 -> {
        // Transfer Market: Buy / Sell
        var marketMode by remember { mutableIntStateOf(0) } // 0=Buy, 1=Sell
        val targets =
          if (marketMode == 0) PlayerCatalog.allPlayers.filter { !career.squadIds.contains(it.id) }.sortedByDescending { it.ovr }
          else PlayerCatalog.playersForIds(career.squadIds)

        Column(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp, vertical = 4.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FcChip("BUY PLAYERS", marketMode == 0, { marketMode = 0 }, PitchVolt)
            FcChip("SELL SQUAD", marketMode == 1, { marketMode = 1 }, GoalCrimson)
            Spacer(Modifier.weight(1f))
            Text("AVAILABLE BUDGET: €${career.budgetM}M", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TrophyGold)
          }
          Spacer(Modifier.height(6.dp))
          LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(targets, key = { it.id }) { p ->
              val club = TeamCatalog.getById(p.clubId)
              val sellPrice = (p.valueM * 0.9f).toInt().coerceAtLeast(5)
              Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(StadiumCard).border(1.dp, StadiumBorder, RoundedCornerShape(10.dp)).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                PuppetPortrait(p, club.homeKit, size = 40.dp)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text("${p.name} • ${p.position.label}", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BroadcastWhite)
                  Text("${club.name} • ${p.specialAbility.title}", fontSize = 10.sp, color = BroadcastMuted)
                }
                RatingPill(p.ovr, "OVR", PitchVolt)
                Spacer(Modifier.width(8.dp))
                Surface(
                  onClick = { if (marketMode == 0) onBuyPlayer(p.id) else onSellPlayer(p.id) },
                  shape = RoundedCornerShape(8.dp),
                  color = if (marketMode == 0) PitchVolt else GoalCrimson,
                ) {
                  Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = PitchVoid, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                      if (marketMode == 0) "BUY €${p.valueM}M" else "SELL €$sellPrice M",
                      fontFamily = DisplayFontFamily,
                      fontWeight = FontWeight.Black,
                      fontSize = 12.sp,
                      color = if (marketMode == 0) PitchVoid else BroadcastWhite,
                    )
                  }
                }
              }
            }
          }
        }
      }

      3 -> {
        // League Standings Table
        LazyColumn(
          modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) {
              Text("#", fontFamily = MonoFontFamily, fontSize = 10.sp, color = BroadcastMuted, modifier = Modifier.width(24.dp))
              Text("CLUB", fontFamily = MonoFontFamily, fontSize = 10.sp, color = BroadcastMuted, modifier = Modifier.weight(1f))
              listOf("P", "W", "D", "L", "GD", "PTS").forEach {
                Text(it, fontFamily = MonoFontFamily, fontSize = 10.sp, color = BroadcastMuted, modifier = Modifier.width(34.dp))
              }
            }
          }
          itemsIndexed(career.standings, key = { _, s -> s.teamId }) { idx, s ->
            val t = TeamCatalog.getById(s.teamId)
            val isMine = s.teamId == career.clubId
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (isMine) PitchVolt.copy(alpha = 0.16f) else StadiumCard)
                  .border(1.dp, if (isMine) PitchVolt else StadiumBorder, RoundedCornerShape(8.dp))
                  .padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("${idx + 1}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (idx == 0) TrophyGold else BroadcastSilver, modifier = Modifier.width(24.dp))
              TeamCrest(t, size = 24.dp)
              Spacer(Modifier.width(8.dp))
              Text(t.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastWhite, modifier = Modifier.weight(1f))
              Text("${s.played}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = BroadcastSilver, modifier = Modifier.width(34.dp))
              Text("${s.won}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = PitchVolt, modifier = Modifier.width(34.dp))
              Text("${s.drawn}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = BroadcastMuted, modifier = Modifier.width(34.dp))
              Text("${s.lost}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = GoalCrimson, modifier = Modifier.width(34.dp))
              Text("${if (s.gd >= 0) "+" else ""}${s.gd}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = ChampionsCyan, modifier = Modifier.width(34.dp))
              Text("${s.points}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BroadcastWhite, modifier = Modifier.width(34.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.clip(RoundedCornerShape(10.dp)).background(StadiumCard).border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)).padding(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(label, fontFamily = MonoFontFamily, fontSize = 9.sp, color = BroadcastMuted)
    Text(value, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 19.sp, color = accent)
  }
}
