# KiriTube handset build and verification

The handset APK is `artifacts/KiriTube-0.4.0dev.apk` (191,745 bytes). It is the ProGuard-optimized release build signed with the local Android debug key for sideload testing. Both emulator installations were pulled back with ADB and matched the handoff file byte for byte. The APK passed 4-byte zip alignment and signature verification for API 14, including the v1 JAR signature required by ICS.

```text
SHA-256  819b4e095a09ac7b764954b29587cc9f602c869cd0e3f289ba8c08b74133e4f5
```

```sh
adb install -r artifacts/KiriTube-0.4.0dev.apk
```

## Baseline and scope

The baseline was upstream commit `7866f0ba11bbefada7a28fad8fc0912d6851dbe2`, built in a separate directory with the project's Gradle wrapper. The original APK launched on stock Android 4.0.2 and fetched the production HTTP instance registry. A replay against the original APK also passed the same registry → popular feed → search → open result → play sequence used for KiriTube.

The source inventory covered Invidious, Piped, yt2009, TypeType, YtAPILegacy, the YtFixer authentication stub, instance selection and fallback, channel browsing, comments, subscriptions, history, ratings, login, download, conversion, internal and external playback, deep links, and phone and tablet layouts. The backend implementations and capability interfaces match upstream after the package rename. NNJSON and both upstream license files are byte-identical to the baseline.

## Implementation decisions

- The minimum is API 14. The target and compile SDK remain 25. There are no additional application dependencies. The package, activity names, custom views in XML, test namespace and video provider use `sis.kousaka.kiritube`. Upstream notPipe can be installed alongside KiriTube. Each has its own private preferences and accounts. KiriTube uses its own external video cache directory.
- The manifest selects `@android:style/Theme.DeviceDefault`. Native tab indicators, checkboxes, spinners, buttons, dividers and text colors follow the installed framework. Duration labels retain a white-on-dark overlay for legibility over thumbnails. The launcher uses the unmodified AOSP play icon. Its attribution and Apache license ship in the APK.
- Removed the Cupcake video layout, old drawable variants, tab-strip reflection, the pre-Eclair tab-focus subclass, the alternate channel sort menu, the custom multiline title renderer and its pre-Honeycomb fallback and OpenCORE layout and delayed-start workarounds. The app now calls the native action bar, system UI, surface validity, clipboard and bitmap APIs directly.
- Removed parsing of the old SDK string, the pre-Gingerbread keep-alive override and CPU-based automatic conversion settings. Users can still select conversion, codec, quality, external player and download-before-playback. The API 14–18 asynchronous player setting, aspect-ratio controls, tablet tab handling, image cache limits and ICS text filtering remain applicable.
- HTTP registry and backend addresses are preserved, including the original `notPipe.json` path. Cleartext traffic is explicitly allowed on platforms that honor the manifest flag. HTTPS uses the system trust store and hostname verifier. ProGuard preserves the `getHost()` method name used by the instance manager when removing an unavailable host from its pools.

## Emulator results

| Check | Stock Android 4.0.2, API 14 | Project Kousaka Android 4.0.4, API 15 |
| --- | --- | --- |
| Install and launch the signed handset APK | Passed | Passed |
| HTTP registry on an IP address and nonstandard port | Passed | Passed |
| Load popular feed, submit search, open the result and retrieve video metadata | Passed | Passed |
| Stream H.264 Baseline MP4 in the native player | Passed | Passed |
| HTTPS with a trusted test CA, an untrusted CA and a trusted certificate for the wrong host | Accepted only the matching trusted certificate | Accepted only the matching trusted certificate |
| Settings and login selection screens | Opened | Opened |
| Native theme and readability | Blue tab indicator and checkbox, legible labels | Orange tab indicator and checkbox, legible labels |

The HTTP fixture used `http://10.0.2.2:18414` and a 12-second 160 × 120 test-pattern video. Instrumentation waited for the player's duration and advancing playback position. The signed, optimized APK also performed the flow through UI input on each emulator, with Stagefright opening the fixture stream. On 4.0.4, download-before-playback wrote the 149,739-byte MP4 to the internal cache and opened it through `content://sis.kousaka.kiritube.videos/kiritube123`. The decoder reported the expected 160 × 120 crop. The temporary test CA existed only in the disposable emulator data.

[Stock 4.0.2 settings screenshot](img/kiritube-settings-api14.png) · [Kousaka 4.0.4 settings screenshot](img/kiritube-settings-kousaka-api15.png)

## Live services

On December 3, 2026 the default HTTP registry returned 200 and listed 43 Invidious instances, four yt2009 instances, 13 Piped entries, one TypeType instance and zero YtAPILegacy instances. The default YtAPILegacy fallback at `45.132.96.44:2823` returned a host-unreachable error from the build machine. Two registry-listed Invidious instances returned search results over HTTP. Both returned an empty response body for the video metadata probe for `jNQXAC9IVRw`. One Piped endpoint returned HTTP 500, and another returned metadata and later HTTP 500 for the same video. These responses were reproduced directly from the build machine.

On stock 4.0.2 the signed APK also loaded the live Google for Developers channel via TypeType, including thumbnails, the native For You and Videos tabs, and the Latest sort control.

The signed APK opened a YouTube deep link on 4.0.2, obtained metadata through TypeType, selected its 360p AVC stream for `M7lc1UVf-VE`, and passed the resulting HTTP artifact to Android’s media player. The emulator decoder failed on the stream’s H.264 Main profile. FFmpeg decoded the downloaded file on the host. Running that identical file directly through Android’s `stagefright` tool reproduced the decoder failure on 4.0.2, and the Kousaka emulator reported support only up to Baseline profile. The local Baseline clip played on both. Physical handset codec coverage remains to be checked.

## Repeat the build and playback check

Use JDK 8, SDK Platform 25, Build Tools 25.0.0 and the checked-in Gradle 3.3 wrapper. For this legacy lint version, Platform Tools 25.0.3 provides `platform-tools/api/api-versions.xml`. Debug and optimized release builds passed. Debug lint completed with zero errors and 195 warnings.

```sh
bash gradlew assembleDebug assembleDebugAndroidTest lintDebug assembleRelease
```

Generate a local test pattern and start the loopback-only fixture server on the emulator host. FFmpeg and Python 3 are test tools and do not ship in the client.

```sh
ffmpeg -f lavfi -i testsrc2=size=160x120:rate=12 -t 12 -c:v libx264 \
  -profile:v baseline -pix_fmt yuv420p -movflags +faststart /tmp/kiritube-clip.mp4
python3 tests/fixture.py /tmp/kiritube-clip.mp4
```

With a disposable emulator booted, set `ANDROID_SERIAL` to its ADB serial. The test temporarily configures the fixture registry and restores the saved configuration afterward.

```sh
adb install -r app/build/outputs/apk/KiriTube-0.4.0dev-debug.apk
adb install -r app/build/outputs/apk/KiriTube-0.4.0dev-debug-androidTest.apk
adb shell am instrument -w -e class sis.kousaka.kiritube.PlaybackSmokeTest \
  sis.kousaka.kiritube.test/android.test.InstrumentationTestRunner
```

## Handset acceptance

The signed APK installed on a Samsung Galaxy S III (SCH-I535) running Android 4.0.4. ADB confirmed version 0.4.0dev and the main activity in the foreground. Physical TouchWiz and HTC Sense styling, hardware video output and audio, external-player handoff, authenticated account operations, and server-side conversion remain unverified.
