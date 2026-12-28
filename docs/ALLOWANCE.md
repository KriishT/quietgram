# Daily allowance and earned breaks — 0.3.0

Both Android and the Safari script now have a local daily allowance shared across the sections you restrict. DMs, authentication and unrecognized Android layouts do not consume it. This is a voluntary friction tool, not tamper-proof parental control.

## Setup and changes

Choose 0–1440 daily minutes and 0–12 extra breaks per day. Default: zero daily minutes, two extra breaks. The first allowance setup applies immediately. Later increases to daily minutes or the extra-break cap are queued for the next local calendar day. Decreases apply immediately without resetting today's used minutes. Switching a restriction off, including the master switch or messages-only mode, is queued for tomorrow; switching it on applies now. A strengthening choice cancels the opposite pending choice.

The Android page and Safari floating settings panel show current allowance, extra breaks used, any earned section time, and the next-day change date. Select a cap of zero if you want no extra breaks.

## When the daily allowance is exhausted

1. Request an extra break for Reels, Stories, Explore or the home feed.
2. Wait five full minutes. Closing the panel/app does not restart the request. Messaging remains available.
3. When the countdown finishes, type the newly generated seven-word phrase and three-digit number exactly.
4. Receive five minutes of use for that section only. An incorrect answer or an early submission does not grant time or consume a break.

Use **Cancel current break request** to abandon a request; a new request starts a fresh five-minute wait. **Cancel tomorrow's changes** removes queued weakening/increases without changing current settings or refunding time.

You cannot stack breaks or request a different break while earned time remains. Successful grants count toward the daily cap. Unused daily/extra time and unfinished requests expire at the local daily reset; counters reset and pending changes apply. Requests made just before midnight may therefore expire before their five-minute wait finishes.

## What time means

Time is sampled while a recognized restricted section is in the foreground (Android) or the focused, visible Instagram Safari tab is open. It counts section visibility, not whether a particular video is playing. Daily time is shared across restricted sections; earned time is restricted to its chosen section. The existing recognition limitations remain: unknown Android screens are left open, and embedded media in a chat is not treated as a fullscreen feed.

Sampling, browser throttling and transitions mean small timing errors are possible. This is not exact forensic usage measurement. Desktop/iPad multiple-window use and simultaneous tabs are best-effort; use one focused Instagram tab for predictable accounting. Android and Safari keep separate allowances; they do not synchronize.

## Local persistence and escape routes

Saved data now includes settings, today's aggregate use, successful extra-break count, remaining earned time and its section, the current challenge/deadline, and pending changes. It does not include messages, screenshots or browsing history. Typed challenge answers are checked in memory and are not saved. Android still has no Internet permission; the Safari script still contains no upload APIs.

The old one-tap five-minute pause has been removed. Android's recovery is Back/Open messages; it does not grant extra time. For a persistent false block you can still disable the accessibility service in Android Settings. Safari users can disable Userscripts. App uninstall/data clearing, website-data clearing, a modified script/APK, or device-clock manipulation can bypass these local controls. Five-minute waits and tomorrow's changes use the device clock; they are not backed by a trusted server clock.

## Device test

- Set a one-minute allowance during first setup. Spend time in DMs and confirm the allowance does not fall.
- Open Reels, leave it in the foreground, and verify the allowance falls and blocking resumes when it is exhausted.
- Request a Reels break. Close/reopen settings and verify the same countdown resumes; submitting early or an incorrect phrase must fail.
- After five minutes, type the correct phrase. Reels should receive five minutes; Stories should remain blocked if its ordinary allowance is exhausted.
- Confirm used allowance and the active request survive an app/browser restart.
- Raise the allowance after setup: current remaining time must not increase today. The panel should show the pending date.
- Test daily reset on an emulator or browser test fixture. Do not change your everyday phone's clock just to test this feature.

Automated core and DOM tests cover these transitions with simulated time. Physical-phone behavior still needs checking, particularly Android section recognition and Safari lifecycle accounting.
