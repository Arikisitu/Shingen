# Yomiko Branding Audit

## Summary

User-facing product branding has been updated to **Yomiko** (`app.yomiko.reader`, `1.0.0`), while internal compatibility identifiers and legally required Apache 2.0 attributions have been preserved.

## Branding Changes Completed

- **App Identity**: `app/build.gradle.kts` (`applicationId = "app.yomiko.reader"`, `versionCode = 1`, `versionName = "1.0.0"`), `i18n/.../base/strings.xml` (`app_name = "Yomiko"`).
- **Icons & Splash**: Original vector assets `ic_yomiko.xml`, `ic_yomiko_splash.xml`, `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`; `themes.xml` and `colors.xml` updated; `LogoHeader.kt`, `BackupNotifier.kt`, and `LibraryUpdateNotifier.kt` updated to `R.drawable.ic_yomiko`.
- **About & More Screens**: `AboutScreen.kt` displays Yomiko 1.0.0, in-app Changelog, in-app Privacy Policy, Open Source Licenses, and Technical & Upstream Attribution; `MoreScreen.kt` removed Mihon donation (`Support us`) and Mihon Help links; `LibraryTab.kt` empty-state action routes to `BrowseTab` instead of `mihon.app`.
- **Export & Diagnostic Filenames**: Updated to `yomiko_crash_logs.txt`, `yomiko_restore_error.txt`, `yomiko_update_errors.txt`, `yomiko_library.csv`, and `yomiko_<timestamp>.tachibk` (while still matching legacy `.tachibk` filenames).
- **Telemetry & Updater**: `Config.includeTelemetry` and `Config.enableUpdater` remain `false` for local builds; `TelemetryConfig` is a no-op outside `app.mihon`.

## Preserved Upstream / Compatibility References

- **Kotlin Packages & Internal Modules** (`eu.kanade.tachiyomi.*`, `mihon.*`, `tachiyomi.*`): Preserved to maintain full extension, database, and backup serialization compatibility.
- **Backup Format** (`.tachibk`, `BackupManga.kt` protobuf fields): Preserved so existing Mihon/Tachiyomi backups restore cleanly.
- **Deep Links & OAuth Schemes** (`AndroidManifest.xml`, `*Api.kt` `mihon://*-auth`, `tachiyomi://add-repo`, `mihon://extension-store`): Preserved for extension repository and tracker compatibility.
- **User-Agent Headers** (`*Interceptor.kt`, `*Api.kt`): Kept upstream User-Agent strings for tracker API compatibility.
- **Open Source Licenses & Attribution**: Preserved Apache 2.0 `LICENSE` and `OpenSourceLicensesScreen`.
- **Non-English Locale `strings.xml` / `supportUsScreen` strings**: Unused `supportUsScreen` strings remain in `i18n` base strings (the screen is no longer linked from `MoreScreen`).
