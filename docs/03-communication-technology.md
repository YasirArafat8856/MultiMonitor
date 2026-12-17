# 3. Communication Technology — Evaluation & Recommendation

## The hard constraint

> **No backend, no cloud, no relay.** Two devices can only talk if they are physically **near each other** (Bluetooth / Wi-Fi range). There is **no way** to sync across the internet without a reachable endpoint. This document picks the best *proximity* transport; it does not pretend remote sync is possible.

## Candidate comparison

| Criterion | BLE | Bluetooth Classic | Wi-Fi Direct | **Nearby Connections** | LAN Sockets |
|---|---|---|---|---|---|
| Range | 10–100 m | ~10 m | ~100 m | Adaptive (uses all) | Router range |
| Transfer speed | Very low (~KB/s) | ~1–2 Mbps | ~100+ Mbps | High (auto-picks Wi-Fi) | High |
| Battery | Lowest | Low–med | High | Managed/adaptive | Low (Wi-Fi already on) |
| Internet needed | No | No | No | **No** | **Needs shared LAN** (infra) |
| Security | App-layer | App-layer | WPS (weak-ish) | **Built-in encryption + auth token** | App-layer only |
| Android compat | API 18+ | Universal | Flaky across OEMs | API 16+ *(needs Play Services)* | Universal |
| Background limits | Heavy | Moderate | Heavy | Moderate (foreground OK) | Moderate |
| External infra | None | None | None | **None** | **Requires a router/AP** |
| Bulk transfer fit | Poor | Fair | Great | **Great** | Great |
| Dev complexity | High (GATT) | Medium | **High** (OEM bugs) | **Low** | Medium |

### Notes per option
- **BLE** — superb for tiny control messages and battery, but GATT throughput is far too slow for syncing days of usage + location records. Good as a *control* channel, bad as a *bulk* channel.
- **Bluetooth Classic** — workable RFCOMM sockets, but pairing UX is clunky and speed is marginal for bulk.
- **Wi-Fi Direct** — fastest raw transport, but the Android API is **notoriously inconsistent across OEMs** (group-owner negotiation failures), making it fragile for a product.
- **LAN sockets** — fast and simple, **but requires both devices on the same Wi-Fi network = infrastructure**, which the spec forbids. Rejected on that basis (kept only as an optional "same-Wi-Fi fast path").
- **Nearby Connections** — Google's abstraction that **automatically negotiates Bluetooth, BLE, and a Wi-Fi hotspot** under one API, with **built-in payload encryption and an authentication token** shown on both devices. Fully offline, no router, no backend.

## ✅ Recommendation: **Nearby Connections API** (`P2P_CLUSTER` strategy)

### Why
1. **Backend-free & offline** — negotiates a direct link (incl. its own Wi-Fi hotspot) with zero infrastructure. Exactly the spec's model.
2. **Handles both message sizes** — small control frames *and* bulk encrypted sync payloads (via `Payload.Type.BYTES` and `Payload.Type.STREAM`).
3. **Security built in, and it strengthens pairing** — Nearby surfaces an **authentication token** on connect. We bind our pairing to it: the token defeats man-in-the-middle, and we layer our own ECDH + AES-256-GCM on top (so we never rely on the transport alone). This directly satisfies *"OTP alone must not be sufficient authentication."*
4. **Lowest implementation risk** — one API instead of hand-rolling GATT + Wi-Fi Direct group negotiation and their OEM quirks.
5. **Manual, foreground, proximity sync** — matches the spec's "sync only on button press" perfectly; we only advertise/discover during an active pairing or sync session, then stop (battery-friendly).

### The one cost
Requires **Google Play Services** on both devices. Acceptable for the vast majority of consumer Android phones. Documented as a prerequisite.

## Fallback plan (designed for, implemented if time allows)

The transport sits behind a `P2PTransport` interface so it can be swapped:
- **Primary fallback:** BLE control channel + Wi-Fi Direct bulk channel (no Play Services).
- **Opportunistic fast path:** if both devices are already on the same Wi-Fi, a direct TCP socket (still app-layer encrypted) for faster bulk transfer.

Phase 1–4 ship on Nearby Connections; the interface keeps the door open without blocking delivery.

## How this maps to the sync flow
Discover → request connection → **both users confirm the Nearby auth token** → our ECDH/OTP-bound handshake → authenticated session key → encrypted record transfer → disconnect. Full flow in [05-sequence-diagrams](05-sequence-diagrams.md).
