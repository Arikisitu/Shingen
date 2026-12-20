<div align="center">

<img src="docs/shingen-logo.png" alt="SHINGEN Logo" width="140" />

# SHINGEN

**A better way to read.**

![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-D91E36?style=flat-square)
![Version](https://img.shields.io/badge/Version-1.0.0-161519?style=flat-square)
![License](https://img.shields.io/badge/License-Apache%202.0-F4F1EA?style=flat-square)

Shingen is a free, open-source, local-first Android manga, manhwa, manhua, webtoon, and comic reader built with Kotlin, Jetpack Compose, and Material 3 on top of [Mihon](https://github.com/mihonapp/mihon) (`v0.21.3`).

</div>

---

## Key Features

- **Dynamic Cover Gradient System**: Automatically extracts colors from each series' cover artwork off the main thread (`CoverColorExtractor`) to theme the Manga Details background, action buttons, genre chips, and reading overview.
- **Home Dashboard**: Personalized Home tab with Continue Reading, Reading Overview (daily goals & streaks), Quick Actions, Recently Updated, Rediscover, and offline library recommendations.
- **Smart Reading Mode & Auto-Scroll**: Non-intrusive reading mode suggestions for manga, manhwa, webtoons, and comics (never overriding manual per-series settings), plus lifecycle-aware Webtoon auto-scroll and memory-aware page preloading.
- **Advanced Chapter Optimization**: Natural numeric sorting, inline chapter search, quick jump (First, Latest, Next Unread, Jump to `#`), collapsible chapter range grouping, and duplicate release grouping.
- **Crimson & Obsidian Identity**: Default theme inspired by the official Shingen emblem (`#D91E36` Crimson, `#0B0B0E` Obsidian, `#000000` AMOLED, `#FAF8F5` Light) with adaptive and monochrome Android themed icons.
- **Privacy-First**: Zero ads, zero subscriptions, zero telemetry, and full `.tachibk` backup compatibility.

---

## Screenshots (UI Showcase)

| Home Dashboard | Dynamic Cover Details | Paged Manga Reader |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-home-dashboard.jpg" alt="SHINGEN Home Dashboard" width="240" /> | <img src="docs/screenshots/02-manga-details-gradient.jpg" alt="Dynamic Cover Gradient Manga Details" width="240" /> | <img src="docs/screenshots/03-reader-manga.jpg" alt="Paged Manga Reader" width="240" /> |
| **Webtoon Auto-Scroll** | **Library Grid** | **About SHINGEN** |
| <img src="docs/screenshots/04-reader-webtoon.jpg" alt="Webtoon Long-Strip & Auto-Scroll" width="240" /> | <img src="docs/screenshots/05-library-grid.jpg" alt="Modern Library Grid" width="240" /> | <img src="docs/screenshots/06-about-shingen.jpg" alt="About SHINGEN" width="240" /> |

---

## Installation & Data Migration

1. Download `Shingen-v1.0.0.apk` from Releases (or `dist/Shingen-v1.0.0.apk` locally).
2. Install on Android 8.0+ (`minSdk 26`, `targetSdk 36`). Shingen uses application ID `app.shingen.reader` (`app.shingen.reader.dev` for debug builds) and can be installed side-by-side with Mihon.
3. **Migrating Data**: Export a `.tachibk` backup from your previous Mihon/Tachiyomi installation and restore it in Shingen via **More -> Data and storage -> Restore backup**. Shingen supports `shingen_*.tachibk`, `yomiko_*.tachibk`, and standard `.tachibk` backups.

---

## Build Instructions

See [BUILD_GUIDE.md](BUILD_GUIDE.md), [TEST_REPORT.md](TEST_REPORT.md), and [PERFORMANCE_REPORT.md](PERFORMANCE_REPORT.md).

---

## Official Credits & Attribution

Shingen is an independent open-source derivative licensed under the **Apache License 2.0** ([LICENSE](LICENSE)) and is not affiliated with or endorsed by upstream developers.

- **Upstream Foundation**: Built upon [Mihon](https://github.com/mihonapp/mihon) (`v0.21.3`, commit `feadad5e1e2bf638be6e2ca317d11657b09d4596`) by the Mihon contributors, and the open-source [Tachiyomi](https://github.com/tachiyomiorg) ecosystem.
- **Core Libraries & Tooling**:
  - [Jetpack Compose](https://developer.android.com/compose) & [Material 3](https://m3.material.io/)
  - [Kotlin Coroutines & Serialization](https://github.com/Kotlin)
  - [SQLDelight](https://github.com/cashapp/sqldelight)
  - [Coil 3](https://github.com/coil-kt/coil) & [Subsampling Scale Image View](https://github.com/tachiyomiorg/subsampling-scale-image-view)
  - [OkHttp](https://github.com/square/okhttp), [Metro](https://github.com/ZacSweers/metro), [moko-resources](https://github.com/icerockdev/moko-resources), [AboutLibraries](https://github.com/mikepenz/AboutLibraries), and [libarchive](https://github.com/zhanghai/AndroidLibarchive)
- **Privacy**: See [PRIVACY.md](PRIVACY.md).
