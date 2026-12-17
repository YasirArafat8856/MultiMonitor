# 5–6. Sequence Diagrams

## 5. Device pairing

OTP proves user intent + proximity; the **ECDH key exchange bound to the OTP and the Nearby auth token** is the actual cryptographic authentication. OTP alone is never sufficient.

```mermaid
sequenceDiagram
    autonumber
    participant PU as Primary user
    participant P as Primary app
    participant N as Nearby Connections
    participant S as Secondary app
    participant SU as Secondary user

    PU->>P: Tap "Pair new device"
    P->>P: Generate 6-digit OTP + nonce<br/>(random, 5-min expiry, stored in Keystore)
    P->>P: Ensure EC P-256 identity key exists (Keystore/StrongBox)
    P->>N: startAdvertising(P2P_CLUSTER)
    P-->>PU: Show OTP + "waiting for device"

    SU->>S: Tap "Connect to Primary", enter OTP
    S->>S: Ensure EC identity key exists (Keystore)
    S->>N: startDiscovery()
    N-->>S: onEndpointFound(primary)
    S->>N: requestConnection(secondaryPubKey, endpoint)
    N-->>P: onConnectionInitiated(authToken)
    N-->>S: onConnectionInitiated(authToken)

    Note over P,S: Both apps compare the Nearby auth token<br/>(anti-MITM). Users need not read it aloud —<br/>OTP binding below covers confirmation.
    P->>N: acceptConnection()
    S->>N: acceptConnection()

    S->>P: Handshake: {secPubKey, HMAC(OTP, authToken, secPubKey)}
    P->>P: Verify OTP + HMAC; reject if OTP wrong/expired/replayed
    P->>S: Handshake: {priPubKey, HMAC(OTP, authToken, priPubKey)}
    S->>S: Verify

    Note over P,S: ECDH(priPriv, secPub) == ECDH(secPriv, priPub) = shared<br/>longTermKey = HKDF(shared, salt = OTP‖authToken, info="mm-pair")
    P->>P: Store peer pubkey + wrapped longTermKey (Keystore)
    S->>S: Store peer pubkey + wrapped longTermKey (Keystore)
    P->>P: Invalidate OTP (single-use)
    P-->>PU: "Paired ✓"
    S-->>SU: "Paired with Primary ✓"
```

**Failure branches:** wrong/expired OTP → reject + retry; auth-token mismatch → abort (possible MITM); timeout → cancel advertising/discovery; user cancel → tear down. Either side can later **revoke** (delete long-term key + peer record), which invalidates all future sessions.

## 6. Data synchronization (manual)

Runs **only** when the Primary user presses Sync. Per-session key gives forward secrecy; record ids give dedup; GCM tags give integrity.

```mermaid
sequenceDiagram
    autonumber
    participant PU as Primary user
    participant P as Primary (SyncManager)
    participant N as Nearby Connections
    participant S as Secondary
    participant ST as Secondary store

    PU->>P: Press "Sync now"
    P->>N: startDiscovery() (paired endpoint)
    N-->>P: endpoint found → requestConnection()
    N-->>S: onConnectionInitiated(authToken)
    S->>N: acceptConnection()  (only if still paired + not paused)
    P->>N: acceptConnection()

    Note over P,S: Mutual auth using long-term key<br/>sessionKey = HKDF(longTermKey, salt = freshNonceP‖freshNonceS)
    P->>S: AuthRequest{nonceP, sig}
    S->>P: AuthResponse{nonceS, sig}  (reject if not paired)

    P->>S: SyncRequest{sinceCursor, lastSeenIds}
    S->>ST: Read records newer than cursor
    ST-->>S: Record batch (day-partitioned)
    loop batched, incremental
        S->>S: Encrypt batch (AES-256-GCM, sessionKey, counter++)
        S->>P: Payload(encrypted batch + MAC + seq)
        P->>P: Verify seq+MAC, decrypt, validate schema
        P->>P: Dedup by record id, persist to encrypted store
        P->>S: Ack{upToSeq}
    end
    S->>P: SyncComplete{newCursor, counts}
    P->>P: Save cursor, update dashboard
    P->>N: disconnect()
    P-->>PU: Notify: "N new activities, M locations synced"
```

**Failure branches:** device unavailable → "not in range" notice; interrupted mid-transfer → acked batches are kept, cursor advances only on confirmed persist, rest resumes next sync (no duplicates, no data loss); auth fail → abort + "re-pair"; Secondary paused → declines connection with a clear reason. After success or failure the transport is **disconnected** (no lingering channel).
