package com.multimonitor.pairing

import com.multimonitor.crypto.KeystoreManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Orchestrates consent-based pairing: OTP generation/verification, ECDH handshake
 * bound to the OTP + Nearby auth token, and Keystore-backed key storage.
 * Scaffold only — protocol lands in Phase 2 (see docs/05 and docs/12).
 */
@Singleton
class PairingManager @Inject constructor(
    private val keystore: KeystoreManager,
) {
    // TODO(Phase 2): generateOtp(), startPairing(), verifyAndDeriveKeys(), revoke()
}
