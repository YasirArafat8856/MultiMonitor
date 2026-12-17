package com.multimonitor.storage

import com.multimonitor.crypto.KeystoreManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Day-partitioned, append-only, AES-256-GCM record log in app-private storage.
 * Scaffold only — append/read/retention/dedup land in Phase 3.
 * Design: docs/07-local-storage-structure.md.
 */
@Singleton
class EncryptedFileStore @Inject constructor(
    private val keystore: KeystoreManager,
) {
    // TODO(Phase 3): append(record), readSince(cursor), runRetention(days = 7)
}
