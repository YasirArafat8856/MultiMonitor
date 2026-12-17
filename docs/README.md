# MultiMonitor — Peer-to-Peer Android Device Activity Monitoring

Two independent native Android apps that pair directly and sync on demand, with **no backend, no cloud, no remote database**. Built for **consent-based** device monitoring (managed / family / personal devices), with visible notifications, visible monitoring status, and user-controlled pause/disconnect/delete.

> **Scope note:** This project deliberately does **not** implement system-wide keystroke logging, password interception, clipboard surveillance, or private-message extraction. Those are unreliable on modern Android (they require Accessibility-API abuse) and are the hallmark of stalkerware. Activity data comes from the official `UsageStatsManager` API only (see [01-feasibility](01-feasibility.md) §Excluded).

## The two apps

| App | Role | Installed on |
|---|---|---|
| **Primary** | Dashboard, manual sync, activity/location history, notifications | The monitoring device (parent / admin / owner) |
| **Secondary** | Consent-based collection (app usage + location), encrypted 7-day local store, minimal UI | The monitored device |

Data flows **Secondary → Primary**, encrypted, **only when the Primary user presses Sync**. Nothing is transmitted continuously.

## Phase 0 deliverables (this folder)

| # | Document |
|---|---|
| 1 | [Technical feasibility analysis](01-feasibility.md) |
| 2 | [Android API & permission limitations](02-api-permission-limitations.md) |
| 3 | [Communication technology recommendation](03-communication-technology.md) |
| 4 | [System architecture](04-system-architecture.md) |
| 5–6 | [Sequence diagrams (pairing + sync)](05-sequence-diagrams.md) |
| 7 | [Application folder structures](06-folder-structure.md) |
| 8 | [Local file storage structure](07-local-storage-structure.md) |
| 9 | [Data models](08-data-models.md) |
| 10 | [Required Android permissions](09-permissions.md) |
| 11 | [UI wireframes](10-wireframes.md) |
| 12 | [Development roadmap](11-roadmap.md) |
| 13 | [Security architecture](12-security-architecture.md) |
| 14 | [Performance optimization strategy](13-performance-strategy.md) |

Deliverables 15 (full implementation) and 16 (APK build & install) follow in Phases 1–6 — see the [roadmap](11-roadmap.md).

## Technology stack (fixed)

Kotlin · Jetpack Compose · Clean Architecture + MVVM · Hilt · Coroutines/Flow · WorkManager + Foreground Services · encrypted local files · DataStore · Android Keystore · Nearby Connections API (see [03](03-communication-technology.md)) · Fused Location Provider · UsageStatsManager.

## How you get an APK

You have no local Android toolchain, so builds run in **GitHub Actions** (cloud). You push the repo; CI compiles two APKs you download from the Actions tab. An APK is a compiled output — every change means *edit source → rebuild*, so the source project in this repo is the real deliverable. See [11-roadmap](11-roadmap.md) §Build.
