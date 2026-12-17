package com.multimonitor.model

import kotlinx.serialization.Serializable

/**
 * Shared domain models (pure Kotlin, no Android types).
 * Full field documentation lives in docs/08-data-models.md.
 */

enum class MotionState { STATIONARY, MOVING, UNKNOWN }

enum class StreamType { USAGE, LOCATION }

enum class PairingState { UNPAIRED, ADVERTISING, DISCOVERING, HANDSHAKING, PAIRED, REVOKED }

@Serializable
data class AppUsageSession(
    val recordId: String,
    val deviceId: String,
    val packageName: String,
    val appLabel: String,
    val foregroundStart: Long,
    val foregroundEnd: Long,
    val durationMs: Long,
    val date: String,
)

@Serializable
data class LocationSample(
    val recordId: String,
    val deviceId: String,
    val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val accuracyM: Float,
    val speedMps: Float? = null,
    val bearingDeg: Float? = null,
    val altitudeM: Double? = null,
    val motion: MotionState = MotionState.UNKNOWN,
    val date: String,
)

@Serializable
data class PeerDevice(
    val deviceId: String,
    val displayName: String,
    val peerPublicKey: ByteArray,
    val pairedAt: Long,
    val lastSyncAt: Long? = null,
) {
    override fun equals(other: Any?): Boolean =
        this === other || (other is PeerDevice && deviceId == other.deviceId)

    override fun hashCode(): Int = deviceId.hashCode()
}

@Serializable
data class Cursor(
    val lastUsageRecordId: String? = null,
    val lastLocationRecordId: String? = null,
)

@Serializable
data class SyncResult(
    val newUsageCount: Int,
    val newLocationCount: Int,
    val newCursor: Cursor,
    val success: Boolean,
    val error: String? = null,
)
