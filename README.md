# KiriTube

**English** / [русский](README.ru.md)

KiriTube is Project Kousaka’s fork of [notPipe by gohoski and contributors](https://github.com/gohoski/notPipe) for Android 4.0 (API 14) and later. The app uses the device’s native theme. You can use the public instance registry or configure your own HTTP or HTTPS servers, including IP addresses and custom ports.

List of supported APIs:
* [Invidious](https://docs.invidious.io/api/) (metadata, 360p)
* [yt2009](https://github.com/ftde0/yt2009) (all qualities, conversion, channels, authorization)
* [Piped](https://docs.piped.video/docs/api-documentation/) (metadata, 360p)
* [TypeType](https://typetype.video) (metadata, all qualities, channels)
* YtAPILegacy (metadata, all qualities, conversion)

## Install

Install the [handset test APK](artifacts/KiriTube-0.4.0dev.apk) with `adb install -r artifacts/KiriTube-0.4.0dev.apk`. The package is `sis.kousaka.kiritube`. It can coexist with upstream notPipe and has its own settings and account data.

## Features
> [!NOTE]  
> This app does not connect to YouTube directly, which can bypass various network restrictions. See ["Why and how"](#why-and-how) for more information.
* Popular, search
* Videos, related videos, comments
* Video playback in 360p/480p/720p/1080p
* Channels
* Video conversion for devices that do not support H.264 to MPEG-4 Visual and H.263 codecs
* YouTube account login via yt2009 (recommendations, subscriptions, history, etc.)
* Automatic updates of the list of instances from a URL
* Video downloader
* Tablet UI
### TODO
* Audio downloader
* Playlists
* Local account for subscriptions (NewPipe-like)
* SponsorBlock
* Return YouTube Dislike
* Audio background playback

## Playback on handsets

Use the playback instance selector to retry through another server. Settings also offers streaming, download-before-playback, an external player, and server-side conversion for devices with limited codec support.

## Why and how
Existing methods for watching YouTube on legacy Android suffer from two fatal flaws—poor usability and an inability to survive YouTube’s current anti-bot measures. Current workarounds generally have the following issues:
* **Single point of failure.** Previous ways of watching YouTube rely on a single specific API instance. The moment an instance gets a noticeable amount of traffic, YouTube automatically bans its IP address. A single instance may also be heavily overloaded, rendering it unusable.
* **Poor usability.** Web wrappers like S60Tube lack a native feel and require constantly switching between a browser and a video player. yt2009 patched APKs require tedious, per-instance patching—furthermore, they often suffer from heavy server-side video transcoding overhead, crippling in endless buffering. The old mobile YouTube design also isn't always practical. Everything feels clunky.

This project was built from the ground up to solve these exact issues. Instead of relying on a single point of failure, this client **utilizes multiple APIs and instances** simultaneously, randomly selecting a new instance for each activity. This decentralized approach provides critical advantages:
1. **Ban evasion.** Requests are distributed across a big enough pool of servers. Because no single server generates massive traffic, the chances of YouTube triggering an IP ban are drastically reduced.
2. **Performance.** Server bandwidth is load-balanced naturally, preventing the crippling slowdowns seen in single-instance patched APKs.
3. **It just works.** You get a native Android interface without needing to patch your own APKs or configure private servers.
4. **No single point of failure.** Because this is exactly how previous YouTube clients died, everything is decentralized and open for anyone to contribute.
5. **Automatic updates of the instances.** The list of the instances is automatically updated and by default loads from http://144.31.189.129/notPipe.json, requiring as less actions from the user as possible.

## Reporting bugs
**Report bugs in the [Issues](https://github.com/Project-Kousaka-CM/KiriTube/issues) tab!** Don't forget to specify which version of Android you encountered the bug on.

## Build

Use JDK 8, Android SDK Platform 25 and Build Tools 25.0.0 with the included Gradle 3.3 wrapper and Android Gradle plugin 2.3.2.

```sh
bash gradlew assembleDebug
```

[Compatibility changes and emulator tests](TESTING.md)

## Acknowledgments
* The launcher uses the Android Open Source Project’s stock play icon. [Artwork notice](app/src/main/assets/licenses/NOTICE.txt) · [Apache 2.0 license](app/src/main/assets/licenses/Apache-2.0.txt)
* [How-to-develop-and-backport-for-Android-2.1-in-2020](https://github.com/Mik-el/How-to-develop-and-backport-for-Android-2.1-in-2020) project template by Michele
* [NNJSON](https://github.com/shinovon/NNJSON) library by nnproject
* **Special thanks to all [Invidious](https://github.com/iv-org/invidious/graphs/contributors?all=1), [yt2009](https://github.com/ftde0/yt2009/graphs/contributors?all=1), [TypeType](https://github.com/TypeType-Video/TypeType-Server/graphs/contributors?all=1) and [Piped](https://github.com/TeamPiped/Piped-Backend/graphs/contributors?all=1) contributors for making these awesome APIs possible**
### Previous YouTube clients
Although not used as inspiration or a codebase, these other attempts of implementing YouTube deserve acknowledgment, as they led to the idea of this project.
* [Mini YouTube by monobogdan](https://github.com/monobogdan/selfeco) — client for Android 2.0+ utilizing a hardcoded Invidious instance with requests proxied to monobogdan's Russian server. The proxy server is dead and considering it has a single point of failure, it's not worth it to compile the project with a new instance even with the proxy removed.
* [ReOldTube by YMP Yuri](https://github.com/YMP-CO/ReOld-Tube) — client for Android 3.0+ utilizing Invidious. While it can be configured in settings to be used today, it has numerous bugs *(and is vibecoded)*.
* [YT-Legacy-Eclair by MoreVista](https://github.com/MoreVista/YT-Legacy-Eclair) — simple client for Android 2.1+ utilizing Invidious. The single instance can be changed in settings.
## License
KiriTube and upstream **notPipe** are licensed under the Do What The Fuck You Want To Public License, Version 2. See [LICENSE](LICENSE) for details.

HOWEVER, the NNJSON library is licensed under the MIT license. See [LICENSE-NNJSON](LICENSE-NNJSON) for details.