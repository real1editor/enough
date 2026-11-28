# Contributing

Thanks for helping improve Enough.

## Development setup

1. Install Android Studio (or the Android SDK with platform 34 and build tools) and a JDK 17.
2. Point `local.properties` at your SDK, e.g. `sdk.dir=C:/Users/you/AppData/Local/Android/Sdk`.
3. Build from the terminal:

   ```powershell
   .\gradlew.bat compileDebugKotlin
   .\gradlew.bat testDebugUnitTest
   .\gradlew.bat assembleDebug
   ```

   On macOS/Linux use `./gradlew`.

The optional `.toolchain/` directory contains a pre-downloaded JDK/Gradle for machines with unreliable access to public mirrors; it is git-ignored.

## Code style

- Kotlin official style, 4-space indentation, trailing commas allowed (see `.editorconfig`).
- Keep business logic out of Composables; view models and plain Kotlin classes own decisions.
- Add or update JVM unit tests for changes to budget evaluation, cooldown policy, time formatting or repository behaviour.
- Do not commit `local.properties`, build outputs, IDE files or toolchain archives.

## Pull requests

- Keep one concern per PR and describe the user-visible effect.
- Make sure `compileDebugKotlin`, `testDebugUnitTest`, `lintDebug` and `assembleDebug` pass.
- GitHub Actions runs the same checks on every PR; Dependabot keeps Gradle/Actions versions current.
