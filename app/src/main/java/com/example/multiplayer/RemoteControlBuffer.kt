package com.example.multiplayer

import com.example.game.ControlInput
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Holds the newest remote controller state.
 *
 * Level inputs (left/right/shootHeld) remain active until a newer packet arrives.
 * Edge inputs are consumed exactly once, and all input is cleared when packets go stale.
 */
class RemoteControlBuffer(
  private val staleAfterNanos: Long = 300_000_000L,
) {
  private data class Frame(
    val sequence: Long,
    val input: ControlInput,
    val receivedAtNanos: Long,
  )

  private val lastSequence = AtomicLong(-1L)
  private val latest = AtomicReference<Frame?>(null)

  fun offer(sequence: Long, input: ControlInput, receivedAtNanos: Long) {
    if (sequence < 0L) return
    while (true) {
      val previous = lastSequence.get()
      if (sequence <= previous) return
      if (lastSequence.compareAndSet(previous, sequence)) {
        latest.set(Frame(sequence, input, receivedAtNanos))
        return
      }
    }
  }

  fun consume(nowNanos: Long): ControlInput {
    val frame = latest.getAndUpdate { current ->
      current?.copy(
        input = current.input.copy(
          jump = false,
          shootTriggered = false,
          specialTriggered = false,
          switchPlayerTriggered = false,
        ),
      )
    } ?: return ControlInput()

    if (nowNanos < frame.receivedAtNanos || nowNanos - frame.receivedAtNanos > staleAfterNanos) {
      return ControlInput()
    }
    return frame.input
  }
}
