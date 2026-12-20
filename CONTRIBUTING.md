# Contributing

The most useful contribution is a comparison on a real dock. Follow the [test plan](docs/testing.md) and open a compatibility issue, including successful results. For a crash or regression, use the helper problem form.

Keep raw device dumps private. Share only short, redacted excerpts. Never attach signing keys, ADB pairing details or full system logs.

For code changes, start with the [build guide](docs/build.md). Keep changes focused on HDMI audio. Preserve the no-focus behavior, local-only operation and explicit off switch. Add unit coverage for new recovery behavior. Include the platform, tests and known gaps in your pull request.

Run `./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease`. Debug builds use a separate app ID. Disable monitoring in the release build before testing a debug build to avoid two simultaneous streams.
