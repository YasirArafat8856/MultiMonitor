# 7. Application Folder Structure

Multi-module Gradle project. Shared logic lives in `core-*`; each app module holds only its own presentation + use cases + DI.

```
MultiMonitor/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/libs.versions.toml          # version catalog
├── .github/workflows/android.yml      # CI → builds both APKs
├── docs/                              # ← Phase 0 (this folder)
│
├── core-common/
│   └── src/main/java/com/multimonitor/common/
│       ├── result/Result.kt            # sealed success/failure
│       ├── di/DispatchersModule.kt
│       ├── time/TimeProvider.kt
│       └── log/
│
├── core-model/
│   └── src/main/java/com/multimonitor/model/
│       ├── usage/                      # AppUsageSession, DailyUsageSummary
│       ├── location/                   # LocationSample, MovementSegment
│       ├── sync/                       # SyncEnvelope, Cursor, RecordId
│       └── pairing/                    # PeerDevice, PairingState
│
├── core-crypto/
│   └── src/main/java/com/multimonitor/crypto/
│       ├── KeystoreManager.kt          # EC identity key, StrongBox
│       ├── AeadCipher.kt               # AES-256-GCM
│       ├── KeyExchange.kt              # ECDH + HKDF
│       └── OtpGenerator.kt
│
├── core-storage/
│   └── src/main/java/com/multimonitor/storage/
│       ├── EncryptedFileStore.kt       # day-partitioned, AEAD
│       ├── RecordCodec.kt              # efficient serialization
│       └── RetentionCleaner.kt         # 7-day delete
│
├── core-transport/
│   └── src/main/java/com/multimonitor/transport/
│       ├── P2PTransport.kt             # interface
│       └── nearby/NearbyTransport.kt   # Nearby Connections impl
│
├── core-pairing/
│   └── src/main/java/com/multimonitor/pairing/
│       ├── PairingManager.kt
│       └── Handshake.kt
│
├── app-secondary/
│   └── src/main/java/com/multimonitor/secondary/
│       ├── MultiMonitorApp.kt          # @HiltAndroidApp
│       ├── di/
│       ├── data/
│       │   ├── collector/UsageStatsCollector.kt
│       │   ├── collector/LocationCollector.kt
│       │   ├── collector/AdaptiveLocationController.kt
│       │   └── repository/
│       ├── domain/usecase/
│       ├── service/CollectorService.kt # foreground service
│       ├── work/CleanupWorker.kt
│       ├── receiver/BootReceiver.kt
│       └── ui/                         # minimal screens
│           ├── pairing/ status/ permissions/
│
└── app-primary/
    └── src/main/java/com/multimonitor/primary/
        ├── MultiMonitorApp.kt
        ├── di/
        ├── data/
        │   ├── sync/SyncManager.kt
        │   └── repository/
        ├── domain/usecase/
        ├── notification/SyncNotifier.kt
        └── ui/
            ├── dashboard/ history/ location/ pairing/ settings/
```

**Per feature package (inside each app)** follows the layer convention: `ui/ (screen + ViewModel)`, `domain/ (usecases)`, `data/ (repo impl + sources)`. Domain never imports Android.
