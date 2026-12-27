#!/usr/bin/env python3
"""Build the minimal APK with official SDK tools, without Gradle dependencies.
Requires JDK 21, ANDROID_HOME, platform 35, build-tools 35.0.0.
Uses the standard Android debug keystore outside the repository.
"""
import os, pathlib, subprocess, xml.etree.ElementTree as ET, zipfile, shutil
root=pathlib.Path(__file__).resolve().parents[1]
sdk=pathlib.Path(os.environ.get('ANDROID_HOME') or os.environ['ANDROID_SDK_ROOT'])
bt=sdk/'build-tools/35.0.0'; platform=sdk/'platforms/android-35/android.jar'
out=root/'android/app/build/sdk'
if out.exists(): shutil.rmtree(out)
out.mkdir(parents=True,exist_ok=True)
classes=out/'classes';classes.mkdir(exist_ok=True)
source=root/'android/app/src/main'
def run(*args): subprocess.run([str(x) for x in args],check=True)
run('javac','--release','17','-classpath',platform,'-d',classes,*sorted((source/'java').rglob('*.java')))
ET.register_namespace('android','http://schemas.android.com/apk/res/android')
tree=ET.parse(source/'AndroidManifest.xml');tree.getroot().set('package','dev.quietgram')
tree.write(out/'AndroidManifest.xml',encoding='utf-8',xml_declaration=True)
run(bt/'aapt2','compile','--dir',source/'res','-o',out/'resources.zip')
run(bt/'aapt2','link','-o',out/'base.apk','--manifest',out/'AndroidManifest.xml','-I',platform,'--min-sdk-version','26','--target-sdk-version','35','--version-code','2','--version-name','0.2.0',out/'resources.zip')
run(bt/'d8','--lib',platform,'--min-api','26','--output',out,*sorted(classes.rglob('*.class')))
with zipfile.ZipFile(out/'base.apk','a',compression=zipfile.ZIP_DEFLATED) as z:z.write(out/'classes.dex','classes.dex')
run(bt/'zipalign','-f','4',out/'base.apk',out/'aligned.apk')
key=pathlib.Path(os.environ.get('QUIETGRAM_TEST_KEYSTORE',str(pathlib.Path.home()/'.android/quietgram-debug.keystore')));key.parent.mkdir(parents=True,exist_ok=True)
if not key.exists():run('keytool','-genkeypair','-noprompt','-keystore',key,'-storepass','android','-keypass','android','-alias','androiddebugkey','-dname','CN=Quietgram Test Build','-keyalg','RSA','-keysize','2048','-validity','10000')
run(bt/'apksigner','sign','--ks',key,'--ks-pass','pass:android','--out',out/'quietgram.apk',out/'aligned.apk')
run(bt/'apksigner','verify','--verbose',out/'quietgram.apk')
print(out/'quietgram.apk')
