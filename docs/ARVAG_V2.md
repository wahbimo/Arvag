# Arvag 2.0 — scope and validation

## Implementation decisions

- **New module** `:arvag2` with the original legacy code kept intact. This makes rollback possible without reintroducing Google libraries in the new build.
- The existing JSON assets are reused without claiming their 2023 values are current. Images are decoded asynchronously, at thumbnail/detail size.
- Local favorites are stored as catalogue IDs. Search is accent-insensitive and sorting puts unavailable grades last.
- Native MapLibre renderer + `https://tiles.openfreemap.org/styles/liberty`, configurable in MapPanel.kt. Coordinates from the original assets are shown as interactive points. Search and place categories filter both map and directory. List mode works offline. Optional coarse positioning uses Android LocationManager, not a Google service. Never silently request a location.
- External mapping links open OpenStreetMap. No server, API key, account or payments are included.

## Acceptance checks

1. Build on JDK 17 and compile/target API 37; inspect the actual manifest with aapt.
2. Run pure Kotlin unit tests (accent-insensitive filters, score ordering, favorites, coordinate bounds).
3. Verify ADB installs and launches on an API 37 emulator; exercise catalogue search, detail, favourites, directory, and project navigation with instrumented smoke test.
4. On a physical Android device, verify touch, dark/light modes, map tiles and point selection, location opt-in, project video and offline list fallback. Confirm the exact original installation error is resolved on the recipient's phone.
5. The public map requires internet. If provider is unavailable, the UI must allow retry or switch to list. No map tiles are pre-downloaded.
6. Before stable distribution: persistent signing key kept outside git, confirm product image rights, refresh catalogue/places/partners, check upgrade path and backup/export of favorites.

## Future scope

Data refresh/admin console, barcode scanning, migration/export for favourites, optional sync and self-hosted tile provider. These are not part of this beta.
