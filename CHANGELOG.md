# Changelog

Lohe (FOSS) releases. Version numbers follow the Play Edition build they were exported from. Signed APKs are on [GitHub Releases](https://github.com/dave-patrick/Lohe/releases).

## 1232.0 (2026-12-08)

- Fix an out-of-memory crash when loading very large episode libraries (episodes are no longer loaded with their full notes text).
- Fix the custom accent color picker dialog, which re-measured itself every frame and never settled.
- Includes everything from the Play Edition 1229 to 1231 builds:
  - **1229:** more reliable lock-screen and Bluetooth playback resumption; new **Played** smart playlist.
  - **1230:** 12 app accent color presets plus a custom HSV/hex color picker; fixed Up Next indicator dots; fixed a Playlists crash.
  - **1231:** live audio-reactive audiogram on Home ("Your Signal"); gently hovering Kani on the Home header.

## 1228.0 (2026-12-01)

- Fix podcast feed syncing: streamed XML parsing, Atom/MediaRSS enclosures, named/ISO dates, parallel refresh, automatic stale-feed refresh on launch/resume, and per-show refresh.
- Add pull-down-and-release refresh on Podcasts, Podcast Detail, Playlists, and Playlist Detail.
- Shrink the launcher dragonfly by 25% across adaptive and light mipmap icons.
- Add per-podcast skip intro/outro controls to the Now Playing settings sheet.

## Earlier

0.11.x builds (November 2026) predate the switch to exporting the FOSS edition from the Play Edition. See [GitHub Releases](https://github.com/dave-patrick/Lohe/releases) for their notes.
