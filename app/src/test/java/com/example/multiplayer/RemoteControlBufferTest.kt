package com.example.multiplayer

import com.example.game.ControlInput
import org.junit.Assert.assertEquals
import org.junit.Test

class RemoteControlBufferTest {
  @Test fun edgeActionsAreConsumedOnlyOnce() {
    val buffer = RemoteControlBuffer()
    buffer.offer(1, ControlInput(jump = true, switchPlayerTriggered = true), 1_000L)

    assertEquals(true, buffer.consume(2_000L).jump)
    val next = buffer.consume(3_000L)
    assertEquals(false, next.jump)
    assertEquals(false, next.switchPlayerTriggered)
  }

  @Test fun heldControlsRemainUntilReplacedOrStale() {
    val buffer = RemoteControlBuffer(staleAfterNanos = 100L)
    buffer.offer(1, ControlInput(left = true, shootHeld = true), 1_000L)

    assertEquals(true, buffer.consume(1_050L).left)
    assertEquals(false, buffer.consume(1_101L).left)
  }

  @Test fun olderPacketsAreIgnored() {
    val buffer = RemoteControlBuffer()
    buffer.offer(4, ControlInput(right = true), 1_000L)
    buffer.offer(3, ControlInput(left = true), 1_100L)

    val input = buffer.consume(1_200L)
    assertEquals(true, input.right)
    assertEquals(false, input.left)
  }
}
