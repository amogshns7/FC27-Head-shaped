package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CrestShape
import com.example.data.model.FacialHair
import com.example.data.model.HairStyle
import com.example.data.model.Kit
import com.example.data.model.KitPattern
import com.example.data.model.Player
import com.example.data.model.Team
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.PitchVoid
import com.example.ui.theme.TrophyGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TeamCrest(
  team: Team,
  size: Dp = 44.dp,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = this.size.width
      val h = this.size.height
      val primary = Color(team.crestPrimaryHex)
      val secondary = Color(team.crestSecondaryHex)
      val accent = Color(team.crestAccentHex)

      val shapePath =
        Path().apply {
          when (team.crestShape) {
            CrestShape.CIRCLE -> {
              addOval(Rect(w * 0.08f, h * 0.08f, w * 0.92f, h * 0.92f))
            }
            CrestShape.SHIELD,
            CrestShape.BANNER -> {
              moveTo(w * 0.14f, h * 0.12f)
              lineTo(w * 0.86f, h * 0.12f)
              lineTo(w * 0.86f, h * 0.56f)
              quadraticTo(w * 0.82f, h * 0.82f, w * 0.5f, h * 0.94f)
              quadraticTo(w * 0.18f, h * 0.82f, w * 0.14f, h * 0.56f)
              close()
            }
            CrestShape.DIAMOND -> {
              moveTo(w * 0.5f, h * 0.06f)
              lineTo(w * 0.92f, h * 0.5f)
              lineTo(w * 0.5f, h * 0.94f)
              lineTo(w * 0.08f, h * 0.5f)
              close()
            }
            CrestShape.HEX -> {
              val cx = w / 2f
              val cy = h / 2f
              val r = w * 0.44f
              for (i in 0 until 6) {
                val angle = (i * 60.0 - 90.0) * PI / 180.0
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
              }
              close()
            }
          }
        }

      drawPath(shapePath, color = primary)
      clipPath(shapePath) {
        // Stylized crest split
        drawRect(
          color = secondary,
          topLeft = Offset(0f, h * 0.52f),
          size = Size(w, h * 0.5f),
        )
        drawLine(
          color = accent,
          start = Offset(0f, h * 0.52f),
          end = Offset(w, h * 0.52f),
          strokeWidth = h * 0.08f,
        )
      }
      drawPath(shapePath, color = accent, style = Stroke(width = w * 0.07f))
      drawPath(shapePath, color = PitchVoid.copy(alpha = 0.55f), style = Stroke(width = w * 0.025f))
    }
    Text(
      text = team.shortCode,
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.Black,
      fontSize = (size.value * 0.28f).sp,
      color = if (luminanceOf(team.crestPrimaryHex) > 0.65f) Color(0xFF0A111D) else Color.White,
      modifier = Modifier.padding(bottom = (size.value * 0.06f).dp),
    )
  }
}

private fun luminanceOf(hex: Long): Float {
  val r = ((hex shr 16) and 0xFF) / 255f
  val g = ((hex shr 8) and 0xFF) / 255f
  val b = (hex and 0xFF) / 255f
  return 0.299f * r + 0.587f * g + 0.114f * b
}

@Composable
fun KitJerseySwatch(
  kit: Kit,
  size: Dp = 44.dp,
  selected: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(10.dp))
        .background(Color(0xFF0D1420))
        .border(
          width = if (selected) 2.dp else 1.dp,
          color = if (selected) TrophyGold else Color(0xFF2B3A55),
          shape = RoundedCornerShape(10.dp),
        )
        .padding(4.dp)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = this.size.width
      val h = this.size.height
      val jersey =
        Path().apply {
          moveTo(w * 0.22f, h * 0.14f)
          lineTo(w * 0.36f, h * 0.10f)
          quadraticTo(w * 0.5f, h * 0.22f, w * 0.64f, h * 0.10f)
          lineTo(w * 0.78f, h * 0.14f)
          lineTo(w * 0.96f, h * 0.36f)
          lineTo(w * 0.80f, h * 0.48f)
          lineTo(w * 0.73f, h * 0.38f)
          lineTo(w * 0.73f, h * 0.92f)
          lineTo(w * 0.27f, h * 0.92f)
          lineTo(w * 0.27f, h * 0.38f)
          lineTo(w * 0.20f, h * 0.48f)
          lineTo(w * 0.04f, h * 0.36f)
          close()
        }
      drawPath(jersey, color = kit.primaryColor)
      clipPath(jersey) { drawKitPattern(kit, w, h) }
      drawPath(jersey, color = kit.accentColor.copy(alpha = 0.75f), style = Stroke(width = 1.6f))
    }
  }
}

fun DrawScope.drawKitPattern(kit: Kit, w: Float, h: Float) {
  when (kit.pattern) {
    KitPattern.SOLID -> Unit
    KitPattern.STRIPES -> {
      val stripeW = w / 7f
      for (i in 0 until 7 step 2) {
        drawRect(kit.secondaryColor, Offset(i * stripeW, 0f), Size(stripeW, h))
      }
    }
    KitPattern.HOOPS -> {
      val stripeH = h / 6f
      for (i in 0 until 6 step 2) {
        drawRect(kit.secondaryColor, Offset(0f, i * stripeH), Size(w, stripeH))
      }
    }
    KitPattern.HALF_SPLIT -> {
      drawRect(kit.secondaryColor, Offset(w * 0.5f, 0f), Size(w * 0.5f, h))
    }
    KitPattern.SASH -> {
      val path =
        Path().apply {
          moveTo(0f, h * 0.1f)
          lineTo(w * 0.30f, 0f)
          lineTo(w, h * 0.85f)
          lineTo(w * 0.72f, h)
          close()
        }
      drawPath(path, kit.secondaryColor)
    }
    KitPattern.CHEVRON -> {
      val path =
        Path().apply {
          moveTo(0f, h * 0.28f)
          lineTo(w * 0.5f, h * 0.56f)
          lineTo(w, h * 0.28f)
          lineTo(w, h * 0.46f)
          lineTo(w * 0.5f, h * 0.74f)
          lineTo(0f, h * 0.46f)
          close()
        }
      drawPath(path, kit.secondaryColor)
    }
  }
}

/** Expressive big-headed cartoon puppet portrait used in cards, lineups, and goal celebrations. */
@Composable
fun PuppetPortrait(
  player: Player,
  kit: Kit,
  size: Dp = 56.dp,
  facingRight: Boolean = true,
  expression: Int = 0, // 0=neutral, 1=happy, 2=determined, 3=surprised
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val cx = w / 2f
    val headCy = h * 0.47f
    val headR = w * 0.33f * player.appearance.headScale.coerceIn(0.9f, 1.12f)

    // Subtle jersey shoulders at bottom
    drawRoundRect(
      color = kit.primaryColor,
      topLeft = Offset(cx - w * 0.28f, h * 0.74f),
      size = Size(w * 0.56f, h * 0.26f),
      cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
    )
    drawRoundRect(
      color = Color(0xFF0A0F18),
      topLeft = Offset(cx - w * 0.28f, h * 0.74f),
      size = Size(w * 0.56f, h * 0.26f),
      cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
      style = Stroke(width = w * 0.032f),
    )

    drawPuppetHead(
      cx = cx,
      cy = headCy,
      radius = headR,
      player = player,
      facingRight = facingRight,
      expression = expression,
      outlineWidth = w * 0.042f,
    )
  }
}

/** Shared cartoon big-head drawing routine used by BOTH UI portraits and the 60fps MatchCanvas. */
fun DrawScope.drawPuppetHead(
  cx: Float,
  cy: Float,
  radius: Float,
  player: Player,
  facingRight: Boolean,
  expression: Int,
  outlineWidth: Float = 3.2f,
) {
  val dir = if (facingRight) 1f else -1f
  val skin = Color(player.appearance.skinToneHex)
  val skinShade =
    Color(
      red = (skin.red * 0.84f).coerceIn(0f, 1f),
      green = (skin.green * 0.82f).coerceIn(0f, 1f),
      blue = (skin.blue * 0.82f).coerceIn(0f, 1f),
    )
  val hairColor = Color(player.appearance.hairColorHex)
  val outline = Color(0xFF10151F)

  // Back ear
  val earX = cx - dir * radius * 0.92f
  drawCircle(skinShade, radius * 0.24f, Offset(earX, cy + radius * 0.08f))
  drawCircle(outline, radius * 0.24f, Offset(earX, cy + radius * 0.08f), style = Stroke(outlineWidth * 0.8f))

  // Back long hair (if ponytail or blonde long)
  if (player.appearance.hairStyle == HairStyle.BLONDE_LONG) {
    drawOval(
      color = hairColor,
      topLeft = Offset(cx - dir * radius * 1.18f - radius * 0.22f, cy - radius * 0.2f),
      size = Size(radius * 0.72f, radius * 1.2f),
    )
    drawOval(
      color = outline,
      topLeft = Offset(cx - dir * radius * 1.18f - radius * 0.22f, cy - radius * 0.2f),
      size = Size(radius * 0.72f, radius * 1.2f),
      style = Stroke(outlineWidth * 0.75f),
    )
  } else if (player.appearance.hairStyle == HairStyle.PONYTAIL) {
    drawOval(
      color = hairColor,
      topLeft = Offset(cx - dir * radius * 1.15f - radius * 0.2f, cy - radius * 0.45f),
      size = Size(radius * 0.52f, radius * 0.42f),
    )
  }

  // Head main shape (funny slightly oblong cartoon bean)
  val headBrush =
    Brush.radialGradient(
      colors = listOf(skin, skin, skinShade),
      center = Offset(cx + dir * radius * 0.2f, cy - radius * 0.25f),
      radius = radius * 1.45f,
    )
  drawOval(
    brush = headBrush,
    topLeft = Offset(cx - radius * 0.96f, cy - radius * 1.02f),
    size = Size(radius * 1.92f, radius * 2.04f),
  )

  // Hair styles on top of head
  when (player.appearance.hairStyle) {
    HairStyle.BALD -> {
      // Subtle glossy cartoon shine on bald head
      drawOval(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(cx - radius * 0.45f, cy - radius * 0.78f),
        size = Size(radius * 0.6f, radius * 0.28f),
      )
    }
    HairStyle.BUZZ -> {
      val path =
        Path().apply {
          moveTo(cx - radius * 0.88f, cy - radius * 0.25f)
          cubicTo(
            cx - radius * 0.88f, cy - radius * 1.08f,
            cx + radius * 0.88f, cy - radius * 1.08f,
            cx + radius * 0.88f, cy - radius * 0.25f,
          )
          lineTo(cx + radius * 0.72f, cy - radius * 0.48f)
          lineTo(cx - radius * 0.72f, cy - radius * 0.48f)
          close()
        }
      drawPath(path, hairColor.copy(alpha = 0.85f))
    }
    HairStyle.CURLY,
    HairStyle.AFRO -> {
      val puffs = if (player.appearance.hairStyle == HairStyle.AFRO) 7 else 5
      val puffR = if (player.appearance.hairStyle == HairStyle.AFRO) radius * 0.42f else radius * 0.30f
      for (i in 0 until puffs) {
        val t = (i.toFloat() / (puffs - 1)) * 2f - 1f
        val px = cx + t * radius * 0.72f
        val py = cy - radius * (0.86f - t * t * 0.24f)
        drawCircle(hairColor, puffR, Offset(px, py))
        drawCircle(outline, puffR, Offset(px, py), style = Stroke(outlineWidth * 0.55f))
      }
      drawOval(
        color = hairColor,
        topLeft = Offset(cx - radius * 0.88f, cy - radius * 1.02f),
        size = Size(radius * 1.76f, radius * 0.66f),
      )
    }
    HairStyle.SPIKY -> {
      val path =
        Path().apply {
          moveTo(cx - radius * 0.90f, cy - radius * 0.26f)
          lineTo(cx - radius * 0.78f, cy - radius * 1.18f)
          lineTo(cx - radius * 0.35f, cy - radius * 0.92f)
          lineTo(cx - radius * 0.08f, cy - radius * 1.38f)
          lineTo(cx + radius * 0.24f, cy - radius * 0.98f)
          lineTo(cx + radius * 0.58f, cy - radius * 1.24f)
          lineTo(cx + radius * 0.88f, cy - radius * 0.36f)
          quadraticTo(cx, cy - radius * 0.62f, cx - radius * 0.90f, cy - radius * 0.26f)
          close()
        }
      drawPath(path, hairColor)
      drawPath(path, outline, style = Stroke(outlineWidth * 0.8f))
    }
    HairStyle.BRAIDS -> {
      drawOval(
        color = hairColor,
        topLeft = Offset(cx - radius * 0.95f, cy - radius * 1.08f),
        size = Size(radius * 1.9f, radius * 0.72f),
      )
      for (i in -2..2) {
        val bx = cx - dir * radius * 0.22f + i * radius * 0.26f
        drawRoundRect(
          color = hairColor,
          topLeft = Offset(bx - radius * 0.08f, cy - radius * 0.98f),
          size = Size(radius * 0.16f, radius * 0.68f),
          cornerRadius = CornerRadius(radius * 0.08f, radius * 0.08f),
        )
      }
    }
    HairStyle.HEADBAND -> {
      val path =
        Path().apply {
          moveTo(cx - radius * 0.95f, cy - radius * 0.32f)
          cubicTo(
            cx - radius * 0.92f, cy - radius * 1.24f,
            cx + radius * 0.92f, cy - radius * 1.24f,
            cx + radius * 0.95f, cy - radius * 0.32f,
          )
          close()
        }
      drawPath(path, hairColor)
      drawPath(path, outline, style = Stroke(outlineWidth * 0.7f))
      // Crisp white headband
      drawLine(
        color = Color(0xFFF5F8FC),
        start = Offset(cx - radius * 0.92f, cy - radius * 0.38f),
        end = Offset(cx + radius * 0.92f, cy - radius * 0.38f),
        strokeWidth = radius * 0.16f,
        cap = StrokeCap.Round,
      )
    }
    else -> {
      val topLift = if (player.appearance.hairStyle == HairStyle.MESSY) 1.32f else 1.20f
      val path =
        Path().apply {
          moveTo(cx - radius * 0.94f, cy - radius * 0.22f)
          cubicTo(
            cx - radius * 0.96f, cy - radius * topLift,
            cx + radius * 0.96f, cy - radius * topLift,
            cx + radius * 0.94f, cy - radius * 0.26f,
          )
          // Stylized front fringe
          quadraticTo(
            cx + dir * radius * 0.4f, cy - radius * 0.62f,
            cx - dir * radius * 0.2f, cy - radius * 0.48f,
          )
          quadraticTo(cx - radius * 0.75f, cy - radius * 0.52f, cx - radius * 0.94f, cy - radius * 0.22f)
          close()
        }
      drawPath(path, hairColor)
      drawPath(path, outline, style = Stroke(outlineWidth * 0.7f))
    }
  }

  // Head crisp outer stroke
  drawOval(
    color = outline,
    topLeft = Offset(cx - radius * 0.96f, cy - radius * 1.02f),
    size = Size(radius * 1.92f, radius * 2.04f),
    style = Stroke(width = outlineWidth),
  )

  // Facial hair
  when (player.appearance.facialHair) {
    FacialHair.BEARD -> {
      drawArc(
        color = hairColor.copy(alpha = 0.95f),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = true,
        topLeft = Offset(cx - radius * 0.84f, cy - radius * 0.10f),
        size = Size(radius * 1.68f, radius * 1.12f),
      )
    }
    FacialHair.STUBBLE -> {
      drawArc(
        color = hairColor.copy(alpha = 0.36f),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = true,
        topLeft = Offset(cx - radius * 0.78f, cy + radius * 0.08f),
        size = Size(radius * 1.56f, radius * 0.9f),
      )
    }
    FacialHair.GOATEE -> {
      drawOval(
        color = hairColor,
        topLeft = Offset(cx + dir * radius * 0.05f - radius * 0.24f, cy + radius * 0.55f),
        size = Size(radius * 0.48f, radius * 0.38f),
      )
    }
    FacialHair.MUSTACHE -> {
      drawOval(
        color = hairColor,
        topLeft = Offset(cx + dir * radius * 0.14f - radius * 0.32f, cy + radius * 0.28f),
        size = Size(radius * 0.64f, radius * 0.18f),
      )
    }
    FacialHair.NONE -> Unit
  }

  // Funny oversized cartoon eyes shifted toward facing direction
  val eyeOffsetX = dir * radius * 0.22f
  val eyeY = cy - radius * 0.06f
  val eyeSep = radius * 0.32f
  val leftEyeX = cx + eyeOffsetX - eyeSep * 0.78f
  val rightEyeX = cx + eyeOffsetX + eyeSep * 0.78f
  val eyeR = radius * if (expression == 3) 0.25f else 0.22f

  drawCircle(Color.White, eyeR, Offset(leftEyeX, eyeY))
  drawCircle(Color.White, eyeR * 0.94f, Offset(rightEyeX, eyeY))
  drawCircle(outline, eyeR, Offset(leftEyeX, eyeY), style = Stroke(outlineWidth * 0.65f))
  drawCircle(outline, eyeR * 0.94f, Offset(rightEyeX, eyeY), style = Stroke(outlineWidth * 0.65f))

  val pupilShift = dir * eyeR * 0.32f
  drawCircle(Color(0xFF10151F), eyeR * 0.44f, Offset(leftEyeX + pupilShift, eyeY + eyeR * 0.06f))
  drawCircle(Color(0xFF10151F), eyeR * 0.42f, Offset(rightEyeX + pupilShift, eyeY + eyeR * 0.06f))
  // Eye sparkle
  drawCircle(Color.White, eyeR * 0.16f, Offset(leftEyeX + pupilShift - eyeR * 0.12f, eyeY - eyeR * 0.16f))
  drawCircle(Color.White, eyeR * 0.15f, Offset(rightEyeX + pupilShift - eyeR * 0.12f, eyeY - eyeR * 0.16f))

  // Expressive eyebrows
  val browStroke = radius * if (player.appearance.eyebrowThick) 0.13f else 0.08f
  val browSlant =
    when (expression) {
      2 -> radius * 0.10f // fiercely determined
      1 -> -radius * 0.06f // happy lift
      3 -> -radius * 0.11f // shocked high
      else -> radius * 0.03f
    }
  drawLine(
    color = hairColor,
    start = Offset(leftEyeX - eyeR * 0.9f, eyeY - eyeR * 1.15f - browSlant),
    end = Offset(leftEyeX + eyeR * 0.9f, eyeY - eyeR * 1.15f + browSlant),
    strokeWidth = browStroke,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = hairColor,
    start = Offset(rightEyeX - eyeR * 0.9f, eyeY - eyeR * 1.15f + browSlant),
    end = Offset(rightEyeX + eyeR * 0.9f, eyeY - eyeR * 1.15f - browSlant),
    strokeWidth = browStroke,
    cap = StrokeCap.Round,
  )

  // Cartoon nose
  drawOval(
    color = skinShade,
    topLeft = Offset(cx + eyeOffsetX - radius * 0.10f, cy + radius * 0.06f),
    size = Size(radius * 0.22f, radius * 0.17f),
  )

  // Expressive mouth
  val mouthCx = cx + eyeOffsetX
  val mouthCy = cy + radius * 0.44f
  when (expression) {
    1 -> { // Big toothy celebratory grin
      val smile =
        Path().apply {
          moveTo(mouthCx - radius * 0.34f, mouthCy - radius * 0.06f)
          quadraticTo(mouthCx, mouthCy + radius * 0.42f, mouthCx + radius * 0.34f, mouthCy - radius * 0.06f)
          close()
        }
      drawPath(smile, Color(0xFFFFFFFF))
      drawPath(smile, outline, style = Stroke(outlineWidth * 0.7f))
    }
    2 -> { // Shouting fierce kick face
      drawOval(
        color = Color(0xFF4A0D19),
        topLeft = Offset(mouthCx - radius * 0.24f, mouthCy - radius * 0.06f),
        size = Size(radius * 0.48f, radius * 0.30f),
      )
      drawRect(
        color = Color.White,
        topLeft = Offset(mouthCx - radius * 0.17f, mouthCy - radius * 0.02f),
        size = Size(radius * 0.34f, radius * 0.09f),
      )
      drawOval(
        color = outline,
        topLeft = Offset(mouthCx - radius * 0.24f, mouthCy - radius * 0.06f),
        size = Size(radius * 0.48f, radius * 0.30f),
        style = Stroke(outlineWidth * 0.6f),
      )
    }
    3 -> { // Surprised O-mouth when conceding
      drawCircle(Color(0xFF3E0D19), radius * 0.17f, Offset(mouthCx, mouthCy + radius * 0.05f))
      drawCircle(outline, radius * 0.17f, Offset(mouthCx, mouthCy + radius * 0.05f), style = Stroke(outlineWidth * 0.65f))
    }
    else -> { // Confident smirk
      val smirk =
        Path().apply {
          moveTo(mouthCx - radius * 0.26f, mouthCy)
          quadraticTo(mouthCx, mouthCy + radius * 0.22f, mouthCx + radius * 0.28f, mouthCy - radius * 0.04f)
        }
      drawPath(smirk, outline, style = Stroke(width = outlineWidth * 0.9f, cap = StrokeCap.Round))
    }
  }
}
