# 9. Data Models

Domain models live in `core-model` (pure Kotlin, `@Serializable` via kotlinx-serialization ProtoBuf). No Android types in the domain layer. Icons are *not* stored in records (they're resolved on the Primary from package name, or sent once as a small cached blob) — see note at end.

## 9.1 App usage

```kotlin
@Serializable
data class AppUsageSession(
    val recordId: String,          // hash(package ‖ foregroundStart)
    val deviceId: String,          // paired secondary id
    val packageName: String,
    val appLabel: String,          // resolved human name
    val foregroundStart: Long,     // epoch ms
    val foregroundEnd: Long,       // epoch ms
    val durationMs: Long,          // end - start
    val date: String               // "yyyy-MM-dd" (local) for partitioning
)

@Serializable
data class DailyUsageSummary(      // derived, not stored raw; computed on read
    val date: String,
    val perApp: List<AppDayUsage>, // package, label, totalMs, sessionCount
    val totalMs: Long,
    val sessionCount: Int
)

@Serializable
data class AppDayUsage(
    val packageName: String,
    val appLabel: String,
    val totalMs: Long,
    val sessionCount: Int
)
```

## 9.2 Location & movement

```kotlin
@Serializable
data class LocationSample(
    val recordId: String,          // hash(timestamp)
    val deviceId: String,
    val timestamp: Long,           // epoch ms
    val latitude: Double,
    val longitude: Double,
    val accuracyM: Float,          // horizontal accuracy radius
    val speedMps: Float?,          // null if unavailable
    val bearingDeg: Float?,        // direction of movement, null if unavailable
    val altitudeM: Double?,        // null if unavailable
    val motion: MotionState,       // STATIONARY / MOVING
    val date: String
)

enum class MotionState { STATIONARY, MOVING, UNKNOWN }

@Serializable
data class MovementSegment(        // derived from consecutive samples
    val startTs: Long,
    val endTs: Long,
    val distanceM: Double,         // summed haversine between samples
    val durationMs: Long,
    val avgSpeedMps: Float,
    val motion: MotionState
)
```

## 9.3 Pairing / peer

```kotlin
@Serializable
data class PeerDevice(
    val deviceId: String,          // stable per-pairing id
    val displayName: String,       // "Pixel 7 (Secondary)"
    val peerPublicKey: ByteArray,  // EC P-256 public key
    val pairedAt: Long,
    val lastSyncAt: Long?
)

enum class PairingState { UNPAIRED, ADVERTISING, DISCOVERING, HANDSHAKING, PAIRED, REVOKED }
```

## 9.4 Sync envelope (wire format)

```kotlin
@Serializable
data class SyncRequest(val sinceCursor: Cursor, val streams: List<StreamType>)

@Serializable
data class Cursor(val lastUsageRecordId: String?, val lastLocationRecordId: String?)

@Serializable
data class SyncBatch(               // encrypted before send
    val stream: StreamType,
    val seq: Int,                   // monotonic per session (replay/order)
    val records: ByteArray          // ProtoBuf of List<AppUsageSession|LocationSample>
)

enum class StreamType { USAGE, LOCATION }

@Serializable
data class SyncResult(
    val newUsageCount: Int,
    val newLocationCount: Int,
    val newCursor: Cursor,
    val success: Boolean,
    val error: String? = null
)
```

## 9.5 Secondary status (shown in its minimal UI / sent on sync)

```kotlin
@Serializable
data class SecondaryStatus(
    val paired: Boolean,
    val primaryName: String?,
    val monitoringEnabled: Boolean,
    val locationTrackingEnabled: Boolean,
    val missingPermissions: List<String>,
    val lastSyncAt: Long?
)
```

## 9.6 Crypto envelope (every encrypted record/payload)

```kotlin
// Stored/transmitted bytes, not a domain model:
// [nonce:12][ciphertext][tag:16]  — AES-256-GCM
// AAD binds: formatVersion ‖ streamType ‖ recordId (at rest)
//            sessionId ‖ seq (in transit)
```

### Note on app icons
Records store `packageName` + `appLabel` only. On the **Primary**, the icon shown in history is resolved from the Primary's own `PackageManager` when the app is also installed there; otherwise a neutral placeholder is used, or (optional) the Secondary sends a small PNG once per package, cached under `peers/<id>/icons/`. Icons are never embedded per-session (would bloat every record).
