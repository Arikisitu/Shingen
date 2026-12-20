# SHINGEN

**A better way to read.**

Shingen is a free, open-source, local-first Android manga, manhwa, manhua, webtoon, and comic reader built with Kotlin, Jetpack Compose, and Material 3 on top of [Mihon](https://github.com/mihonapp/mihon) (`v0.21.3`).

## Key Features

- **Dynamic Cover Gradients**: Adapts the Manga Details screen, action buttons, and genre chips to each series' cover artwork.
- **Home Dashboard**: Continue Reading, Reading Overview with daily goals & streaks, Quick Actions, Recently Updated, Rediscover, and local library recommendations.
- **Smart Reading Mode & Auto-Scroll**: Intelligent reading-mode suggestions (never overriding manual choices), lifecycle-aware Webtoon auto-scroll, and memory-aware page preloading.
- **Advanced Chapter Management**: Natural numeric sorting, fast chapter search, quick jump to chapter number, collapsible chapter range grouping, and duplicate release grouping.
- **Privacy-First**: Zero ads, zero subscriptions, zero telemetry, and full `.tachibk` backup compatibility.

## Installation & Data Migration

Install `dist/Shingen-v1.0.0.apk` on Android 8.0+ (`minSdk 26`, `targetSdk 36`). Shingen uses application ID `app.shingen.reader` (`app.shingen.reader.dev` for debug builds) and can be installed side-by-side with Mihon.

If migrating from Mihon or an earlier build, export a `.tachibk` backup from your previous installation and restore it in Shingen via **More -> Data and storage -> Restore backup**. Shingen recognizes `shingen_*.tachibk`, `yomiko_*.tachibk`, and standard `.tachibk` backups.

## Build Instructions

See [BUILD_GUIDE.md](BUILD_GUIDE.md).

## License & Attribution

Licensed under the **Apache License 2.0** (`LICENSE`).
Shingen is an independent derivative based on [Mihon](https://github.com/mihonapp/mihon) (`v0.21.3`, commit `feadad5e1e2bf638be6e2ca317d11657b09d4596`).
