# 12. Development Roadmap

Phased, with a validation gate after each phase before moving on.

## Phases

| Phase | Goal | Key output | Validation gate |
|---|---|---|---|
| **0 ✅** | Design | This `docs/` set | You approve the architecture & comms choice |
| **1** | Project skeleton | Root Gradle, 8 modules, Hilt + Compose wired, DataStore, Keystore manager, **CI that builds 2 APKs** | CI produces installable (empty-shell) APKs you can download |
| **2** | Secure pairing | OTP gen/verify, Nearby transport, ECDH handshake, Keystore-stored keys, revoke | Two devices pair; replay/expired-OTP rejected (unit + manual) |
| **3** | Secondary collection | UsageStats collector, adaptive location, FGS, encrypted day files, 7-day cleanup, Boot receiver | Records written & encrypted; files expire at 7 days; survives reboot |
| **4** | Sync | SyncManager, incremental+resumable transfer, dedup, decrypt+persist | Manual sync moves records Secondary→Primary with no dupes/loss |
| **5** | Primary UI | Dashboard, history (filter/search/lazy), location dashboard + map, notifications | All screens render real synced data; notifications fire |
| **6** | Hardening & tests | Full test suite, error-handling matrix, Profiler pass, build/install docs | Tests green in CI; resource budgets met; docs complete |

## Build & APK delivery (your path — no local SDK)

1. I add `.github/workflows/android.yml` in **Phase 1**. It runs on every push: sets up JDK + Android SDK, runs `./gradlew :app-primary:assembleDebug :app-secondary:assembleDebug`, and **uploads both APKs as workflow artifacts**.
2. You connect this folder to your GitHub repo and push (I'll give exact commands when Phase 1 lands).
3. Download **`app-primary-debug.apk`** and **`app-secondary-debug.apk`** from the run's **Artifacts**.
4. Sideload: on each phone, Settings → enable "Install unknown apps" for your file manager/browser, open the APK, install.

> Debug APKs are unsigned-for-store but installable. For long-term installs we add a release signing step later (keystore secret in GitHub) — optional.

## The modification loop (important)

You can't edit a compiled APK. Any change = **edit Kotlin source → push → CI rebuilds → download new APK**. Concretely: you tell me the change, I edit source in this repo, you push, a fresh APK appears in Actions minutes later. That's why the **source project** is the deliverable and the APK is just its output.

## Honest limits carried from Phase 0
- Sync works **only when both phones are near each other** (no backend = no remote sync).
- Location precision varies; we show accuracy, never fake it.
- Some aggressive OEMs may still throttle background collection despite our mitigations.
- No keystroke/message/clipboard capture — excluded by design.
