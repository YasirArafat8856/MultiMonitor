# 11. UI Wireframes (ASCII)

Low-fidelity layout for every screen. Compose implementation in Phases 2–5.

## 11.1 Secondary (minimal — no dashboard)

```
┌──────── Consent (first run) ─────────┐   ┌──────── Pairing ─────────┐
│  MultiMonitor — Secondary            │   │  Pair with Primary       │
│                                      │   │                          │
│  This device will share, with your   │   │   Enter the 6-digit code │
│  consent:                            │   │   shown on the Primary:  │
│   • Which apps you use & for how long│   │      ┌─┐┌─┐┌─┐┌─┐┌─┐┌─┐  │
│   • Location (only while enabled)    │   │      └─┘└─┘└─┘└─┘└─┘└─┘  │
│                                      │   │                          │
│  Not collected: typed text, messages,│   │   [ Connect ]            │
│  passwords, screen content.          │   │   searching for device…  │
│                                      │   └──────────────────────────┘
│  [ I Agree & Continue ]  [ Exit ]    │
└──────────────────────────────────────┘

┌─────────────── Status (home) ────────────────┐
│  ● Paired with: Pixel-7 (Primary)            │
│                                              │
│  Monitoring .............. ● ON   [ Pause ]  │
│  Location tracking ....... ● ON   [ Pause ]  │
│                                              │
│  Permissions                                 │
│    Usage access .......... ✓ granted         │
│    Location (all time) ... ⚠ tap to fix      │
│    Notifications ......... ✓                 │
│                                              │
│  Last sync by Primary .... 2:14 PM today     │
│                                              │
│  [ Disconnect device ]   [ Delete my data ]  │
└──────────────────────────────────────────────┘
          (persistent FGS notification: "Monitoring active")
```

## 11.2 Primary

```
┌──────────────── Dashboard ─────────────────┐
│  MultiMonitor — Primary        [⟳ Sync now] │
│                                             │
│  Device: Pixel-7   ● Connected / Last 2:14  │
│  Total activities: 1,284   Locations: 342   │
│                                             │
│  Today's usage ───────────────────────────  │
│   Instagram   ▓▓▓▓▓▓▓▓  1h 12m              │
│   Chrome      ▓▓▓▓▓     42m                 │
│   YouTube     ▓▓▓       28m                 │
│                                             │
│  Last location: 23.81, 90.41  ±8m  2:10 PM  │
│  Movement: 3.2 km today                     │
│                                             │
│  [ Activity ]  [ Location ]  [ Settings ]   │
└─────────────────────────────────────────────┘

┌──────────── Activity History ──────────────┐   ┌──────────── Location ──────────────┐
│  🔎 search apps…                           │   │   ┌──────────────────────────────┐ │
│  Filters: [Date ▾][App ▾][Type ▾]          │   │   │     interactive map          │ │
│                                            │   │   │   ◍ last loc  ─── route       │ │
│  Dec 17  (newest first)                    │   │   │   • • • history points        │ │
│   2:05 PM Instagram      22m   ▸ details   │   │   └──────────────────────────────┘ │
│   1:40 PM Chrome          9m   ▸           │   │  Last: 23.81,90.41  ±8m            │
│   1:10 PM YouTube        14m   ▸           │   │  Distance today: 3.2 km           │
│  Dec 16                                    │   │  Moving 48m · Stationary 6h       │
│   …(lazy-loaded pages)…                    │   │  ⚑ Historical (synced) vs ◉ Live  │
└────────────────────────────────────────────┘   └────────────────────────────────────┘

┌──────── Session detail ────────┐   ┌──────── Settings / Pairing ────────┐
│  Instagram                     │   │  Paired devices                    │
│  com.instagram.android         │   │   Pixel-7   paired Dec 15  [Revoke] │
│  Start 2:05:11 PM              │   │                                    │
│  End   2:27:38 PM              │   │  [ Pair new device ]  → shows OTP   │
│  Duration 22m 27s              │   │                                    │
│  Sessions today: 4             │   │  Notifications ......... [on/off]  │
│  Daily total: 1h 12m           │   │  Clear local data ......  [ ... ]  │
└────────────────────────────────┘   └────────────────────────────────────┘
```

## 11.3 Notifications (Primary, post-sync)
```
✓ Sync complete — 37 new activities, 12 new locations
✗ Sync failed — device not in range. Tap to retry.
```

Design language: Material 3, single-accent, high-contrast, works in light/dark. "Historical synced" vs "live" location are visually distinct (icon + legend) per §6.4.
