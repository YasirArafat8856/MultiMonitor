# MultiMonitor

Two native Android apps for **consent-based** peer-to-peer device activity monitoring — no backend, no cloud, no remote database. Data is collected on the **Secondary** device and synced, encrypted, to the **Primary** device only on a manual button press, over a direct proximity link.

> Design and scope (including what is deliberately **not** built — no keystroke/message/clipboard capture) are documented in **[docs/](docs/README.md)**.

## Modules

| Module | Purpose |
|---|---|
| `app-primary` | Dashboard, manual sync, history, location view, notifications |
| `app-secondary` | Consent-based collection (usage + location), encrypted 7-day store, minimal UI |
| `core-common` | Result types, coroutine dispatchers (Hilt) |
| `core-model` | Shared serializable domain models |
| `core-crypto` | Android Keystore, AES-256-GCM (ECDH/HKDF in Phase 2) |
| `core-storage` | Encrypted day-partitioned file store (Phase 3) |
| `core-transport` | P2P transport abstraction + Nearby Connections (Phase 2) |
| `core-pairing` | OTP + handshake protocol (Phase 2) |

Stack: Kotlin · Jetpack Compose · Clean Architecture + MVVM · Hilt · Coroutines/Flow · WorkManager · DataStore · Nearby Connections · Fused Location · UsageStatsManager. Versions are centralized in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Build the APKs (no local Android SDK needed)

Builds run in **GitHub Actions** ([`.github/workflows/android.yml`](.github/workflows/android.yml)). On every push it compiles both apps and uploads **`app-primary-debug`** and **`app-secondary-debug`** as workflow artifacts.

1. Push this repo to GitHub.
2. Open the **Actions** tab → latest run → **Artifacts** → download both APKs.
3. Sideload onto two Android phones (enable "Install unknown apps").

To build locally instead (if you install Android Studio): open the project and run
`./gradlew :app-primary:assembleDebug :app-secondary:assembleDebug`.

## Status

**Phase 1 — project skeleton** (this commit): modules, Hilt + Compose wired, DataStore, Keystore manager, CI building two installable shell APKs. Roadmap and remaining phases: [docs/11-roadmap.md](docs/11-roadmap.md).
