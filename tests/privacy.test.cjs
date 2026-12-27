const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const root=path.join(__dirname,'..');
const manifest=fs.readFileSync(path.join(root,'android/app/src/main/AndroidManifest.xml'),'utf8');
const service=fs.readFileSync(path.join(root,'android/app/src/main/java/dev/quietgram/BlockerService.java'),'utf8');
const config=fs.readFileSync(path.join(root,'android/app/src/main/res/xml/accessibility.xml'),'utf8');
test('Android manifest retains no requested permissions or exported data providers',()=>{
 assert.doesNotMatch(manifest,/<uses-permission\b/);
 assert.match(manifest,/android:allowBackup="false"/);
 assert.match(manifest,/android:usesCleartextTraffic="false"/);
 assert.match(manifest,/android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"/);
 assert.doesNotMatch(manifest,/<(?:provider|receiver)\b/);
 assert.match(config,/android:packageNames="com.instagram.android,dev.quietgram"/);
});
test('detector does not read message text, content descriptions, screenshots or network APIs',()=>{
 assert.doesNotMatch(service,/\.(?:getText|getContentDescription|takeScreenshot)\s*\(/);
 assert.doesNotMatch(service,/java\.net|Socket|URLConnection|WebView|DexClassLoader|sendBroadcast|Log\./);
 assert.match(service,/getViewIdResourceName/);
 assert.match(service,/if \(shield != null\)/);
});
test('Safari script has no explicit upload APIs or external executable imports',()=>{
 const script=fs.readFileSync(path.join(root,'web/quietgram.user.js'),'utf8');
 assert.doesNotMatch(script,/\bfetch\s*\(|XMLHttpRequest|sendBeacon|new\s+WebSocket|@require|@connect/);
});
