package com.sakeena.launcher.bridge

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class NsdDiscoveryManager(context: Context) {
    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val _discovered = MutableStateFlow<List<DiscoveredBridge>>(emptyList())
    val discovered: StateFlow<List<DiscoveredBridge>> = _discovered.asStateFlow()

    private var discoveryListener: NsdManager.DiscoveryListener? = null

    fun startDiscovery() {
        stopDiscovery()
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String?) {}
            override fun onServiceFound(serviceInfo: NsdServiceInfo?) {
                if (serviceInfo == null) return
                @Suppress("DEPRECATION")
                nsdManager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(info: NsdServiceInfo?, errorCode: Int) {}
                    override fun onServiceResolved(info: NsdServiceInfo?) {
                        val host = info?.host?.hostAddress ?: return
                        val port = info.port
                        val entry = DiscoveredBridge(
                            serviceName = info.serviceName ?: "Honor Device",
                            host = host,
                            port = port
                        )
                        val current = _discovered.value.filterNot { it.host == host && it.port == port }
                        _discovered.value = current + entry
                    }
                })
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo?) {
                val name = serviceInfo?.serviceName ?: return
                _discovered.value = _discovered.value.filterNot { it.serviceName == name }
            }

            override fun onDiscoveryStopped(serviceType: String?) {}
            override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) {}
            override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) {}
        }
        discoveryListener = listener
        runCatching {
            nsdManager.discoverServices(BridgeConstants.SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    fun stopDiscovery() {
        val listener = discoveryListener ?: return
        runCatching { nsdManager.stopServiceDiscovery(listener) }
        discoveryListener = null
    }
}

class BridgeClient {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private fun baseUrl(host: String, port: Int) = "http://${host.trim()}:$port"

    private fun Request.Builder.withPin(pin: String): Request.Builder =
        header(BridgeConstants.HEADER_TOKEN, pin.trim())

    suspend fun fetchInfo(host: String, port: Int, pin: String): Result<PhoneDeviceInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("${baseUrl(host, port)}/api/info")
                .withPin(pin)
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                json.decodeFromString<PhoneDeviceInfo>(resp.body?.string().orEmpty())
            }
        }
    }

    suspend fun fetchNotifications(host: String, port: Int, pin: String): Result<List<PhoneNotificationDto>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url("${baseUrl(host, port)}/api/notifications")
                    .withPin(pin)
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    json.decodeFromString<List<PhoneNotificationDto>>(resp.body?.string().orEmpty())
                }
            }
        }

    suspend fun dismissNotification(host: String, port: Int, pin: String, key: String): Result<Boolean> =
        postAction(host, port, pin, "/api/notifications/dismiss", key)

    suspend fun pullClipboard(host: String, port: Int, pin: String): Result<ClipboardPayload> =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url("${baseUrl(host, port)}/api/clipboard")
                    .withPin(pin)
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    json.decodeFromString<ClipboardPayload>(resp.body?.string().orEmpty())
                }
            }
        }

    suspend fun pushClipboard(host: String, port: Int, pin: String, text: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = json.encodeToString(ClipboardPayload(text))
                val req = Request.Builder()
                    .url("${baseUrl(host, port)}/api/clipboard")
                    .withPin(pin)
                    .post(payload.toRequestBody(jsonMedia))
                    .build()
                client.newCall(req).execute().use { resp -> resp.isSuccessful }
            }
        }

    suspend fun listFiles(host: String, port: Int, pin: String, path: String): Result<RemoteFilesResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(path, "UTF-8")
                val req = Request.Builder()
                    .url("${baseUrl(host, port)}/api/files?path=$encoded")
                    .withPin(pin)
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    json.decodeFromString<RemoteFilesResponse>(resp.body?.string().orEmpty())
                }
            }
        }

    suspend fun downloadFile(
        host: String,
        port: Int,
        pin: String,
        remotePath: String,
        destinationFile: File
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(remotePath, "UTF-8")
            val req = Request.Builder()
                .url("${baseUrl(host, port)}/api/files/download?path=$encoded")
                .withPin(pin)
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                destinationFile.parentFile?.mkdirs()
                val body = resp.body ?: error("Empty file body")
                body.byteStream().use { input ->
                    FileOutputStream(destinationFile).use { out ->
                        input.copyTo(out)
                    }
                }
            }
            destinationFile
        }
    }

    suspend fun uploadFile(host: String, port: Int, pin: String, localFile: File): Result<Boolean> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encodedName = URLEncoder.encode(localFile.name, "UTF-8")
                val body = localFile.asRequestBody("application/octet-stream".toMediaType())
                val req = Request.Builder()
                    .url("${baseUrl(host, port)}/api/files/upload")
                    .withPin(pin)
                    .header(BridgeConstants.HEADER_FILENAME, encodedName)
                    .post(body)
                    .build()
                client.newCall(req).execute().use { resp -> resp.isSuccessful }
            }
        }

    suspend fun fetchApps(host: String, port: Int, pin: String): Result<List<RemoteAppItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url("${baseUrl(host, port)}/api/apps")
                    .withPin(pin)
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    json.decodeFromString<List<RemoteAppItem>>(resp.body?.string().orEmpty())
                }
            }
        }

    suspend fun launchApp(host: String, port: Int, pin: String, packageName: String) =
        postAction(host, port, pin, "/api/actions/launch-app", packageName)

    suspend fun openUrl(host: String, port: Int, pin: String, url: String) =
        postAction(host, port, pin, "/api/actions/open-url", url)

    suspend fun ringPhone(host: String, port: Int, pin: String) =
        postAction(host, port, pin, "/api/actions/ring", "ring")

    suspend fun sendMediaCommand(host: String, port: Int, pin: String, cmd: String) =
        postAction(host, port, pin, "/api/actions/media", cmd)

    private suspend fun postAction(
        host: String,
        port: Int,
        pin: String,
        endpoint: String,
        value: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = json.encodeToString(ActionRequest(value))
            val req = Request.Builder()
                .url("${baseUrl(host, port)}$endpoint")
                .withPin(pin)
                .post(payload.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching false
                val text = resp.body?.string().orEmpty()
                runCatching { json.decodeFromString<ActionResponse>(text).ok }.getOrDefault(true)
            }
        }
    }
}
