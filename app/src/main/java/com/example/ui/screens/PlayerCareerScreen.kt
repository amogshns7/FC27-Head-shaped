package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.TeamCatalog
import com.example.data.model.PlayerCareerState
import com.example.ui.components.BroadcastTopBar
import com.example.ui.components.FcPrimaryButton
import com.example.ui.components.TeamCrest
import com.example.ui.theme.*

@Composable
fun PlayerCareerScreen(
  career: PlayerCareerState?,
  onBack: () -> Unit,
  onCreate: (String, String, String, String, Int, Int, Int, String, String, String, String) -> Unit,
  onPlayMatch: () -> Unit,
  onSimSeasonMatch: () -> Unit,
  onTrain: () -> Unit,
  onTransfer: (String) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var nation by remember { mutableStateOf("Germany") }
  var position by remember { mutableStateOf("FWD") }
  var clubId by remember { mutableStateOf("") }
  var hairstyle by remember { mutableStateOf("Short") }
  var shirt by remember { mutableStateOf("9") }
  var height by remember { mutableStateOf("178") }
  var weight by remember { mutableStateOf("72") }
  var foot by remember { mutableStateOf("Right") }
  var archetype by remember { mutableStateOf("Finisher") }
  var face by remember { mutableStateOf("Classic") }
  var tab by remember { mutableStateOf("OVERVIEW") }
  val club = TeamCatalog.getById(career?.clubId ?: clubId)
  val tabs = listOf("OVERVIEW", "CALENDAR", "OBJECTIVES", "INBOX", "NEWS")

  Column(Modifier.fillMaxSize().background(PitchVoid).windowInsetsPadding(WindowInsets.safeDrawing)) {
    BroadcastTopBar(title = "PLAYER CAREER", subtitle = "Your journey. Your shirt. Your legacy.", onBack = onBack)
    if (career == null) {
      Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CREATE YOUR PRO", color = PitchVolt, fontFamily = DisplayFontFamily, fontSize = 23.sp, fontWeight = FontWeight.Black)
        Text("Start at age 17 and build a career from your first contract.", color = BroadcastMuted)
        OutlinedTextField(name, { name = it }, label = { Text("Player name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(nation, { nation = it }, label = { Text("Nationality") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("POSITION", color = BroadcastMuted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("FWD", "MID", "DEF", "GK").forEach { p -> FilterChip(selected = position == p, onClick = { position = p }, label = { Text(p) }) } }
        Text("ARCHETYPE", color = BroadcastMuted, fontSize = 11.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("Finisher", "Playmaker", "Speedster", "Defender", "Goalkeeper").forEach { a -> FilterChip(selected = archetype == a, onClick = { archetype = a }, label = { Text(a) }) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(shirt, { shirt = it.filter(Char::isDigit).take(2) }, label = { Text("Shirt no.") }, singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(height, { height = it.filter(Char::isDigit).take(3) }, label = { Text("Height cm") }, singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(weight, { weight = it.filter(Char::isDigit).take(3) }, label = { Text("Weight kg") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        Text("PREFERRED FOOT", color = BroadcastMuted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Right", "Left").forEach { f -> FilterChip(selected = foot == f, onClick = { foot = f }, label = { Text(f) }) } }
        Text("HAIRSTYLE", color = BroadcastMuted, fontSize = 11.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("Short", "Long Wavy", "Curly", "Braids", "Fade", "Long Straight").forEach { h -> FilterChip(selected = hairstyle == h, onClick = { hairstyle = h }, label = { Text(h) }) } }
        Text("FACE PRESET", color = BroadcastMuted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("Classic", "Young", "Athletic", "Creative").forEach { f -> FilterChip(selected = face == f, onClick = { face = f }, label = { Text(f) }) } }
        Text("FOUR CLUBS WANT TO SIGN YOU", color = PitchVolt, fontWeight = FontWeight.Black)
        Text("Your first contract starts at a smaller club. Prove yourself to earn bigger offers.", color = BroadcastMuted, fontSize = 12.sp)
        TeamCatalog.clubs.filter { !it.isNational }.sortedBy { it.ovr }.take(4).forEach { team ->
          Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (clubId == team.id) PitchVolt.copy(alpha = .16f) else StadiumCard).border(1.dp, if (clubId == team.id) PitchVolt else StadiumBorder, RoundedCornerShape(10.dp)).clickable { clubId = team.id }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            TeamCrest(team, size = 38.dp); Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) { Text(team.name, color = BroadcastWhite, fontWeight = FontWeight.Bold); Text("FIRST CONTRACT • ${team.league} • ${team.country}", color = BroadcastMuted, fontSize = 10.sp) }
            Text("OVR ${team.ovr}", color = PitchVolt, fontWeight = FontWeight.Bold)
          }
        }
        FcPrimaryButton(if (clubId.isBlank()) "SELECT ONE OF THE FOUR OFFERS" else "ACCEPT OFFER • AGE 17", {
          if (clubId.isNotBlank()) onCreate(name, nation, position, clubId, shirt.toIntOrNull() ?: 9, height.toIntOrNull() ?: 178, weight.toIntOrNull() ?: 72, foot, archetype, face, hairstyle)
        }, Modifier.fillMaxWidth(), icon = Icons.Filled.PlayArrow)
      }
    } else {
      Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          tabs.forEach { item -> FilterChip(selected = tab == item, onClick = { tab = item }, label = { Text(item) }) }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(StadiumCard).border(1.dp, StadiumBorder, RoundedCornerShape(16.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            TeamCrest(club, size = 58.dp); Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
              Text(career.playerName, color = BroadcastWhite, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp)
              Text("${career.position} • ${career.nationality} • ${club.name}", color = BroadcastMuted)
              Text("AGE ${career.age}  •  #${career.shirtNumber}  •  ${career.archetype}", color = PitchVolt, fontWeight = FontWeight.Bold)
              Text("${career.heightCm} cm • ${career.weightKg} kg • ${career.preferredFoot} foot • ${career.hairstyle}", color = BroadcastMuted, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(career.overall.toString(), color = PitchVolt, fontSize = 30.sp, fontWeight = FontWeight.Black); Text("OVR", color = BroadcastMuted, fontSize = 10.sp) }
          }
          if (tab == "OVERVIEW") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
              StatCard("FORM", career.form.toString(), Modifier.weight(1f)); StatCard("MORALE", career.morale.toString(), Modifier.weight(1f)); StatCard("FITNESS", career.fitness.toString(), Modifier.weight(1f)); StatCard("COACH", career.managerTrust.toString(), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
              StatCard("MATCHES", career.appearances.toString(), Modifier.weight(1f)); StatCard("GOALS", career.goals.toString(), Modifier.weight(1f)); StatCard("ASSISTS", career.assists.toString(), Modifier.weight(1f)); StatCard("WAGE", "€${career.salaryK}K", Modifier.weight(1f))
            }
            Text("NEXT FIXTURE • WEEK ${career.calendarWeek}", color = PitchVolt, fontWeight = FontWeight.Black)
            Text(career.lastMatchSummary, color = BroadcastWhite)
            Text("LEAGUE • ${club.league}     POINTS ${career.leaguePoints}     POSITION ${career.leaguePosition}", color = BroadcastMuted, fontSize = 12.sp)
            Text("PLAYER DEVELOPMENT", color = PitchVolt, fontWeight = FontWeight.Black, fontSize = 18.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) { StatCard("PACE", career.pace.toString(), Modifier.weight(1f)); StatCard("SHOOTING", career.shooting.toString(), Modifier.weight(1f)); StatCard("PASSING", career.passing.toString(), Modifier.weight(1f)) }
            FcPrimaryButton("PLAY NEXT MATCH", onPlayMatch, Modifier.fillMaxWidth(), icon = Icons.Filled.PlayArrow)
            FcPrimaryButton("SIMULATE NEXT FIXTURE", onSimSeasonMatch, Modifier.fillMaxWidth(), containerColor = StadiumCardHigh, contentColor = PitchVolt)
            FcPrimaryButton("TRAIN PLAYER • ${career.trainingPoints} LEFT", onTrain, Modifier.fillMaxWidth(), icon = Icons.Filled.FitnessCenter, containerColor = StadiumCardHigh, contentColor = PitchVolt)
            Text("SEASON PROGRESS  •  ${career.simulatedMatches}/10 fixtures", color = BroadcastMuted)
            LinearProgressIndicator(progress = { career.simulatedMatches / 10f }, modifier = Modifier.fillMaxWidth())
          } else if (tab == "CALENDAR") {
            Text("SEASON CALENDAR", color = PitchVolt, fontWeight = FontWeight.Black, fontSize = 19.sp)
            repeat(10) { index -> Text("WEEK ${index + 1}   •   " + if (index < career.simulatedMatches) "PLAYED" else if (index + 1 == career.calendarWeek) "NEXT FIXTURE" else "UPCOMING", color = if (index < career.simulatedMatches) PitchVolt else BroadcastWhite, modifier = Modifier.fillMaxWidth().background(StadiumCard, RoundedCornerShape(8.dp)).padding(12.dp)) }
            FcPrimaryButton("SIMULATE NEXT FIXTURE", onSimSeasonMatch, Modifier.fillMaxWidth())
          } else if (tab == "OBJECTIVES") {
            Text("SEASON OBJECTIVES", color = PitchVolt, fontWeight = FontWeight.Black, fontSize = 19.sp)
            Text("• Earn the manager's trust: ${career.managerTrust}/100", color = BroadcastWhite)
            Text("• Improve your form: ${career.form}/100", color = BroadcastWhite)
            Text("• Contribute to the team: ${career.goals} goals • ${career.assists} assists", color = BroadcastWhite)
            Text("• Help the club climb the league table: ${career.leaguePoints} points", color = BroadcastWhite)
          } else if (tab == "INBOX") {
            Text("MANAGER & CLUB INBOX", color = PitchVolt, fontWeight = FontWeight.Black, fontSize = 19.sp)
            Text("Manager: Keep working hard in training and earn your place in the starting XI.", color = BroadcastWhite)
            Text("Contract: Current weekly wage €${career.salaryK}K. Contract discussions will unlock in a later career update.", color = BroadcastWhite)
            career.transferOffers.forEach { offer -> Row(Modifier.fillMaxWidth().background(StadiumCard, RoundedCornerShape(8.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) { Text(offer, Modifier.weight(1f), color = BroadcastWhite); TextButton(onClick = { onTransfer(offer) }) { Text("ACCEPT") } } }
          } else {
            Text("CAREER NEWS", color = PitchVolt, fontWeight = FontWeight.Black, fontSize = 19.sp)
            Text("${career.playerName} begins a new chapter at ${club.name}. The club and supporters are watching the young prospect's progress.", color = BroadcastWhite)
            Text("Latest result: ${career.lastMatchSummary}", color = BroadcastMuted)
          }
        }
      }
    }
  }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
  Column(modifier.clip(RoundedCornerShape(10.dp)).background(StadiumCard).padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, color = BroadcastWhite, fontWeight = FontWeight.Black, fontSize = 18.sp)
    Text(label, color = BroadcastMuted, fontSize = 9.sp)
  }
}
