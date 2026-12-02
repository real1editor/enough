# Android toolchain migration plan

The v1.1.0 build stack is pinned intentionally. Dependabot is configured to
ignore these dependencies because bumping one in isolation produces red builds:
AGP, Kotlin, KSP, Compose, the core AndroidX libraries, Room, DataStore,
coroutines, and the Gradle wrapper all move together with `compileSdk`.

Do this as a dedicated branch and a dedicated release. Do not mix it with product
or UI work.

## Current baseline

| Component | Version |
| --- | --- |
| Gradle wrapper | 8.7 |
| Android Gradle Plugin | 8.6.1 |
| Kotlin | 2.0.20 |
| KSP | 2.0.20-1.0.25 |
| Compose BOM | 2024.09.03 |
| compileSdk / targetSdk | 34 / 34 |
| minSdk | 26 |
| Java | 17 |
| Room | 2.6.1 |
| DataStore | 1.1.1 |
| coroutines | 1.9.0 |

## Candidate target

These are the versions Dependabot proposed. Treat them as candidates, not a
guaranteed matrix — confirm the official AGP/Kotlin/Compose compatibility tables
before starting.

| Component | Candidate |
| --- | --- |
| Gradle wrapper | 8.14.8, or the version required by the chosen AGP |
| Android Gradle Plugin | 9.5.3 |
| Kotlin | 2.4.21 |
| KSP | matching Kotlin release |
| Compose BOM | 2026.11.01 |
| compileSdk / targetSdk | 35 or 36, per AGP requirement |
| Room | 2.8.5 |
| DataStore | 1.3.0 |
| coroutines | 1.11.0 |

AGP 9 and current Compose BOM releases may also require a newer Gradle and JDK
than the current stack. Update the wrapper and JDK first, then the plugins.

## Order of work

1. Create the branch:

   ```powershell
   git switch -c chore/toolchain-v1.2.0
   ```

2. Update the Gradle wrapper to the version required by the target AGP:

   ```powershell
   .\gradlew.bat wrapper --gradle-version 8.14.8
   ```

3. Update `gradle/libs.versions.toml` in this order:
   - AGP
   - Kotlin and the Compose compiler plugin
   - KSP
   - Compose BOM
   - core-ktx, activity-compose, lifecycle
   - Room
   - DataStore
   - coroutines

4. Update `app/build.gradle.kts`:
   - `compileSdk` and `targetSdk`
   - `buildToolsVersion` if the chosen AGP requires it
   - Java/Kotlin JVM target if the toolchain moves to 21

5. Resolve AGP DSL changes and Compose compiler changes. Kotlin 2.x keeps the
   Compose plugin, but check for removed or renamed DSL properties.

6. Check Room:
   - keep `MIGRATION_1_2` and the existing schema unchanged
   - run a migration test from v1 to v2
   - confirm KSP generates the schema without warnings

7. Run the full gate:

   ```powershell
   .\gradlew.bat compileDebugKotlin compileReleaseKotlin testDebugUnitTest lintDebug
   ```

8. Run the device QA checklist in `docs/DEVICE_QA.md`.

9. Re-enable Dependabot:
   - remove the per-dependency ignores from `.github/dependabot.yml`
   - keep the global `semver-major` ignore unless you intend to track majors
   - open one verification PR and confirm CI before merging

10. Ship as `v1.2.0`:

    ```powershell
    git add -A
    git commit -m "Upgrade Android toolchain for v1.2.0"
    git push origin main
    git tag -a v1.2.0 -m "Enough v1.2.0 - toolchain upgrade"
    git push origin v1.2.0
    ```

    The release workflow derives `versionName`/`versionCode` from the tag and
    verifies the signed APK before publishing.

## Risk areas

- **Kotlin metadata:** newer libraries compiled with a newer Kotlin can fail on
  the old compiler. This is why KSP and coroutines updates are frozen.
- **Compose compiler:** Kotlin and the Compose plugin must match exactly.
- **AGP 9:** may require Gradle 9.x, a newer JDK, and DSL migrations.
- **compileSdk:** AndroidX 1.16+ and Compose 2025+ releases may require SDK 35
  or 36. Update the GitHub workflow SDK install list at the same time.
- **Room:** do not edit the existing migration or schema in the same change.
- **Foreground service / overlay:** no behavioral changes belong in this
  migration. Re-run the blocker and permission tests afterward.
- **Release signing:** keep `KEYSTORE_FILE` conditional and never commit the
  keystore.

## Rollback

If the migration cannot be completed cleanly, delete the branch and keep
`v1.1.0` as the supported release. Do not merge a partially upgraded toolchain.
