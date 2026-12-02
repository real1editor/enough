# Play Store submission pack

Status: **not submitted**. Enough currently ships as a free signed APK from
GitHub Releases. Use this document only if distribution moves to Google Play.

Policy text below is a drafting aid. Verify the current Play Console wording and
policy requirements before submitting; sensitive permissions can trigger manual
review.

## Sensitive permissions and declarations

### `FOREGROUND_SERVICE_SPECIAL_USE`

Manifest already declares:

```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
<service
    android:name=".service.UsageTrackerService"
    android:foregroundServiceType="specialUse">
    <property
        android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
        android:value="enough_usage_budget_monitoring" />
</service>
```

Suggested declaration:

> Enough runs a user-enabled foreground service that polls Android usage events
> to measure time spent in apps the user explicitly chose to track. It compares
> that time with a daily budget the user set and shows a local notification or a
> full-screen stop screen when the budget is reached. Tracking is opt-in per app,
> can be switched off from the dashboard, and all data stays on the device.

### `SYSTEM_ALERT_WINDOW`

Suggested declaration:

> Enough uses display-over-other-apps only to show its own full-screen stop
> screen over an app whose user-defined daily budget has been reached. The
> permission is requested from the dashboard with an explanation. It is not used
> for ads, overlays on unrelated apps, or remote content. Without it, Enough
> continues in notify-only mode and tells the user that Kick-Out cannot appear.

### `PACKAGE_USAGE_STATS`

Suggested declaration:

> Usage access is required to detect which app is in the foreground and count
> active seconds for apps the user explicitly tracks. It is not used to inspect
> content, keystrokes, or data inside other apps.

## Data safety answers

- Data collected: **none**
- Data shared: **none**
- Data stored on device: tracked app package names, display names, daily budgets,
  elapsed seconds, lock/alert state, monitoring preference, cooldown preference
- Account required: **no**
- Ads: **no**
- Analytics / crash reporting: **no**
- Network permission: **none**
- Backup: Room database and DataStore preferences are excluded from cloud backup
  and device transfer
- Encryption in transit: not applicable — no network transmission

## Store listing draft

**App name:** Enough

**Short description:** A calm daily time budget for the apps that steal your time.

**Full description:**

> Enough is a local-first Android app for short-form-video time blindness.
>
> Pick an app, set a daily budget in minutes or hours, and get a quiet heads-up
> at 80%. When the budget is spent, Enough can show a full-screen stop screen
> through optional Kick-Out Mode. A short cooldown makes impulsive disabling
> harder.
>
> No account. No ads. No analytics. No cloud profile. Usage totals, budgets, and
> lock state stay on your device.
>
> Enough needs usage access to count foreground time and, only for Kick-Out,
> display-over-other-apps to show the stop screen. Without overlay permission it
> still warns you in notify-only mode.

**Category:** Health & Fitness or Productivity (choose based on final positioning)

**Tags:** digital wellbeing, screen time, focus, habit

## Assets to prepare

- [ ] 512×512 Play Store icon (PNG, no transparency)
- [ ] 1024×500 feature graphic
- [ ] At least 4 phone screenshots (dashboard, budget editor, blocker, permissions)
- [ ] 7-inch and 10-inch tablet screenshots if targeting tablets
- [ ] Privacy policy URL: <https://enough-delta-wine.vercel.app/privacy.html>
- [ ] Promo video (optional)

Screenshots must be captured from a real device or emulator running the release
build. Do not use the website mockup or a debug build.

## Build format

Google Play requires an Android App Bundle for new apps. The current release
workflow publishes an APK. Add a Play-specific workflow step:

```bash
./gradlew bundleRelease
# app/build/outputs/bundle/release/app-release.aab
```

Keep the APK workflow for GitHub Releases, or publish both formats. Play App
Signing should be enabled; the existing upload keystore can remain the upload
key.

## Submission checklist

- [ ] Complete `docs/DEVICE_QA.md` on real hardware
- [ ] Run `.\gradlew.bat compileDebugKotlin compileReleaseKotlin testDebugUnitTest lintDebug`
- [ ] Build `bundleRelease` with the production keystore
- [ ] Complete Data safety, content rating, ads, and target-audience forms
- [ ] Add the privacy policy URL and support contact
- [ ] Provide the FGS and overlay declarations above
- [ ] Upload to internal testing first
- [ ] Verify install, permissions, tracking, notifications, and Kick-Out from the
      Play-installed build
- [ ] Promote to closed testing, then production
- [ ] Keep the GitHub APK release available for users who prefer direct install

## Policy risks

- `SYSTEM_ALERT_WINDOW` and usage access are sensitive and may receive manual
  review.
- The `specialUse` foreground-service subtype must match the declared use.
- A blocker that covers other apps must remain user-controlled, transparent, and
  easy to exit. Do not add remote configuration or hidden behavior before review.
- If Play rejects the overlay use, keep the GitHub APK channel and ship the
  notify-only variant on Play.
