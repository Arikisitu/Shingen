# Shingen Test Report

## Summary

| Check / Suite | Scope | Status | Notes |
| --- | --- | --- | --- |
| Domain Unit Tests | `:domain:testDebugUnitTest` (incl. `ChapterSortTest`) | Passed | Natural sorting & 10,000-chapter sort verified |
| App Unit Tests | `:app:testDebugUnitTest` (incl. `CoverColorExtractorTest`, `SmartReadingModeDetectorTest`, `ChapterListOptimizerTest`, `DashboardCalculationsTest`, `DownloadProviderTest`, `MigratorTest`, `BackupStreamTest`) | Passed | 2m 57s |
| Final Debug APK Build | `:app:assembleDebug` | Passed | 2m 8s; universal + 4 ABI APKs |
| APK Badging Verification | `aapt2 dump badging dist/Shingen-v1.0.0.apk` | Passed | `app.shingen.reader.dev`, `versionCode=1`, `minSdk=26`, `targetSdk=36` |
| On-Device / Emulator UI Smoke Test | `adb devices` | Not Tested | No physical device or emulator attached in environment |
