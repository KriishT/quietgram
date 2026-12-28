# Install and test Quietgram Android 0.3.0 / Safari script

This is a device-test prototype. Version 0.1.0 produced false blocks in chats in a physical-phone test. Version 0.2.0 changed classification, geometry checks and overlay lifecycle. Version 0.3.0 adds allowances and earned breaks. Real-device retesting remains necessary. Automated tests use synthetic Instagram-like elements and identifiers and do not prove compatibility with current Instagram.

## Your Android

**Updating from an older test build:** if Android rejects the update, disable the old service and uninstall the old app before installing 0.3.0. CI test signing certificates can change. Reinstallation resets switches and allowance data; you must enable accessibility again.

1. Download the [Android APK](https://raw.githubusercontent.com/KriishT/quietgram/main/downloads/quietgram-0.3.0.apk) directly on your phone. Alternatively, on GitHub, open Actions → latest successful **Test and build Quietgram** run → Artifacts → **Quietgram-Android-test-apk**. Sign in if necessary. Download and unzip. Alternatively use the APK attached in the delivery message if provided.
2. Open `quietgram-0.3.0.apk` (or `app-release.apk` from Actions) on your Android phone. If asked, allow installation from the browser or file manager you used. Install Quietgram. You can revoke that install permission afterwards.
3. Open Quietgram. Read the permission disclosure, tap **Accessibility setup**, then select Quietgram under installed/downloaded accessibility apps and enable it.
4. On some Android versions sideloaded accessibility services are restricted. If Android explicitly offers **Allow restricted settings** in Quietgram's App info menu, only use it after reviewing the code and trusting this build; return to Accessibility settings afterwards. If your device does not offer it, report the device model and Android version rather than bypassing another protection.
5. During first allowance setup, set one daily minute for a short test. The default messages-only mode restricts all recognized feeds. If you request a weaker filter, that change will be scheduled for tomorrow. Open Instagram and first confirm normal DMs work. Open Reels: expect a Quietgram blocking screen. Tap **Back to what I was doing** or **Open messages**.
6. After exhausting the daily minute, test the earned-break request. Then test Stories and other recognized feeds. Reopen Quietgram to see **Last screen**, which reports only a section label, not message content.
7. If DMs are blocked or a restricted section gets through, turn blocking off and report: phone model, Android version, Instagram version, app language, toggle settings, last screen label and exact action. Do not post private DMs/screenshots publicly.

**Escape:** open Quietgram from your launcher and turn **Protection OFF**, or disable its service in Android Settings. Quietgram does not prevent either action. Reboot may require verifying that the service remains enabled. Do not rely on Android's service switch alone: check the app's connected status.

## Your friend's iPhone

No Mac, weekly signing, paid Apple account, continuous broadcast or custom iPhone app installation is needed for this Safari version.

1. Install **Userscripts** from the App Store: https://apps.apple.com/us/app/userscripts/id1463298887
2. Launch Userscripts once. Note its script folder/save location (the app may provide a link into Files). If you choose a custom folder, choose a local folder and keep the script there.
3. Download `web/quietgram.user.js` from this repo into that folder using Files. Ensure it is available locally and named `quietgram.user.js`, not `.js.txt`. If Userscripts offers an install prompt when the raw script opens in Safari, that is another installation route.
4. Enable Userscripts in **Settings → Apps → Safari → Extensions** (older iOS: **Settings → Safari → Extensions**). Allow it on `instagram.com`. Do not grant access to unrelated websites. Open Safari's extensions menu on Instagram and confirm the Quietgram script is enabled.
5. In ordinary **Safari**, visit https://www.instagram.com/direct/inbox/ and sign in directly with Instagram. Never enter credentials into a separate Quietgram website. Confirm **Quietgram · Settings** appears near the bottom-right. If it does not appear, filtering is not active.
6. Default messages-only mode should keep chats usable and redirect other Instagram pages to your inbox. Open settings, disable messages-only, and test each filter independently. Leave **Enable filtering** on.
7. Make a Home Screen shortcut: open Apple's **Shortcuts** app → **+** → add **URL** with `https://www.instagram.com/direct/inbox/` → add **Open URLs**. If another browser is your default, use **Open URLs in Safari** if available, or set Safari as default. Run once and verify it opens ordinary Safari with the Quietgram button present. Name it **Quietgram** → shortcut details/share menu → **Add to Home Screen**.
8. Do not use Safari's standalone **Add to Home Screen web app** as a substitute without testing extension support; ordinary Safari is the supported surface here.
9. Test sending/receiving messages and attachments you need. Then remove native Instagram from the Home Screen, or delete it if you want to remove that bypass. Merely removing its icon does not disable it in App Library or notifications.

**Escape:** turn **Enable filtering OFF** in the floating panel, or disable Quietgram in Userscripts/Safari Extensions. Clearing Instagram website data also resets local preferences and can sign you out.

## Acceptance checklist — repeat on Android 0.3.0

| Check | Expected | Android | iPhone Safari |
| --- | --- | --- | --- |
| Login / 2FA / challenge | Can finish authentication | Not yet tested | Not yet tested |
| Inbox, existing thread, new chat | Usable with messages-only | Not yet tested | Not yet tested |
| Send and receive text + photo | Works normally for that client | Not yet tested | Not yet tested |
| Reels ON; messages-only OFF | Reel viewer blocked; DMs usable | Not yet tested | Not yet tested |
| Stories ON; messages-only OFF | Story viewer blocked through supported entry points | Not yet tested | Not yet tested |
| Reels OFF; Stories ON | Reels accessible, Stories restricted | Not yet tested | Not yet tested |
| Both ON | Both restricted | Not yet tested | Not yet tested |
| Messages-only ON | Recognized feeds restricted; chats/unknown layouts open | Not yet tested | Not yet tested |
| Pause filtering | Restrictions removed | Not yet tested | Not yet tested |
| Leave Instagram / Safari | Other apps unaffected | Not yet tested | Not yet tested |
| Restart phone/browser | Verify service/script and preferences | Not yet tested | Not yet tested |
| 15 minutes messaging | Note battery, heat, lag, false blocks | Not yet tested | Not yet tested |

Android 0.3.0 deliberately leaves unknown layouts open. It may allow media when a visible chat container is also present, to avoid blocking conversations. If a block is missed, report the **Last screen** label and the exact path into that viewer. Do not assume all viewers are supported.

Also test a Reel shared in a DM, a Story opened from a profile, direct links from another app, browser Back/Forward, modal viewers and different account states. Report each result rather than assuming a hidden tab means every entry point is blocked.

For a bug report, include app/OS versions and reproduction steps. Avoid account credentials, private messages and identifying friend information. You can report privately in the ChatGPT conversation instead of a public GitHub issue.

## Daily allowance test (0.3.0)

See [ALLOWANCE.md](ALLOWANCE.md). Start with a one-minute allowance during first setup, confirm DMs do not spend it, exhaust it on a recognized feed, then request a five-minute wait and complete the typing challenge. The old instant pause is removed. Weakening filters after setup waits until the next day; OS-level disable/uninstall remains possible. Replace the old Safari script file rather than running both versions.
