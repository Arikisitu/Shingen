# Shingen Build Guide

## Environment Requirements

- **OS**: Windows / Linux / macOS
- **JDK**: JDK 21 (verified with JetBrains Runtime `21.0.11`, `JAVA_HOME` set; project JVM target is 17)
- **Android SDK**: `compileSdk = 37` (`37.2`), `targetSdk = 36`, `minSdk = 26`, `build-tools 35.0.0`
- **Gradle**: Wrapper `9.8.2` (`./gradlew` / `.\gradlew.bat`)

## Verified Build & Test Commands

```powershell
# Run domain and app unit tests
.\gradlew.bat :domain:testDebugUnitTest :app:testDebugUnitTest --no-daemon

# Compile debug APK (universal + ABI splits)
.\gradlew.bat :app:assembleDebug --no-daemon
```

## Generated APK Output

- `app/build/outputs/apk/debug/app-universal-debug.apk`
- Packaged distribution copy: `dist/Shingen-v1.0.0.apk`
- High-resolution distribution logo: `dist/shingen-logo.png`

## Release Signing Procedure

To build a signed release APK (`:app:assembleRelease`), create `keystore.properties` in the repository root (never commit it):

```properties
storeFile=path/to/your-release-keystore.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```
