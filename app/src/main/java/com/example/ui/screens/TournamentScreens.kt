package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.TeamCatalog
import com.example.data.model.CareerStanding
import com.example.data.model.CompetitionType
import com.example.data.model.TournamentMatch
import com.example.data.model.TournamentState
import com.example.ui.components.BroadcastTopBar
import com.example.ui.components.FcChip
import com.example.ui.components.FcPrimaryButton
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
fun TournamentHubScreen(
  presetType: CompetitionType?,
  activeTournament: TournamentState?,
  computeTable: (List<TournamentMatch>, List<String>) -> List<CareerStanding>,
  onBack: () -> Unit,
  onStartCompetition: (CompetitionType, String) -> Unit,
  onPlayNextMatch: () -> Unit,
  onSimNextMatch: () -> Unit,
  onNewTournament: () -> Unit,
) {
  var selectedType by remember(presetType) { mutableStateOf(presetType ?: CompetitionType.CHAMPIONS_LEAGUE) }
  val pool = if (selectedType.usesNationalTeams) TeamCatalog.nationalTeams else TeamCatalog.clubs
  var selectedTeamId by remember(selectedType) { mutableStateOf(pool.first().id) }

  Column(
    modifier = Modifier.fillMaxSize().background(PitchVoid).windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    BroadcastTopBar(
      title = activeTournament?.title ?: (presetType?.title ?: "Tournaments & Cups"),
      subtitle =
        if (activeTournament != null) "Stage: ${activeTournament.stage} • ${TeamCatalog.getById(activeTournament.userTeamId).name}"
        else "8 playable competitions with brackets, tables & trophies",
      onBack = onBack,
      trailing = {
        if (activeTournament != null) {
          Surface(onClick = onNewTournament, shape = RoundedCornerShape(8.dp), color = StadiumCardHigh) {
            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Refresh, contentDescription = "Reset", tint = BroadcastMuted, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("NEW CUP", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BroadcastMuted)
            }
          }
        }
      },
    )

    if (activeTournament == null) {
      // Competition Picker + Team Picker
      Column(modifier = Modifier.fillMaxWidth().weight(1f).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (presetType == null) {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CompetitionType.entries) { ct ->
              val sel = ct == selectedType
              Column(
                modifier =
                  Modifier.width(156.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (sel) Color(ct.accentHex).copy(alpha = 0.22f) else StadiumCard)
                    .border(1.5.dp, if (sel) Color(ct.accentHex) else StadiumBorder, RoundedCornerShape(12.dp))
                    .clickable { selectedType = ct }
                    .padding(10.dp),
              ) {
                Text(ct.shortTitle, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(ct.accentHex))
                Text(ct.title, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = BroadcastWhite, maxLines = 1)
                Text("${ct.teamCount} teams • ${if (ct.isLeagueOnly) "League" else "Knockout"}", fontSize = 10.sp, color = BroadcastMuted)
              }
            }
          }
        }

        Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          // Left Summary
          val team = TeamCatalog.getById(selectedTeamId)
          Column(
            modifier =
              Modifier.weight(0.38f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(StadiumCard)
                .border(1.dp, Color(selectedType.accentHex).copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(selectedType.accentHex), modifier = Modifier.size(44.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(selectedType.title.uppercase(), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, color = BroadcastWhite)
              Text(selectedType.subtitle, fontSize = 11.sp, color = BroadcastMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              TeamCrest(team, size = 38.dp)
              Text(team.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BroadcastWhite)
            }
            FcPrimaryButton(
              text = "ENTER ${selectedType.shortTitle}",
              containerColor = Color(selectedType.accentHex),
              icon = Icons.Filled.PlayArrow,
              onClick = { onStartCompetition(selectedType, selectedTeamId) },
              modifier = Modifier.fillMaxWidth().testTag("start_tournament_btn"),
            )
          }

          // Right Team Selection
          LazyColumn(modifier = Modifier.weight(0.62f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(pool, key = { it.id }) { t ->
              val sel = t.id == selectedTeamId
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) Color(selectedType.accentHex).copy(alpha = 0.16f) else StadiumCard)
                    .border(1.dp, if (sel) Color(selectedType.accentHex) else StadiumBorder, RoundedCornerShape(10.dp))
                    .clickable { selectedTeamId = t.id }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                TeamCrest(t, size = 34.dp)
                Spacer(Modifier.width(10.dp))
                Text(t.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BroadcastWhite, modifier = Modifier.weight(1f))
                RatingPill(t.ovr, "OVR", Color(selectedType.accentHex))
              }
            }
          }
        }
      }
    } else {
      // Active Tournament Bracket or League Table!
      val accent = Color(activeTournament.accentHex)
      val nextMatch = activeTournament.matches.firstOrNull { !it.played && (it.homeTeamId == activeTournament.userTeamId || it.awayTeamId == activeTournament.userTeamId) }

      Row(modifier = Modifier.fillMaxWidth().weight(1f).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // Left: Next Fixture / Champion Banner
        Column(
          modifier =
            Modifier.weight(0.42f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(16.dp))
              .background(StadiumCard)
              .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          if (activeTournament.stage == "COMPLETE") {
            val champ = activeTournament.championTeamId?.let { TeamCatalog.getById(it) }
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(64.dp))
            Text("TOURNAMENT COMPLETE", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 24.sp, color = TrophyGold)
            if (champ != null) {
              TeamCrest(champ, size = 48.dp)
              Text("${champ.name} ARE CHAMPIONS!", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = BroadcastWhite)
            }
            FcPrimaryButton("PLAY AGAIN", onNewTournament, Modifier.fillMaxWidth(), containerColor = accent)
          } else if (nextMatch == null) {
            Text("ELIMINATED", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 28.sp, color = GoalCrimson)
            Text("Your team bowed out of ${activeTournament.title}.", fontSize = 13.sp, color = BroadcastSilver)
            FcPrimaryButton("TRY AGAIN", onNewTournament, Modifier.fillMaxWidth(), containerColor = accent)
          } else {
            val h = TeamCatalog.getById(nextMatch.homeTeamId)
            val a = TeamCatalog.getById(nextMatch.awayTeamId)
            Text(nextMatch.roundName.uppercase(), fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = accent)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TeamCrest(h, size = 54.dp)
                Text(h.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = BroadcastWhite)
              }
              Text("VS", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 28.sp, color = accent)
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TeamCrest(a, size = 54.dp)
                Text(a.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = BroadcastWhite)
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FcPrimaryButton("PLAY", onPlayNextMatch, Modifier.weight(1f).testTag("tournament_play_btn"), containerColor = accent, icon = Icons.Filled.PlayArrow)
              FcPrimaryButton("SIM", onSimNextMatch, Modifier.weight(0.65f), containerColor = StadiumCardHigh, contentColor = BroadcastWhite, icon = Icons.Filled.FastForward)
            }
          }
        }

        // Right: League Table OR Bracket Matches
        LazyColumn(modifier = Modifier.weight(0.58f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          if (activeTournament.isLeagueOnly) {
            val table = computeTable(activeTournament.matches, activeTournament.teamIds)
            itemsIndexed(table, key = { _, s -> s.teamId }) { idx, s ->
              val t = TeamCatalog.getById(s.teamId)
              val isMine = s.teamId == activeTournament.userTeamId
              Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (isMine) accent.copy(alpha = 0.16f) else StadiumCard).border(1.dp, if (isMine) accent else StadiumBorder, RoundedCornerShape(10.dp)).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("${idx + 1}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = if (idx == 0) TrophyGold else BroadcastSilver, modifier = Modifier.width(24.dp))
                TeamCrest(t, size = 26.dp)
                Spacer(Modifier.width(8.dp))
                Text(t.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BroadcastWhite, modifier = Modifier.weight(1f))
                Text("W${s.won} D${s.drawn} L${s.lost}", fontFamily = MonoFontFamily, fontSize = 11.sp, color = BroadcastMuted, modifier = Modifier.padding(end = 10.dp))
                Text("${s.points} PTS", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PitchVolt)
              }
            }
          } else {
            items(activeTournament.matches, key = { it.id }) { m ->
              val h = TeamCatalog.getById(m.homeTeamId)
              val a = TeamCatalog.getById(m.awayTeamId)
              val involvesUser = m.homeTeamId == activeTournament.userTeamId || m.awayTeamId == activeTournament.userTeamId
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (involvesUser && !m.played) accent.copy(alpha = 0.16f) else StadiumCard)
                    .border(1.dp, if (involvesUser) accent else StadiumBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(m.roundName, fontFamily = MonoFontFamily, fontSize = 10.sp, color = accent, modifier = Modifier.width(96.dp))
                TeamCrest(h, size = 24.dp)
                Spacer(Modifier.width(6.dp))
                Text(h.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastWhite, modifier = Modifier.weight(1f))
                Text(
                  if (m.played) "${m.homeScore} - ${m.awayScore}" else "VS",
                  fontFamily = MonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = if (m.played) PitchVolt else BroadcastMuted,
                )
                Spacer(Modifier.width(10.dp))
                Text(a.shortCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BroadcastWhite)
                Spacer(Modifier.width(6.dp))
                TeamCrest(a, size = 24.dp)
              }
            }
          }
        }
      }
    }
  }
}
