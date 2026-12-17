# 1. Technical Feasibility Analysis

## Summary verdict

The system is **buildable with supported Android APIs**, with two honest caveats (location precision and physical range) and **one feature excluded by design** (system-wide keystroke logging).

## Feasibility by requirement

| Requirement | Verdict | Notes |
|---|---|---|
| Two native Kotlin apps | ✅ | Standard. |
| No backend / cloud / remote DB | ✅ | All data stays on-device; transport is direct P2P. |
| Encrypted local file storage | ✅ | AES-256-GCM, keys in Android Keystore. |
| OTP device pairing | ✅ | OTP + cryptographic key exchange (OTP alone is *not* the authenticator). |
| App usage name / package / duration / sessions | ✅ | `UsageStatsManager` + `UsageEvents`, requires `PACKAGE_USAGE_STATS` (user-granted in Settings). |
| App icon | ✅ | `PackageManager.getApplicationIcon()`. |
| Foreground start/end time, session duration | ✅ | Derived from `MOVE_TO_FOREGROUND` / `MOVE_TO_BACKGROUND` events. |
| 7-day auto cleanup | ✅ | Daily WorkManager job deletes day-partitioned files older than 7 days. |
| Manual sync only | ✅ | Transfer runs solely on Primary's button press. |
| Location + movement history | ✅ | Fused Location Provider; speed/bearing/altitude from `Location`. |
| Interactive map | ✅ | osmdroid (offline-friendly, no API key) — see note below. |
| Exact location in all conditions | ⚠️ | GPS accuracy varies (indoors, urban canyon). We report accuracy radius honestly; we do not fabricate precision. |
| Long-distance sync with no infrastructure | ⚠️ | **Not physically possible.** Direct P2P needs proximity (Bluetooth/Wi-Fi range). No internet endpoint = no remote sync. Documented, not promised. |
| Zero performance impact | ⚠️ | Can be **minimized**, not eliminated. We measure with Profiler. |
| System-wide typed-text monitoring | ❌ **Excluded** | See below. |

## Excluded: system-wide keystroke / text monitoring

Your pasted feasibility table listed this as "Include," but it contradicts §5.2 of the spec itself. We exclude it because:

- Android has **no supported API** for capturing text typed into other apps. The only route is abusing `AccessibilityService`, which is: (a) unreliable across keyboards/apps, (b) flagged by Play Protect as spyware, (c) a privacy violation of third parties who never consented. This is the defining capability of **stalkerware**.
- It also breaks the project's own consent model (you cannot get informed consent from everyone whose messages would be captured).

What we **do** capture instead is lawful and reliable: *which* apps were used and for how long (via `UsageStatsManager`), not *what was typed*.

## Map rendering choice

The map (Primary §6.4) must render **without a cloud API key or account** to honor "no third-party services." We use **osmdroid** with OpenStreetMap tiles. Tiles are fetched from OSM only when the Primary device itself has internet and the user opens the map — this is the Primary user viewing their own data, not the monitoring channel, and it is clearly separate from the backend-free sync path. If even that is unacceptable, the map degrades to a plotted-points canvas with no tiles.

## The two unavoidable physical limits (stated up front)

1. **Range.** Secondary and Primary must be **near each other** (same room / building) to sync. There is no backend relay, so there is no way to sync across the city or country. This is inherent to "no infrastructure," not a defect.
2. **GPS precision.** Outdoor accuracy is typically 3–10 m; indoors it can be 20–50 m or unavailable. We always attach the accuracy radius and a "moving/stationary" flag so the Primary user interprets points correctly.
