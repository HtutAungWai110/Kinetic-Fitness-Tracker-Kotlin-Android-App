package com.example.fitnessapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

// Wire DTOs for the notification endpoints. Field names match the Laravel JSON
// exactly (see docs/api.md in the backend).

@Serializable
internal data class NotificationDto(
    val id: Long = 0,
    @SerialName("recipient_id") val recipientId: Long = 0,
    val type: String = "",
    val title: String? = null,
    val message: String = "",
    val data: JsonObject = JsonObject(emptyMap()),
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
)

/** Laravel resource collection: the rows are under `data`, links/meta are ignored. */
@Serializable
internal data class NotificationListResponseDto(
    val data: List<NotificationDto> = emptyList(),
)

@Serializable
internal data class UnreadCountResponseDto(
    @SerialName("unread_count") val unreadCount: Int = 0,
)

@Serializable
internal data class MarkReadResponseDto(
    val notification: NotificationDto? = null,
)

@Serializable
internal data class ReadAllResponseDto(
    val message: String = "",
    @SerialName("updated_count") val updatedCount: Int = 0,
)

@Serializable
internal data class RegisterPushTokenRequestDto(
    val token: String,
    val platform: String = "android",
    @SerialName("device_id") val deviceId: String,
)

@Serializable
internal data class RemovePushTokenRequestDto(
    val token: String,
)

@Serializable
internal data class PushDeviceDto(
    val id: Long = 0,
    val platform: String = "",
    @SerialName("device_id") val deviceId: String? = null,
)

@Serializable
internal data class PushTokenResponseDto(
    val message: String = "",
    val device: PushDeviceDto? = null,
)
