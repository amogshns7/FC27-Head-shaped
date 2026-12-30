package com.example.multiplayer

import com.example.game.ControlInput

/**
 * Small versioned line protocol used over LanMatchTransport (and a future
 * authenticated internet relay). Frames are bounded and reject malformed input.
 */
data class MatchControlFrame(
  val sequence: Long,
  val input: ControlInput,
) {
  fun encode(): String = listOf(
    VERSION, sequence,
    input.left.bit(), input.right.bit(), input.jump.bit(),
    input.shootHeld.bit(), input.shootTriggered.bit(),
    input.specialTriggered.bit(), input.switchPlayerTriggered.bit(),
  ).joinToString("|")

  companion object {
    private const val VERSION = "FC27C1"
    fun decode(line: String): MatchControlFrame? {
      if (line.length > 128) return null
      val p = line.split('|')
      if (p.size != 9 || p[0] != VERSION) return null
      val seq = p[1].toLongOrNull()?.takeIf { it >= 0L } ?: return null
      val flags = p.drop(2).map { when (it) { "1" -> true; "0" -> false; else -> return null } }
      return MatchControlFrame(seq, ControlInput(
        left = flags[0], right = flags[1], jump = flags[2],
        shootHeld = flags[3], shootTriggered = flags[4],
        specialTriggered = flags[5], switchPlayerTriggered = flags[6],
      ))
    }
    private fun Boolean.bit() = if (this) "1" else "0"
  }
}
