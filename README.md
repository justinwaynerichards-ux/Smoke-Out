# Smoke Off

Head-to-head Android collectible card game built with Kotlin, Jetpack Compose, Material 3, and Firebase (Cloud Save Slots, Street Cred progression, and Online VS multiplayer).

## Automated APK Builds via GitHub Actions

This repository includes an automated GitHub Actions workflow (`.github/workflows/build-apk.yml`) that compiles, tests, signs, and publishes a **Debug APK** on every push to `main` or manual trigger.

### How to Build an APK

1. **Sync this repo to GitHub**: Ensure `.github/workflows/build-apk.yml`, `debug.keystore.base64`, `gradle/`, `gradlew`, and `app/` are committed and pushed to your GitHub `main` branch.
2. **Automatic or Manual Trigger**:
   - Pushing any commit to `main` automatically starts **Build Smoke Off APK**.
   - To trigger a build manually anytime, open your GitHub repository -> **Actions** -> **Build Smoke Off APK** -> **Run workflow**.

### How to Download & Install the APK

Once the workflow finishes (green checkmark):

- **Option 1 — GitHub Releases (Recommended on Android)**:
  1. Open your repository's **Releases** page on GitHub.
  2. Select the latest **Smoke Off** release.
  3. Download `SmokeOff-v<version>-debug.apk` directly onto your Android device and open it to install.
- **Option 2 — Workflow Artifacts**:
  1. Open the completed run under the **Actions** tab.
  2. Scroll down to **Artifacts** and download `SmokeOff-v<version>-debug-apk`.
  3. Unzip the archive and install the `.apk` on your Android device.

### Keystore & Firebase Compatibility

- The workflow restores `debug.keystore` from the tracked `debug.keystore.base64` file before running Gradle so the generated Debug APK retains the exact debug SHA-1 fingerprint registered with Firebase Authentication & Google Sign-In.
- Ensure GitHub Actions workflow permissions allow read/write contents (`Settings -> Actions -> General -> Workflow permissions -> Read and write permissions`, or via the workflow's `permissions: contents: write` setting) so GitHub Releases publish cleanly.
