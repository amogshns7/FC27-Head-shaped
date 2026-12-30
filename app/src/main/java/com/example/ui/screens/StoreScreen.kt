package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppStrings
import com.example.ui.theme.BroadcastMuted
import com.example.ui.theme.BroadcastWhite
import com.example.ui.theme.ChampionsCyan
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.PitchVoid
import com.example.ui.theme.PitchVolt
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardHigh
import com.example.ui.theme.TrophyGold

@Composable
fun StoreScreen(coins: Int, onBack: () -> Unit) {
  val context = LocalContext.current
  fun tr(key: String, fallback: String) = AppStrings.text(context, key, fallback)

  Column(
    modifier = Modifier.fillMaxSize().background(PitchVoid).windowInsetsPadding(WindowInsets.safeDrawing).padding(18.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Surface(onClick = onBack, shape = RoundedCornerShape(50), color = StadiumCardHigh) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = BroadcastWhite)
          Spacer(Modifier.width(6.dp))
          Text("BACK", color = BroadcastWhite, fontWeight = FontWeight.Bold)
        }
      }
      Spacer(Modifier.width(14.dp))
      Text(tr("store_title", "Official Game Store"), color = PitchVolt, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp)
    }

    Row(
      modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(StadiumCard).border(1.dp, TrophyGold, RoundedCornerShape(14.dp)).padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(Modifier.weight(1f)) {
        Text(tr("store_balance", "Current balance"), color = BroadcastMuted, fontSize = 12.sp)
        Text("$coins COINS", color = TrophyGold, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 26.sp)
      }
      Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = TrophyGold)
    }

    Row(
      modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(ChampionsCyan.copy(alpha = 0.12f)).border(1.dp, ChampionsCyan, RoundedCornerShape(12.dp)).padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Filled.Lock, contentDescription = null, tint = ChampionsCyan)
      Spacer(Modifier.width(10.dp))
      Text(tr("store_online", "Go online to make purchases"), color = BroadcastWhite, fontWeight = FontWeight.Bold)
    }

    Column(
      modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(StadiumCard).border(1.dp, StadiumBorder, RoundedCornerShape(14.dp)).padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(tr("store_welcome", "Welcome reward: 50 coins after account verification"), color = PitchVolt, fontWeight = FontWeight.Bold)
      Text(tr("store_stage", "Stage reward: 100 coins after result verification"), color = TrophyGold, fontWeight = FontWeight.Bold)
      Text(tr("store_security", "Payments and coin balances must be verified by the server."), color = BroadcastMuted, fontSize = 11.sp)
    }

    Column(
      modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(StadiumCard).border(1.dp, StadiumBorder, RoundedCornerShape(14.dp)).padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(tr("store_kit", "Special kit set"), color = BroadcastWhite, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp)
      Text(tr("store_coming", "Pricing and checkout will activate with Bazaar integration"), color = BroadcastMuted, fontSize = 12.sp)
      Text("BAZAAR CHECKOUT • NOT CONNECTED", color = TrophyGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
  }
}
