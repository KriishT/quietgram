#!/usr/bin/env python3
"""Check security-relevant facts from the packaged Android manifest, not just source."""
import os, pathlib, subprocess, sys
sdk = pathlib.Path(os.environ.get('ANDROID_HOME') or os.environ['ANDROID_SDK_ROOT'])
aapt = sdk / 'build-tools/35.0.0/aapt'
apk = pathlib.Path(sys.argv[1])
def dump(*args):
    return subprocess.check_output([str(aapt), 'dump', *args, str(apk)], text=True)
permissions = dump('permissions')
badging = dump('badging')
assert 'uses-permission:' not in permissions, permissions
assert 'application-debuggable' not in badging, badging
assert "name='dev.quietgram'" in badging
assert "versionName='0.3.0'" in badging
print('Packaged APK: no requested runtime/normal permissions; not debuggable; expected package and version.')
print(permissions.strip())
