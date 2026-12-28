# Quietgram privacy and security review — Android 0.3.0

This is a focused source/manifest review with automated regression checks. It is not an independent penetration test, proof of exploit resistance, or a guarantee that a device cannot be compromised.

## What Android Quietgram processes

The accessibility detector inspects Instagram resource identifiers, selected navigation state, visibility, bounds and foreground package identity. Those values are used transiently in memory to decide whether a recognized feed is open. It does not call `AccessibilityNodeInfo.getText()` or `getContentDescription()`, take screenshots, access camera/microphone/location/contacts/shared files, or read Instagram credentials. The currently classified section label stays in process memory only. Allowance accounting is described below.

Private SharedPreferences now hold settings, the current local date, today's aggregate use, extra-break count/remaining credit, the active challenge/deadline, and queued next-day changes. Typed challenge answers are not stored. There is no message history, screen history, statistics database, diagnostics dump, analytics SDK, account, remote configuration or backend. Uninstall clears local settings/accounting; the last section label disappears when the process ends.

## Network and sharing

The Android manifest requests **no normal/runtime permissions**, including no INTERNET permission. On ordinary Android this prevents the app from opening its own network sockets. `usesCleartextTraffic=false` is also explicit. No networking APIs, WebViews, automatic update loaders, data-sharing broadcasts, or upload code are implemented.

Missing INTERNET permission alone is not a universal proof of non-exfiltration: apps can sometimes pass data to other apps through intents. This build's outgoing intents are limited to opening Android accessibility settings, opening the official Instagram app, opening a fixed Instagram inbox link with no inspected data attached, and opening Quietgram settings. No inspected identifiers or messages are passed through those intents.

Instagram itself still sends and receives account/message data over its own connection. Quietgram does not make Instagram offline or change Meta's data practices.

## Accessibility is a powerful permission

The service's event filter names only Instagram and Quietgram. Foreground-window checks prevent deliberate background-tree scanning. Android's accessibility capability itself remains broader than the implementation's choices; the event filter is not an OS-enforced fine-grained content-read permission. You must trust the installed binary, the OS and future updates. Only the system can bind to the service, through BIND_ACCESSIBILITY_SERVICE.

The launcher activity is exported so Android can open it; it accepts only a whitelisted break-section name to open the earned-break form. It does not accept arbitrary URLs, grant time from intent data, or process credentials. No content providers, receivers or custom exported data endpoints are declared. Backups are disabled.

## Packaged-build checks

GitHub Actions compiles and lints the release variant, then checks the actual APK for no requested normal/runtime permissions and no debuggable flag. Source checks guard against reading accessibility text/descriptions/screenshots and adding common network/upload APIs. The Android code uses only platform APIs and no third-party runtime libraries. These are regression checks, not a complete formal audit.

The APK is signed with a development/test certificate. It is for personal testing, not a store-ready production release. Older test installations may need uninstalling because CI builds can use different development signing certificates. This resets the allowance data. No signing private keys are committed to the public repository. Use the download from this repository, and compare SHA256SUMS if verifying bytes. Checksums help identify a changed download; they do not independently establish trust in its publisher.

## iPhone Safari version

The separate Safari script requires website access through Userscripts. It can therefore access page content in principle. The reviewed script stores configuration, daily accounting, the active challenge and queued changes in Instagram-origin localStorage, modifies page elements, and redirects to fixed Instagram inbox paths. It contains no fetch, XMLHttpRequest, WebSocket, beacon, external executable imports, or upload code. Safari/Instagram themselves still use the network; the extension's capability must not be described as having no network access. Instagram-origin settings are readable/editable by that website and are not a secure storage location for secrets; no secrets are stored there.

## What is not promised

- "Unhackable" or safe against a compromised/rooted device, malicious OS, modified APK or hostile future update.
- Tamper-proof blocking. The owner can disable/uninstall it.
- Perfect recognition of every Instagram release or every modal/embedded media viewer.
- Real-device validation of the 0.3.0 changes until the user's test completes.

Daily counters and wait deadlines rely on local storage and the device clock, not a trusted server. Data/clock resets can bypass this voluntary tool. See ALLOWANCE.md for exact retention and timing behavior.
