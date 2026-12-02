# Enough

An Android app that stops short-form-video "time blindness" by tracking per-app foreground time, warning at 80% of a daily budget, and optionally intercepting the app when the budget is spent.

Package: `com.real1editor.enough` · Kotlin + Jetpack Compose · minSdk 26 / targetSdk 34

**Live website:** <https://enough-delta-wine.vercel.app/> · **Download:** <https://github.com/real1editor/enough/releases/latest>

## Features

- **App picker** — search every installed launchable app, see its real launcher icon, and set a daily budget in minutes or hours.
- **Quiet tracking** — a foreground service polls `UsageStatsManager.queryEvents()` once per second and accumulates active foreground seconds per tracked app. State resets at local midnight.
- **Heads-up warning** — high-priority notification at 80% of the daily budget.
- **Limit notification** — high-priority alert when the budget is reached.
- **Kick-Out Mode (off by default)** — starts a full-screen, non-dismissible `BlockerActivity` over the tracked app, with a single **Exit to Home** action. While the app is locked, re-entry re-shows the blocker instead of the target app. If display-over-other-apps is revoked, the dashboard and affected card show a direct **Grant** action.
- **Adaptive icon** — safe-zone artwork with a charcoal background, emerald mark, round launcher fallback, and a single-tint Android 13+ themed icon.
- **Cooldown friction lock** — enabling Kick-Out starts a short cooldown; disabling it before the cooldown expires is blocked with an explanatory dialog.
- **Boot recovery** — `BootReceiver` restarts monitoring after reboot or app replacement.

## Setup on a device

Grant the three onboarding permissions from the dashboard:

1. **Usage access** — required for foreground-app tracking.
2. **Display over other apps** — required for Kick-Out to appear above the tracked app.
3. **Notifications** (Android 13+) — required for warnings and limit alerts.

Without overlay permission, the app still notifies when a budget is reached; Kick-Out simply cannot display. The dashboard warns only when a tracked app actually has Kick-Out enabled, so monitoring alone never produces a false prompt.

## Build

```powershell
.\gradlew.bat compileDebugKotlin   # required verification command
.\gradlew.bat testDebugUnitTest    # JVM unit tests
.\gradlew.bat lintDebug            # Android lint
.\gradlew.bat assembleDebug        # produces app/build/outputs/apk/debug/app-debug.apk
```

All dependency versions live in `gradle/libs.versions.toml`. The repository includes a local toolchain under `.toolchain/` (JDK 17 + Gradle 8.7) so the build works even when public mirrors are unreachable; the wrapper falls back to `gradle/wrapper/gradle-wrapper.properties` when that directory is absent. `local.properties` points at the Android SDK.

Debug builds include a **Test blocker screen** button on the dashboard for verifying Slice 1 behaviour. It is compiled out of release builds.

## Quality checks

GitHub Actions (`.github/workflows/ci.yml`) runs compile, unit tests, lint and debug packaging on every push and pull request, then uploads the debug APK as an artifact. Dependabot checks Gradle and Actions versions weekly.

Unit tests cover the budget evaluator, cooldown policy, elapsed-time formatting and repository state transitions (25 tests). Alert and lock state is persisted in Room, so tests use `InMemoryTrackedAppRepository`, which mirrors the same contract without an emulator. Android lint currently reports no issues.

## Project docs

- [`docs/DEVICE_QA.md`](docs/DEVICE_QA.md) — device matrix, permission/blocker/accessibility checks, OEM battery notes.
- [`docs/TOOLCHAIN_MIGRATION.md`](docs/TOOLCHAIN_MIGRATION.md) — the planned v1.2.0 Android build-stack upgrade.
- [`docs/PLAY_STORE.md`](docs/PLAY_STORE.md) — policy declarations, Data safety answers, listing copy, and submission checklist.

## Website

The free public landing page is deployed on Vercel Hobby at <https://enough-delta-wine.vercel.app/>. It is built from the `web/` directory with no build command; settings are in `vercel.json` and `web/README.md`.

Preview the same files locally with:

```powershell
python -m http.server 4173 --directory web
```

Then open <http://localhost:4173>.

## Releases

Pushing a `v*` tag (for example `v1.1.0`) runs `.github/workflows/release.yml`. It derives `versionName` and `versionCode` from the tag, builds a signed APK, verifies the signature and version metadata with `apksigner`/`aapt2`, generates `app-release.sha256`, and publishes both on the GitHub Release page. The website download buttons point to `https://github.com/real1editor/enough/releases/latest`.

The current public release is [`v1.1.1`](https://github.com/real1editor/enough/releases/tag/v1.1.1), with `app-release.apk` and `app-release.sha256`. It reports `versionCode 10101`, `versionName 1.1.1`. Its verified SHA-256 is:

```text
42af345ea38b3e091f84ea37a1d4a3df866b5fae3ee50f6d4295ffee913c8076
```

`apksigner verify` confirms the APK is signed with APK Signature Scheme v2. Signer certificate SHA-256 digest: `1438857f3bb5f2ae5d7b05823be8090d8e9d188fa858a15bed48424c9b664991`.

Required repository secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`. Local debug builds do not need them.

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
- Usage-event polling is approximate (1 s granularity) and depends on the device granting usage access and allowing background execution of the foreground service.
- Overlay permission is required only for Kick-Out, not for monitoring. The dashboard warns and offers a direct **Grant** action when a tracked rule uses Kick-Out without it; notify-only mode remains intentionally supported.
- Daily usage, lock state and notification de-duplication flags are persisted in Room, but a forced stop of the app can still delay re-arming the blocker until the service is restarted.

Prior-art research and feasibility notes are in `RESEARCH.md`.
