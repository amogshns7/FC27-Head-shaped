package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BroadcastMuted
import com.example.ui.theme.BroadcastSilver
import com.example.ui.theme.BroadcastWhite
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PitchVoid
import com.example.ui.theme.PitchVolt
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardHigh
import com.example.ui.theme.TrophyGold

@Composable
fun BroadcastTopBar(
  title: String,
  subtitle: String? = null,
  coins: Int? = null,
  onBack: () -> Unit,
  trailing: @Composable (() -> Unit)? = null,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .background(
          Brush.horizontalGradient(listOf(StadiumCard.copy(alpha = 0.94f), PitchVoid.copy(alpha = 0.85f)))
        )
        .border(width = 1.dp, color = StadiumBorder.copy(alpha = 0.6f))
        .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(onClick = onBack, modifier = Modifier.testTag("top_back_button")) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = "Back",
        tint = BroadcastWhite,
      )
    }
    Spacer(Modifier.width(4.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title.uppercase(),
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 22.sp,
        color = BroadcastWhite,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = BroadcastMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (coins != null) {
      CoinBadge(coins = coins)
      Spacer(Modifier.width(8.dp))
    }
    trailing?.invoke()
  }
}

@Composable
fun CoinBadge(coins: Int, modifier: Modifier = Modifier) {
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(50))
        .background(StadiumCardHigh)
        .border(1.dp, TrophyGold.copy(alpha = 0.5f), RoundedCornerShape(50))
        .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Filled.MonetizationOn,
      contentDescription = "Coins",
      tint = TrophyGold,
      modifier = Modifier.size(16.dp),
    )
    Spacer(Modifier.width(4.dp))
    Text(
      text = "%,d".format(coins),
      fontFamily = MonoFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      color = BroadcastWhite,
    )
  }
}

@Composable
fun RatingPill(ovr: Int, label: String? = null, accent: Color = PitchVolt) {
  Row(
    modifier =
      Modifier.clip(RoundedCornerShape(6.dp))
        .background(accent.copy(alpha = 0.16f))
        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
        .padding(horizontal = 6.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (label != null) {
      Text(
        text = "$label ",
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        color = BroadcastSilver,
      )
    }
    Text(
      text = ovr.toString(),
      fontFamily = MonoFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      color = accent,
    )
  }
}

@Composable
fun FcPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  containerColor: Color = PitchVolt,
  contentColor: Color = PitchVoid,
  enabled: Boolean = true,
) {
  Surface(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(12.dp),
    color = if (enabled) containerColor else StadiumCardHigh,
    contentColor = if (enabled) contentColor else BroadcastMuted,
    modifier = modifier.height(48.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (icon != null) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
      }
      Text(
        text = text.uppercase(),
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 17.sp,
        letterSpacing = 0.8.sp,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun FcChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  accent: Color = PitchVolt,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .background(if (selected) accent.copy(alpha = 0.2f) else StadiumCardHigh)
        .border(1.dp, if (selected) accent else StadiumBorder, RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      color = if (selected) accent else BroadcastSilver,
      maxLines = 1,
    )
  }
}

@Composable
fun LevelBadge(xp: Int, modifier: Modifier = Modifier) {
  val level = (xp / 500) + 1
  val progress = (xp % 500) / 500f
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(50))
        .background(StadiumCardHigh)
        .border(1.dp, PitchVolt.copy(alpha = 0.5f), RoundedCornerShape(50))
        .padding(start = 6.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.size(22.dp).clip(CircleShape).background(PitchVolt),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "$level",
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        color = PitchVoid,
      )
    }
    Spacer(Modifier.width(6.dp))
    Column {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Star, contentDescription = null, tint = PitchVolt, modifier = Modifier.size(10.dp))
        Spacer(Modifier.width(2.dp))
        Text("LVL $level", fontFamily = MonoFontFamily, fontSize = 9.sp, color = BroadcastWhite, fontWeight = FontWeight.Bold)
      }
      Box(
        modifier = Modifier.width(46.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(StadiumBorder)
      ) {
        Box(
          modifier = Modifier.fillMaxWidth(progress.coerceIn(0.08f, 1f)).height(4.dp).background(PitchVolt)
        )
      }
    }
  }
}
