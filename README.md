# Enough

An Android app that stops short-form-video "time blindness" by tracking per-app foreground time, warning at 80% of a daily budget, and optionally intercepting the app when the budget is spent.

Package: `com.real1editor.enough` · Kotlin + Jetpack Compose · minSdk 26 / targetSdk 34

## Features

- **App picker** — search every installed launchable app and set a daily budget in minutes or hours.
- **Quiet tracking** — a foreground service polls `UsageStatsManager.queryEvents()` once per second and accumulates active foreground seconds per tracked app. State resets at local midnight.
- **Heads-up warning** — high-priority notification at 80% of the daily budget.
- **Limit notification** — high-priority alert when the budget is reached.
- **Kick-Out Mode (off by default)** — starts a full-screen, non-dismissible `BlockerActivity` over the tracked app, with a single **Exit to Home** action. While the app is locked, re-entry re-shows the blocker instead of the target app.
- **Cooldown friction lock** — enabling Kick-Out starts a short cooldown; disabling it before the cooldown expires is blocked with an explanatory dialog.
- **Boot recovery** — `BootReceiver` restarts monitoring after reboot or app replacement.

## Setup on a device

Grant the three onboarding permissions from the dashboard:

1. **Usage access** — required for foreground-app tracking.
2. **Display over other apps** — required for Kick-Out to appear above the tracked app.
3. **Notifications** (Android 13+) — required for warnings and limit alerts.

Without overlay permission, the app still notifies when a budget is reached; Kick-Out simply cannot display.

## Build

```powershell
.\gradlew.bat compileDebugKotlin   # required verification command
.\gradlew.bat assembleDebug        # produces app/build/outputs/apk/debug/app-debug.apk
```

The repository includes a local toolchain under `.toolchain/` (JDK 17 + Gradle 8.7) so the build works even when public mirrors are unreachable. The standard Gradle wrapper scripts fall back to `gradle/wrapper/gradle-wrapper.properties` when that directory is absent. `local.properties` points at the Android SDK.

Debug builds include a **Test blocker screen** button on the dashboard for verifying Slice 1 behaviour. It is compiled out of release builds.

## Architecture

| Layer | Main files |
| --- | --- |
| UI | `ui/dashboard`, `ui/picker`, `ui/onboarding`, `ui/theme` |
| Monitoring | `service/UsageTrackerService`, `service/NotificationHelper`, `monitor/UsageEventPoller`, `monitor/DailyLimitEvaluator`, `monitor/BlockerLauncher` |
| Blocking | `BlockerActivity`, `blocker/BlockerCoordinator` |
| Data | `data/db` (Room), `data/datastore` (Preferences), `data/repository`, `data/model` |
| Bootstrap | `EnoughApplication` (`AppContainer`), `service/BootReceiver` |

Dependencies are provided manually through `AppContainer`; there is no DI framework.

## Known limitations

- Android exposes no public API to force-stop a third-party app. Kick-Out works by covering the target app with an activity, not by killing its process. True force-stop would require Shizuku, root, device-owner privileges, or an accessibility service.
- The "app is locked" set is kept in memory by the foreground service. If the service process is killed entirely, the in-memory lock is lost; the daily usage total itself is persisted.
- Usage-event polling is approximate (1 s granularity) and depends on the device granting usage access and allowing background execution of the foreground service.

Prior-art research and feasibility notes are in `RESEARCH.md`.
