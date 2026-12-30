package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Kit
import com.example.data.model.Stadium
import com.example.data.model.Weather
import com.example.ui.components.drawKitPattern
import com.example.ui.components.drawPuppetHead
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun MatchCanvas(
  engine: MatchEngine,
  stadium: Stadium,
  frameTick: Long,
  modifier: Modifier = Modifier,
) {
  val isSunset = stadium.useSunsetArt || engine.config.weather == Weather.SUNSET
  val bgRes = if (isSunset) R.drawable.img_stadium_sunset_1798575735560 else R.drawable.img_stadium_night_1798575734415
  val previewPainter = if (LocalInspectionMode.current) painterResource(bgRes) else null

  Box(modifier = modifier.fillMaxSize()) {
    // Generated stadium upper backdrop art loaded asynchronously with Coil 2
    AsyncImage(
      model = bgRes,
      contentDescription = null,
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
      // Read frameTick so Compose redraws smoothly each animation frame
      val _tick = frameTick
      val w = size.width
      val h = size.height
      if (w <= 0f || h <= 0f) return@Canvas

      // Scale world coords cleanly to fill viewport width/height without stretching puppets
      val scaleX = w / PitchWorld.WIDTH
      val scaleY = h / PitchWorld.HEIGHT
      val t = engine.worldClock

      val shakeX =
        if (engine.shakeTimer > 0f) sin(t * 95f) * engine.shakeMagnitude * (engine.shakeTimer * 3f).coerceAtMost(1f)
        else 0f
      val shakeY =
        if (engine.shakeTimer > 0f) cos(t * 112f) * engine.shakeMagnitude * 0.7f * (engine.shakeTimer * 3f).coerceAtMost(1f)
        else 0f

      withTransform({
        translate(shakeX * scaleX, shakeY * scaleY)
        scale(scaleX, scaleY, pivot = Offset.Zero)
      }) {
        // Subtle sky atmosphere overlay matching weather & stadium
        drawAtmosphereOverlay(stadium, engine.config.weather, t)

        // Diagonal floodlight beams
        drawFloodlights(stadium, engine.config.weather, t)

        // Animated spectators grandstand
        drawCrowdStands(stadium, t, celebrating = engine.phase == MatchPhase.GOAL_CELEBRATION)

        // Scrolling LED advertising boards
        drawAdBoards(stadium, t)

        // Jogging cartoon referee near touchline
        drawReferee(engine.ball.x, t, celebrating = engine.phase == MatchPhase.GOAL_CELEBRATION)

        // Detailed striped grass pitch & chalk markings
        drawPitch(stadium, engine.config.weather, t)

        // Back net halves (drawn behind players/ball)
        drawGoalBackNet(isLeft = true, topY = engine.goalTopY, ripple = engine.leftNetRipple, t = t)
        drawGoalBackNet(isLeft = false, topY = engine.goalTopY, ripple = engine.rightNetRipple, t = t)

        // Training drill target rings or dummy walls
        drawTrainingElements(engine, t)

        // Ground shadows
        engine.allActors.forEach { if (it.x > -50f) drawActorShadow(it) }
        drawBallShadow(engine.ball)

        // Animated big-headed puppet players
        val homeKit = engine.homeTeam.kitFor(engine.config.homeKitType)
        val awayKit = engine.awayTeam.kitFor(engine.config.awayKitType)
        engine.allActors.forEach { actor ->
          if (actor.x > -50f) {
            drawPuppetActor(
              actor = actor,
              kit = if (actor.isHome) homeKit else awayKit,
              showActiveArrow = actor === engine.homeStriker,
              specialCharge = if (actor.isHome) engine.homeSpecialCharge else engine.awaySpecialCharge,
              t = t,
            )
          }
        }

        // Charge power arc above user striker while holding SHOOT
        if (engine.shootCharge > 0.05f) {
          drawChargeArc(engine.homeStriker, engine.shootCharge)
        }

        // Football with trail & spin
        drawSoccerBall(engine.ball, t)

        // Front goal posts & crossbars (drawn over ball when ball enters net!)
        drawGoalPosts(isLeft = true, topY = engine.goalTopY)
        drawGoalPosts(isLeft = false, topY = engine.goalTopY)

        // Impact & confetti particles
        drawParticles(engine.particles)

        // Weather overlay (Rain / Snow)
        drawWeatherParticles(engine.config.weather, t)
      }
    }
  }
}

private fun DrawScope.drawAtmosphereOverlay(stadium: Stadium, weather: Weather, t: Float) {
  val topTint =
    when (weather) {
      Weather.CLEAR -> Color(0xFF1D4ED8).copy(alpha = 0.25f)
      Weather.SUNSET -> Color(0xFFFB7185).copy(alpha = 0.16f)
      Weather.RAIN -> Color(0xFF0F172A).copy(alpha = 0.56f)
      Weather.SNOW -> Color(0xFF93C5FD).copy(alpha = 0.22f)
      Weather.NIGHT -> Color(stadium.skyTopHex).copy(alpha = 0.36f)
    }
  drawRect(
    brush =
      Brush.verticalGradient(
        colors = listOf(topTint, Color(stadium.skyBottomHex).copy(alpha = 0.35f)),
        startY = 0f,
        endY = 390f,
      ),
    size = Size(PitchWorld.WIDTH, 390f),
  )
}

private fun DrawScope.drawFloodlights(stadium: Stadium, weather: Weather, t: Float) {
  if (weather == Weather.CLEAR) return
  val accent = Color(stadium.accentHex)
  val pulse = 0.09f + sin(t * 1.4f) * 0.02f
  val leftBeam =
    Path().apply {
      moveTo(90f, 0f)
      lineTo(150f, 0f)
      lineTo(440f, PitchWorld.GROUND_Y)
      lineTo(220f, PitchWorld.GROUND_Y)
      close()
    }
  val rightBeam =
    Path().apply {
      moveTo(850f, 0f)
      lineTo(910f, 0f)
      lineTo(780f, PitchWorld.GROUND_Y)
      lineTo(560f, PitchWorld.GROUND_Y)
      close()
    }
  drawPath(leftBeam, Brush.verticalGradient(listOf(accent.copy(alpha = pulse + 0.06f), Color.Transparent)))
  drawPath(rightBeam, Brush.verticalGradient(listOf(Color.White.copy(alpha = pulse + 0.04f), Color.Transparent)))
}

private fun DrawScope.drawCrowdStands(stadium: Stadium, t: Float, celebrating: Boolean) {
  // Lower stadium concrete bowl behind crowd
  drawRect(
    brush = Brush.verticalGradient(listOf(Color(0xFF0A101B).copy(alpha = 0.72f), Color(0xFF161F2E))),
    topLeft = Offset(0f, 228f),
    size = Size(PitchWorld.WIDTH, 166f),
  )

  val c1 = Color(stadium.crowdPrimaryHex)
  val c2 = Color(stadium.crowdSecondaryHex)
  val c3 = Color(stadium.accentHex)
  val rng = Random(2027)
  val rows = 6
  val cols = 48

  for (r in 0 until rows) {
    val rowY = 248f + r * 22f
    val rowScale = 0.78f + r * 0.06f
    for (c in 0 until cols) {
      val cx = 12f + c * (PitchWorld.WIDTH - 24f) / (cols - 1)
      val wavePhase = sin(t * (if (celebrating) 11f else 2.2f) - c * 0.34f + r * 0.5f)
      val jumpY = if (celebrating) -kotlin.math.abs(wavePhase) * 10f else (wavePhase.coerceAtLeast(0f) * 3.5f * -1f)
      val colorChoice = rng.nextInt(5)
      val shirt =
        when (colorChoice) {
          0 -> c1
          1 -> c2
          2 -> c3
          3 -> Color(0xFF334155)
          else -> Color(0xFF64748B)
        }
      val headColor = if (colorChoice % 2 == 0) Color(0xFFE7BA96) else Color(0xFF9E6B47)

      // Body bob
      drawRoundRect(
        color = shirt.copy(alpha = 0.88f),
        topLeft = Offset(cx - 5f * rowScale, rowY + jumpY),
        size = Size(10f * rowScale, 12f * rowScale),
        cornerRadius = CornerRadius(3f, 3f),
      )
      // Head dot
      drawCircle(
        color = headColor.copy(alpha = 0.92f),
        radius = 4.1f * rowScale,
        center = Offset(cx, rowY - 3.5f * rowScale + jumpY),
      )
      // Occasional waving flag
      if (c % 11 == 0 && r % 2 == 0) {
        val flagSwing = sin(t * 4.5f + c) * 6f
        drawLine(Color.White.copy(alpha = 0.7f), Offset(cx + 4f, rowY + jumpY), Offset(cx + 8f + flagSwing, rowY - 18f + jumpY), 1.6f)
        drawRect(
          color = if (c % 22 == 0) c1 else c3,
          topLeft = Offset(cx + 8f + flagSwing, rowY - 18f + jumpY),
          size = Size(10f, 6f),
        )
      }
    }
  }
  // Tier divider rails
  drawLine(Color.White.copy(alpha = 0.14f), Offset(0f, 294f), Offset(PitchWorld.WIDTH, 294f), 2f)
  drawLine(Color.White.copy(alpha = 0.14f), Offset(0f, 342f), Offset(PitchWorld.WIDTH, 342f), 2f)
}

private fun DrawScope.drawAdBoards(stadium: Stadium, t: Float) {
  val boardY = 392f
  val boardH = 26f
  val base = Color(stadium.boardHex)
  val accent = Color(stadium.accentHex)
  drawRect(base, Offset(0f, boardY), Size(PitchWorld.WIDTH, boardH))

  val segW = 140f
  val scroll = (t * 42f) % (segW * 2f)
  clipRect(0f, boardY, PitchWorld.WIDTH, boardY + boardH) {
    for (i in -2..9) {
      val sx = i * segW - scroll
      val isLit = i % 2 == 0
      drawRect(
        color = if (isLit) accent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
        topLeft = Offset(sx + 4f, boardY + 3f),
        size = Size(segW - 8f, boardH - 6f),
      )
      drawRect(
        color = if (isLit) accent else Color.White.copy(alpha = 0.35f),
        topLeft = Offset(sx + 16f, boardY + 10f),
        size = Size(segW - 56f, 6f),
      )
    }
  }
  drawLine(accent.copy(alpha = 0.7f), Offset(0f, boardY), Offset(PitchWorld.WIDTH, boardY), 2f)
  drawLine(Color(0xFF0A0F1A), Offset(0f, boardY + boardH), Offset(PitchWorld.WIDTH, boardY + boardH), 3f)
}

private fun DrawScope.drawReferee(ballX: Float, t: Float, celebrating: Boolean) {
  val refX = (ballX * 0.45f + PitchWorld.WIDTH * 0.275f).coerceIn(240f, 760f)
  val refY = 424f
  val armWave = if (celebrating) -12f - sin(t * 14f) * 5f else 0f
  // Ref shirt (volt/black)
  drawRoundRect(Color(0xFF111827), Offset(refX - 6f, refY - 18f), Size(12f, 16f), CornerRadius(3f, 3f))
  drawRect(Color(0xFFB8FF2C), Offset(refX - 5f, refY - 17f), Size(10f, 11f))
  drawCircle(Color(0xFFE7B992), 6f, Offset(refX, refY - 24f))
  // Raised arm
  drawLine(Color(0xFFB8FF2C), Offset(refX + 5f, refY - 14f), Offset(refX + 12f, refY - 16f + armWave), 3f, StrokeCap.Round)
}

private fun DrawScope.drawPitch(stadium: Stadium, weather: Weather, t: Float) {
  val turfTop = 418f
  val turfH = PitchWorld.HEIGHT - turfTop
  val grassL = if (weather == Weather.SNOW) Color(0xFF478A6A) else Color(stadium.grassLightHex)
  val grassD = if (weather == Weather.SNOW) Color(0xFF3A7358) else Color(stadium.grassDarkHex)

  // Mowed grass perspective stripes
  val stripes = 14
  val sw = PitchWorld.WIDTH / stripes
  for (i in 0 until stripes) {
    drawRect(
      color = if (i % 2 == 0) grassL else grassD,
      topLeft = Offset(i * sw, turfTop),
      size = Size(sw + 1f, turfH),
    )
  }

  // Soft directional lighting and subtle turf texture add depth without heavy assets.
  drawRect(
    brush = Brush.verticalGradient(
      colors = listOf(Color.White.copy(alpha = 0.075f), Color.Transparent, Color.Black.copy(alpha = 0.16f)),
      startY = turfTop,
      endY = PitchWorld.HEIGHT,
    ),
    topLeft = Offset.Zero,
    size = Size(PitchWorld.WIDTH, PitchWorld.HEIGHT),
  )
  for (i in 0 until 84) {
    val x = (i * 47f) % PitchWorld.WIDTH
    val y = turfTop + ((i * 31f) % turfH)
    val alpha = 0.035f + (i % 3) * 0.012f
    drawLine(
      color = Color.White.copy(alpha = alpha),
      start = Offset(x, y),
      end = Offset(x + 18f, y - 2f),
      strokeWidth = 1.1f,
    )
  }

  // Deep grass apron below play line
  drawRect(
    brush = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0f), Color.Black.copy(alpha = 0.48f))),
    topLeft = Offset(0f, PitchWorld.GROUND_Y - 10f),
    size = Size(PitchWorld.WIDTH, PitchWorld.HEIGHT - PitchWorld.GROUND_Y + 10f),
  )

  // Full, crisp pitch geometry with soft painted edges.
  val chalk = Color.White.copy(alpha = 0.82f)
  val midX = PitchWorld.WIDTH / 2f
  drawLine(chalk, Offset(0f, PitchWorld.GROUND_Y), Offset(PitchWorld.WIDTH, PitchWorld.GROUND_Y), 3.2f)
  drawLine(chalk, Offset(midX, turfTop + 4f), Offset(midX, PitchWorld.HEIGHT), 2.5f)
  drawOval(chalk, Offset(midX - 54f, PitchWorld.GROUND_Y - 12f), Size(108f, 24f), style = Stroke(2.4f))
  drawCircle(chalk, 5f, Offset(midX, PitchWorld.GROUND_Y))

  // Penalty areas and six-yard boxes, scaled to the game's side-on pitch.
  val boxTop = turfTop + 5f
  val boxBottom = PitchWorld.GROUND_Y
  drawRect(chalk, Offset(0f, boxTop), Size(214f, boxBottom - boxTop), style = Stroke(2.5f))
  drawRect(chalk, Offset(0f, boxTop + 42f), Size(92f, boxBottom - boxTop - 42f), style = Stroke(2.2f))
  drawRect(chalk, Offset(PitchWorld.WIDTH - 214f, boxTop), Size(214f, boxBottom - boxTop), style = Stroke(2.5f))
  drawRect(chalk, Offset(PitchWorld.WIDTH - 92f, boxTop + 42f), Size(92f, boxBottom - boxTop - 42f), style = Stroke(2.2f))

  // Goal-line ticks and penalty marks.
  drawLine(chalk, Offset(PitchWorld.LEFT_POST_X, turfTop + 6f), Offset(PitchWorld.LEFT_POST_X, PitchWorld.GROUND_Y + 18f), 3f)
  drawLine(chalk, Offset(PitchWorld.RIGHT_POST_X, turfTop + 6f), Offset(PitchWorld.RIGHT_POST_X, PitchWorld.GROUND_Y + 18f), 3f)
  drawCircle(chalk, 4f, Offset(290f, PitchWorld.GROUND_Y))
  drawCircle(chalk, 4f, Offset(710f, PitchWorld.GROUND_Y))

  // Fluttering corner flags follow the same frame clock as the match.
  val sway = sin(t * 4.75f) * 6f
  drawCornerFlag(PitchWorld.LEFT_POST_X - 4f, PitchWorld.GROUND_Y, sway, Color(stadium.accentHex))
  drawCornerFlag(PitchWorld.RIGHT_POST_X + 4f, PitchWorld.GROUND_Y, -sway, Color(stadium.accentHex))
}

private fun DrawScope.drawCornerFlag(x: Float, y: Float, sway: Float, color: Color) {
  drawLine(Color.White, Offset(x, y), Offset(x, y - 42f), 2.4f)
  val flag =
    Path().apply {
      moveTo(x, y - 42f)
      lineTo(x + 18f + sway, y - 35f)
      lineTo(x, y - 28f)
      close()
    }
  drawPath(flag, color)
}

private fun DrawScope.drawGoalBackNet(isLeft: Boolean, topY: Float, ripple: Float, t: Float) {
  val postX = if (isLeft) PitchWorld.LEFT_POST_X else PitchWorld.RIGHT_POST_X
  val backX = if (isLeft) postX - PitchWorld.GOAL_DEPTH else postX + PitchWorld.GOAL_DEPTH
  val netColor = Color.White.copy(alpha = 0.58f)
  val bgFill = Color.White.copy(alpha = 0.08f)

  val leftX = minOf(postX, backX)
  val rightX = maxOf(postX, backX)
  val h = PitchWorld.GROUND_Y - topY

  drawRect(bgFill, Offset(leftX, topY), Size(rightX - leftX, h))

  // Horizontal rippled mesh lines
  val hLines = 8
  for (i in 0..hLines) {
    val ly = topY + i * (h / hLines)
    val bulge = sin(t * 28f + i * 1.1f) * ripple * 11f * (if (isLeft) -1f else 1f)
    val path =
      Path().apply {
        moveTo(postX, ly)
        quadraticTo((postX + backX) / 2f + bulge, ly + bulge * 0.2f, backX + bulge * 0.7f, ly)
      }
    drawPath(path, netColor, style = Stroke(1.3f))
  }
  // Vertical rippled mesh lines
  val vLines = 5
  for (i in 0..vLines) {
    val lx = leftX + i * ((rightX - leftX) / vLines)
    val bulge = sin(t * 24f + i * 0.9f) * ripple * 8f * (if (isLeft) -1f else 1f)
    val path =
      Path().apply {
        moveTo(lx, topY)
        quadraticTo(lx + bulge, (topY + PitchWorld.GROUND_Y) / 2f, lx, PitchWorld.GROUND_Y)
      }
    drawPath(path, netColor, style = Stroke(1.3f))
  }
}

private fun DrawScope.drawGoalPosts(isLeft: Boolean, topY: Float) {
  val postX = if (isLeft) PitchWorld.LEFT_POST_X else PitchWorld.RIGHT_POST_X
  val backX = if (isLeft) postX - PitchWorld.GOAL_DEPTH else postX + PitchWorld.GOAL_DEPTH

  // Support diagonal bar
  drawLine(Color(0xFF94A3B8), Offset(postX, topY), Offset(backX, topY), 5f, StrokeCap.Round)
  drawLine(Color(0xFF94A3B8), Offset(backX, topY), Offset(backX, PitchWorld.GROUND_Y), 5f, StrokeCap.Round)

  // Crisp glossy white front post & crossbar
  drawLine(Color(0xFF0F172A), Offset(postX, topY), Offset(postX, PitchWorld.GROUND_Y), 11f, StrokeCap.Round)
  drawLine(Color(0xFFF8FAFC), Offset(postX, topY), Offset(postX, PitchWorld.GROUND_Y), 7.5f, StrokeCap.Round)
  drawCircle(Color(0xFFB8FF2C), 5f, Offset(postX, topY))
}

private fun DrawScope.drawTrainingElements(engine: MatchEngine, t: Float) {
  // Glowing shooting targets
  for (target in engine.targets) {
    if (!target.alive) continue
    val pulse = 1f + sin(t * 6f + target.id) * 0.08f
    val r = target.radius * pulse
    drawCircle(Color(0xFFB8FF2C).copy(alpha = 0.25f), r * 1.35f, Offset(target.x, target.y))
    drawCircle(Color(0xFFFF3358), r, Offset(target.x, target.y))
    drawCircle(Color.White, r * 0.65f, Offset(target.x, target.y))
    drawCircle(Color(0xFFFF3358), r * 0.34f, Offset(target.x, target.y))
  }

  // Cartoon free-kick wall dummies
  for (wx in engine.wallDummies) {
    drawRoundRect(
      color = Color(0xFFFFB800),
      topLeft = Offset(wx - 15f, PitchWorld.GROUND_Y - 76f),
      size = Size(30f, 76f),
      cornerRadius = CornerRadius(12f, 12f),
    )
    drawCircle(Color(0xFFFDE68A), 14f, Offset(wx, PitchWorld.GROUND_Y - 88f))
    drawRoundRect(
      color = Color(0xFF0F172A),
      topLeft = Offset(wx - 15f, PitchWorld.GROUND_Y - 76f),
      size = Size(30f, 76f),
      cornerRadius = CornerRadius(12f, 12f),
      style = Stroke(2.4f),
    )
  }
}

private fun DrawScope.drawActorShadow(actor: PuppetActor) {
  val height = (PitchWorld.GROUND_Y - actor.y).coerceAtLeast(0f)
  val scale = (1f - height / 280f).coerceIn(0.35f, 1f)
  drawOval(
    color = Color.Black.copy(alpha = 0.34f * scale),
    topLeft = Offset(actor.x - 28f * scale, PitchWorld.GROUND_Y - 6f),
    size = Size(56f * scale, 12f),
  )
}

private fun DrawScope.drawBallShadow(ball: BallState) {
  val height = (PitchWorld.GROUND_Y - (ball.y + ball.radius)).coerceAtLeast(0f)
  val scale = (1f - height / 340f).coerceIn(0.22f, 1f)
  drawOval(
    color = Color.Black.copy(alpha = 0.38f * scale),
    topLeft = Offset(ball.x - ball.radius * 1.1f * scale, PitchWorld.GROUND_Y - 5f),
    size = Size(ball.radius * 2.2f * scale, 10f),
  )
}

private fun DrawScope.drawPuppetActor(
  actor: PuppetActor,
  kit: Kit,
  showActiveArrow: Boolean,
  specialCharge: Float,
  t: Float,
) {
  val s = actor.bodyScale * if (actor.wallBoostTimer > 0f) 1.24f else 1.0f
  val dir = if (actor.facingRight) 1f else -1f
  val bootColor = Color(actor.player.appearance.bootColorHex)
  val outline = Color(0xFF0B0F17)

  // Special ready / frozen / dash aura
  if (actor.freezeTimer > 0f) {
    drawCircle(Color(0xFF66E0FF).copy(alpha = 0.36f), 58f * s, Offset(actor.x, actor.y - 54f * s))
  } else if (actor.dashTimer > 0f || (showActiveArrow && specialCharge >= 1f)) {
    val auraColor = Color(actor.player.specialAbility.colorHex)
    val pulse = 54f * s + sin(t * 10f) * 6f
    drawCircle(auraColor.copy(alpha = 0.22f), pulse, Offset(actor.x, actor.y - 54f * s))
  }

  // Active player indicator chevron floating above head
  if (showActiveArrow) {
    val bob = sin(t * 6.5f) * 4f
    val py = actor.headCenterY - actor.headRadius - 22f + bob
    val chevron =
      Path().apply {
        moveTo(actor.x - 10f, py - 10f)
        lineTo(actor.x + 10f, py - 10f)
        lineTo(actor.x, py)
        close()
      }
    drawPath(chevron, Color(0xFFB8FF2C))
    drawPath(chevron, outline, style = Stroke(2f))
  }

  // Swing legs (running stride & big kick animation!)
  val kickAngle =
    if (actor.kickTimer > 0f) {
      val phase = (actor.kickTimer / 0.22f).coerceIn(0f, 1f)
      -dir * sin(phase * PI.toFloat()) * 78f
    } else {
      sin(actor.stridePhase) * (actor.vx * 0.08f).coerceIn(-24f, 24f)
    }

  // Back leg
  rotate(degrees = -kickAngle * 0.55f, pivot = Offset(actor.x, actor.y - 26f * s)) {
    drawRoundRect(kit.socksColor, Offset(actor.x - 8f * s, actor.y - 24f * s), Size(13f * s, 20f * s), CornerRadius(5f, 5f))
    drawOval(bootColor, Offset(actor.x - 8f * s + (if (dir > 0) 0f else -10f), actor.y - 10f * s), Size(22f * s, 11f * s))
    drawOval(outline, Offset(actor.x - 8f * s + (if (dir > 0) 0f else -10f), actor.y - 10f * s), Size(22f * s, 11f * s), style = Stroke(2.2f))
  }

  // Shorts
  drawRoundRect(kit.shortsColor, Offset(actor.x - 19f * s, actor.y - 38f * s), Size(38f * s, 18f * s), CornerRadius(6f, 6f))
  drawRoundRect(outline, Offset(actor.x - 19f * s, actor.y - 38f * s), Size(38f * s, 18f * s), CornerRadius(6f, 6f), style = Stroke(2.5f))

  // Jersey torso with real team kit pattern
  val torsoLeft = actor.x - 19f * s
  val torsoTop = actor.y - 62f * s
  val torsoW = 38f * s
  val torsoH = 29f * s
  clipRect(torsoLeft, torsoTop, torsoLeft + torsoW, torsoTop + torsoH) {
    // Layered fabric lighting gives the kit a more dimensional match-render finish.
    drawRect(
      brush = Brush.horizontalGradient(
        colors = listOf(kit.primaryColor.copy(alpha = 0.78f), kit.primaryColor, kit.primaryColor.copy(alpha = 0.72f)),
        startX = torsoLeft,
        endX = torsoLeft + torsoW,
      ),
      topLeft = Offset(torsoLeft, torsoTop),
      size = Size(torsoW, torsoH),
    )
    withTransform({ translate(torsoLeft, torsoTop) }) {
      drawKitPattern(kit, torsoW, torsoH)
    }
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent, Color.Black.copy(alpha = 0.18f)),
        startY = torsoTop,
        endY = torsoTop + torsoH,
      ),
      topLeft = Offset(torsoLeft, torsoTop),
      size = Size(torsoW, torsoH),
    )
    // Fine collar and side seams remain subtle at the game's native scale.
    drawLine(Color.White.copy(alpha = 0.42f), Offset(actor.x - 7f * s, torsoTop + 3f * s), Offset(actor.x + 7f * s, torsoTop + 3f * s), 1.4f * s)
    drawLine(Color.Black.copy(alpha = 0.20f), Offset(torsoLeft + 3f * s, torsoTop + 7f * s), Offset(torsoLeft + 3f * s, torsoTop + torsoH - 5f * s), 1f * s)
  }
  drawRoundRect(outline, Offset(torsoLeft, torsoTop), Size(torsoW, torsoH), CornerRadius(7f, 7f), style = Stroke(2.6f))

  // Goalkeeper gloves badge on front arm
  if (actor.isKeeper) {
    drawCircle(Color(0xFFB8FF2C), 8.5f * s, Offset(actor.x + dir * 21f * s, actor.y - 46f * s))
    drawCircle(outline, 8.5f * s, Offset(actor.x + dir * 21f * s, actor.y - 46f * s), style = Stroke(2f))
  }

  // Kicking front leg + oversized cartoon boot
  rotate(degrees = kickAngle, pivot = Offset(actor.x + dir * 5f * s, actor.y - 26f * s)) {
    drawRoundRect(kit.socksColor, Offset(actor.x - 3f * s, actor.y - 24f * s), Size(14f * s, 21f * s), CornerRadius(5f, 5f))
    val bootX = if (dir > 0) actor.x - 4f * s else actor.x - 17f * s
    drawOval(bootColor, Offset(bootX, actor.y - 10f * s), Size(25f * s, 12f * s))
    drawOval(outline, Offset(bootX, actor.y - 10f * s), Size(25f * s, 12f * s), style = Stroke(2.4f))
    // White cleat studs
    drawCircle(Color.White, 2f, Offset(bootX + 6f, actor.y + 1f))
    drawCircle(Color.White, 2f, Offset(bootX + 18f, actor.y + 1f))
  }

  // Hilarious bobbling oversized cartoon head
  rotate(degrees = actor.headTilt, pivot = Offset(actor.x, actor.y - 60f * s)) {
    drawPuppetHead(
      cx = actor.headCenterX,
      cy = actor.headCenterY,
      radius = actor.headRadius,
      player = actor.player,
      facingRight = actor.facingRight,
      expression = actor.expression,
      outlineWidth = 3.2f,
    )
  }
}

private fun DrawScope.drawChargeArc(actor: PuppetActor, charge: Float) {
  val w = 52f
  val h = 7f
  val left = actor.x - w / 2f
  val top = actor.headCenterY - actor.headRadius - 12f
  drawRoundRect(Color(0xFF0A111C).copy(alpha = 0.85f), Offset(left, top), Size(w, h), CornerRadius(4f, 4f))
  val fillColor =
    when {
      charge > 0.78f -> Color(0xFFFF3358)
      charge > 0.45f -> Color(0xFFFFB800)
      else -> Color(0xFFB8FF2C)
    }
  drawRoundRect(fillColor, Offset(left + 1f, top + 1f), Size((w - 2f) * charge, h - 2f), CornerRadius(3f, 3f))
}

private fun DrawScope.drawSoccerBall(ball: BallState, t: Float) {
  // Motion / special trail
  val trailColor = ball.specialEffect?.let { Color(it.colorHex) } ?: Color.White
  ball.trail.forEachIndexed { idx, (tx, ty) ->
    val frac = (idx + 1f) / ball.trail.size.coerceAtLeast(1)
    drawCircle(
      color = trailColor.copy(alpha = frac * if (ball.specialEffect != null) 0.52f else 0.16f),
      radius = ball.radius * frac * 0.92f,
      center = Offset(tx, ty),
    )
  }

  val c = Offset(ball.x, ball.y)
  val r = ball.radius

  // Outer special glow
  ball.specialEffect?.let {
    drawCircle(Color(it.colorHex).copy(alpha = 0.35f + sin(t * 20f) * 0.1f), r * 1.45f, c)
  }

  rotate(degrees = (ball.rotation * 180f / PI.toFloat()), pivot = c) {
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9), Color(0xFFCBD5E1)),
          center = Offset(ball.x - r * 0.3f, ball.y - r * 0.3f),
          radius = r * 1.4f,
        ),
      radius = r,
      center = c,
    )
    // Five-sided stitched panels replace flat dots while keeping the ball readable in motion.
    val patchColor = if (ball.specialEffect != null) Color(ball.specialEffect!!.colorHex) else Color(0xFF172033)
    fun panelPath(cx: Float, cy: Float, radius: Float, phase: Float): Path =
      Path().apply {
        for (i in 0 until 5) {
          val a = phase + i * (2f * PI.toFloat() / 5f)
          val px = cx + cos(a) * radius
          val py = cy + sin(a) * radius
          if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
      }
    drawPath(panelPath(ball.x, ball.y, r * 0.31f, -PI.toFloat() / 2f), patchColor)
    for (i in 0 until 5) {
      val a = i * (2f * PI.toFloat() / 5f) + ball.rotation * 0.18f
      val px = ball.x + cos(a) * r * 0.70f
      val py = ball.y + sin(a) * r * 0.70f
      drawPath(panelPath(px, py, r * 0.19f, a), patchColor)
      drawCircle(Color.White.copy(alpha = 0.34f), r * 0.035f, Offset(px - r * 0.04f, py - r * 0.04f))
    }
    drawCircle(Color.White.copy(alpha = 0.42f), r * 0.08f, Offset(ball.x - r * 0.34f, ball.y - r * 0.42f))
    drawCircle(Color(0xFF0F172A), r, c, style = Stroke(2.2f))
  }
}

private fun DrawScope.drawParticles(particles: List<Particle>) {
  for (p in particles) {
    val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
    drawCircle(
      color = Color(p.colorHex).copy(alpha = alpha),
      radius = p.size * (0.4f + alpha * 0.6f),
      center = Offset(p.x, p.y),
    )
  }
}

private fun DrawScope.drawWeatherParticles(weather: Weather, t: Float) {
  when (weather) {
    Weather.RAIN -> {
      val color = Color(0xFFBAE6FD).copy(alpha = 0.42f)
      for (i in 0 until 42) {
        val seed = i * 97.3f
        val x = ((seed * 3.1f + t * 240f) % (PitchWorld.WIDTH + 80f)) - 40f
        val y = ((seed * 5.7f + t * 760f) % (PitchWorld.HEIGHT + 60f)) - 30f
        drawLine(color, Offset(x, y), Offset(x - 10f, y + 24f), 1.8f)
      }
    }
    Weather.SNOW -> {
      val color = Color.White.copy(alpha = 0.78f)
      for (i in 0 until 48) {
        val seed = i * 53.7f
        val x = ((seed * 4.3f + sin(t + i) * 32f + PitchWorld.WIDTH) % PitchWorld.WIDTH)
        val y = ((seed * 7.1f + t * (72f + (i % 4) * 18f)) % PitchWorld.HEIGHT)
        drawCircle(color, 2.2f + (i % 3) * 1.4f, Offset(x, y))
      }
    }
    else -> Unit
  }
}
