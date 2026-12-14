# BIZORA — Phase 2 Handover Record

## Phase and Acceptance Status

- **Phase:** 2 — Android Application Foundation
- **Implementation:** Foundation files committed to `main`
- **Formal acceptance:** **ACCEPTED — Debug Build, JVM Unit Tests, and Android Emulator instrumentation all passed in GitHub Actions run #6**
- **Canonical branch:** `main`
- **Date:** 2026-12-14
- **Specification baseline:** `docs/PHASE_1_SPECIFICATION.md`

This record is the durable Phase 2 closeout and continuation point. Phase 2 acceptance is supported by the completed run #6 evidence below. No test requirement has been waived.

## 1. Work Implemented

1. Created the Android Gradle project and app module.
2. Added the Gradle 9.6.0 Wrapper files.
3. Configured Kotlin 2.5.0, Jetpack Compose, Room 2.8.5, and KSP 2.3.10.
4. Added the Compose application entry screen and Android Application class.
5. Added the Phase 1 transaction entity, enum, stable type converter, Room database, and DAO contract.
6. Added Room instrumentation tests for CRUD, history ordering, inclusive-start/exclusive-end date range behavior, and persistence after database reopen.
7. Added a Compose instrumentation test for the application entry screen and a JVM unit test.
8. Added the Phase verification workflow. It performs a full build, JVM unit tests, Android Emulator instrumentation tests, and uploads available evidence.
9. Updated the workflow to grant the Linux runner access to KVM before starting the Android Emulator. This uses hardware virtualization rather than relying on slow TCG software CPU emulation; no verification step or test was removed.
10. Corrected the AGP version in the Phase 1 specification after checking the official Kotlin/AGP compatibility matrix.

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

The GitHub Actions workflow runs these commands in order, using JDK 17, Android SDK platform 37.2, build-tools 36.0.0, and an API 36 Google APIs x86_64 emulator. Before Emulator startup, the workflow enables the runner's KVM device permissions and verifies that `/dev/kvm` is available.

Local execution environment inspected before implementation:
- OpenJDK 21.0.12.1 is installed; JDK 17 is not the active local JDK.
- A system `gradle` command is not installed.
- `ANDROID_HOME` is not configured and no Android SDK was available.
- The container could not resolve `raw.githubusercontent.com`, so a local Android build/emulator run was not possible.
- The Gradle Wrapper JAR and scripts were retrieved from the official Gradle repository source and added to this project; the distribution URL is pinned to Gradle 9.6.0.

Actual results:
- Local Gradle build: **BLOCKED / NOT RUN**.
- Local unit tests: **BLOCKED / NOT RUN**.
- Local Emulator/instrumentation tests: **BLOCKED / NOT RUN**.
- GitHub Actions run #1: **FAILURE** at `Set up Android SDK` (run ID `49289625866`). The action attempted to install the obsolete SDK package `tools`; the log reported `Warning: Failed to find package 'tools'`.
- Workflow correction 1: request `platform-tools` only; this fixed the obsolete `tools` package failure.
- GitHub Actions run #2: **FAILURE** at `Install compile SDK and build tools` (run ID `49289824319`). The SDK repository did not contain `platforms;android-37`.
- Workflow correction 2: install the explicit minor API package `platforms;android-37.0`.
- GitHub Actions run #3: **FAILURE** at `Build and run unit tests` (run ID `49290054766`). Compose 1.13.1 artifacts require API 37.1 or later, while the project compiled against API 37.0. The project and workflow were corrected to use API 37.2 (`minorApiLevel = 2`) and install `platforms;android-37.2`.
- GitHub Actions run #4 (`49290444905`) tested commit `e62ba97d57cee70f2a136c41f10c7c2431e42753`: SDK setup, API 37.2 installation, Debug Build, and JVM Unit Tests **PASSED**. Emulator startup failed because the Linux runner had no accessible hardware CPU accelerator and software CPU emulation was not enabled.
- Workflow correction commit `b18ad2c675504a766688d9b030cf747de34b746d` enabled `ANDROID_I_WANT_MY_TCG=yes`. This allowed the Emulator process to start, but run #5 showed the device remained unresponsive to ADB shell property queries. Gradle reported `Unknown API Level` and `ShellCommandUnresponsiveException`; the instrumentation tests could not run against a compatible device. This is an Emulator/runner infrastructure failure, not a passing instrumentation result.
- GitHub Actions run #5 (`49293939449`) tested commit `b18ad2c675504a766688d9b030cf747de34b746d`: SDK setup, API 37.2 installation, `./gradlew --no-daemon clean testDebugUnitTest assembleDebug`, and JVM Unit Tests **PASSED**. Emulator instrumentation **FAILED** because the software-emulated device did not become responsive enough for Android tooling to identify its API level.
- Current workflow correction: enable KVM access on the Linux runner before launching the Emulator, verify `/dev/kvm`, and explicitly allow hardware acceleration in the Emulator runner. This addresses the root environment limitation identified in runs #4 and #5 without changing the API level, test suite, or acceptance criteria.
- The new workflow run triggered by this correction must be reviewed before claiming Emulator PASS.

## 5. Final Phase 2 Verification Evidence

- **GitHub Actions run #6:** `49297569077`
- **Run URL:** https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49297569077
- **Tested commit:** `e75646a4ca97dfcef7f9207eb9fb117b330ce059` (KVM-enabled workflow correction)
- **Workflow conclusion:** **SUCCESS**
- **Debug build and JVM unit tests:** `./gradlew --no-daemon clean testDebugUnitTest assembleDebug` — **PASSED** (`BUILD SUCCESSFUL`).
- **KVM setup:** `/dev/kvm` was present and accessible (`crw-rw-rw-`); setup step **PASSED**.
- **Emulator:** API 36, Google APIs, x86_64, Pixel 6 AVD; boot completed and `sys.boot_completed` returned `1`.
- **Instrumentation:** `./gradlew --no-daemon connectedDebugAndroidTest` — **PASSED** (`BUILD SUCCESSFUL`); Gradle reported tests running on `test(AVD) - 16`, and the Emulator runner completed successfully.
- **Evidence artifact:** `bizora-phase-verification-evidence`, artifact ID `16756925607`, available until 2026-12-28.
- **Artifact URL:** https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49297569077/artifacts/16756925607
- The instrumentation suite includes Room database tests and the Compose entry-screen launch test. The successful `connectedDebugAndroidTest` task verifies that these tests completed without failures on the API 36 emulator.
- No tests were skipped, disabled, or weakened to obtain this result.

## 6. Remaining Limitations and Follow-up

1. Phase 2 delivers the Android application foundation only. Income/expense entry screens, dashboard, history, reports, and charts remain for their later approved phases.
2. Local build/emulator verification remains unavailable in the inspected development container; the phase-end CI run provides the recorded verification evidence.
3. Phase 0 and Phase 1 acceptance statuses remain as previously recorded; this Phase 2 result does not automatically change them.

## 7. Ordered Next Steps

1. Proceed to Phase 3 — Income and Expense Recording — using the approved Phase 1 specification.
2. Keep all Version 1 work directly on `main`.
3. Use targeted checks during implementation and run the full verification suite at the end of Phase 3.
4. Update the Roadmap after every successful build and create a durable Phase 3 handover at phase close.

## 8. Governance

- All Version 1 work is committed directly to `main`.
- No feature branches, PRs, force-pushes, resets, or history rewrites were used.
- No signing, keystore, official release, or distribution configuration was changed.
- No testing standard was reduced.
- This handover does not claim Phase 2 is closed.
