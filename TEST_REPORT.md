# Yomiko Test Report

## Summary

| Check / Suite | Scope | Status | Notes |
| --- | --- | --- | --- |
| Baseline Upstream Build | `:app:assembleDebug` (`v0.21.3`) | Passed | 16m 11s (initial cold build) |
| Domain Unit Tests | `:domain:testDebugUnitTest` (incl. `ChapterSortTest`) | Passed | Natural sorting & 10,000-chapter sort verified |
| App Unit Tests | `:app:testDebugUnitTest` (incl. `CoverColorExtractorTest`, `SmartReadingModeDetectorTest`, `ChapterListOptimizerTest`, `DashboardCalculationsTest`, `DownloadProviderTest`, `MigratorTest`, `BackupStreamTest`) | Passed | 2m 40s |
| Final Debug APK Build | `:app:assembleDebug` | Passed | 3m 19s; universal + 4 ABI APKs |
| APK Badging Verification | `aapt2 dump badging dist/Yomiko-v1.0.0-debug.apk` | Passed | `app.yomiko.reader.dev`, `versionCode=1`, `minSdk=26`, `targetSdk=36` |
| On-Device / Emulator UI Smoke Test | `adb devices` | Not Tested | No physical device or emulator attached in environment |
