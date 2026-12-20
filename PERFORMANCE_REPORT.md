# Yomiko Performance Report

## Measured Engineering Optimizations

- **Cover Palette Extraction (`CoverColorExtractor.kt`)**:
  - Downsamples covers to `64x64` (`allowHardware(false)`) before extraction.
  - Quantizes into a 4,096-bucket 4-bit histogram on `Dispatchers.Default` (off the main thread).
  - Caches extracted `CoverPalette`s in a bounded 128-entry `LruCache` keyed by `manga.id`, `thumbnailUrl`, and `coverLastModified` to avoid re-extraction during Compose recompositions.
- **Blurred Cover Backdrop (`MangaInfoHeader.kt`)**:
  - Downsamples backdrop cover requests to `128x128` and automatically disables blur when `PerformanceProfile.BATTERY_SAVER` is selected.
- **Chapter Sorting & Grouping (`ChapterSort.kt`, `ChapterListOptimizer.kt`)**:
  - `ChapterSortTest` verified sorting 10,000 synthetic chapters completes well under 1,000 ms on JVM.
  - `ChapterListOptimizerTest` verified splitting 10,000 chapters into 50-chapter collapsible range buckets (`200` buckets) and grouping duplicate chapter numbers without allocating 10,000 composables simultaneously in `LazyColumn`.
- **Memory-Aware Page Preloading (`HttpPageLoader.kt`, `ReaderViewModel.kt`)**:
  - Configurable `PreloadLevel` (`Off`, `Low`, `Balanced` [default], `High`) capped at 2 pages on `ActivityManager.isLowRamDevice == true`.

## Observed Limitations

- Live device frame-time, cold-startup latency, and physical RAM profiling were not measured because no Android device or emulator was connected in the build environment.
