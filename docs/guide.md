# Getting started with Lohe

Lohe is an Android podcast player built around listening on your own terms. This guide covers the main listening flows in the current app.

## Install the current release

1. Open the [latest GitHub release](https://github.com/dave-patrick/Lohe/releases/latest) (currently 1232.0) and download `Lohe-1232.0-foss-release.apk`.
2. Open the downloaded APK on your Android device. If Android asks, allow your browser or file manager to install apps.
3. Launch Lohe and add a podcast from **Discover**, or import an OPML subscription file from your podcast library.

This is the free, open-source edition, signed and distributed through GitHub. A Google Play edition is coming soon; it installs as a separate app.

## Find and play episodes

- **Podcasts** contains subscribed shows and their episodes.
- **Discover** searches the podcast catalog so you can find and subscribe to shows.
- Tap an episode in a podcast to open its details and notes. Use its Play button to start playback, or add it to **Up Next** to build a listening queue.
- In Up Next, swipe an episode for Top and End actions, or drag its grip to change the order. Hold it near either screen edge to keep scrolling. Podcast settings can add newly released episodes to the beginning or end of the queue.
- Playback continues in the background. The notification and Android media controls provide basic transport actions.

When an episode finishes, Lohe marks it played and removes it from explicit playlists and Up Next. It remains in the Played smart playlist. Its downloaded audio follows the archive delay selected in **Settings → Archiving** (24 hours by default).

## Tune playback

Open **Settings → Playback** to set the skip-back and skip-forward intervals, default playback speed, volume boost, voice enhancement, silence handling, and other playback defaults. The player also has episode-level controls. Use the sleep timer from the player when you want playback to stop after a chosen period.

## Make it yours

Open **Settings → Appearance** to choose Dark or Light theme and an app accent color: pick one of 12 presets, or open the custom picker to set any color by hue, saturation, brightness, or hex code. Home shows **Your Signal**, a live audiogram that moves with what is playing.

The floating cross-app player, Wear OS companion, and Google Drive sync are part of the optional Lohe Pro upgrade in the Google Play edition.

## Organize your listening

Create playlists in **Playlists**, then add episodes and arrange them in the order you want. Grid and list views are available. Smart playlists collect played, in-progress, unplayed, downloaded, and recently released episodes automatically. Their visibility can be adjusted from the Up Next playlist controls.

To include a podcast in a custom playlist, open the playlist and tap the **Podcasts** row or **Edit**. Search for your subscribed shows, select them, and save. Lohe shows matching active episodes and adds new episodes after feed updates. Normal playlists exclude played and archived episodes. Episodes you remove from that playlist stay hidden. This uses the episodes in your library; it does not retrieve a missing back catalogue. Clear the assignments to return to the playlist’s previous rules. The playlist’s auto-download setting applies to new matching episodes, rather than downloading the whole back catalogue.

Playlists open showing unplayed episodes. Use the filter icon beside the playback controls to switch between unplayed and all episodes; reopening a playlist resets it to unplayed. **Play** and **Up Next** inside a playlist use the currently displayed episodes. If the filter leaves the list empty, tap the filter icon to show all episodes.

The playlist header and episodes scroll together. Use the three-dot menu for selection, auto-download, folders, show rules, and deletion. Long-press an episode to select it; selection actions stay visible while you scroll. The podcast picker uses artwork and selected highlights to make assignments easier to scan; changes take effect only after **Save**.

## Android Auto

Lohe exposes its podcast library and playback through Android's media browser, which Android Auto uses to browse and play audio. Android Automotive OS is a separate system; its in-car screen integration has not yet been verified on a head unit.

## Help and source

- [Project landing page](index.html)
- [Report a bug or request a feature](https://github.com/dave-patrick/Lohe/issues)
- [Source code](https://github.com/dave-patrick/Lohe)
- [Changelog](https://github.com/dave-patrick/Lohe/blob/main/CHANGELOG.md)
