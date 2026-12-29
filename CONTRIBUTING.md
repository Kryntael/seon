# Contributing to SEON

Thanks for helping improve SEON (선)!

## Local Setup

- **JDK**: 17–21 (CI uses Temurin 21)
- **Android SDK**: API 36 (`compileSdk = 36`, `targetSdk = 35`, `minSdk = 26`)
- **Gradle**: Use the included wrapper (`./gradlew`, Gradle `8.11.1`)

## Build & Test

Before opening a pull request, verify both unit tests and the debug build pass with zero new compiler warnings:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

## Guidelines

- Keep changes focused and small; explain **why** in commit messages and PR descriptions.
- Preserve existing non-destructive photo guarantees (never overwrite or delete a user's untouched original).
- Do **not** copy GPL/copyleft source code or third-party LUT tables into this MIT-licensed repository. Any new dependency must be documented in [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
- Test CameraX / Camera2 / gesture changes on a physical Android device whenever possible and note which device & Android version you tested on.
- Never commit APKs, signing keystores, local SDK paths, or personal photos.

## License Agreement

By submitting a contribution, you agree that it will be licensed under the repository's [MIT License](LICENSE).
