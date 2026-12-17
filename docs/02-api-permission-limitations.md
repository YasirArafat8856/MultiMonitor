# 2. Android API & Permission Limitations

These constraints shape every later design decision. Knowing them now prevents promising things Android won't deliver.

## Usage stats (`UsageStatsManager`)

- Requires the special permission **`PACKAGE_USAGE_STATS`**, which is **not** a runtime permission. The user must toggle it manually in **Settings → Special app access → Usage access**. We can only *deep-link* there (`ACTION_USAGE_ACCESS_SETTINGS`); we cannot grant it programmatically.
- `queryUsageStats()` is coarse (aggregated); accurate per-session foreground/background requires iterating **`UsageEvents`** (`MOVE_TO_FOREGROUND`/`MOVE_TO_BACKGROUND`, API 29+: `ACTIVITY_RESUMED`/`ACTIVITY_PAUSED`).
- Historical depth is OS-managed and **not guaranteed beyond ~7 days–months** depending on OEM — fine, since our retention is 7 days anyway.
- No access to *in-app* content, screens, or typed text. By design (see [01](01-feasibility.md)).

## Location

- **Background location** (`ACCESS_BACKGROUND_LOCATION`) must be requested **separately and after** foreground location, on Android 10+ (API 29+), and the user must pick **"Allow all the time"** in a system dialog we cannot bypass.
- Android 12+ (API 31+): user may grant **approximate** location only (`ACCESS_COARSE`) even if we ask for fine — we must handle degraded precision.
- Continuous background location **requires a Foreground Service** with type `location` (API 29+) and a persistent notification. No silent background tracking is possible or permitted.
- `FusedLocationProviderClient` needs **Google Play Services**. Fallback: `LocationManager` (GPS/network) if absent.

## Background execution

- **Doze / App Standby** throttle background work. WorkManager respects these; exact timing is not guaranteed.
- **Battery optimization**: OEMs (Xiaomi, Oppo, Samsung, etc.) aggressively kill background apps. We must (a) run a Foreground Service while actively monitoring, (b) prompt the user to exempt the app via `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, and (c) recover via `BOOT_COMPLETED` after restart. Even then, some OEMs may still kill us — documented as a known limitation.
- **`BOOT_COMPLETED`** lets us restart the collector after reboot, but the app must have been launched at least once first (Android 3.1+ stopped-state rule).

## Connectivity / Nearby Connections

- **Nearby Connections API** requires **Google Play Services** and, on Android 12+, the new Bluetooth runtime permissions (`BLUETOOTH_SCAN`, `BLUETOOTH_ADVERTISE`, `BLUETOOTH_CONNECT`) plus `NEARBY_WIFI_DEVICES` (API 33+, with `neverForLocation` where possible). On Android ≤11 it needs fine location to scan for Bluetooth.
- Works **offline, same-area only** (Bluetooth/BLE/Wi-Fi hotspot range). **No remote/internet path** — see [03](03-communication-technology.md).
- Background discovery/advertising is restricted; pairing and sync are **user-initiated, foreground** actions (which matches the "manual sync" requirement perfectly).

## Storage

- Scoped storage (API 29+): we write only to **app-private internal storage** (`filesDir`) — no storage permission needed, and data is removed on uninstall. Encrypted regardless.

## Keystore / crypto

- **StrongBox** (hardware security module) is available only on some devices (`FEATURE_STRONGBOX_KEYSTORE`); we request it and fall back to TEE-backed Keystore.
- Keystore keys are **non-exportable** — we never move private keys off-device; we exchange only **public** keys during pairing.

## Permission revocation (Android 11+)

- The OS can **auto-revoke** permissions for unused apps, and the user can revoke any permission at any time. Every collector must check permission state before each operation and degrade gracefully (see [error handling in roadmap](11-roadmap.md)).

## Net effect on design

- Collection is **event-driven and foreground-service-backed**, never a free-running silent background loop.
- Sync is **proximity-based and manual** — which is exactly what the spec wants.
- Every capability is **permission-gated and revocable**, so the UI must always reflect real, current permission state.
