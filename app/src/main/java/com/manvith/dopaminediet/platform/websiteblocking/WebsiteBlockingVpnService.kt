package com.manvith.dopaminediet.platform.websiteblocking

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import androidx.datastore.preferences.core.edit
import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.data.local.datastore.websiteBlockingPreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/** IPv4/UDP DNS filter. It does not inspect HTTPS URLs or handle encrypted DNS, TCP DNS, IPv6 or fragments. */
class WebsiteBlockingVpnService : VpnService() {
    companion object {
        const val ACTION_START = "com.manvith.dopaminediet.websiteblocking.START"
        const val ACTION_STOP = "com.manvith.dopaminediet.websiteblocking.STOP"
        private const val CHANNEL_ID = "website_blocking"
        private const val NOTIFICATION_ID = 4201
        private const val VPN_DNS = "10.77.0.2"
        private const val UPSTREAM_DNS = "1.1.1.1"
    }

    private var tunnel: ParcelFileDescriptor? = null
    private val running = AtomicBoolean(false)
    private var packetThread: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { stopFiltering(); stopSelf(); return START_NOT_STICKY }
            ACTION_START, null -> startFiltering()
        }
        return START_STICKY
    }

    private fun startFiltering() {
        if (running.get()) return
        startForeground(NOTIFICATION_ID, buildNotification())
        val descriptor = Builder().setSession("Dopamine Diet Website Blocking")
            .addAddress("10.77.0.1", 32)
            .addDnsServer(VPN_DNS)
            .addRoute(VPN_DNS, 32)
            .setMtu(1500)
            .establish()
        if (descriptor == null) {
            setProtectionActive(false)
            stopSelf()
            return
        }
        tunnel = descriptor
        running.set(true)
        setProtectionActive(true)
        packetThread = thread(name = "WebsiteDnsFilter", isDaemon = true) { processPackets(descriptor) }
    }

    private fun processPackets(descriptor: ParcelFileDescriptor) {
        val input = FileInputStream(descriptor.fileDescriptor)
        val output = FileOutputStream(descriptor.fileDescriptor)
        val buffer = ByteArray(32767)
        try {
            while (running.get()) {
                val length = input.read(buffer)
                if (length <= 0) continue
                val packet = buffer.copyOf(length)
                val dns = extractDnsPayload(packet) ?: continue
                val domain = readQuestionDomain(dns) ?: continue
                val blocked = runBlocking {
                    val domains = websiteBlockingPreferencesDataStore.data.first()[PreferencesKeys.BLOCKED_WEBSITE_DOMAINS] ?: emptySet()
                    domains.any { domain == it || domain.endsWith(".$it", ignoreCase = true) }
                }
                val response = if (blocked) makeNxDomainResponse(dns) else forwardDns(dns) ?: continue
                buildUdpIpv4Reply(packet, response)?.let(output::write)
            }
        } catch (_: Exception) {
            // Closing the VPN descriptor ends this worker; packet payloads are not persisted.
        } finally {
            runCatching { input.close() }
            runCatching { output.close() }
        }
    }

    private fun extractDnsPayload(packet: ByteArray): ByteArray? {
        if (packet.size < 28 || ((packet[0].toInt() ushr 4) and 0x0F) != 4) return null
        val headerLength = (packet[0].toInt() and 0x0F) * 4
        if (headerLength < 20 || packet.size < headerLength + 8) return null
        if ((packet[9].toInt() and 0xFF) != 17 || u16(packet, headerLength + 2) != 53) return null
        val udpLength = u16(packet, headerLength + 4)
        if (udpLength < 8 || headerLength + udpLength > packet.size) return null
        return packet.copyOfRange(headerLength + 8, headerLength + udpLength)
    }

    private fun readQuestionDomain(dns: ByteArray): String? {
        if (dns.size < 17 || u16(dns, 4) < 1) return null
        var index = 12
        val labels = mutableListOf<String>()
        while (index < dns.size) {
            val size = dns[index++].toInt() and 0xFF
            if (size == 0) break
            if (size > 63 || index + size > dns.size) return null
            labels += dns.copyOfRange(index, index + size).toString(Charsets.US_ASCII)
            index += size
        }
        if (labels.isEmpty() || index + 4 > dns.size) return null
        return labels.joinToString(".").lowercase()
    }

    private fun makeNxDomainResponse(query: ByteArray): ByteArray {
        val end = run {
            var index = 12
            while (index < query.size) {
                val size = query[index++].toInt() and 0xFF
                if (size == 0) break
                if (size > 63 || index + size > query.size) return query
                index += size
            }
            (index + 4).coerceAtMost(query.size)
        }
        val response = query.copyOf(end)
        response[2] = 0x81.toByte()
        response[3] = 0x83.toByte()
        for (i in 6..11) response[i] = 0
        return response
    }

    private fun forwardDns(query: ByteArray): ByteArray? = try {
        DatagramSocket().use { socket ->
            if (!protect(socket)) return null
            socket.soTimeout = 2500
            socket.send(DatagramPacket(query, query.size, InetAddress.getByName(UPSTREAM_DNS), 53))
            val buffer = ByteArray(4096)
            val reply = DatagramPacket(buffer, buffer.size)
            socket.receive(reply)
            buffer.copyOf(reply.length)
        }
    } catch (_: Exception) { null }

    private fun buildUdpIpv4Reply(request: ByteArray, dns: ByteArray): ByteArray? {
        val ipLength = (request[0].toInt() and 0x0F) * 4
        if (ipLength != 20 || request.size < ipLength + 8) return null
        val udpLength = 8 + dns.size
        val totalLength = ipLength + udpLength
        if (totalLength > 65535) return null
        val result = ByteArray(totalLength)
        result[0] = 0x45
        put16(result, 2, totalLength)
        result[8] = 64
        result[9] = 17
        request.copyInto(result, 12, 16, 20)
        request.copyInto(result, 16, 12, 16)
        put16(result, 10, checksum(result, 0, 20))
        put16(result, 20, u16(request, 22))
        put16(result, 22, u16(request, 20))
        put16(result, 24, udpLength)
        dns.copyInto(result, 28)
        return result
    }

    private fun checksum(data: ByteArray, offset: Int, length: Int): Int {
        var sum = 0L
        var i = offset
        while (i + 1 < offset + length) { sum += u16(data, i); i += 2 }
        if (i < offset + length) sum += (data[i].toInt() and 0xFF) shl 8
        while (sum ushr 16 != 0L) sum = (sum and 0xFFFF) + (sum ushr 16)
        return sum.inv().toInt() and 0xFFFF
    }

    private fun u16(data: ByteArray, index: Int): Int =
        ((data[index].toInt() and 0xFF) shl 8) or (data[index + 1].toInt() and 0xFF)

    private fun put16(data: ByteArray, index: Int, value: Int) {
        data[index] = (value ushr 8).toByte()
        data[index + 1] = value.toByte()
    }

    private fun setProtectionActive(active: Boolean) {
        runBlocking { websiteBlockingPreferencesDataStore.edit { it[PreferencesKeys.WEBSITE_PROTECTION_ACTIVE] = active } }
    }

    private fun buildNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Website protection", NotificationManager.IMPORTANCE_LOW)
            )
        }
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("Dopamine Diet")
            .setContentText("Website protection is active")
            .setOngoing(true)
            .build()
    }

    private fun stopFiltering() {
        running.set(false)
        runCatching { tunnel?.close() }
        tunnel = null
        packetThread?.interrupt()
        packetThread = null
        setProtectionActive(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onRevoke() {
        stopFiltering()
        stopSelf()
        super.onRevoke()
    }

    override fun onDestroy() {
        stopFiltering()
        super.onDestroy()
    }
}
