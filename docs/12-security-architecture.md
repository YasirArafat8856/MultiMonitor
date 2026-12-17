# 13. Security Architecture

## 13.1 Keys & identity

| Key | Type | Where | Lifetime |
|---|---|---|---|
| Device identity key | EC P-256 keypair | **Android Keystore** (StrongBox if available), non-exportable | Per install |
| Long-term pairing key | 256-bit symmetric | Derived via ECDH+HKDF, wrapped by a Keystore AES master key, stored in `keys/` | Until unpair/revoke |
| Session key | 256-bit symmetric | Derived per sync (HKDF with fresh nonces), memory only | One sync session |
| Data-at-rest key | 256-bit AES | Keystore-backed master key | Per install (rotatable) |

Private keys **never leave the device**; only public keys are exchanged. Keystore keys are hardware-backed where the device supports it.

## 13.2 Pairing authentication (OTP is *not* the authenticator)

Three independent factors must all hold:
1. **OTP** (6-digit, random, 5-min single-use, Keystore-stored) → proves user intent + proximity.
2. **Nearby auth token** comparison → anti-MITM on the transport.
3. **ECDH key exchange** bound to OTP+token via `HKDF(shared, salt = OTP ‖ authToken)` → cryptographic device identity.

An attacker who guesses/sees the OTP but lacks the ECDH private key and transport token **cannot** derive the long-term key. OTP compromise alone ≠ access.

## 13.3 Encryption

- **At rest:** AES-256-GCM per record; AAD binds `formatVersion ‖ streamType ‖ recordId` (prevents record swapping/forgery). Key from Keystore.
- **In transit:** AES-256-GCM per batch with session key; AAD binds `sessionId ‖ seq`.
- **End-to-end:** records are encrypted on the Secondary and only decrypted on the paired Primary — the transport never sees plaintext.

## 13.4 Replay & integrity

- **OTP**: single-use + expiry + invalidated after success.
- **Session**: fresh random nonces each side → unique session key; a replayed handshake yields a different/non-matching key.
- **Messages**: monotonic `seq` counter per session; out-of-order/duplicate/old `seq` rejected.
- **Integrity**: every record/batch carries a GCM tag; any tampering fails verification and is dropped.
- **Nonces**: 96-bit random per message, never reused under a given key.

## 13.5 Authorization / anti-rogue-device

- A sync connection is accepted **only** if the requesting endpoint authenticates with the stored long-term key for a currently-paired peer. Unknown/revoked peers are refused → data is never sent to an unauthorized device.
- Either side can **revoke**: delete the long-term key + peer record. All future handshakes fail; no re-pair without a new OTP flow.

## 13.6 Consent, revocation, data control

- Explicit consent screen before any collection; monitoring off by default.
- Persistent foreground-service notification whenever active (no covert operation).
- User can **pause**, **disconnect**, and **delete all local data** on the Secondary at any time.
- OS permission revocation is detected and the matching collector stops immediately.

## 13.7 Threat model & mitigations

| Threat | Mitigation |
|---|---|
| MITM during pairing | Nearby auth token + OTP-bound ECDH |
| OTP interception | OTP alone insufficient; needs ECDH private key |
| Replay of captured sync | Per-session keys, nonces, seq counters, single-use OTP |
| Rogue device requesting data | Long-term-key mutual auth; unknown peers refused |
| Device theft (at rest) | Keystore-backed, non-exportable keys; encrypted files; data wiped on uninstall |
| Tampered records | GCM AAD binding + tag verification |
| Stalkerware misuse | No covert mode (always-visible notification), no keylogging, consent-gated, revocable |

## 13.8 What we explicitly do **not** do
Collect typed text, messages, passwords, clipboard, or screen content; transmit to any third party or cloud; operate without a visible notification; retain data beyond 7 days.
