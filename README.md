# Arvag — Android 2.0

A native Android rewrite of the 2023 Arvag maritime transport prototype. This branch builds only the new **:arvag2** module; the legacy application and original map code remain in the repository and on the recovery/android-1.1 and master branches.

## Application

- Jetpack Compose and Material 3: home, catalogue, product details, favourites, map/directory and project.
- 418 historic product records, their existing product photos, 341 historic shops and ports and the project partner list from the original bundled assets.
- Search by name, brand, category or place; product grade sorting; local favourites.
- MapLibre Native, with vector tiles from OpenFreeMap using OpenStreetMap data. No Google Maps SDK, no Google Play Services requirement, no Maps API token. The interactive map needs network access; local directory and catalogue do not. Location access is optional and requested only after tapping Ma position. The map provider receives tile requests based on the visible region; the app has no user tracking or account system.
- OpenStreetMap data attribution is shown on the map. The public OpenFreeMap instance is external and has no contractual availability guarantee; self-hosting or another compatible style URL is possible.
- Historic product grades, allergens, locations and partners are not verified as current. Check the current product packaging and merchant details. Rights to existing product photos should be verified before public distribution.

## Build

- Android SDK 37 (Android 17), build-tools 37.0.0, minimum Android 8 (API 26).
- AGP 9.4.0, Gradle 9.6, built-in Kotlin / Compose compiler, JDK 17.
- Package ID remains com.example.arvag; changing signing key may require uninstalling the old app. The 2023 favourites database is not migrated: v2 saves product IDs locally. No lost-device data can be restored by this application.

```bash
./gradlew :arvag2:testDebugUnitTest :arvag2:assembleDebug
```

The feature/arvag-2.0 branch triggers Android CI, checks the packaged targetSdk (37), verifies APK signing and zip alignment for 16 KiB native libraries, and uploads a test APK and SHA-256 checksum. Instrumentation smoke tests run on an API 37 emulator. The downloadable beta is debug-signed. For distribution beyond testing, a persistent release signing key must be securely generated and backed up; do not commit a private signing key or credentials. Subsequent debug builds signed by a different ephemeral key may require reinstalling, which erases local favourites.

The original 2023 project remains on master. See docs/ARVAG_V2.md for feature scope and acceptance criteria.
