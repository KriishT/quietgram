# Quietgram

Keep Instagram conversations without the endless scroll. A free, local-first **experimental prototype** built for Android native Instagram and iPhone Safari.

**Status:** Source implemented; automated routing/DOM tests exist. Real Instagram accounts and physical phones have not been validated. Android screen identifiers vary by Instagram version and language. Do not assume every toggle works until the device checklist passes.

| Platform | What you use | What Quietgram does |
| --- | --- | --- |
| Android 8+ | Official `com.instagram.android` app | Accessibility service recognizes screen structure and places a blocking screen over restricted sections. |
| iPhone | Instagram website in Safari + free Userscripts extension | Script blocks routes, hides restricted links, and redirects to the inbox. No broadcast or Apple developer account. |

These are two clients with the same concept, not identical platform capabilities. **The iPhone script does not change the native Instagram app.**

## Downloads

- [Download Android test APK](https://raw.githubusercontent.com/KriishT/quietgram/main/downloads/quietgram-0.1.0.apk) (Android 8+). This test-signed package was built with official Android SDK tools; its checksum is in `downloads/SHA256SUMS`. For a CI-built alternative, open [Actions](https://github.com/KriishT/quietgram/actions), select the latest successful **Test and build Quietgram** run, then download **Quietgram-Android-test-apk** under Artifacts (GitHub sign-in may be required). Unzip to get `app-debug.apk`.
- iPhone: [download the script](https://raw.githubusercontent.com/KriishT/quietgram/main/web/quietgram.user.js). If Safari displays text, use its Share menu to save it to Files, or use the repository file menu to download the raw file. Preserve the `.user.js` extension, not `.txt`.
- [Step-by-step installation and tests](docs/TESTING.md)

## Controls

Both clients default to **messages-only**. Turning that off enables individual choices for Reels, Stories, Explore and home feed. Turning off filtering restores access. Preferences stay on the device; there is no account, sync or server.

**Android:** go to Quietgram settings to change controls. Unrecognized screens are blocked in messages-only mode and allowed in individual-filter mode. The block screen provides Go back, Open messages and Settings. Open messages tries the visible inbox button, then an Instagram inbox link; compatibility needs device testing. The blocker does not remove Instagram buttons. A restricted screen may briefly appear.

**iPhone:** use the floating **Quietgram · Settings** button on Instagram in Safari. Account/login/challenge routes are exempt so authentication can complete. In messages-only mode all non-account, non-DM routes are redirected to the inbox. Reels shared in DMs are also blocked when opened as a Reel page. Media already embedded inside a chat is not classified by this script. Separate filters hide known links and Story containers, but Instagram can expose other entry points. Blocking the feed means the entire home feed, not just recommendations.

## Privacy and limitations

- Android declares **no Internet permission**. Screen structure is inspected transiently for Instagram only. No message text, screenshots, credentials or analytics are stored or transmitted. Android's accessibility permission itself is broad, so read the source before enabling it.
- Safari script runs only on `instagram.com`; settings use that origin's local storage. No remote scripts, external API calls, or tracking are included. Instagram continues handling its own account and website data. The extension can technically access webpage content; grant website access only to Instagram.
- This is a voluntary barrier. You can disable it, uninstall it, or use another browser/client. Safari filtering does not apply to the official iPhone Instagram app or automatically to standalone Home Screen web apps.
- Native Android detection uses experimental resource-ID/selected-navigation patterns. Different versions, languages, Instagram Lite and cloned apps may behave differently. No claim of guaranteed blocking, battery impact, or store approval.
- Instagram calls, notifications, media upload and other website features may differ on iPhone. Verify the messaging features you need before removing the native app.

## Development

Requires Node 22.22.2+ (or Node 24.15.0+) for web tests, JDK 21, Android SDK platform 35/build-tools 35.0.0 and Gradle 8.13 for Android. Android Studio can import `android/`; allow it to use an installed Gradle 8.13 distribution if needed. No Gradle wrapper binary is bundled.

```sh
npm ci
npm run build:web
npm test
mkdir -p /tmp/quietgram-rules
javac -d /tmp/quietgram-rules android/app/src/main/java/dev/quietgram/Rules.java tests/RulesTest.java
java -cp /tmp/quietgram-rules RulesTest
gradle -p android assembleDebug lintDebug
```

For an SDK-only build without Gradle dependency downloads, run `python3 scripts/build-sdk.py` with JDK tools on PATH and ANDROID_HOME configured. It compiles, packages and verifies the APK with official SDK tools.

The workflow builds a debug-signed APK for personal testing. The directly downloadable APK uses a separate test key, so switching between it and CI builds requires uninstalling first. CI debug keys can change between builds; an update may require uninstalling the previous version, which resets preferences. Keep production signing keys outside the public repository.

Not affiliated with Instagram or Meta. MIT license.
