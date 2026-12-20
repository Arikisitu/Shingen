# Shingen Branding Audit

## Summary

All ordinary user-facing product branding has been updated to **Shingen** / **SHINGEN** (`app.shingen.reader`, `1.0.0`), while internal compatibility identifiers and legally required Apache 2.0 attributions have been preserved.

## Branding Changes Completed

- **App Identity**: `app/build.gradle.kts` (`applicationId = "app.shingen.reader"`, `versionCode = 1`, `versionName = "1.0.0"`), `i18n/.../base/strings.xml` (`app_name = "Shingen"`).
- **Logo & Icons**: Integrated the official attached Shingen emblem into `dist/shingen-logo.png`, `drawable-nodpi/ic_shingen_logo.png`, `drawable-nodpi/ic_launcher_foreground.png`, `drawable-nodpi/ic_launcher_monochrome.png`, `drawable/ic_launcher_background.xml` (`#000000`), `drawable/ic_shingen_splash.xml`, `drawable/ic_shingen_notif.xml`, `mipmap/ic_launcher.xml`, `mipmap/ic_launcher_round.xml`, and `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher{,_round}.png`.
- **Theme**: Applied Shingen Crimson & Obsidian palette (`#D91E36`, `#FAF8F5`, `#0B0B0E`, `#000000`) in `TachiyomiColorScheme.kt`.
- **About & More Screens**: `AboutScreen.kt` displays the official Shingen logo, `SHINGEN`, `Version 1.0.0`, Changelog, Privacy Policy, Open Source Licenses, and Technical & Upstream Attribution; `MoreScreen.kt` removed Mihon donation and help links; `LibraryTab.kt` routes empty-library action to `BrowseTab`.
- **Export & Diagnostic Filenames**: Updated to `shingen_crash_logs.txt`, `shingen_restore_error.txt`, `shingen_update_errors.txt`, `shingen_library.csv`, and `shingen_<timestamp>.tachibk` (while still matching legacy `.tachibk` filenames).
- **Telemetry & Updater**: `Config.includeTelemetry` and `Config.enableUpdater` remain `false` for local builds.

## Preserved Upstream / Compatibility References

- **Kotlin Packages & Internal Modules** (`eu.kanade.tachiyomi.*`, `mihon.*`, `tachiyomi.*`): Preserved to maintain extension, database, and backup serialization compatibility.
- **Backup Format** (`.tachibk`, `BackupCreator.FILENAME_REGEX` matching `shingen_`, `yomiko_`, and `${BuildConfig.APPLICATION_ID}_`): Preserved so existing backups restore cleanly.
- **Deep Links & OAuth Schemes** (`AndroidManifest.xml`, `*Api.kt` `mihon://*-auth`, `tachiyomi://add-repo`, `mihon://extension-store`): Preserved for extension repository and tracker compatibility.
- **Open Source Licenses & Attribution**: Preserved Apache 2.0 `LICENSE` and `OpenSourceLicensesScreen`.
