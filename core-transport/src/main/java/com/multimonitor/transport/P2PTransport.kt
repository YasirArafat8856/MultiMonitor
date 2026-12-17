package com.multimonitor.transport

/**
 * Transport abstraction so the stack (Nearby Connections) can be swapped for a
 * BLE / Wi-Fi Direct fallback without touching callers. See docs/03.
 * The Nearby Connections implementation lands in Phase 2.
 */
interface P2PTransport {
    // TODO(Phase 2): advertise(), discover(), connect(), send(), receive(), disconnect()
}
