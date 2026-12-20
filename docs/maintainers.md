# Release process

1. Confirm the [physical checks](testing.md) for the intended release. Mark incomplete checks in the release notes and keep the prerelease label while they remain open.
2. Set a unique version name and increase the Android version code in `app/build.gradle`. Keep the application ID and signing certificate stable.
3. Update the changelog and release notes. Run the [local signing steps](build.md) from reviewed source and confirm the certificate fingerprint matches. Install over the previous build, open the app, then test a clean installation separately.
4. Check the files tracked by Git. Exclude keystores, password files, SDKs, local configuration, logs and private reports. Inspect screenshots for personal information.
5. Create the local source archive from the reviewed commit, then checksum both deliverables. Run from the project root with the version set to match the release.

```sh
version=1.0.0-rc1
git archive --format=zip --prefix="ThorDockAudio-$version/" \
    -o "dist/ThorDockAudio-$version-source.zip" HEAD
(cd dist && sha256sum "ThorDockAudio-$version.apk" "ThorDockAudio-$version-source.zip" > SHA256SUMS && sha256sum -c SHA256SUMS)
```

6. Publish only the signed APK, source ZIP and checksum file as release assets. GitHub Actions produces unsigned review builds and never needs a signing secret. Use the release notes and link to the compatibility issue form. Keep the previous signed APK available for recovery. An older version code may require uninstalling first, which clears local preferences.
