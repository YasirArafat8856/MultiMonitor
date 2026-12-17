# 8. Local File Storage Structure

No database. **Encrypted, day-partitioned, append-oriented files** in app-private internal storage (`context.filesDir`), removed on uninstall, inaccessible to other apps.

## 8.1 On-disk layout (Secondary)

```
filesDir/
├── keys/                       # key material refs only (actual keys in Keystore)
│   └── peer_primary.json       # peer public key + wrapped long-term key handle
├── prefs/                      # DataStore (see below)
└── data/
    ├── usage/
    │   ├── 2026-12-15.mmlog     # encrypted usage sessions for that day
    │   ├── 2026-12-16.mmlog
    │   └── 2026-12-17.mmlog
    ├── location/
    │   ├── 2026-12-15.mmlog
    │   ├── 2026-12-16.mmlog
    │   └── 2026-12-17.mmlog
    └── index/
        └── cursor.json          # last-written record ids per stream (dedup + sync cursor)
```

Primary mirrors `data/usage` and `data/location` with the **synced** records, plus `peers/` (one folder per paired secondary) so multiple devices don't collide.

## 8.2 File format (`.mmlog`)

Each day file is a sequence of **length-prefixed, individually AEAD-encrypted records** (not one big blob), so we can append cheaply and recover from a truncated tail:

```
[magic "MM1"][fileHeader: streamType, date, formatVersion]
repeat:
  [uint32 length][AES-256-GCM: nonce(12) ‖ ciphertext ‖ tag(16)]
```

- **Append-only**: new records are appended; no rewrite of existing bytes → cheap, low wear, crash-friendly.
- **Per-record encryption**: a corrupted/truncated final record is detected by its GCM tag and skipped on read; earlier records stay valid (graceful recovery from unexpected termination).
- **Serialization**: compact binary via `kotlinx.serialization` (ProtoBuf) before encryption → small files, fast (see [13-performance](13-performance-strategy.md)).

## 8.3 Record identity & dedup

Every record carries a deterministic `RecordId = hash(streamType ‖ deviceId ‖ naturalKey)`:
- usage session natural key = `packageName ‖ foregroundStart`
- location sample natural key = `timestamp (ms)`

Writing checks the day file's in-memory id set (lazy-loaded) before append → **no duplicates**, even if a collector re-emits. Sync dedups again on the Primary by the same id.

## 8.4 Seven-day retention

- Files are named by date → cleanup is a **filename comparison**, not a content scan.
- `RetentionCleaner` (run by daily `CleanupWorker` and once on service start) deletes any `data/**/*.mmlog` whose date < `today − 7`.
- Guarantees: bounded storage, automatic, no manual action, survives offline periods.

## 8.5 Incremental retrieval

Sync reads only files/records **after the Primary's last cursor** (`lastSyncedRecordId` per stream). Within a day file, records are read sequentially and filtered by id > cursor → **incremental, resumable** transfer with no re-send of already-synced data.

## 8.6 Crash & corruption handling

| Event | Behavior |
|---|---|
| Process killed mid-write | Partial final record fails GCM verify on next read → skipped; file still usable. |
| Truncated file | Reader stops at first unparsable length/record; logs and continues. |
| Corrupted header | File quarantined (renamed `.bad`), excluded from sync, surfaced in logs. |
| Disk full | Writes fail gracefully; collector pauses + notifies; retention cleanup frees space. |
