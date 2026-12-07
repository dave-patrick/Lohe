# Lohe

<p align="center"><img src="docs/assets/feature-graphic.png" alt="Kani, Lohe's blue dragonfly mascot, alongside the LOHE wordmark" width="760"></p>

**ua lohe ʻoe? — Have you heard?**

Lohe is a podcast player for listening on your own terms. Find the stories, conversations, news, and curious detours you want to hear. Keep your shows and playlists together, shape Up Next, customize the look to fit your style, and pick up right where you left off.

**[Open the Lohe landing page](https://dave-patrick.github.io/Lohe/)** · **[Download the latest signed release](https://github.com/dave-patrick/Lohe/releases)** · **[Getting started](docs/guide.md)** · **[Privacy policy](https://dave-patrick.github.io/Lohe/privacy/)**

## See Lohe

| Home & live signal | Library & shows | Settings overview |
| --- | --- | --- |
| ![Lohe home screen with Kani and live audio-reactive audiogram](docs/assets/screenshot-home.png) | ![Lohe library and podcast overview](docs/assets/screenshot-library.png) | ![Settings screen showing appearance, playback, archiving, and downloads](docs/assets/screenshot-settings.png) |

## Made for the way you listen

- **Discover podcasts** and organize subscribed shows in your library with pull-to-refresh feed sync.
- **Shape Up Next.** Drag to reorder episodes, choose where new episodes go, customize Up Next indicator styles and colors, and configure shows to add new releases automatically.
- **Pick up where you left off.** Reliable background playback with lock-screen and Bluetooth headset resumption, Android media controls, home-screen widget, and Android Auto media browsing.
- **Set your playback.** Customize skip intervals, per-show **skip intro / skip outro**, playback speed, volume boost, skip silence, and a shake-to-extend sleep timer.
- **Make it yours.** Choose Dark or Light theme and pick your **app accent color** from 12 standard presets or the interactive HSV/hex color picker. Watch your Home **Your Signal** audiogram react live to what is playing.
- **Build playlists.** Create unlimited custom playlists with folders and drag-to-reorder, or use smart lists for **Played**, **In Progress**, **Unplayed**, **Recent Releases**, **Downloaded**, **Starred**, and **Short Episodes**.
- **Listen offline & sync anywhere.** Download episodes with configurable auto-archive delays, import/export OPML and JSON backups, and sync across devices via Nextcloud/WebDAV or Android SAF cloud folders (OneDrive, Dropbox, Box, pCloud, Syncthing).

## Free, open source, and Lohe Pro

- **Lohe (FOSS)** (`com.lohe.app.foss`, this repository) is completely free and open source, with all core features plus direct Nextcloud/WebDAV and SAF cloud sync without proprietary dependencies.
- **Lohe — Podcast Player** (`com.lohe.app`, currently in Google Play Closed Testing) shares the same core player and offers an optional one-time **Lohe Pro** upgrade that adds the floating cross-app mini-player, Wear OS companion app, extra Up Next indicator styles, custom queue hex colors, and Google Drive AppData sync.

The app code in this repository is exported from the Play Edition by `tools/foss-export`. Please open issues here; code changes to `app/` are made upstream and arrive through the export.

## Install the release

Download the latest signed APK from [GitHub Releases](https://github.com/dave-patrick/Lohe/releases), open it on your Android device, and allow app installs from your browser or file manager if Android asks.

## Build from source

Requires **JDK 21** and the Android SDK (Gradle downloads the platform it needs once licenses are accepted). Create `local.properties` in the repository root with your SDK path:

```properties
sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
```

Build the app:

```cmd
gradlew.bat assembleRelease         # Windows release APK
./gradlew assembleRelease           # macOS / Linux release APK
```

The build writes an unsigned `app/build/outputs/apk/release/app-release-unsigned.apk` unless you set `LOHE_KEYSTORE`, `LOHE_KEYSTORE_PASSWORD`, `LOHE_KEY_ALIAS`, and `LOHE_KEY_PASSWORD` (or `keystore.*` in `local.properties`). To run JVM unit tests:

```cmd
./gradlew testDebugUnitTest
```

Gradle comes from the wrapper. The app uses Kotlin, Jetpack Compose, Room, and AndroidX Media3.

## Project docs

- [Getting started](docs/guide.md)
- [Privacy policy](docs/privacy-policy.md)
- [Lohe landing page](https://dave-patrick.github.io/Lohe/)
- [Known gaps and planned work](docs/TODO.md)

Lohe means “to hear, to listen, to take something to heart.” Kani keeps an eye on your library so your next listen is ready when you are.
