# Enough — prior art & feasibility research

## Verdict

Yes — apps with this exact purpose and a very similar architecture already exist. The closest
open-source match is **Nudge** (`dev.astraedus.nudge`), which implements per-app daily budgets,
hard blocking, full-screen block screens, app groups, schedules, scroll counters and "auto-kick"
on top of `AccessibilityService` + `UsageStatsManager` + Room + DataStore, with Jetpack Compose and
minSdk 26 — almost the same stack and structure as Enough.

## Closest matches

| App | Type | What it does | How it works |
| --- | --- | --- | --- |
| **Nudge** (`dev.astraedus.nudge`) | Open source, GPL-3.0, Play + F-Droid | Per-app daily budgets, hard block, delay-to-open / breathing friction, block YouTube Shorts / Instagram Reels / TikTok For You, interaction counter with auto-kick after N scrolls, schedules, grayscale, usage dashboard | `AccessibilityService` detects foreground app and in-app navigation; `UsageStatsManager` for screen time; overlay block screens; Room + DataStore; Compose/Material3; Hilt; no internet permission |
| **Stop** (`burakgon/stop`) | Open source, GPL-3.0 | Force-stops selected apps shortly after you leave them; stops them again if something wakes them | Uses **Shizuku** (adb/root-level helper) with `IUidObserver`; hidden APIs; no root required but needs Shizuku running |
| **Digital Wellbeing** (Google), **ActionDash**, **StayFree**, **AppBlock**, **StayFocused** | Commercial | App timers, schedules, block/limit modes, usage dashboards | Accessibility service / usage stats / VPN or device-admin depending on vendor |
| **one sec**, **ScreenZen** | Commercial | "Friction before opening" — a delay/breathing gate before a social app opens | Accessibility service detecting app launch, then a full-screen gate |

Key sources:
- https://github.com/astraedus/nudge — README documents the full feature set, permissions and blocking pipeline.
- https://github.com/burakgon/stop — README documents force-stopping via Shizuku and why plain Android cannot.
- Nudge's README also notes that ActionDash/StayFree were acquired by a data-intelligence company — a privacy argument for an open/local-only design.

## What Android actually allows

1. **You cannot force-stop a third-party app from a normal SDK app.** `ActivityManager.forceStopPackage()` is a hidden, signature/privileged API. Options are:
   - overlay/Activity interception (what Enough does) — no root, Play-safe;
   - `AccessibilityService` that detects the target launch and sends Home/back (Nudge's approach);
   - Shizuku or root helper for real force-stop (Stop's approach);
   - Device Owner / kiosk mode (only for enterprise-owned devices).
2. **Full-screen `BlockerActivity` with `FLAG_ACTIVITY_NEW_TASK`** is the reliable, permission-light way to cover the target app. `SYSTEM_ALERT_WINDOW` alone cannot reliably intercept all input on modern Android, so the Activity is the primary mechanism and the overlay permission is kept for future friction UI.
3. **Re-entry interception** must be driven by a foreground-change signal. `UsageStatsManager.queryEvents()` polling works but is racy and can be delayed by Doze; an `AccessibilityService` with `TYPE_WINDOW_STATE_CHANGED` filtered to target packages is significantly more reliable. This is the recommended next hardening step for Enough.
4. **Foreground service requirements (API 34+):** `FOREGROUND_SERVICE_SPECIAL_USE` plus a declared `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` and a Play Store declaration are mandatory.
5. **Permissions:** `PACKAGE_USAGE_STATS`, `SYSTEM_ALERT_WINDOW` and `POST_NOTIFICATIONS` (runtime on API 33+) all require Settings/runtime flows; none are auto-granted.
6. **Privacy:** like Nudge, Enough should keep all data local and declare no internet permission — a real differentiator vs. commercial blockers.

## How Enough compares / differentiates

- Same achievable core as Nudge (budgets + notifications + block screen), but with a distinct, explicit **"Kick-Out Mode" toggle that is OFF by default** and a **cooldown friction lock** when users try to switch it off mid-binge.
- Minimal, intentionally calm dark Compose UI with per-app progress, budget chips and direct permission deep links.
- No Accessibility permission required for v1 — Enough only needs usage access, overlay and notifications. That is a privacy advantage over most competitors, at the cost of slightly less reliable interception than Nudge's Accessibility-based approach.
- No analytics, no accounts, no internet permission.

## Recommended follow-ups after v1

- Add an optional `AccessibilityService` (package-filtered, no text/keystroke reading) for instant launch interception — mirroring Nudge.
- Request battery-optimization exemption with a clear in-app explanation; otherwise 1s polling may stall in Doze.
- Add in-app feature blocking (Shorts/Reels/For You) only if Accessibility is adopted.
- Consider Shizuku-based force-stop as an **opt-in advanced mode** if users demand true kick-out.
