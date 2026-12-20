# Test record and release checklist

## Results

| Test | Environment | Result |
| --- | --- | --- |
| Independent tone comparison | Physical AYN Thor 1.0.0.377 | Low-latency tone audible with concurrent silent deep-buffer playback |
| Cocoon 3.13 and Asterwake 1.3.4 | Same Thor, temporary stream | Owner confirmed sound in both |
| Remove temporary stream, unplug and reconnect | Same Thor, installed prototype 1.0 | Automatic stop and resume logged, owner confirmed TV sound |
| Original signed APK to version code 2 | Android 13 x86_64 emulator | In-place upgrade accepted, matching certificate |
| Controller input | Android 13 emulator | D-pad and gamepad A key events toggled the control |
| Boot with monitoring enabled and disabled | Android 13 emulator | Started after unlock when enabled, remained stopped when disabled |
| Notification action | Android 13 emulator | Disable stopped the foreground service |
| Stream recovery | JVM tests | Seven tests cover route matching, stalls, write failure, replacement and retry limits |

The emulator had no physical HDMI sink. In one undocked foreground-service sample after reboot, proportional memory was 5,467 KiB and four short CPU samples rounded to 0.0%. These numbers describe an idle emulator process. Physical battery use and active playback overhead are unknown.

## Before promoting the candidate

- [ ] Upgrade the physical Thor, open the helper once and repeat the game and menu checks with YouTube paused.
- [ ] Try five dock and undock cycles, including starting a game before docking and after docking.
- [ ] Reboot the handheld while docked and undocked. Unlock and confirm monitoring resumes when enabled.
- [ ] Disable from the notification, reboot, and confirm monitoring remains off until re-enabled.
- [ ] Sleep and wake during a game. Check audio after returning to the launcher.
- [ ] Switch to Bluetooth or a headset while docked, then return to HDMI. Confirm volume and preferred output are preserved.
- [ ] Try another game or emulator and a longer session. Compare CPU, memory and battery under matched conditions with the helper off and on.
- [ ] Record the dock, TV and any receiver model. Test on another display if possible.

Save gameplay before rebooting. Start with a comfortable TV volume. A notification confirms the software state, not audibility.
