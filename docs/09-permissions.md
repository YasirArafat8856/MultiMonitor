# 10. Required Android Permissions

Only what each app actually needs. Secondary carries the sensitive permissions; Primary is mostly transport + notifications.

## 10.1 Secondary app

| Permission | Type | Why | Notes |
|---|---|---|---|
| `PACKAGE_USAGE_STATS` | Special (Settings toggle) | App usage collection | Deep-link to Usage Access settings; cannot grant programmatically. |
| `ACCESS_FINE_LOCATION` | Runtime | Precise location | May be downgraded to coarse by user (API 31+). |
| `ACCESS_COARSE_LOCATION` | Runtime | Fallback precision | Requested alongside fine. |
| `ACCESS_BACKGROUND_LOCATION` | Runtime (separate step) | Track while app backgrounded | API 29+: request **after** foreground grant; user picks "Allow all the time". |
| `FOREGROUND_SERVICE` | Normal | Host collectors | — |
| `FOREGROUND_SERVICE_LOCATION` | Normal (API 34+) | Declare FGS type | Required on Android 14+. |
| `POST_NOTIFICATIONS` | Runtime (API 33+) | FGS + status notifications | — |
| `BLUETOOTH_ADVERTISE` | Runtime (API 31+) | Nearby pairing/sync | — |
| `BLUETOOTH_CONNECT` | Runtime (API 31+) | Nearby | — |
| `BLUETOOTH_SCAN` | Runtime (API 31+) | Nearby discovery | `neverForLocation` flag where possible. |
| `NEARBY_WIFI_DEVICES` | Runtime (API 33+) | Nearby Wi-Fi transport | `neverForLocation`. |
| `BLUETOOTH`, `BLUETOOTH_ADMIN` | Normal (≤API 30) | Legacy Nearby | `maxSdkVersion=30`. |
| `ACCESS_WIFI_STATE`, `CHANGE_WIFI_STATE` | Normal | Nearby Wi-Fi hotspot | — |
| `RECEIVE_BOOT_COMPLETED` | Normal | Restart collector after reboot | App must have been opened once. |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Special prompt | Survive OEM battery killers | User-optional; app still works without it (less reliably). |

**On Android ≤11**, Nearby/Bluetooth scanning also requires `ACCESS_FINE_LOCATION` — already present.

## 10.2 Primary app

| Permission | Type | Why |
|---|---|---|
| `POST_NOTIFICATIONS` | Runtime (API 33+) | Sync result / failure notifications |
| `BLUETOOTH_ADVERTISE` / `CONNECT` / `SCAN` | Runtime (API 31+) | Nearby sync |
| `NEARBY_WIFI_DEVICES` | Runtime (API 33+) | Nearby Wi-Fi transport |
| `ACCESS_WIFI_STATE`, `CHANGE_WIFI_STATE` | Normal | Nearby |
| `INTERNET` | Normal | **Only** for OSM map tiles in the location view (user viewing own data). Not used for sync. |
| `ACCESS_FINE_LOCATION` | Runtime | Only if targeting ≤API 30 for Nearby scan; otherwise omitted. |

Primary does **not** need usage-stats or background-location permissions — it only receives already-collected records.

## 10.3 Consent & transparency model

- **No collection before explicit consent.** Secondary shows a plain-language consent screen before any permission request; monitoring stays off until the user enables it.
- **Always visible while active.** A persistent foreground-service notification is shown whenever monitoring/location is running — the OS requires it and we embrace it.
- **Revocable anytime.** Pause monitoring, disconnect device, and "delete my data" are always available in the Secondary UI; revoking an OS permission immediately degrades the matching collector.
- **Least privilege.** We request background location and battery-exemption only when the user opts into continuous tracking; everything degrades gracefully if denied.
