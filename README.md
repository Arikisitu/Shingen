# Yomiko

**A better way to read.**

Yomiko is a free, open-source, local-first Android manga, manhwa, manhua, webtoon, and comic reader built with Kotlin, Jetpack Compose, and Material 3 on top of [Mihon](https://github.com/mihonapp/mihon) (`v0.21.3`).

## Key Features

- **Dynamic Cover Gradients**: Adapts the Manga Details screen, action buttons, and genre chips to each series' cover artwork.
- **Home Dashboard**: Continue Reading, Reading Overview with daily goals & streaks, Quick Actions, Recently Updated, Recently Added, Rediscover, and local library recommendations.
- **Smart Reading Mode & Auto-Scroll**: Intelligent reading-mode suggestions (never overriding manual choices), lifecycle-aware Webtoon auto-scroll, and memory-aware page preloading.
- **Advanced Chapter Management**: Natural numeric sorting, fast chapter search, quick jump to chapter number, collapsible chapter range grouping, and duplicate release grouping.
- **Privacy-First**: Zero ads, zero subscriptions, zero telemetry, and full local backup compatibility (`.tachibk`).

## Installation

Install `dist/Yomiko-v1.0.0-debug.apk` on Android 8.0+ (`minSdk 26`, `targetSdk 36`). Uses application ID `app.yomiko.reader` (`app.yomiko.reader.dev` for debug builds) and can be installed alongside Mihon.

## Build Instructions

See [BUILD_GUIDE.md](BUILD_GUIDE.md).

## License & Attribution

Licensed under the **Apache License 2.0** (`LICENSE`).
Yomiko is an independent derivative based on [Mihon](https://github.com/mihonapp/mihon) (`v0.21.3`, commit `feadad5e1e2bf638be6e2ca317d11657b09d4596`).
