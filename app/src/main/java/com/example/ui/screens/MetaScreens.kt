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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.AchievementCatalog
import com.example.data.catalog.StadiumCatalog
import com.example.data.db.GameSettingsEntity
import com.example.data.db.MatchHistoryEntity
import com.example.data.db.PlayerProfileEntity
import com.example.data.model.Difficulty
import com.example.data.model.MatchFormat
import com.example.data.model.TrainingDrill
import com.example.data.model.TrophyRecord
import com.example.data.model.Weather
import com.example.ui.AppStrings
import com.example.ui.components.BroadcastTopBar
import com.example.ui.components.FcChip
import com.example.ui.components.FcPrimaryButton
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
fun TrainingHubScreen(
  bestScore: Int,
  onBack: () -> Unit,
  onStartDrill: (TrainingDrill) -> Unit,
) {
  val colors = listOf(PitchVolt, ChampionsCyan, TrophyGold, Color(0xFFD966FF), GoalCrimson)
  Column(
    modifier = Modifier.fillMaxSize().background(PitchVoid).windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    BroadcastTopBar(
      title = "Training Ground",
      subtitle = "Sharpen shooting, headers, curves & penalties • Best Score: $bestScore",
      onBack = onBack,
    )
    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      modifier = Modifier.fillMaxWidth().weight(1f).padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(TrainingDrill.entries) { drill ->
        val accent = colors[drill.ordinal % colors.size]
        Column(
          modifier =
            Modifier.height(146.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.22f), StadiumCard)))
              .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
              .clickable { onStartDrill(drill) }
              .padding(14.dp)
              .testTag("drill_${drill.name.lowercase()}"),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Icon(
              if (drill == TrainingDrill.PENALTY_SHOOTOUT) Icons.Filled.SportsSoccer else Icons.Filled.FitnessCenter,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(26.dp),
            )
            Text("${drill.durationSec}s", fontFamily = MonoFontFamily, fontSize = 11.sp, color = accent, fontWeight = FontWeight.Bold)
          }
          Column {
            Text(drill.title.uppercase(), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 19.sp, color = BroadcastWhite)
            Text(drill.subtitle, fontSize = 11.sp, color = BroadcastMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Text("START DRILL", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = accent)
          }
        }
      }
    }
  }
}

@Composable
fun TrophyRoomScreen(
  profile: PlayerProfileEntity,
  trophies: List<TrophyRecord>,
  history: List<MatchHistoryEntity>,
  onBack: () -> Unit,
  onUnlockStadium: (String) -> Unit,
) {
  val unlockedAch = profile.unlockedAchievements.split(",").filter { it.isNotBlank() }.toSet()
  val unlockedStadiums = profile.unlockedStadiumIds.split(",").filter { it.isNotBlank() }.toSet()
  val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_trophy_room_1798575734274) else null

  Box(modifier = Modifier.fillMaxSize().background(PitchVoid)) {
    AsyncImage(
      model = R.drawable.img_trophy_room_1798575734274,
      contentDescription = null,
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(modifier = Modifier.fillMaxSize().background(PitchVoid.copy(alpha = 0.78f)))

    Column(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
      BroadcastTopBar(
        title = "Trophy Room & Achievements",
        subtitle = "${profile.matchesWon}W • ${profile.matchesDrawn}D • ${profile.matchesLost}L • ${profile.goalsScored} Goals • ${trophies.size} Trophies",
        coins = profile.coins,
        onBack = onBack,
      )

      Row(modifier = Modifier.fillMaxWidth().weight(1f).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // Left: Trophies & Unlockable Stadiums
        LazyColumn(modifier = Modifier.weight(0.48f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            Text("TROPHY CABINET (${trophies.size})", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = TrophyGold)
          }
          if (trophies.isEmpty()) {
            item {
              Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(StadiumCard.copy(alpha = 0.9f)).border(1.dp, StadiumBorder, RoundedCornerShape(12.dp)).padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = BroadcastMuted, modifier = Modifier.size(32.dp))
                Text("No trophies yet. Win a Tournament, World Cup, or Career League!", fontSize = 11.sp, color = BroadcastMuted)
              }
            }
          } else {
            items(trophies, key = { it.id }) { t ->
              Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(StadiumCard.copy(alpha = 0.92f)).border(1.dp, TrophyGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                  Text(t.title, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = BroadcastWhite)
                  Text("${t.teamName} • ${t.seasonOrDate}", fontSize = 10.sp, color = TrophyGold)
                }
              }
            }
          }

          item {
            Spacer(Modifier.height(6.dp))
            Text("UNLOCKABLE STADIUMS", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ChampionsCyan)
          }
          items(StadiumCatalog.allStadiums.filter { it.unlockCost > 0 }, key = { it.id }) { st ->
            val owned = unlockedStadiums.contains(st.id)
            Row(
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(StadiumCard.copy(alpha = 0.92f)).border(1.dp, if (owned) PitchVolt else TrophyGold, RoundedCornerShape(10.dp)).padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(if (owned) Icons.Filled.CheckCircle else Icons.Filled.Lock, contentDescription = null, tint = if (owned) PitchVolt else TrophyGold, modifier = Modifier.size(22.dp))
              Spacer(Modifier.width(8.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(st.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BroadcastWhite)
                Text(st.city, fontSize = 10.sp, color = BroadcastMuted)
              }
              if (owned) {
                Text("UNLOCKED", fontFamily = MonoFontFamily, fontSize = 10.sp, color = PitchVolt, fontWeight = FontWeight.Bold)
              } else {
                FcChip("${st.unlockCost} COINS", false, { onUnlockStadium(st.id) }, TrophyGold)
              }
            }
          }
        }

        // Right: Achievements & Recent Match History
        LazyColumn(modifier = Modifier.weight(0.52f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            Text("ACHIEVEMENTS (${unlockedAch.size}/${AchievementCatalog.all.size})", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PitchVolt)
          }
          items(AchievementCatalog.all, key = { it.id }) { ach ->
            val done = unlockedAch.contains(ach.id)
            Row(
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (done) PitchVolt.copy(alpha = 0.14f) else StadiumCard.copy(alpha = 0.9f)).border(1.dp, if (done) PitchVolt else StadiumBorder, RoundedCornerShape(10.dp)).padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(if (done) Icons.Filled.Star else Icons.Filled.Lock, contentDescription = null, tint = if (done) PitchVolt else BroadcastMuted, modifier = Modifier.size(22.dp))
              Spacer(Modifier.width(8.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(ach.title, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BroadcastWhite)
                Text(ach.desc, fontSize = 10.sp, color = BroadcastMuted)
              }
              Text("+${ach.rewardCoins}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (done) PitchVolt else TrophyGold)
            }
          }
          if (history.isNotEmpty()) {
            item {
              Spacer(Modifier.height(6.dp))
              Text("RECENT MATCHES", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = BroadcastSilver)
            }
            items(history.take(5), key = { it.id }) { h ->
              Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(StadiumCard.copy(alpha = 0.88f)).padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(h.modeName, fontFamily = MonoFontFamily, fontSize = 10.sp, color = BroadcastMuted)
                Text("${h.homeTeamId.uppercase()} ${h.homeScore} - ${h.awayScore} ${h.awayTeamId.uppercase()}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = BroadcastWhite)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SettingsScreen(
  settings: GameSettingsEntity,
  onUpdate: ((GameSettingsEntity) -> GameSettingsEntity) -> Unit,
  onBack: () -> Unit,
  onResetAll: () -> Unit,
) {
  val context = LocalContext.current
  fun tr(key: String, fallback: String) = AppStrings.text(context, key, fallback)
  val languagePrefs = remember { context.getSharedPreferences("fc27_preferences", android.content.Context.MODE_PRIVATE) }
  var selectedLanguage by remember { mutableStateOf(languagePrefs.getString("app_language", "en") ?: "en") }
  var languageMenuExpanded by remember { mutableStateOf(false) }
  val languages = listOf(
    "fa" to "فارسی (ایران)", "en" to "English", "nl" to "Nederlands", "ar" to "العربية",
    "es" to "Español", "fr" to "Français", "de" to "Deutsch", "pt" to "Português",
    "tr" to "Türkçe", "it" to "Italiano", "ja" to "日本語", "zh" to "中文"
  )
  Column(
    modifier = Modifier.fillMaxSize().background(PitchVoid).windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    BroadcastTopBar(
      title = tr("settings", "Settings"),
      subtitle = "Audio, touch controls & saved data",
      onBack = onBack,
    )

    Row(modifier = Modifier.fillMaxWidth().weight(1f).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      // Left: Audio & Haptics
      Column(
        modifier = Modifier.weight(0.5f).fillMaxHeight().clip(RoundedCornerShape(14.dp)).background(StadiumCard).border(1.dp, StadiumBorder, RoundedCornerShape(14.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(tr("language", "LANGUAGE"), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = ChampionsCyan)
        Box {
          Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(StadiumCardHigh).clickable { languageMenuExpanded = true }.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(languages.firstOrNull { it.first == selectedLanguage }?.second ?: "English", color = BroadcastWhite, fontSize = 14.sp)
            Text("▼", color = PitchVolt)
          }
          DropdownMenu(expanded = languageMenuExpanded, onDismissRequest = { languageMenuExpanded = false }) {
            languages.forEach { (code, label) ->
              DropdownMenuItem(text = { Text(label) }, onClick = {
                selectedLanguage = code
                languagePrefs.edit().putString("app_language", code).apply()
                languageMenuExpanded = false
                (context as? Activity)?.recreate()
              })
            }
          }
        }
        Text(tr("audio_atmosphere", "AUDIO & ATMOSPHERE"), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = PitchVolt)
        ToggleRow(tr("sound_effects", "Sound Effects (Kicks & Whistle)"), settings.sfxEnabled) { v -> onUpdate { it.copy(sfxEnabled = v) } }
        ToggleRow(tr("stadium_crowd", "Stadium Crowd & Goal Roar"), settings.crowdEnabled) { v -> onUpdate { it.copy(crowdEnabled = v) } }
        ToggleRow(tr("haptic_feedback", "Haptic Vibration Feedback"), settings.hapticsEnabled) { v -> onUpdate { it.copy(hapticsEnabled = v) } }
        Column {
          Text("Master SFX Volume: ${(settings.sfxVolume * 100).toInt()}%", fontFamily = MonoFontFamily, fontSize = 11.sp, color = BroadcastSilver)
          Slider(
            value = settings.sfxVolume,
            onValueChange = { v -> onUpdate { it.copy(sfxVolume = v) } },
            colors = SliderDefaults.colors(thumbColor = PitchVolt, activeTrackColor = PitchVolt),
          )
        }
      }

      // Right: Gameplay Defaults & Controls Size
      Column(
        modifier = Modifier.weight(0.5f).fillMaxHeight().clip(RoundedCornerShape(14.dp)).background(StadiumCard).border(1.dp, StadiumBorder, RoundedCornerShape(14.dp)).padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(tr("gameplay_controls", "GAMEPLAY & CONTROLS"), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = ChampionsCyan)
          Text(tr("default_difficulty", "Default Difficulty"), fontSize = 11.sp, color = BroadcastMuted)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Difficulty.entries.forEach { d ->
              FcChip(d.label, settings.defaultDifficulty == d.name, { onUpdate { it.copy(defaultDifficulty = d.name) } }, TrophyGold)
            }
          }
          Text(tr("default_match_format", "Default Match Format"), fontSize = 11.sp, color = BroadcastMuted)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MatchFormat.entries.forEach { f ->
              FcChip(f.label, settings.matchFormat == f.name, { onUpdate { it.copy(matchFormat = f.name) } }, ChampionsCyan)
            }
          }
          Text(tr("default_weather", "Default Weather"), fontSize = 11.sp, color = BroadcastMuted)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(Weather.NIGHT, Weather.CLEAR, Weather.SUNSET, Weather.RAIN, Weather.SNOW).forEach { w ->
              FcChip(w.label, settings.defaultWeather == w.name, { onUpdate { it.copy(defaultWeather = w.name) } }, PitchVolt)
            }
          }
          Column {
            Text("Touch Button Size: ${(settings.controlsScale * 100).toInt()}%", fontFamily = MonoFontFamily, fontSize = 11.sp, color = BroadcastSilver)
            Slider(
              value = settings.controlsScale,
              onValueChange = { v -> onUpdate { it.copy(controlsScale = v) } },
              valueRange = 0.8f..1.3f,
              colors = SliderDefaults.colors(thumbColor = ChampionsCyan, activeTrackColor = ChampionsCyan),
            )
          }
        }

        FcPrimaryButton(
          text = "RESET ALL SAVED PROGRESS",
          icon = Icons.Filled.DeleteForever,
          containerColor = GoalCrimson,
          contentColor = BroadcastWhite,
          onClick = onResetAll,
          modifier = Modifier.fillMaxWidth().testTag("reset_all_btn"),
        )
      }
    }
  }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, fontSize = 13.sp, color = BroadcastWhite)
    Switch(
      checked = checked,
      onCheckedChange = onChange,
      colors = SwitchDefaults.colors(checkedThumbColor = PitchVoid, checkedTrackColor = PitchVolt),
    )
  }
}
