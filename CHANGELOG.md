# Changelog

All notable changes to **SEON (선)** are documented in this file.

## [1.1.0] - 2027-01-01

### Added
- **15 new film profiles (`28 → 43` unified presets)**:
  - **B&W (+4)**: `HP5 Plus 400`, `Tri-X 400`, `Acros 100`, `Delta 3200`
  - **Y2K / CCD (+3)**: `Pocket CCD '04`, `Warm CCD '06`, `Night Flash '02`
  - **Night / Cine / 35mm (+3)**: `Halation 800T`, `Sodium Night`, `Monsoon Blue`
  - **Café / Golden-Hour / Festive (+3)**: `Golden Chai`, `Diwali Amber`, `Monsoon Café`
  - **Instant & Expired (+2)**: `Instant Soft`, `Expired 200`
- Added `FrameAndDateStampTest` unit tests for rebate formatting and duplicate date stamp suppression.

### Fixed
- **Highlight white-point crushing (`ColorMath.kt`)**: Normalized RGB headroom across neutral white and sunlit highlight anchors instead of the positive-only corner sum, keeping highlights `<= 255` while preserving crisp whites across all 43 profiles (e.g. `Velvia 100`: `183 → 245`, `Ektar 100`: `198 → 242`, `Euljiro Night`: `214 → 238`).
- **35mm rebate name truncation (`FrameRenderer.kt`)**: Removed `.take(12)` (which cut off 9 built-in names like `EULJIRO NIGH`) and auto-fits font size against the frame number (`34A`); widened contact sheet captions from 20 to 26 chars.
- **Hardcoded `SEON 400` (`FrameRenderer.kt`)**: Uses each built-in profile's actual ISO rating (`SEON 800 • EULJIRO NIGHT`, `SEON 200 • FUJI C200`, or `SEON` for ISO 0 / custom), and updated the contact sheet footer to `SEON • DEVELOPED FROM ORIGINAL`.
- **Duplicate date stamps (`FilmProcessor.kt`, `CameraScreen.kt`)**: Skips the in-photo LED date stamp in both export and live viewfinder when a Polaroid or 35mm frame already prints the date.
- **Date stamp legibility (`FilmProcessor.kt`, `ViewfinderOverlays.kt`)**: Added a subtle dark drop shadow behind rendered and live LED date stamps so bright colors like `CCD_MINT` stay legible over light fabric, skies, and foliage.

## [1.0.0] - 2026-12-31

First official stable release of SEON (선), graduating the tested `1.0.0-beta.8` build.

### Changed
- Promoted `1.0.0-beta.8` to stable release **`1.0.0`** (`versionCode = 9`).
- Release APKs are now split by architecture (**Universal**, **ARM64 / `arm64-v8a`**, and **ARMv7 / `armeabi-v7a`**) and published release-only (no debug APK attached to GitHub Releases).
- Updated GitHub Actions release workflow so stable `v*` tags are published as **Latest** while tags with a pre-release suffix (e.g., `-beta`) are marked as **Pre-release**.
- Updated security policy and issue template references from beta to `1.0.0`.

## [1.0.0-beta.8] - 2026-12-29

### Fixed
- **Highlight overflow (`Fuji C200` blue/green disc)**: Normalized RGB `ColorMatrix` headroom (`≤ 255.0`) in `ColorMath`, bounded halation bloom matrix in `FilmProcessor`, and added a regression test covering all 28 built-in profiles (`ColorMathTest`, 22/22 unit tests passing).
- **Portrait mode black preview**: Omitted `ImageAnalysis` during vendor extension modes (`PORTRAIT`/`HDR`/`NIGHT`) in `SeonCameraController` and added a 2.5s `previewStreamState` auto-fallback watchdog in `CameraScreen`.

### Changed
- **Pocket Film Camera UI redesign** (keeping all features):
  - Fixed `3:4` viewfinder size and position across every mode; EV, Pro, Quick, More, and Filter panels overlay the lower deck.
  - Replaced plain film name badge with a swipeable 35mm **`FilmCanisterSelector`** (`200 ms` load animation, amber dot, monospace `ISO · PROCESS` readout, haptic feedback).
  - Enforced one location per control (Quick = shooting toggles + Settings, More = secondary capture modes only, primary strip = `PHOTO · PRO · VIDEO · MORE`).
  - Unified palette around matte blacks + single warm amber accent (`#F5A623`), consistent `Icons.Outlined.*` icons, monospace `TabularStyle` readouts, and `48dp` minimum touch targets.
  - Solid opaque backgrounds across all panels, sheets, cards, histogram, and badges.
  - Tilt-only tapered amber spirit level line (`|roll| > 1.0°`) fading cleanly away when level (`220 ms`).
  - Labelled 3-segment view switcher in Film Roll (**`Roll` | `Grid` | `Contact Sheet`**) with in-app 2×2 Contact Sheet view and export.

## [1.0.0-beta.7] - 2026-12-29

### Fixed
- **Clean Android Lint pass (0 errors)**: Moved `android:windowLayoutInDisplayCutoutMode` to `res/values-v27/themes.xml` (`NewApi`), added AndroidX `@OptIn` on `SeonCameraController` (`UnsafeOptInUsageError`), passed `Locale.US` to all 12 `String.format(...)` calls (`DefaultLocale`), added `full_backup_content.xml` alongside `data_extraction_rules.xml` (`DataExtractionRules`), removed redundant API 26 check in `MediaExporter` (`ObsoleteSdkInt`), and cleaned 7 unused color/string resources.
- **Session zoom persistence**: Wired `lastZoomRatio` restore and debounced save into `CameraViewModel` when **Save state** is enabled.
- **Fresh repository**: Re-initialized cleanly as `Kryntael/seon` with zero legacy commit history.

## [1.0.0-beta.6] - 2026-12-28

### Added
- **28 unified film profiles** following one consistent format (`Display Name`, `Full Film Name`, `Processing`, `ISO`, `Process Code`), including all 18 requested classic negative, positive slide scan, and cinema (`2383 print film`) stocks alongside the 10 existing SEON profiles.
- **Retro color-block `FilmProfileCard` design** with geometric stepped diagonal vector stripes and bold ISO typography used consistently across the Camera filter tray (with header & dashed `+ NEW` card), Recipes screen, Gallery batch edit dialog, Editor strip, and profile info dialog.
- **Centered viewfinder profile badge** (warm italic serif display name over crisp white ISO readout) tapping into the full **Film Profile Info Dialog** with plain descriptive trademark notice.
- **Missing Settings & live wiring**:
  - `OUTPUT` card: **Engine** (`Analog` | `Digital` segmented pill), **Colour space** (`sRGB` | `Display P3`, wired to `MediaExporter` on API 26+), **Output format** readout, **Keep RAW (DNG)**, and **Export RAW next to photo** (decoupled from vault retention).
  - `CAMERA` card: **Haptics**, **Save state** (restores film, mode, Polaroid, EV & lens), and **Shutter button** (`Off` | `Volume up` | `Volume down` segmented pill wired to `MainActivity`).
  - `VIEWFINDER` card: **Grid**, **Watermark & date stamp**, **Composition assistance**, **Formats**, **Preserve settings**.
  - `ABOUT` page: **Version**, **Developed by (`Kryntael`)**, **Open-source licences**, **Crash diagnostics**, and plain descriptive film/paper trademark disclaimer.
- **Film catalog unit tests** (`FilmCatalogFormatTest`) verifying all 28 profiles and exact Display/Full/Processing labels for all 18 requested stocks.

## [1.0.0-beta.5] - 2026-12-28

### Fixed
- **Camera black screen returning from Settings / background**: Re-attaches `PreviewView.surfaceProvider` whenever Compose recreates `PreviewView` and re-verifies bindings on `ON_RESUME` (with automatic fallback rebind).
- **Blurry photos & resolution handling**: Added `Prioritize sharp focus` AF convergence before shutter, live `targetRotation` tracking, explicit JPEG quality (`96%` / `90%`), and true CameraX `ResolutionSelector` targeting for `Hi-Res / Full`, `Balanced`, and `Compact`.
- **Photo library & recipe reliability**: Serialized repository mutations with `Mutex`, added `fsync` atomic temp-rename writes, rolling `.bak` recovery, corruption quarantine instead of silent data wipes, and `missingOriginal` flags.
- **Preview ↔ export parity**: Stored deterministic `renderSeed` per `PhotoRecord`, scaled film grain proportionally to image dimensions (removing the 4K clamp mismatch), and added live vignette preview overlay.
- **Error handling & MediaStore hygiene**: Added `StatFs` storage checks, `OutOfMemoryError` retry fallback, orphaned `MediaStore` row cleanup on failed writes, and partial-file cleanup on capture/import errors.
- **Release build security**: Explicitly set `isDebuggable = false`, `isJniDebuggable = false`, `android:allowBackup = false`, and tightened `proguard-rules.pro`.
- **Codebase independence**: Removed all external camera app references across source comments and documentation.

### Added
- **True 3D `.cube` LUT engine**: Persists imported `.cube` files under `filesDir/luts/` and renders via row-buffered trilinear interpolation instead of slider approximation.
- **Filter Intensity slider (`0–100%`)** uniformly blending color matrices, 3D LUTs, and analog effects in both viewfinder and editor.
- **Video recording (`VIDEO`)**: CameraX `VideoCapture<Recorder>` (1.6.2) with pause/resume, live timer badge, resolution matching, optional microphone audio, and live graded viewfinder saving MP4 to `Movies/SEON`.
- **Kelvin manual White Balance (`2500K–8500K`)**: Camera2 RGGB channel gains when supported, with closest native AWB fallback.
- **Processing Queue**: Tappable badge & modal displaying active progress bars, failure messages, **Retry**, **Dismiss**, and **Clear Done**.
- **Favorite & reorder film recipes** with `"Favorites"` filter chip and persistent order across the camera strip and recipe list.
- **Interactive split-screen before/after compare slider** in Editor alongside hold-to-compare and double-tap 2.2× zoom.
- **Bulk selection, bulk delete, batch recipe editing**, `Imported` / `Missing` gallery filters, and sort order (`Newest` / `Oldest` / `Recipe`).
- **Offline ZIP backup & restore** (SAF) plus preview repair and broken-entry cleanup under `Settings → Backup & Storage`.
- Optional **film watermark banner** (`recipeName` + `ISO`) toggleable under `Settings → Film`.

## [1.0.0-beta.4] - 2026-12-28

### Added
- 8 `"Classic"` film stock presets (`Portra 400`, `Gold 200`, `Fuji C200`, `Ektar 100`, `Pro 400H`, `Classic Chrome`, `Vision3 500T`, `Velvia 100`), bringing the catalog to **18 built-in presets**.
- Pure-Kotlin `.cube` 3D LUT parser (`CubeLutParser`) and document picker import alongside JSON recipes.
- Category filter chips (`All`, `Classic`, `Cafe`, `CCD`, `35mm`, `Instant`, `B&W`, `Custom`) in Recipes.
- **Film Roll card view** (default) with grid toggle and **2×2 Analog Contact Sheet** export in Gallery.
- **35mm-equivalent focal length labels** computed from Camera2 sensor/lens metadata, shown on zoom pills and stored in EXIF metadata (toggleable under `Settings → Photo`).
- Background `DEVELOPING N…` queue badge on the camera screen.
- On-device **Crash diagnostics** (`CrashReporter` → `filesDir/last_crash.txt`) with inspect / Copy Log / Clear dialog in `Settings → About Camera`.
- App logo (`ic_launcher_foreground`) in **About Camera** and a one-time welcome onboarding card.
- Non-destructive **Rotate 90°** override and **double-tap 2.2× preview zoom** in Editor.
- `4×4` viewfinder grid, double-tap EV reset, and EV slider haptic ticks.
- Unit tests for `.cube` LUT parsing and 35mm focal length math (`12/12` passing).

### Changed
- Replaced `Icons.Rounded.RotateRight` with `Icons.AutoMirrored.Rounded.RotateRight` (0 compiler warnings).
- Removed unused `exportColorSpaceP3` preference field.

## [1.0.0-beta.3] - 2026-12-28

### Added
- Full flagship camera UI redesign with `Settings` suite (`General`, `Photo`, `Composition`, `Formats`, `Preserve Settings`, `About Camera`).
- Instant `PHOTO ↔ PRO` and aspect ratio switching without unnecessary CameraX unbind/rebind.

## [1.0.0-beta.2] - 2026-12-28

### Fixed
- Real-device CameraX binding/Pro control bugs, stale zoom gesture closure, native Camera2 WB presets, OIS capability check, double-buffered Focus Peaking rotation, and cached grain tiles for smoother 60fps UI.

## [1.0.0-beta.1] - 2026-12-27

### Added
- Initial SEON analog, Polaroid, and CameraX Pro camera app with 10 curated Korean café / 35mm / CCD presets, Polaroid frames, non-destructive vault, custom JSON recipes, and GitHub Actions CI.
