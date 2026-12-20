# Upstream Foundation & Sync Strategy

- **Upstream Project**: [Mihon](https://github.com/mihonapp/mihon) (Apache License 2.0)
- **Selected Stable Tag**: `v0.21.3`
- **Upstream Commit Hash**: `feadad5e1e2bf638be6e2ca317d11657b09d4596`
- **Development Branch**: `yomiko-dev`

## Key Modifications

- Independent application ID (`app.shingen.reader`), version (`1.0.0`), official Shingen emblem assets, and Crimson & Obsidian default theme.
- Modular Shingen additions:
  - `CoverColorExtractor.kt` & `ChapterOverviewCard.kt` (dynamic cover gradients and details overview)
  - `SmartReadingModeDetector.kt` & `YomikoReaderOverlay.kt` (smart reading suggestions & webtoon auto-scroll)
  - `ChapterListOptimizer.kt`, `ChapterToolsBar.kt`, & natural sorting in `ChapterSort.kt`
  - `DashboardTab.kt`, `DashboardViewModel.kt`, `DashboardScreenContent.kt`, & `HistoryScreen.kt`

## Merging Future Upstream Updates

1. Fetch upstream tags (`git fetch origin --tags`).
2. Merge or cherry-pick target release tag into `yomiko-dev`.
3. Keep `app/build.gradle.kts` (`applicationId`, `versionName`), `i18n/.../base/strings.xml` (`app_name`), `AboutScreen.kt`, `MoreScreen.kt`, and Shingen's modular files intact during conflict resolution.
4. Re-run `:domain:testDebugUnitTest`, `:app:testDebugUnitTest`, and `:app:assembleDebug`.
