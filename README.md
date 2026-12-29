# Set — Native Android Card Game

A clean, native Android app for playing the pattern-matching card game **Set**, built with Kotlin, Jetpack Compose, and Material 3.

## Features

- **Crisp vector cards:** Custom Compose `Canvas` rendering for Ovals, Diamonds, and Squiggles across Solid, Striped, and Open shadings.
- **Official Set rules:**
  - In-place card replacement on 12-card boards so remaining cards stay anchored.
  - Automatic 15 → 12 compaction without dealing extra cards.
  - Clear single- and multi-attribute mismatch explanations when a 3-card selection isn't a Set.
  - Progressive `1/3 → 2/3 → 3/3` hints.
- **Three game modes:**
  - **Classic:** Full 81-card deck.
  - **Quick:** 27 solid-only cards for a fast warmup.
  - **Endless:** Found sets reshuffle back into the deck.
- **Themes & accessibility:**
  - One-tap **Dark / Light** mode toggle right in the top bar (plus **System / Light / Dark** in Settings).
  - **Colorblind-friendly palette** (Orange, Blue, and Magenta).
  - Optional auto-deal `+3` toggle (with manual `+3 Cards` button when disabled) and optional available Set count display.
- **In-app visual Rules guide & stats:** Visual valid/invalid Set examples, pause overlay that hides cards to keep the timer fair, and persisted best times.

## Building & Testing

Requires JDK 17+ (tested on OpenJDK 21), Gradle 8.8, and Android SDK Platform 35 (`compileSdk = 35`, `minSdk = 26`).

1. Ensure `local.properties` points to your Android SDK:
   ```properties
   sdk.dir=/path/to/android-sdk
   ```
2. Run unit tests:
   ```bash
   gradle testDebugUnitTest --no-daemon
   ```
3. Build a debug APK:
   ```bash
   gradle assembleDebug --no-daemon
   ```
4. Build a signed release APK (optional):
   Create a local `signing.properties` (gitignored) pointing to your keystore:
   ```properties
   storeFile=keystore/your-release.jks
   storePassword=your-store-password
   keyAlias=your-alias
   keyPassword=your-key-password
   ```
   Then run:
   ```bash
   gradle assembleRelease --no-daemon
   ```
   If `signing.properties` or the keystore file is not present, `assembleRelease` falls back to producing an unsigned release APK.
