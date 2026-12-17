# 4. System Architecture

## 4.1 High-level

```mermaid
flowchart TB
    subgraph SEC["SECONDARY DEVICE (monitored, consent-based)"]
      direction TB
      S_UI["Minimal UI (Compose)<br/>pairing · status · pause · disconnect"]
      S_COL["Collectors<br/>UsageStats · Location (Fused)"]
      S_FS["Foreground Service<br/>(location/data collection)"]
      S_STORE["Encrypted local files<br/>(AES-256-GCM, 7-day, day-partitioned)"]
      S_CLEAN["WorkManager<br/>daily 7-day cleanup"]
      S_P2P["P2P transport<br/>(Nearby Connections)"]
      S_KS["Android Keystore<br/>identity key + wrap keys"]
    end

    subgraph PRI["PRIMARY DEVICE (monitoring)"]
      direction TB
      P_UI["Dashboard · History · Location · Notifications"]
      P_SYNC["Sync Manager<br/>(manual, button-triggered)"]
      P_STORE["Encrypted local files<br/>(synced records)"]
      P_P2P["P2P transport<br/>(Nearby Connections)"]
      P_KS["Android Keystore<br/>identity key + wrap keys"]
    end

    S_COL --> S_STORE
    S_FS --> S_COL
    S_CLEAN --> S_STORE
    S_STORE <--> S_P2P
    S_KS --- S_P2P
    P_KS --- P_P2P
    S_P2P <== "encrypted, proximity,<br/>manual sync only" ==> P_P2P
    P_P2P --> P_SYNC --> P_STORE --> P_UI
```

Data direction: **Secondary → Primary**, encrypted end-to-end, **only on Primary's Sync press**. No continuous transmission.

## 4.2 Clean Architecture layers (both apps)

Each app is layered identically; only the feature set differs.

```mermaid
flowchart LR
    subgraph P["Presentation"]
      C["Compose screens"] --> VM["ViewModels (MVVM)<br/>StateFlow UI state"]
    end
    subgraph D["Domain (pure Kotlin, no Android)"]
      UC["Use cases"] --> RI["Repository interfaces"]
      M["Domain models"]
    end
    subgraph DA["Data"]
      RImpl["Repository impls"] --> DS["Data sources"]
      DS --> FILE["Encrypted file store"]
      DS --> SYS["System APIs<br/>UsageStats · Fused Location"]
      DS --> XP["P2P transport"]
      DS --> DSK["DataStore prefs"]
      DS --> KS["Keystore crypto"]
    end
    VM --> UC
    UC --> RI
    RImpl -. implements .-> RI
```

**Dependency rule:** Presentation → Domain ← Data. Domain depends on nothing Android-specific (fully unit-testable). Hilt wires implementations to interfaces.

## 4.3 Module layout (Gradle)

```
MultiMonitor (root Gradle project)
├── app-primary            # Primary application module
├── app-secondary          # Secondary application module
├── core-common            # Result types, dispatchers, time, logging
├── core-crypto            # Keystore, AES-GCM, ECDH, HKDF, OTP
├── core-storage           # Encrypted day-partitioned file store
├── core-model             # Shared domain models + serialization
├── core-transport         # P2PTransport interface + Nearby impl
└── core-pairing           # Pairing/handshake protocol (shared)
```

Shared `core-*` modules are reused by both apps → no duplicated crypto/transport/storage logic. App modules hold only their own UI, use cases, and DI wiring.

## 4.4 Process / lifecycle model

| App | Always-on? | Mechanism |
|---|---|---|
| Secondary | While monitoring **enabled** | Foreground Service (type `location`) hosts collectors; stops when user pauses. Daily cleanup via WorkManager. Restarts on `BOOT_COMPLETED`. |
| Primary | **No** | No background service. Sync Manager runs only during a user-initiated sync session, then releases the transport. |

## 4.5 Key components

- **CollectorService (Secondary)** — foreground service orchestrating `UsageStatsCollector` and `LocationCollector`; writes batched records to the encrypted store.
- **AdaptiveLocationController** — switches request priority/interval by motion state (see [13-performance](13-performance-strategy.md)).
- **EncryptedFileStore (core-storage)** — append-oriented, day-partitioned, AES-256-GCM, dedup by record id.
- **PairingManager (core-pairing)** — OTP generation/verify, ECDH handshake, session/long-term key derivation.
- **P2PTransport (core-transport)** — `advertise/discover/connect/send/receive/disconnect`; Nearby Connections implementation.
- **SyncManager (Primary)** — drives the 10-step sync workflow; dedups and persists; emits notifications.

## 4.6 Threading

All I/O, crypto, and system-API calls run on coroutine dispatchers (`Dispatchers.IO`/`Default`); UI observes `StateFlow` on `Main`. No blocking calls on the main thread. Flows are cold and lifecycle-scoped.
