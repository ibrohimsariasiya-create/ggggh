import pathlib, shutil
app = pathlib.Path('android/app')
java = app / 'src/main/java/uz/asosiy/tv'
for f in ('MainActivity.java', 'ExoPlayerPlugin.java', 'PlayerActivity.java'):
    shutil.copy(f, java / f)
shutil.copy('debug.keystore', app / 'debug.keystore')

g = app / 'build.gradle'
deps = ''.join(f'    implementation "androidx.media3:media3-{m}:1.5.1"\n'
               for m in ('exoplayer', 'exoplayer-hls', 'exoplayer-dash', 'ui'))
g.write_text(g.read_text().replace('dependencies {\n', 'dependencies {\n' + deps, 1)
             + '\nandroid { signingConfigs { debug { storeFile file("debug.keystore") } } }\n')

m = app / 'src/main/AndroidManifest.xml'
activity = '''    <activity android:name=".PlayerActivity" android:exported="false"
            android:screenOrientation="sensorLandscape"
            android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden"
            android:theme="@android:style/Theme.Black.NoTitleBar.Fullscreen" />
    </application>'''
m.write_text(m.read_text()
             .replace('<application', '<application android:usesCleartextTraffic="true"', 1)
             .replace('</application>', activity))
