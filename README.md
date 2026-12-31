# SEON (선) — Analog, Polaroid & Pro Camera for Android

A daily-driver Android camera app built with **Kotlin**, **Jetpack Compose**, and **CameraX 1.6.2** combining South Korean café / celebrity-inspired 35mm & CCD vintage film looks, Polaroid frames, everyday shooting essentials, and full Camera2 Pro manual controls with non-destructive editing.

## Highlights

- **Candid 35mm / CCD / Classic / Cine / B&W Film Profiles (43 unified presets)**
  - Unified metadata format across every profile: **Display Name**, **Full Film Name**, **Processing**, **ISO**, and **Process Code** (`C-41`, `E-6`, `ECN-2`, `B&W`, `CCD`, `INST`, `EXP`, etc.)
  - **Classic & Slide stocks (13)**: `Portra 160`, `Portra 400`, `Portra 800`, `Gold 200`, `Ultramax 400`, `Ektar 100`, `Fuji C200`, `X-Tra 400`, `Pro 400H`, `Classic Chrome` (`Fujifilm Provia 100F (profile)`), `Velvia 100`, `Kodachrome 64`, `Ektachrome 100`
  - **Cine stocks (6)**: `Vision3 50D`, `Vision3 250D`, `Vision3 200T`, `Vision3 500T`, `Verita 200D`, `Halation 800T`
  - **Café, Festive & Night / 35mm (13)**: `Clean Natural`, `Seongsu Café`, `Hannam Pastel`, `Jeju Milk`, `Golden Chai`, `Diwali Amber`, `Monsoon Café`, `Busan Film 400`, `Euljiro Night`, `Hongdae 35mm`, `Sodium Night`, `Monsoon Blue`, `Expired 200`
  - **Y2K / CCD (4)**: `Yeonnam CCD '03`, `Pocket CCD '04`, `Warm CCD '06`, `Night Flash '02`
  - **Instant (2)**: `Instant 600`, `Instant Soft`
  - **B&W (5)**: `Seoul Mono 400`, `HP5 Plus 400`, `Tri-X 400`, `Acros 100`, `Delta 3200`
  - Retro color-block **`FilmProfileCard`** UI with geometric stepped diagonal vector stripes and bold ISO typography across the Camera tray (with header & dashed `+ NEW` card), Recipes screen, Gallery batch edit dialog, Editor strip, and **Film Profile Info Dialog**
  - Centered warm italic serif **profile badge** + ISO readout above the shutter bar (tap for full film details)
  - Category filter chips (`All`, `Favorites`, `Classic`, `Cine`, `Cafe`, `CCD`, `35mm`, `Instant`, `B&W`, `Custom`)
  - Hardware-universal live viewfinder grading via `ColorMatrixColorFilter` `RenderEffect` (API 31+) with translucent tint fallback on API 26–30 and a `Live viewfinder grading` toggle
  - Full film parameter engine: **Filter Intensity (`0–100%`)**, **Engine (`Analog` | `Digital`)**, exposure, contrast, shadow fade/lift, warmth, tint, saturation, pastel wash, glow/halation bloom, cached **resolution-independent** organic film/CCD grain (`Fine` / `35mm` / `CCD`), chromatic aberration fringe, vignette, light leaks (`Amber` / `Rose` / `Prism` / `Burn`), and retro LED date stamps (`'26 Orange`, `CCD Mint`, `35mm White`, `Seoul Soft`)
  - Optional **film watermark & date stamp** toggle under `Settings → Viewfinder`
- **Polaroid & 35mm Frames**
  - `Classic Polaroid`, `Cream Instax`, `Matte Noir`, `35mm Film Strip` (with sprocket holes & frame markings), `Blush Seoul`, `Sage Café`, and `Sky Busan`
  - Editable caption with `Sans`, `Mono`, and `Serif` italic styles + date & recipe tag
  - **2×2 Analog Contact Sheet** export with amber rebate labels and date directly from the gallery
- **Everyday Daily-Driver Features**
  - Instant cold start (`core-splashscreen` + pre-warmed executor + lazy repositories) + one-time welcome onboarding card
  - **Resilient CameraX lifecycle**: re-attaches `PreviewView` surface on `ON_RESUME` / returning from Settings with zero black screens
  - **Sharpness-prioritized AF** (`Prioritize sharp focus` toggle) or Zero-Shutter-Lag (`CAPTURE_MODE_ZERO_SHUTTER_LAG`) when disabled, plus tappable **Processing Queue** with progress bars and retry
  - Modes: `PHOTO`, `VIDEO` (CameraX `VideoCapture` with pause/resume & optional audio saving to `Movies/SEON`), `HDR`, `NIGHT`, `PORTRAIT`, `HI-RES`, and `PRO`
  - True resolution targeting for `Hi-Res / Full (4096px)`, `Balanced (3072px)`, and `Compact (2048px)` + `High-quality JPEG (96%)` toggle
  - **Output controls**: `Engine` (`Analog` | `Digital`), `Colour space` (`sRGB` | `Display P3` on API 26+), `Keep RAW (DNG)`, and separate `Export RAW next to photo`
  - **Camera controls**: `Save state` (restores film, mode, Polaroid, EV, front/back lens & zoom), `Shutter button` (`Off` | `Volume up` | `Volume down`), `Haptics`, self-timer (`3s` / `5s` / `10s`), aspect ratios (`4:3` / `3:2` / `16:9` / `1:1`), grids (`3×3` / `4×4` / `Golden` / `Center`), accelerometer spirit level, pinch-to-zoom + zoom pills with **35mm-equivalent focal length labels** (`15mm` / `24mm` / `48mm`), flash/torch, warm soft screen-flash ring light, front-camera mirror toggle, double-tap viewfinder to flip lens, swipe left/right to cycle film recipes, and tap-to-focus reticle with quick EV slider (haptic ticks + double-tap to reset EV)
- **Pro Manual Controls (Camera2Interop)**
  - Manual **ISO**, **Shutter Speed**, **EV** exposure compensation, **White Balance** native Camera2 presets + **Kelvin slider (`2500K–8500K`)** (RGGB gains when supported, closest native AWB fallback), **Manual Focus** distance slider
  - Hardened **3A Lock** (`AE/AF/AWB` with persistent AF lock), simultaneous **RAW + JPEG (`.dng`)** via CameraX `OUTPUT_FORMAT_RAW_JPEG` (when supported by hardware)
  - Real-time **RGB / Luma Histogram** with highlight/shadow clipping indicators
  - Real-time double-buffered Sobel **Focus Peaking** overlay (`Cyan` / `Gold` / `Red` / `White`)
  - Preview & OIS **Stabilization** toggle (hardware-capability checked)
- **Saveable Custom Film Recipes, Exact 3D `.cube` LUTs & Resilient Vault**
  - **Favorite & reorder** built-in and custom recipes across the camera strip and recipe manager
  - Save, duplicate, delete, export, and import recipes as shareable **JSON codes**
  - **Exact 3D `.cube` LUT engine**: stores imported `.cube` files under `filesDir/luts/` and renders via row-buffered trilinear interpolation instead of slider approximation
  - Concurrency-safe (`Mutex`), `fsync` atomic index writes with rolling `.bak` backup, corruption quarantine, and `missingOriginal` flags
  - **Offline ZIP Backup & Restore** (Storage Access Framework), preview repair, and broken-entry cleanup under `Settings → Backup & Storage`
  - **Film Roll Gallery** with true-aspect **Roll Card view** (default) / 3-column Grid toggle, `All` / `Favorites` / `Imported` / `Polaroid` / `RAW` / `Missing` filters, sort toggle (`Newest` / `Oldest` / `Recipe`), **bulk selection & deletion**, **batch recipe editing**, **2×2 Contact Sheet export**, and Android Photo Picker import
  - Non-destructive Editor with **interactive split-screen before/after slider**, press-and-hold Original compare, **double-tap 2.2× preview zoom**, **Rotate 90°**, **Filter Intensity**, **Undo**, **Revert to Original**, **Copy / Paste Edits**, **Save as Recipe**, full-res **Export Copy**, and **Share**
- **Settings, Branding & Diagnostics**
  - Grouped Settings cards (`OUTPUT`, `CAMERA`, `VIEWFINDER`, `Backup & Storage`)
  - **SEON app logo** (`ic_launcher_foreground`) in **About Camera** (`Version`, `Developed by: Kryntael`, `Open-source licences`, `Crash diagnostics`, and trademark disclaimer) and the welcome onboarding card
  - Built-in **Crash diagnostics** (`CrashReporter` saves uncaught exceptions to `filesDir/last_crash.txt` with inspect / Copy Log / Clear dialog)

> **Trademark Notice:** Film and paper names are plain descriptive labels. Their trademarks belong to their respective owners. SEON does not include third-party logos or packaging artwork.

## Build & Run

Requirements:
- Android Studio Meerkat/Narwhal+ (or CLI with JDK 17–21 and Android SDK 36)
- Android 8.0 (API 26) or higher

```bash
cd seon
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

The debug APK outputs to `app/build/outputs/apk/debug/app-debug.apk`.

## Documentation & Community

- [Changelog](CHANGELOG.md)
- [Contributing Guide](CONTRIBUTING.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Security & Privacy Policy](SECURITY.md)

## License

Licensed under the [MIT License](LICENSE) — Copyright (c) 2026 Kryntael.
See [Third-Party Notices](THIRD_PARTY_NOTICES.md) for open-source library licenses and acknowledgements.
