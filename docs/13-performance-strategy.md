# 14. Performance Optimization Strategy

Performance is a first-class requirement. Goal: **minimize** CPU, RAM, battery, storage, and background work — honestly minimize, not "zero impact" (impossible).

## 14.1 Battery — the biggest lever (location)

Adaptive sampling via `AdaptiveLocationController`:

| State | Priority | Interval | Rationale |
|---|---|---|---|
| Stationary (detected) | `PRIORITY_BALANCED_POWER` or paused | 5–10 min / none | No point polling GPS when not moving |
| Moving | `PRIORITY_HIGH_ACCURACY` | 10–30 s | Capture the route |
| Transition | Step up/down with hysteresis | — | Avoid flapping |

- Use **Activity Recognition / significant-motion** + successive-fix displacement to classify motion → **avoid unnecessary GPS activation**.
- `setMinUpdateDistanceMeters()` so stationary jitter doesn't log points.
- Handle "no GPS fix" by backing off, not hammering the radio.

## 14.2 No continuous polling / no permanent silent process

- Collection is **event-driven**: `UsageEvents` are read on a light cadence / on relevant triggers, not a tight loop.
- The Secondary runs a Foreground Service **only while monitoring is enabled**; pausing stops it.
- The **Primary has no background service at all** — the sync path spins up only on button press and tears down after.
- No unnecessary `WakeLock`s; location callbacks and WorkManager handle wake timing.

## 14.3 CPU & RAM

- **No unbounded in-memory collections**: records stream to disk in batches; history UI uses **paging/lazy loading** (`LazyColumn` + Paging), never loads all 7 days into memory.
- Crypto runs on `Dispatchers.Default`; I/O on `Dispatchers.IO`; UI thread stays free.
- Flows are cold + lifecycle-scoped; collectors cancel with the service.
- Derived data (daily summaries, movement segments) computed on demand, cached briefly, not held long-term.

## 14.4 Storage

- **Compact binary serialization** (ProtoBuf) before encryption → small files.
- **Append-only** day files → no rewrite churn.
- **7-day retention** caps total footprint; cleanup is a filename check, not a scan.
- Per-record encryption keeps overhead bounded and recovery cheap.

## 14.5 Network / transfer

- **Manual sync only** — zero background traffic.
- **Incremental + resumable**: only records after the Primary's cursor are sent; acked batches never resent.
- **Batched writes and sends** (not per-event) reduce wakeups and transfer overhead.
- Transport disconnected immediately after sync.

## 14.6 Background-execution resilience (without wasting battery)

- Foreground service keeps collection alive while enabled; `BOOT_COMPLETED` restarts it after reboot.
- Optional battery-optimization exemption prompt for aggressive OEMs — user's choice, app still runs (less reliably) without it.
- WorkManager (constraints: none required, battery-not-low for cleanup) respects Doze.

## 14.7 Measurement (deliverable in Phase 6)

- **Android Studio Profiler** on representative **physical** devices: CPU %, RAM MB, energy, and a controlled battery-drain test (e.g. % per hour, stationary vs moving).
- **Macrobenchmark** for cold-start and sync latency.
- Record baseline budgets and track regressions:

| Budget (indicative, to validate on device) | Target |
|---|---|
| Idle RAM (Secondary FGS) | < ~60 MB |
| Battery, stationary monitoring | < ~2%/hr |
| Battery, active movement tracking | < ~6%/hr |
| Sync of 1 day's records | < a few seconds, < ~5 MB transferred |
| 7-day storage footprint | single-digit MB |

Numbers are **validated empirically**, not promised — Profiler results go in Phase 6 docs.
