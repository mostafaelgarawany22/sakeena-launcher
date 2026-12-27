package com.sakeena.launcher.bridge

import kotlinx.serialization.Serializable

object BridgeConstants {
    const val DEFAULT_PORT = 8765
    const val SERVICE_TYPE = "_sakeena._tcp."
    const val HEADER_TOKEN = "X-Bridge-Token"
    const val HEADER_FILENAME = "X-Filename"
}

@Serializable
data class PingResponse(
    val ok: Boolean = true,
    val model: String = "",
    val manufacturer: String = ""
)

@Serializable
data class PhoneDeviceInfo(
    val model: String,
    val manufacturer: String,
    val androidVersion: String,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val freeStorageMb: Long,
    val totalStorageMb: Long,
    val mediaPlaying: Boolean,
    val ipAddress: String,
    val port: Int
)

@Serializable
data class PhoneNotificationDto(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long,
    val otpCode: String? = null
)

@Serializable
data class RemoteFileItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
    val mimeType: String
)

@Serializable
data class RemoteFilesResponse(
    val currentPath: String,
    val parentPath: String?,
    val items: List<RemoteFileItem>
)

@Serializable
data class RemoteAppItem(
    val label: String,
    val packageName: String
)

@Serializable
data class ClipboardPayload(
    val text: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class ActionRequest(
    val value: String
)

@Serializable
data class ActionResponse(
    val ok: Boolean,
    val message: String = ""
)

data class DiscoveredBridge(
    val serviceName: String,
    val host: String,
    val port: Int
)

object OtpExtractor {
    private val contextHintRegex = Regex(
        """(?i)(code|otp|pin|verify|verification|passcode|رمز|كود|التحقق|تأكيد|التفعيل)[^\d]{0,24}(\d{4,8})\b"""
    )
    private val trailingHintRegex = Regex(
        """(?i)\b(\d{4,8})[^\d]{0,24}(code|otp|verification|رمز|كود|التحقق|تأكيد)\b"""
    )

    fun extract(title: String, text: String): String? {
        val combined = "$title $text"
        contextHintRegex.find(combined)?.groupValues?.getOrNull(2)?.let { return it }
        trailingHintRegex.find(combined)?.groupValues?.getOrNull(1)?.let { return it }
        return null
    }
}
