package com.example.multiplayer

import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

data class OnlineRoom(
  val roomCode: String,
  val channelId: String,
  val playerToken: String,
  val role: String,
)

class OnlineMatchService {
  interface Listener {
    fun onStatus(text: String)
    fun onPeerConnected()
    fun onPeerMessage(payload: JSONObject)
    fun onError(text: String)
  }

  @Volatile var listener: Listener? = null
  private val http = OkHttpClient.Builder()
    .callTimeout(15, TimeUnit.SECONDS)
    .pingInterval(20, TimeUnit.SECONDS)
    .build()
  private var socket: WebSocket? = null
  private val refs = AtomicLong(2)
  @Volatile private var joined = false
  @Volatile private var peerReady = false
  private var joinRef = "1"
  private val heartbeatHandler = Handler(Looper.getMainLooper())
  private val heartbeat = object : Runnable {
    override fun run() {
      socket?.send(JSONObject().put("topic", "phoenix").put("event", "heartbeat")
        .put("payload", JSONObject()).put("ref", refs.getAndIncrement().toString()).toString())
      heartbeatHandler.postDelayed(this, 25_000L)
    }
  }
  @Volatile private var activeTopic = ""

  suspend fun createRoom(): OnlineRoom = requestRoom("create", null)
  suspend fun joinRoom(code: String): OnlineRoom = requestRoom("join", code)

  private suspend fun requestRoom(action: String, code: String?): OnlineRoom = withContext(Dispatchers.IO) {
    val body = JSONObject().put("action", action).apply {
      if (code != null) put("roomCode", code)
    }.toString()
    val request = Request.Builder()
      .url("$FUNCTION_URL")
      .header("apikey", PUBLISHABLE_KEY)
      .header("Authorization", "Bearer $PUBLISHABLE_KEY")
      .post(body.toRequestBody("application/json; charset=utf-8".toMediaType()))
      .build()
    http.newCall(request).execute().use { response ->
      val text = response.body?.string().orEmpty()
      val json = JSONObject(if (text.isBlank()) "{}" else text)
      if (!response.isSuccessful) throw IllegalStateException(json.optString("error", "Online service error ${response.code}"))
      OnlineRoom(
        roomCode = json.getString("roomCode"),
        channelId = json.getString("channelId"),
        playerToken = json.getString("playerToken"),
        role = json.getString("role"),
      )
    }
  }

  fun connect(room: OnlineRoom) {
    closeSocket()
    joined = false
    peerReady = false
    val encodedKey = URLEncoder.encode(PUBLISHABLE_KEY, "UTF-8")
    val request = Request.Builder()
      .url("$REALTIME_URL?apikey=$encodedKey&vsn=1.0.0")
      .build()
    socket = http.newWebSocket(request, object : WebSocketListener() {
      override fun onOpen(webSocket: WebSocket, response: okhttp3.Response) {
        heartbeatHandler.removeCallbacks(heartbeat)
        heartbeatHandler.postDelayed(heartbeat, 25_000L)
        listener?.onStatus("وصل شد؛ در حال ورود به اتاق…")
        val topic = "realtime:fc27:${room.channelId}"
        activeTopic = topic
        val payload = JSONObject()
          .put("config", JSONObject()
            .put("broadcast", JSONObject().put("ack", true).put("self", false))
            .put("presence", JSONObject().put("key", room.playerToken))
            .put("private", false))
        webSocket.send(JSONObject()
          .put("topic", topic)
          .put("event", "phx_join")
          .put("payload", payload)
          .put("ref", "1")
          .put("join_ref", joinRef)
          .toString())
      }

      override fun onMessage(webSocket: WebSocket, text: String) {
        try {
          val message = JSONObject(text)
          when (message.optString("event")) {
            "phx_reply" -> {
              val payload = message.optJSONObject("payload")
              if (payload?.optString("status") == "ok" && !joined) {
                joined = true
                listener?.onStatus("به اتاق آنلاین وصل شدی؛ منتظر بازیکن دوم…")
                sendEvent("hello", JSONObject().put("role", room.role))
              } else if (payload?.optString("status") == "error") {
                listener?.onError(payload.optJSONObject("response")?.toString() ?: "اتصال اتاق رد شد")
              }
            }
            "broadcast" -> {
              val payload = message.optJSONObject("payload") ?: return
              val event = payload.optString("event")
              val data = payload.optJSONObject("payload") ?: JSONObject()
              when (event) {
                "hello" -> {
                  peerReady = true
                  listener?.onPeerConnected()
                  sendEvent("hello_ack", JSONObject().put("role", room.role))
                }
                "hello_ack" -> {
                  peerReady = true
                  listener?.onPeerConnected()
                }
                else -> listener?.onPeerMessage(data)
              }
            }
          }
        } catch (error: Exception) {
          listener?.onError(error.message ?: "پیام آنلاین نامعتبر بود")
        }
      }

      override fun onFailure(webSocket: WebSocket, t: Throwable, response: okhttp3.Response?) {
        joined = false
        listener?.onError(t.message ?: "ارتباط آنلاین قطع شد")
      }

      override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        joined = false
        listener?.onStatus("ارتباط آنلاین بسته شد")
      }
    })
  }

  fun sendPeerMessage(payload: JSONObject) {
    if (!joined || !peerReady) return
    sendEvent("peer_data", payload)
  }

  private fun sendEvent(event: String, payload: JSONObject) {
    val active = socket ?: return
    val ref = refs.getAndIncrement().toString()
    active.send(JSONObject()
      .put("topic", activeTopic)
      .put("event", "broadcast")
      .put("payload", JSONObject()
        .put("type", "broadcast")
        .put("event", event)
        .put("payload", payload))
      .put("ref", ref)
      .put("join_ref", joinRef)
      .toString())
  }

  private fun closeSocket() {
    heartbeatHandler.removeCallbacks(heartbeat)
    joined = false
    peerReady = false
    socket?.close(1000, "Leaving FC27 room")
    socket = null
  }

  fun close() {
    closeSocket()
    http.dispatcher.executorService.shutdown()
    http.connectionPool.evictAll()
  }

  companion object {
    private const val FUNCTION_URL = "https://qphknkjkmvzwsroihbcp.supabase.co/functions/v1/fc27-matchmaking"
    private const val REALTIME_URL = "wss://qphknkjkmvzwsroihbcp.supabase.co/realtime/v1/websocket"
    private const val PUBLISHABLE_KEY = "sb_publishable_NcemO8TJ50xOKuli7FPguQ_bpC5I0sZ"
  }
}
