package com.example.game

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.data.model.Stadium

/** Match scene is rendered by the native perspective OpenGL ES renderer. */
@Composable
fun MatchCanvas(
  engine: MatchEngine,
  stadium: Stadium,
  frameTick: Long,
  modifier: Modifier = Modifier,
) {
  ThreeDMatchCanvas(engine = engine, stadium = stadium, modifier = modifier)
}
