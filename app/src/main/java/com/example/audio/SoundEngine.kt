package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates crisp procedural WAV sound effects in cache storage and plays them
 * via SoundPool for zero-latency football audio (kicks, power shots, whistles,
 * crossbar clangs, goal crowd roar, UI clicks). Supports optional TTS commentary.
 */
class SoundEngine(private val context: Context) {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val soundPool: SoundPool =
    SoundPool.Builder()
      .setMaxStreams(8)
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_GAME)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      .build()

  private var idKick = 0
  private var idPowerKick = 0
  private var idHeader = 0
  private var idPost = 0
  private var idWhistle = 0
  private var idGoalRoar = 0
  private var idUiClick = 0
  private var idSpecial = 0
  private var ready = false

  @Volatile var sfxEnabled: Boolean = true
  @Volatile var crowdEnabled: Boolean = true
  @Volatile var commentaryEnabled: Boolean = true
  @Volatile var hapticsEnabled: Boolean = true
  @Volatile var sfxVolume: Float = 0.85f

  private var tts: TextToSpeech? = null
  private var ttsReady = false
  private var lastCommentaryMs = 0L

  private val vibrator: Vibrator? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

  init {
    scope.launch {
      try {
        val dir = File(context.cacheDir, "sfx").apply { mkdirs() }
        idKick = loadSound(dir, "kick.wav", synthesizeKick(heavy = false))
        idPowerKick = loadSound(dir, "power_kick.wav", synthesizeKick(heavy = true))
        idHeader = loadSound(dir, "header.wav", synthesizeHeader())
        idPost = loadSound(dir, "post.wav", synthesizePostClang())
        idWhistle = loadSound(dir, "whistle.wav", synthesizeWhistle())
        idGoalRoar = loadSound(dir, "goal_roar.wav", synthesizeGoalRoar())
        idUiClick = loadSound(dir, "ui_click.wav", synthesizeUiClick())
        idSpecial = loadSound(dir, "special.wav", synthesizeSpecial())
        ready = true
      } catch (_: Exception) {
        ready = false
      }
    }
    try {
      tts =
        TextToSpeech(context.applicationContext) { status ->
          if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setSpeechRate(1.12f)
            tts?.setPitch(1.03f)
            ttsReady = true
          }
        }
    } catch (_: Exception) {
      ttsReady = false
    }
  }

  private fun loadSound(dir: File, name: String, pcm: ShortArray): Int {
    val file = File(dir, name)
    file.writeBytes(wrapWav(pcm, 22050))
    return soundPool.load(file.absolutePath, 1)
  }

  fun playKick(power: Float = 0.5f) {
    if (!ready || !sfxEnabled) return
    val id = if (power > 0.72f) idPowerKick else idKick
    val rate = (0.9f + power * 0.25f).coerceIn(0.8f, 1.25f)
    val vol = (sfxVolume * (0.55f + power * 0.45f)).coerceIn(0.1f, 1f)
    if (id != 0) soundPool.play(id, vol, vol, 1, 0, rate)
    if (power > 0.72f) vibrate(28)
  }

  fun playHeader() {
    if (!ready || !sfxEnabled) return
    if (idHeader != 0) soundPool.play(idHeader, sfxVolume * 0.8f, sfxVolume * 0.8f, 1, 0, 1.0f)
    vibrate(18)
  }

  fun playPost() {
    if (!ready || !sfxEnabled) return
    if (idPost != 0) soundPool.play(idPost, sfxVolume, sfxVolume, 2, 0, 1.0f)
    vibrate(40)
  }

  fun playWhistle() {
    if (!ready || !sfxEnabled) return
    if (idWhistle != 0) soundPool.play(idWhistle, sfxVolume * 0.75f, sfxVolume * 0.75f, 3, 0, 1.0f)
  }

  fun playGoalRoar() {
    if (!ready || !crowdEnabled) return
    if (idGoalRoar != 0) soundPool.play(idGoalRoar, sfxVolume * 0.9f, sfxVolume * 0.9f, 3, 0, 1.0f)
    vibrate(85)
  }

  fun playSpecial() {
    if (!ready || !sfxEnabled) return
    if (idSpecial != 0) soundPool.play(idSpecial, sfxVolume, sfxVolume, 2, 0, 1.05f)
    vibrate(45)
  }

  fun playUiClick() {
    if (!ready || !sfxEnabled) return
    if (idUiClick != 0) soundPool.play(idUiClick, sfxVolume * 0.45f, sfxVolume * 0.45f, 0, 0, 1.0f)
  }

  fun speakCommentary(text: String, force: Boolean = false) {
    if (!commentaryEnabled || !ttsReady) return
    val now = System.currentTimeMillis()
    if (!force && now - lastCommentaryMs < 3500L) return
    lastCommentaryMs = now
    try {
      tts?.speak(
        text,
        if (force) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
        null,
        "fc27_$now",
      )
    } catch (_: Exception) {
      // Ignore TTS failures gracefully
    }
  }

  fun vibrate(ms: Long) {
    if (!hapticsEnabled) return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        vibrator?.vibrate(ms)
      }
    } catch (_: Exception) {
      // Ignore if unavailable
    }
  }

  fun release() {
    soundPool.release()
    tts?.stop()
    tts?.shutdown()
  }

  private fun synthesizeKick(heavy: Boolean): ShortArray {
    val sr = 22050
    val len = (sr * if (heavy) 0.22f else 0.14f).toInt()
    val out = ShortArray(len)
    var phase = 0.0
    val rng = Random(if (heavy) 42 else 7)
    for (i in 0 until len) {
      val t = i.toDouble() / sr
      val env = exp(-t * if (heavy) 18.0 else 28.0)
      val freq = if (heavy) (145.0 * exp(-t * 14.0) + 42.0) else (190.0 * exp(-t * 22.0) + 55.0)
      phase += 2.0 * PI * freq / sr
      val thump = sin(phase)
      val snap = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 85.0) * (if (heavy) 0.65 else 0.4)
      val sample = ((thump * 0.85 + snap) * env * if (heavy) 1.15 else 0.95).coerceIn(-1.0, 1.0)
      out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthesizeHeader(): ShortArray {
    val sr = 22050
    val len = (sr * 0.12f).toInt()
    val out = ShortArray(len)
    var phase = 0.0
    for (i in 0 until len) {
      val t = i.toDouble() / sr
      val env = exp(-t * 32.0)
      val freq = 260.0 * exp(-t * 16.0) + 120.0
      phase += 2.0 * PI * freq / sr
      val s = (sin(phase) * env * 0.78).coerceIn(-1.0, 1.0)
      out[i] = (s * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthesizePostClang(): ShortArray {
    val sr = 22050
    val len = (sr * 0.38f).toInt()
    val out = ShortArray(len)
    for (i in 0 until len) {
      val t = i.toDouble() / sr
      val env = exp(-t * 9.0)
      val metallic =
        sin(2 * PI * 420.0 * t) * 0.45 +
          sin(2 * PI * 760.0 * t) * 0.3 +
          sin(2 * PI * 1190.0 * t) * 0.25
      val s = (metallic * env * 0.9).coerceIn(-1.0, 1.0)
      out[i] = (s * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthesizeWhistle(): ShortArray {
    val sr = 22050
    val len = (sr * 0.42f).toInt()
    val out = ShortArray(len)
    var phase = 0.0
    for (i in 0 until len) {
      val t = i.toDouble() / sr
      val attack = (t / 0.02).coerceAtMost(1.0)
      val release = ((0.42 - t) / 0.08).coerceIn(0.0, 1.0)
      val trill = 0.72 + 0.28 * sin(2 * PI * 36.0 * t)
      val freq = 2780.0 + 95.0 * sin(2 * PI * 28.0 * t)
      phase += 2.0 * PI * freq / sr
      val s = (sin(phase) * attack * release * trill * 0.65).coerceIn(-1.0, 1.0)
      out[i] = (s * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthesizeGoalRoar(): ShortArray {
    val sr = 22050
    val len = (sr * 1.45f).toInt()
    val out = ShortArray(len)
    val rng = Random(99)
    var lp = 0.0
    for (i in 0 until len) {
      val t = i.toDouble() / sr
      val attack = (t / 0.14).coerceAtMost(1.0)
      val release = ((1.45 - t) / 0.55).coerceIn(0.0, 1.0)
      val swell = 0.75 + 0.25 * sin(2 * PI * 2.2 * t)
      val noise = rng.nextDouble() * 2.0 - 1.0
      lp = lp * 0.84 + noise * 0.16
      val horn =
        (sin(2 * PI * 220.0 * t) + sin(2 * PI * 330.0 * t) + sin(2 * PI * 440.0 * t)) *
          0.11 *
          exp(-t * 1.4)
      val s = ((lp * 1.85 + horn) * attack * release * swell * 0.85).coerceIn(-1.0, 1.0)
      out[i] = (s * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthesizeSpecial(): ShortArray {
    val sr = 22050
    val len = (sr * 0.35f).toInt()
    val out = ShortArray(len)
    var phase = 0.0
    for (i in 0 until len) {
      val t = i.toDouble() / sr
      val env = exp(-t * 7.0)
      val freq = 220.0 + 980.0 * (t / 0.35)
      phase += 2.0 * PI * freq / sr
      val s = ((sin(phase) * 0.65 + sin(phase * 1.5) * 0.35) * env * 0.8).coerceIn(-1.0, 1.0)
      out[i] = (s * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthesizeUiClick(): ShortArray {
    val sr = 22050
    val len = (sr * 0.045f).toInt()
    val out = ShortArray(len)
    for (i in 0 until len) {
      val t = i.toDouble() / sr
      val env = exp(-t * 75.0)
      val s = (sin(2 * PI * 680.0 * t) * env * 0.55).coerceIn(-1.0, 1.0)
      out[i] = (s * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun wrapWav(pcm: ShortArray, sampleRate: Int): ByteArray {
    val dataSize = pcm.size * 2
    val out = ByteArrayOutputStream(44 + dataSize)
    val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
    header.put("RIFF".toByteArray(Charsets.US_ASCII))
    header.putInt(36 + dataSize)
    header.put("WAVE".toByteArray(Charsets.US_ASCII))
    header.put("fmt ".toByteArray(Charsets.US_ASCII))
    header.putInt(16)
    header.putShort(1) // PCM
    header.putShort(1) // mono
    header.putInt(sampleRate)
    header.putInt(sampleRate * 2)
    header.putShort(2)
    header.putShort(16)
    header.put("data".toByteArray(Charsets.US_ASCII))
    header.putInt(dataSize)
    out.write(header.array())
    val dataBuf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
    for (s in pcm) dataBuf.putShort(s)
    out.write(dataBuf.array())
    return out.toByteArray()
  }
}
