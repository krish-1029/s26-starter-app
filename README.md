# S26 Starter App

A native Android (**Kotlin + Jetpack Compose + Material 3**) starter app with automated **GitHub Actions CI/CD** that builds a signed release APK on every push to `main` and publishes it to **GitHub Releases** for automatic OTA updates via **Obtainium**.

## Continuous Delivery Flow

1. Push code to `main` (or run the workflow manually).
2. GitHub Actions runs `./gradlew testDebugUnitTest`, increments `versionCode` / `versionName`, builds a signed release APK (`s26-starter-v1.0.<run>.apk`), and publishes a GitHub Release.
3. **Obtainium** on your Galaxy S26 detects the new release and installs the update in place.

## Install on Galaxy S26

1. Install **Obtainium** on your phone (from [obtainium.imranr.dev](https://obtainium.imranr.dev/) or GitHub Releases).
2. Open Obtainium → **Add App** → paste `https://github.com/krish-1029/s26-starter-app`.
3. Tap **Add**, then **Install** (allow "Install unknown apps" for Obtainium when prompted).
4. Future pushes to `main` will automatically appear as updates in Obtainium.

## Local Build

```bash
./gradlew testDebugUnitTest assembleDebug
```
