# Yomiko Build Guide

## Environment Requirements

- **OS**: Windows / Linux / macOS
- **JDK**: JDK 21 (verified with JetBrains Runtime `21.0.11`, `JAVA_HOME` set; project JVM target is 17)
- **Android SDK**: `compileSdk = 37` (`37.2`), `targetSdk = 36`, `minSdk = 26`, `build-tools 35.0.0`
- **Gradle**: Wrapper `9.8.2` (`./gradlew` / `.\gradlew.bat`)

## Verified Build & Test Commands

```powershell
# Compile debug APK (universal + ABI splits)
.\gradlew.bat :app:assembleDebug --no-daemon

# Run domain and app unit tests
.\gradlew.bat :domain:testDebugUnitTest :app:testDebugUnitTest --no-daemon
```

## Generated APK Output

- `app/build/outputs/apk/debug/app-universal-debug.apk`
- Packaged distribution copy: `dist/Yomiko-v1.0.0-debug.apk`

## Release Signing Procedure

To build a signed release APK (`:app:assembleRelease`), create `keystore.properties` in the repository root (never commit it):

```properties
storeFile=path/to/your-release-keystore.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```
