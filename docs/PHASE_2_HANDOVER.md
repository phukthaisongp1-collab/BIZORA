# BIZORA — Phase 2 Handover Record

## Phase and Acceptance Status

- **Phase:** 2 — Android Application Foundation
- **Implementation:** Foundation files committed to `main`
- **Formal acceptance:** **BLOCKED — Build and JVM Unit Tests pass; Emulator instrumentation verification is still running**
- **Canonical branch:** `main`
- **Date:** 2026-12-14
- **Specification baseline:** `docs/PHASE_1_SPECIFICATION.md`

This record is a durable continuation point. The implementation must not be considered Phase 2 accepted until the phase-end workflow has completed successfully and its results have been reviewed. No test requirement has been waived.

## 1. Work Implemented

1. Created the Android Gradle project and app module.
2. Added the Gradle 9.6.0 Wrapper files.
3. Configured Kotlin 2.5.0, Jetpack Compose, Room 2.8.5, and KSP 2.3.10.
4. Added the Compose application entry screen and Android Application class.
5. Added the Phase 1 transaction entity, enum, stable type converter, Room database, and DAO contract.
6. Added Room instrumentation tests for CRUD, history ordering, inclusive-start/exclusive-end date range behavior, and persistence after database reopen.
7. Added a Compose instrumentation test for the application entry screen and a JVM unit test.
8. Updated the Phase verification workflow to run on this workflow-file change and remain manually dispatchable for later phase runs. It performs a full build, unit tests, and Android Emulator instrumentation tests, and uploads available evidence.
9. Fixed Emulator startup for Linux CI runners by setting `ANDROID_I_WANT_MY_TCG: "yes"` on the Emulator runner step. This enables the emulator's documented software CPU emulation fallback when hardware acceleration is unavailable; no verification step or test was removed.
9. Corrected the AGP version in the Phase 1 specification after checking the official Kotlin/AGP compatibility matrix.

No income/expense entry UI, dashboard calculations, reporting, charts, networking, analytics, advertising, cloud sync, or other out-of-scope features were added.

## 2. Toolchain Baseline

| Component | Version / setting |
|---|---|
| Kotlin | 2.5.0 |
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| JDK | 17 |
| compileSdk | 37.2 (minorApiLevel 2) |
| targetSdk | 36 |
| minSdk | 26 |
| Compose BOM | 2026.12.00 |
| Room | 2.8.5 |
| KSP | 2.3.10 |
| Application ID | `com.bizora.app` |

AGP was corrected from 9.5.0 to 9.4.1 because Kotlin 2.5.0's published compatibility matrix lists AGP support through 9.4.1. AGP 9.4 supports API 37 and requires Gradle 9.6.0 and JDK 17. The Compose BOM 2026.12.00 resolves artifacts requiring API 37.1+, so compileSdk is set to API 37.2 with the AGP minorApiLevel setting; targetSdk remains 36. KSP 2.3.x is no longer tied to a Kotlin version and satisfies the AGP 9.x KSP runtime constraint. Product scope and Android SDK targets were not changed.

## 3. Important Files

- `settings.gradle.kts` — Gradle project and repositories.
- `build.gradle.kts` — root plugin declarations.
- `gradle/libs.versions.toml` — pinned plugin and dependency versions.
- `gradle.properties` — AndroidX and Gradle settings.
- `gradle/wrapper/gradle-wrapper.properties` — Gradle 9.6.0 distribution.
- `gradle/wrapper/gradle-wrapper.jar`, `gradlew`, `gradlew.bat` — wrapper runtime and scripts.
- `app/build.gradle.kts` — Android, Compose, KSP, Room, and test configuration.
- `app/src/main/java/com/bizora/app/MainActivity.kt` — Compose application entry screen.
- `app/src/main/java/com/bizora/app/BizoraApplication.kt` — lazy Room database provider.
- `app/src/main/java/com/bizora/app/data/local/` — entity, enum, converter, DAO, and database.
- `app/src/androidTest/` — Room and Compose instrumentation tests.
- `app/schemas/com.bizora.app.data.local.BizoraDatabase/1.json` — generated Room schema version 1.
- `app/src/test/` — JVM unit test.
- `.github/workflows/phase-verification.yml` — full Phase verification workflow.
- `docs/PHASE_1_SPECIFICATION.md` — corrected compatible toolchain baseline.
- `docs/PHASE_1_HANDOVER.md` — compatibility correction note.
- `docs/ROADMAP.md` — Phase 2 implementation and acceptance status.

## 4. Verification Commands and Environment

Required commands:

```bash
./gradlew --no-daemon clean testDebugUnitTest assembleDebug
./gradlew --no-daemon connectedDebugAndroidTest
```

The GitHub Actions workflow runs these commands in order, using JDK 17, Android SDK platform 37, build-tools 36.0.0, and an API 36 Google APIs x86_64 emulator.

Local execution environment inspected before implementation:
- OpenJDK 21.0.12.1 is installed; JDK 17 is not the active local JDK.
- A system `gradle` command is not installed.
- `ANDROID_HOME` is not configured and no Android SDK was available.
- The container could not resolve `raw.githubusercontent.com`, so a local Android build/emulator run was not possible.
- The Gradle Wrapper JAR and scripts were retrieved from the official Gradle repository source and added to this project; the distribution URL is pinned to Gradle 9.6.0.

Actual results at handover creation:
- Source/configuration files: committed; final repository contents must be verified.
- Local Gradle build: **BLOCKED / NOT RUN**.
- Local unit tests: **BLOCKED / NOT RUN**.
- Local Emulator/instrumentation tests: **BLOCKED / NOT RUN**.
- GitHub Actions run #1: **FAILURE** at `Set up Android SDK` (run ID `49289625866`). The action attempted to install the obsolete SDK package `tools`; the log reported `Warning: Failed to find package 'tools'` and the SDK setup step exited with code 1.
- Because SDK setup failed, the compile SDK installation, Gradle Build/unit-test step, and Emulator instrumentation step were skipped. They were **NOT RUN**, not passed.
- Workflow correction 1: request `platform-tools` only; this fixed the obsolete `tools` package failure.
- GitHub Actions run #2: **FAILURE** at `Install compile SDK and build tools` (run ID `49289824319`). The SDK repository did not contain the package path `platforms;android-37`; logs reported `Warning: Failed to find package 'platforms;android-37'`.
- Android 17's minor API platform packages use explicit minor identifiers. Workflow corrected to install `platforms;android-37.0`; this allowed SDK setup to pass.
- GitHub Actions run #3: **FAILURE** at `Build and run unit tests` (run ID `49290054766`). `:app:checkDebugAarMetadata` reported six Compose 1.13.1 artifacts require API 37.1 or later, while the project compiled against API 37.0. The workflow and app configuration are being updated to compile against API 37.2 (`minorApiLevel = 2`) and install `platforms;android-37.2`. Unit tests and Emulator tests did not run because the build stopped at AAR metadata validation.
- GitHub Actions run #4 (`49290444905`) tested commit `e62ba97d57cee70f2a136c41f10c7c2431e42753`: Android SDK setup and API 37.2 installation passed; `./gradlew --no-daemon clean testDebugUnitTest assembleDebug` **PASSED**, including JVM Unit Tests. Emulator startup failed with `Software CPU emulation (-accel off) is not supported` because the Linux runner had no hardware CPU accelerator and the TCG fallback was not enabled.
- Root cause correction: workflow commit `b18ad2c675504a766688d9b030cf747de34b746d` adds `ANDROID_I_WANT_MY_TCG: "yes"` to the Emulator runner step. This permits software CPU emulation on the hosted Linux runner; it does not disable or reduce any tests.
- GitHub Actions run #5 (`49293939449`) tests commit `b18ad2c675504a766688d9b030cf747de34b746d`: SDK setup, API 37.2 installation, `./gradlew --no-daemon clean testDebugUnitTest assembleDebug`, and JVM Unit Tests **PASSED**. Emulator instrumentation is **IN PROGRESS**; do not claim Emulator PASS until the workflow finishes.

## 5. Outstanding Items and Risks

1. Review GitHub Actions run #5 (`49293939449`) and verify the Android Emulator instrumentation result.
2. Fix any actual build or test failures without weakening tests.
3. Room KSP generated the version 1 schema during workflow run #3; the generated file has been committed at `app/schemas/com.bizora.app.data.local.BizoraDatabase/1.json`. Reconfirm it after the next successful build.
4. Confirm APK installation, app launch, and Compose screen visibility on the API 36 emulator.
5. Review full verification evidence and update this handover and Roadmap with exact run ID, commit SHA, results, and remaining limitations.
6. Revisit Phase 0 and Phase 1 blocked verification status when evidence supports it; do not automatically mark either accepted.

## 6. Ordered Next Steps

1. Check workflow run #5 (`49293939449`) after its Emulator step completes.
2. If Emulator startup or instrumentation fails, inspect logs and correct the underlying source/configuration issue without reducing the test standard.
3. Re-run the required full verification after fixes using the manual workflow dispatch.
4. Verify the committed Room schema JSON remains synchronized with the next successful build.
5. Update the Phase 2 handover and Roadmap with verified evidence.
6. Close Phase 2 only after Build, automated tests, Emulator installation/launch, and required Phase 2 acceptance checks all pass.
7. Begin Phase 3 income/expense recording only after Phase 2 acceptance.

## 7. Governance

- All Version 1 work is committed directly to `main`.
- No feature branches, PRs, force-pushes, resets, or history rewrites were used.
- No signing, keystore, official release, or distribution configuration was changed.
- No testing standard was reduced.
- This handover does not claim Phase 2 is closed.
