package com.example.multiplayer

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Local-network transport for two FC27 devices on the same Wi-Fi/hotspot.
 * The caller owns the game protocol and must send/consume authoritative match
 * state messages; this class deliberately does not pretend to run gameplay.
 */
class LanMatchTransport(context: Context) : AutoCloseable {
  interface Listener {
    fun onPeerFound(name: String, host: String, port: Int)
    fun onConnected()
    fun onMessage(message: String)
    fun onDisconnected(reason: String?)
    fun onError(error: String)
  }

  private val appContext = context.applicationContext
  private val nsd = appContext.getSystemService(Context.NSD_SERVICE) as NsdManager
  private val io: ExecutorService = Executors.newCachedThreadPool()
  private val closed = AtomicBoolean(false)
  @Volatile private var socket: Socket? = null
  @Volatile private var server: ServerSocket? = null
  @Volatile private var registration: NsdServiceInfo? = null
  @Volatile private var discovery: NsdManager.DiscoveryListener? = null
  @Volatile var listener: Listener? = null

  fun host(serviceName: String = "FC27-${android.os.Build.MODEL}") {
    check(!closed.get()) { "Transport is closed" }
    io.execute {
      try {
        val serverSocket = ServerSocket(0)
        server = serverSocket
        val info = NsdServiceInfo().apply {
          serviceName = serviceName.take(50)
          serviceType = SERVICE_TYPE
          port = serverSocket.localPort
        }
        registration = info
        nsd.registerService(info, NsdManager.PROTOCOL_DNS_SD,
          object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(serviceInfo: NsdServiceInfo) { }
            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
              listener?.onError("LAN service registration failed: $errorCode")
            }
            override fun onServiceUnregistered(serviceInfo: NsdServiceInfo) { }
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
              listener?.onError("LAN service stop failed: $errorCode")
            }
          })
        val peer = serverSocket.accept()
        attach(peer)
      } catch (e: Exception) {
        if (!closed.get()) listener?.onError(e.message ?: "LAN host failed")
      }
    }
  }

  fun discover() {
    check(!closed.get()) { "Transport is closed" }
    if (discovery != null) return
    val d = object : NsdManager.DiscoveryListener {
      override fun onDiscoveryStarted(serviceType: String) { }
      override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
        listener?.onError("LAN discovery failed: $errorCode")
        discovery = null
      }
      override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
        listener?.onError("LAN discovery stop failed: $errorCode")
      }
      override fun onDiscoveryStopped(serviceType: String) { }
      override fun onServiceLost(serviceInfo: NsdServiceInfo) { }
      override fun onServiceFound(serviceInfo: NsdServiceInfo) {
        if (serviceInfo.serviceType.contains("_fc27match._tcp")) {
          nsd.resolveService(serviceInfo, object : NsdManager.ResolveListener {
            override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {
              listener?.onError("Could not resolve FC27 host: $errorCode")
            }
            override fun onServiceResolved(info: NsdServiceInfo) {
              val host = info.host?.hostAddress ?: return
              listener?.onPeerFound(info.serviceName, host, info.port)
            }
          })
        }
      }
    }
    discovery = d
    nsd.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, d)
  }

  fun connect(host: String, port: Int) {
    check(!closed.get()) { "Transport is closed" }
    io.execute {
      try { attach(Socket(host, port)) }
      catch (e: Exception) { listener?.onError(e.message ?: "LAN connection failed") }
    }
  }

  fun send(message: String) {
    val active = socket ?: throw IllegalStateException("No connected opponent")
    synchronized(active) {
      val writer = BufferedWriter(OutputStreamWriter(active.getOutputStream(), Charsets.UTF_8))
      writer.write(message.replace("\n", " "))
      writer.newLine()
      writer.flush()
    }
  }

  private fun attach(peer: Socket) {
    socket = peer
    listener?.onConnected()
    io.execute {
      try {
        val reader = BufferedReader(InputStreamReader(peer.getInputStream(), Charsets.UTF_8))
        while (!closed.get()) {
          val line = reader.readLine() ?: break
          listener?.onMessage(line)
        }
        if (!closed.get()) listener?.onDisconnected(null)
      } catch (e: Exception) {
        if (!closed.get()) listener?.onDisconnected(e.message)
      }
    }
  }

  override fun close() {
    if (!closed.compareAndSet(false, true)) return
    discovery?.let { runCatching { nsd.stopServiceDiscovery(it) } }
    registration?.let { runCatching { nsd.unregisterService(object : NsdManager.RegistrationListener {
      override fun onServiceRegistered(info: NsdServiceInfo) { }
      override fun onRegistrationFailed(info: NsdServiceInfo, code: Int) { }
      override fun onServiceUnregistered(info: NsdServiceInfo) { }
      override fun onUnregistrationFailed(info: NsdServiceInfo, code: Int) { }
    }) } }
    runCatching { socket?.close() }
    runCatching { server?.close() }
    io.shutdownNow()
  }

  companion object { private const val SERVICE_TYPE = "_fc27match._tcp." }
}
