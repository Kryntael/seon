# Security & Privacy Policy

## Supported Versions

Only the latest stable release receives security fixes:

| Version | Supported |
| :--- | :---: |
| `1.1.0` | Yes |
| `< 1.1.0` | No |

## Privacy Commitment

- **On-device only**: SEON does not include analytics, ads, trackers, or cloud upload services.
- **Photos & Originals**: Untouched originals and `.dng` RAW files stay in app-managed local storage until you export, share, or delete them.
- **Crash Diagnostics**: Uncaught exceptions are written locally to `filesDir/last_crash.txt` so you can inspect, copy, or clear them from `Settings → About Camera → Crash diagnostics`. Nothing is sent automatically.

## Reporting a Vulnerability

If you discover a security or privacy issue (for example, unintended EXIF/GPS exposure, path traversal during `.cube` / JSON import, or unsafe file sharing via `FileProvider`), please **do not** open a public issue.

Instead, report it privately via **GitHub → Security → Advisories → Report a vulnerability**, with:
- Affected version (`versionName` / commit SHA)
- Steps to reproduce or a minimal proof of concept
- Potential impact
