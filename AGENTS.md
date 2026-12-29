# Agent Guide — Set Android App

This repository contains the native Android **Set** card game (`com.antigravity.setgame`, Kotlin + Jetpack Compose).

## Environment & Toolchain

- Android SDK: `/opt/android-sdk` (`platforms/android-35`, `build-tools/35.0.0`, `apksigner`, `apkanalyzer`).
- Create `local.properties` if absent (gitignored):
  ```properties
  sdk.dir=/opt/android-sdk
  ```
- Build tool: preinstalled `gradle` (8.8) with OpenJDK 21.

## Release Signing (Private Project Files)

In fresh Antigravity Project conversations, the release keystore and signing config are attached privately to the Project under `/home/antigravity/upload/` and **must never be committed to Git**:

- `/home/antigravity/upload/set-release.jks.b64.txt`
- `/home/antigravity/upload/signing.properties`

Before building a signed release APK in a fresh session, restore them locally (both paths are gitignored):

```bash
mkdir -p keystore
base64 -d /home/antigravity/upload/set-release.jks.b64.txt > keystore/set-release.jks
cp /home/antigravity/upload/signing.properties signing.properties
```

## Versioning & In-Place Android Updates

- Keep `applicationId = "com.antigravity.setgame"` and sign every release with the same `set-release.jks` keystore so Android installs updates cleanly over previous versions without losing saved stats or settings.
- On every user-facing release, increment `versionCode` by 1 and bump `versionName` in `app/build.gradle.kts`.

## Verification Checklist

Run from the repository root:

```bash
gradle testDebugUnitTest lintDebug assembleRelease --no-daemon
```

Then copy `app/build/outputs/apk/release/app-release.apk` to `dist/SetGame-v<versionName>.apk` (gitignored) and verify:

```bash
/opt/android-sdk/build-tools/35.0.0/apksigner verify --verbose dist/SetGame-v<versionName>.apk
/opt/android-sdk/cmdline-tools/latest/bin/apkanalyzer manifest print dist/SetGame-v<versionName>.apk
```

## Delivery Workflow

1. Confirm `git status` shows no keystores, `signing.properties`, `local.properties`, or `.apk` files staged, then commit and push source changes to `main`.
2. Upload the signed release APK privately to the user's Google Drive `Antigravity APKs` folder (attached to the Project, or locate via `gdrive readonly search --name-exact "Antigravity APKs" --type folder --json`):
   ```bash
   gdrive mutate upload dist/SetGame-v<versionName>.apk \
     --parent <FOLDER_ID> \
     --mime-type "application/vnd.android.package-archive" --json
   ```
   Do **not** call `gdrive mutate share` — keep the APK private to the user's Drive.
3. Bookmark the resulting Drive URL in an actionable `.url.json` artifact and share the link in chat.
