# Android 0.2.0

- Unknown, incomplete and changing accessibility layouts no longer trigger messages-only blocking.
- Chat containers take precedence over embedded Reels/Stories and stale selected navigation.
- Zero-size, offscreen and small preloaded feed/viewer containers are rejected using screen bounds.
- Story viewers take precedence over a preloaded Reels pager or stale Reels tab.
- Blocking requires two stable observations across at least 400 ms, with a two-second return grace after dismissal/navigation.
- An existing overlay is not reclassified as an empty/unknown Instagram screen. It remains a single screen until dismissed or the foreground changes.
- Added a five-minute pause and an explicit escape for a misidentified chat.
- Rebuilt Android UI with cards, status, descriptions, mode-dependent controls and a privacy panel.
- No longer reads accessibility content descriptions; selected navigation uses resource IDs.
- Narrowed accessibility event packages, disabled cleartext traffic explicitly, and ships a non-debuggable test-signed release variant.
- Added exhaustive preference-combination, preview, geometry, debounce and privacy-invariant tests.

Detection still depends on Instagram's private screen structure. In uncertainty, this version leaves the screen open. A successful build and fixture tests are not equivalent to a passing test on the user's phone.
