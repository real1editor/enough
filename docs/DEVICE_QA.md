# Device QA checklist

Status: **partial pass on Samsung SM-A125F (Galaxy A12), Android 11, One UI.**
Verified on hardware: release install, permissions, add-app picker, real icons,
budget presets, decimal-hour entry (`30 min → 0.5 h`, `1.5 h → 90 min`), numeric
IME Done, tracking notification (`TikTok Lite · 1:32 of 60 min`), private lock
screen visibility, blocker launch at limit, back-key consumption, Exit to Home,
and blocker re-entry. Still outstanding: launcher-mask screenshots, TalkBack,
font-scale sweeps, reboot persistence, and other OEM families.

Signed `v1.1.1` was re-verified on the same device after release: `versionCode 10101`, `versionName 1.1.1`, `30 min → 0.5 h`, and `1.5 h → 90 min`.

## Install

1. Uninstall any debug build first. Debug and release signatures differ, so an
   in-place update will fail.
2. Install the release APK from
   <https://github.com/real1editor/enough/releases/latest>.
3. Verify it against the published checksum before installing:

   ```powershell
   Get-FileHash .\app-release.apk -Algorithm SHA256
   ```

4. Confirm `Settings → Apps → Enough` reports version `1.1.0` (versionCode `3`).

## Device matrix

Run at least one pass on each family available to you:

| Device family | Android | Priority |
| --- | --- | --- |
| Pixel / stock Android | 14 or 15 | Required |
| Samsung One UI | 13–15 | Required |
| Xiaomi HyperOS / MIUI | 13–15 | High |
| OnePlus / Oppo / Realme | 13–15 | High |
| Android 8.0 emulator (minSdk 26) | 8.0 | Required |
| Tablet / large screen | 13+ | Optional |

## Functional pass

### Onboarding and permissions

- [ ] Permission rows explain usage access, overlay, and notifications honestly.
- [ ] Each **Grant** button opens the correct system screen.
- [ ] Returning from Settings refreshes the permission state without a restart.
- [ ] Denying notifications leaves the app usable in notify-only mode.
- [ ] With overlay denied, the dashboard warns only when a tracked rule has
      Kick-Out enabled.

### App picker and icons

- [ ] Search filters by app name and package name.
- [ ] Installed apps show their real launcher icon.
- [ ] Scrolling stays smooth; icons load off the main thread.
- [ ] An uninstalled tracked app falls back to the letter avatar.
- [ ] TalkBack announces the app name; decorative icon has no duplicate label.

### Budget editor

- [ ] `min` / `h` toggle updates the field immediately.
- [ ] Presets wrap instead of clipping on a narrow screen.
- [ ] Numeric keyboard opens with a **Done** action.
- [ ] **Done** dismisses the keyboard.
- [ ] **Edit budget** brings the card header (`0:00` / status) back into view.
- [ ] Every change shows the brief **Saved** pill.
- [ ] No clipped card edges, stray dots, or progress-bar artifacts at `0:00`,
      mid-progress, or the daily limit.

### Tracking and reset

- [ ] Usage accumulates only for tracked apps in the foreground.
- [ ] The monitoring notification stays visible while monitoring is on.
- [ ] Toggling monitoring off stops accumulation.
- [ ] At local midnight, elapsed time, warning state, and lock state reset.
- [ ] Reboot restarts monitoring when monitoring was enabled.
- [ ] App update (reinstall over the same signature) restarts monitoring.

### Notifications

- [ ] 80% warning notification appears once.
- [ ] Limit notification appears once when the budget is reached.
- [ ] Lock-screen preview hides usage detail (channel is `VISIBILITY_PRIVATE`).
- [ ] Tapping a notification opens Enough, not the tracked app.
- [ ] Notification permission denial is handled without a crash.

### Kick-Out Mode

- [ ] Kick-Out is off by default.
- [ ] Enabling starts the cooldown.
- [ ] Disabling before cooldown expires shows the explanatory dialog.
- [ ] At the limit, the full-screen blocker appears over the tracked app.
- [ ] Back gesture and system back do not dismiss the blocker.
- [ ] Recents does not expose the blocked app behind the blocker.
- [ ] Returning to the tracked app re-shows the blocker.
- [ ] **Exit to Home** leaves the blocker.
- [ ] The blocker is not resizable into split-screen on a phone.
- [ ] Screenshots are blocked by `FLAG_SECURE`.
- [ ] Revoking overlay while Kick-Out is enabled shows the card/dashboard
      warning and **Grant** action.
- [ ] Granting overlay and returning restores the blocker behavior.

### Launcher icon

- [ ] Circle mask, squircle mask, and One UI rounded-square mask do not clip the
      emerald mark.
- [ ] Android 13+ themed icon shows a single-tint pause mark.
- [ ] `ic_launcher_round` is used on launchers that request a round icon.
- [ ] No white or purple legacy icon appears.

### Accessibility and layout

- [ ] Font scale 85%, 100%, 130%, and 200%: no clipped labels or buttons.
- [ ] RTL layout mirrors without breaking the header or budget controls.
- [ ] Touch targets are at least 48dp.
- [ ] Three-button and gesture navigation both respect system insets.
- [ ] Blocker CTA contrast remains readable.
- [ ] TalkBack can reach every control; dialogs are dismissible.

### OEM background survival

- [ ] Samsung: battery **Unrestricted**, not in Sleeping/Deep sleeping apps.
- [ ] Xiaomi: Autostart on, battery **No restrictions**, app locked in Recents.
- [ ] Oppo/Realme/OnePlus: background activity allowed, auto-launch allowed.
- [ ] Huawei: Auto-start allowed, battery **Manual** with background allowed.
- [ ] After reboot, usage access and overlay are still granted.

Record failures with device model, Android version, OEM build, exact steps,
screen recording or screenshots, and whether the issue reproduces after a
reboot. File them at
<https://github.com/real1editor/enough/issues>.
