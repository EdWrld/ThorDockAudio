# Thor Dock Audio

**A small Android workaround for an AYN Thor that plays YouTube through the TV but goes silent in games.**

I could dock my Thor and see everything on my Samsung TV. Cocoon’s menu sounds and music were missing, and Asterwake was silent. Unplugging brought game audio straight back to the handheld speakers. Plugging it in again gave me a picture and silence. Yet YouTube sounded fine.

The breakthrough was a listening test. A low-latency tone reached the TV while YouTube was playing. With YouTube paused, that same tone disappeared. A second stream filled with digital silence brought it back.

Thor Dock Audio starts that silent stream when Android detects HDMI and releases it when you undock. Your game keeps audio focus. No root, YouTube, Termux, wireless debugging or network connection is needed.

**Release candidate 1.0.0-rc1** · Android 10+ · Independent community project · [MIT](LICENSE)

<img src="docs/waiting.png" width="47%" alt="Waiting for HDMI with monitoring enabled"> <img src="docs/disabled.png" width="47%" alt="Monitoring disabled with an option to enable it">

*Android 13 emulator screenshots. The prototype was tested on one physical Thor. The release candidate still needs an on-device retest.*

## Before we announce v1.0.0

The source is public. The prototype restored TV audio on one Thor, including after reconnecting the dock. The release candidate passed automated and Android 13 emulator checks. **The signed APK will follow after hardware validation.**

### Test the release candidate on the Thor

- [ ] Upgrade from the prototype. With YouTube closed, compare Cocoon music, menu effects and Asterwake game audio with monitoring off and on.
- [ ] Complete five dock and undock cycles. Start games both before and after docking, then check sleep, wake and the return to Cocoon.
- [ ] Reboot docked and undocked. Confirm monitoring resumes after unlock when enabled and stays off after disabling it from the notification.
- [ ] Switch to Bluetooth or a headset and back to HDMI. Check that volume and output selection are preserved.
- [ ] Play a longer session and try another game or emulator. Compare CPU, memory and battery use with monitoring off and on under matching conditions.
- [ ] Record the firmware, dock, TV, receiver and results in the [test record](docs/testing.md). Try a second display if available and document any compatibility gaps.

### Prepare the release and announcement

- [ ] Fix regressions, rerun the affected tests and update the [release notes](docs/release-notes.md) with verified results and known limitations.
- [ ] Build and sign v1.0.0, verify the certificate, and test both a clean install and an upgrade. Follow the [release checklist](docs/maintainers.md).
- [ ] Publish the signed APK, source ZIP and checksums on GitHub Releases. Verify the downloads and link them from this README.
- [ ] Record a short before-and-after demo, including a reconnect. Prepare the X, Reddit and Discord posts with the release link and a request for compatibility reports.

## Is this for my problem?

Try it if docked video works, games are audible on the handheld, and some media plays normally on your TV. If every app is silent, first check the TV input, audio output selection, dock and HDMI media volume. If everything already works, leave monitoring off.

## Install and use

1. Download the signed APK and `SHA256SUMS` from the release assets when available, or [build from source](docs/build.md). Check the file before installing.
2. Open the APK on your Thor. If prompted, allow that installer to install apps, then restore its previous setting afterwards.
3. Open **Thor Dock Audio** once. Allow notifications to see the current state and the **Disable** action.
4. With the TV at a comfortable volume, dock the Thor and start a game. **HDMI active** means the app is writing to Android’s HDMI route. Only a listening test confirms the TV is audible.
5. Unplug to return to handheld audio. Reconnect to resume automatically.

Select **Disable monitoring** in the app or **Disable** in the expanded notification to stop the service and turn off startup. Open the app and select **Enable monitoring** to turn it back on. Uninstall through Android Settings to remove it.

## How it works

```mermaid
flowchart LR
  A[Game] --> B[Low-latency output]
  C[Thor Dock Audio] -->|Zero samples| D[Power-saving output]
  B --> E[Android HDMI route]
  D --> E
  E --> F[Dock and TV]
```

Android chooses the actual mixer. On the tested Thor the power-saving request used the deep-buffer output. The helper never captures game audio, changes volume, requests audio focus or forces a route. The exact driver mechanism remains unknown.

[Read the investigation and controlled tests](docs/investigation.md) · [Firmware report for AYN](docs/ayn-report.md)

## Privacy and tradeoffs

The [manifest](app/src/main/AndroidManifest.xml) declares foreground service and media playback permissions, boot completion and notifications. No network, microphone, storage or analytics permissions. The app stores your on/off choice and notification prompt state locally.

While enabled, a foreground service listens for audio device changes, including when undocked. Streaming silence can use power and may affect media usage statistics, sleep or passthrough. The physical battery impact has not been measured. If HDMI is connected but another device is selected, the helper releases the track and periodically checks the route again.

## Troubleshooting

| Symptom | What to try |
| --- | --- |
| Waiting for HDMI while docked | Check that Android sees an HDMI audio output. USB headsets and Bluetooth do not trigger the helper by themselves. |
| Another output is active | Select HDMI for media. If you prefer the other output, disable monitoring. |
| HDMI active but silent | Pause other media, toggle monitoring off and on, then compare a game and a video. Record your firmware and dock details. |
| No notification after reboot | Unlock the device, open the app and check notification permission and background restrictions. Force-stopping the app can prevent startup. |
| Sound works without the helper after a firmware update | Disable monitoring and retest after a fresh dock connection. |

## Help test other setups

[Testing checklist](docs/testing.md) · [Contributing](CONTRIBUTING.md) · [Build and verify](docs/build.md) · [Changelog](CHANGELOG.md)

Please report the handheld, firmware, dock, display and audio equipment along with what you heard with monitoring off and on. Successful results are useful too. AYN has not endorsed this project.
