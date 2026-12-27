# Android 0.2.0 validation

Source build: `e9cf70f5d5b800805702702de8b6c7876c71e71d`.

[GitHub Actions run](https://github.com/KriishT/quietgram/actions/runs/52158900669)

- 489 native rule/geometry/preference/timing assertions passed using synthetic layouts.
- Nine browser and privacy-invariant tests passed.
- Android release compilation and lint passed.
- Packaged-manifest check: expected package/version, no requested normal/runtime permissions, not debuggable. Accessibility is still required as a separately enabled special capability.
- Downloaded the exact Actions artifact, verified its ZIP digest against GitHub artifact metadata, and extracted the APK without modification.
- Source review found no Android message-text/content-description/screenshot reads, network clients, message/history storage, analytics, dynamic executable loaders or data-sharing code. Settings and current section/pause state are described in SECURITY.md.
- No independent penetration test, emulator UI test or physical-phone retest has been completed for 0.2.0. The field failure report applies to 0.1.0; the updated classification/lifecycle still needs device confirmation.

APK SHA-256: `d2acb54e2e06d9585fd17565fbf1b76b76900ca3be4dfc7bd5a5b7df2c89886e`.

The published APK is the exact tested artifact. A later source build may use a different development signing certificate. This build is a personal test build, not a production-security certification.
