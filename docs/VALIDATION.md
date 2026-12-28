# Quietgram 0.3.0 validation

Source build: 69c186b8fa3892ef25d4ed833fd2f7890d744550.
[GitHub Actions run](https://github.com/KriishT/quietgram/actions/runs/52200817115)

- 489 native screen/geometry/timing assertions and 36 allowance/wait/configuration assertions passed.
- Nineteen JavaScript policy, browser DOM and privacy checks passed. Simulated time exercises the full five-minute deadline without a shortened production timer.
- Android release compilation and lint passed.
- Packaged APK check confirms the expected package/version, no requested normal/runtime permissions, and no debuggable flag. Accessibility remains a separately enabled special capability.
- The downloaded artifact ZIP digest matches GitHub metadata. The published APK is extracted without modification.
- Device tests are still needed for Android section recognition, Safari lifecycle/accounting and the actual Android challenge dialogs. Automated policy/DOM tests are not physical-phone validation.
- Local clock/data manipulation, service disable, extension disable or uninstall can bypass this voluntary tool. It is not tamper-proof and is not an independent security certification.

APK SHA-256: 71eb4508aa8d8ff8ff2ff7c15dfacfc8e9b4af77837c39458c76a5abe5f46c6e
