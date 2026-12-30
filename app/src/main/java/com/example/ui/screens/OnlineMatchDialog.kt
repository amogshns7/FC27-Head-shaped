package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.multiplayer.OnlineMatchService
import com.example.multiplayer.OnlineRoom
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun OnlineMatchDialog(onDismiss: () -> Unit, onReady: (OnlineRoom) -> Unit) {
  val service = remember { OnlineMatchService() }
  val scope = rememberCoroutineScope()
  var roomCode by remember { mutableStateOf("") }
  var createdCode by remember { mutableStateOf("") }
  var status by remember { mutableStateOf("برای بازی از راه دور، اتاق بساز یا کد دوستت را وارد کن.") }
  var room by remember { mutableStateOf<OnlineRoom?>(null) }
  var connected by remember { mutableStateOf(false) }
  var busy by remember { mutableStateOf(false) }
  var handedOff by remember { mutableStateOf(false) }

  DisposableEffect(service) {
    service.listener = object : OnlineMatchService.Listener {
      override fun onStatus(text: String) { status = text }
      override fun onPeerConnected() {
        connected = true
        status = "بازیکن دوم وصل شد! مسابقه در حال شروع است…"
        if (!handedOff) { handedOff = true; room?.let(onReady) }
      }
      override fun onPeerMessage(payload: JSONObject) {
        status = "پیام از بازیکن مقابل دریافت شد."
      }
      override fun onError(text: String) { status = text }
    }
    onDispose { service.close() }
  }

  fun connectToRoom(info: OnlineRoom) {
    room = info
    createdCode = info.roomCode
    service.connect(info)
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(22.dp),
    title = { Text("FC27 • ONLINE 1v1", fontWeight = FontWeight.Black, fontSize = 21.sp) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(status, fontSize = 13.sp)
        if (createdCode.isNotBlank()) {
          Text(
            text = "کد اتاق: $createdCode",
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
          )
        }
        if (room == null) {
          Button(
            onClick = {
              busy = true
              scope.launch {
                try {
                  connectToRoom(service.createRoom())
                } catch (error: Exception) {
                  status = error.message ?: "ساخت اتاق انجام نشد"
                } finally { busy = false }
              }
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
          ) { Text(if (busy) "در حال ساخت…" else "ساخت اتاق جدید") }

          OutlinedTextField(
            value = roomCode,
            onValueChange = { roomCode = it.filter(Char::isDigit).take(8) },
            label = { Text("کد ۸ رقمی اتاق") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Button(
            onClick = {
              busy = true
              scope.launch {
                try {
                  connectToRoom(service.joinRoom(roomCode))
                } catch (error: Exception) {
                  status = error.message ?: "ورود به اتاق انجام نشد"
                } finally { busy = false }
              }
            },
            enabled = !busy && roomCode.length == 8,
            modifier = Modifier.fillMaxWidth(),
          ) { Text("ورود به اتاق") }
        } else {
          Text(
            if (connected) "وضعیت: هر دو بازیکن آنلاین هستند" else "وضعیت: در انتظار بازیکن دوم",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
          )
          Spacer(Modifier.height(2.dp))
          Text("این مرحله اتصال اتاق و حضور بازیکن دوم را آزمایش می‌کند.")
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("بستن") }
    },
  )
}
