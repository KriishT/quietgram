# Quietgram 0.3.0 validation

Source build: fd87f8a90ddd333286b050b36bf0d3dc3bb5cfb5.
[GitHub Actions run](https://github.com/KriishT/quietgram/actions/runs/52201442169)

- 489 native screen/geometry/timing assertions and 46 allowance/wait/configuration assertions passed.
- Twenty-one JavaScript policy, browser DOM and privacy checks passed. Simulated time exercises the full five-minute deadline without a shortened production timer.
- Android release compilation and lint passed.
- Packaged APK check confirms the expected package/version, no requested normal/runtime permissions, and no debuggable flag. Accessibility remains a separately enabled special capability.
- The downloaded artifact ZIP digest matches GitHub metadata. The published APK is extracted without modification.
- Device tests are still needed for Android section recognition, Safari lifecycle/accounting and the actual Android challenge dialogs. Automated policy/DOM tests are not physical-phone validation.
- Local clock/data manipulation, service disable, extension disable or uninstall can bypass this voluntary tool. It is not tamper-proof and is not an independent security certification.

APK SHA-256: 9fcb1eed9eebcf53fd2db332e802071cf5918c4c682cc18d674cfd6b4f5477af
