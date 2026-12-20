# Building and verifying

Open the repository root in Android Studio or use the Gradle wrapper. Install JDK 17, Android SDK Platform 35 and Build Tools 34.0.0. Set `ANDROID_HOME` to the SDK directory or supply a local `sdk.dir` in `local.properties`. The first build downloads pinned tool versions and dependencies.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
```

The debug APK is in `app/build/outputs/apk/debug/` and has a separate package ID. Android Studio can run it directly. The release APK in `app/build/outputs/apk/release/` is unsigned. CI checks both variants, verifies the debug signature and compares the release permissions with [the allowlist](permissions.txt). CI has no release key.

This sideloaded candidate targets API 34. Before changing the target, review [Android’s media playback foreground service restrictions](https://developer.android.com/develop/background-work/services/fgs/service-types#media) and revisit automatic startup. Apps targeting Android 15 and above cannot start this service type from the boot receiver.

## Local signing

The maintainer uses `scripts/sign-release.sh` on Linux with `ANDROID_HOME` set. The script expects the existing private keystore and password file, either supplied as `THOR_KEYSTORE` and `THOR_PASSWORD_FILE` paths or stored locally as `signing.p12` and `signing.pass`. Back them up securely and keep them out of version control. Never sign unreviewed code. Keep the signing identity for in-place updates.

Forks should use their own application ID and key. To try a build without signing credentials, use the debug variant.

## Check a release

Download the APK and SHA256SUMS to the same directory. On Linux run the following from that directory.

```sh
sha256sum -c SHA256SUMS
"$ANDROID_HOME/build-tools/34.0.0/apksigner" verify --print-certs ThorDockAudio-1.0.0-rc1.apk
```

The original signing certificate SHA-256 fingerprint is

```text
36859bc05e83f7b0d0ff61cff85b6002642690d2c99887714e43a5f2de6eeccf
```

The certificate fingerprint stays the same across updates. The APK checksum changes with the file. Compare the fingerprint against a trusted copy before installing. If upgrading the prototype, install over the original and reopen the app once.
