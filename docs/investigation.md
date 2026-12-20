# Why was a game silent when YouTube worked?

The useful finding was that a second, silent playback stream restored audible game audio on one AYN Thor setup. The tests isolate a reproducible dependency on concurrent playback. They do not identify the faulty component inside the device, dock or TV.

## Setup

| Component | Observed configuration |
| --- | --- |
| Handheld | AYN Thor, Android 13, firmware 1.0.0.377 |
| Display | Samsung TV over a USB-C dock. Exact models and downstream audio equipment were not recorded. |
| Software | Cocoon 3.13, Asterwake 1.3.4 and YouTube |
| Display capabilities | EDID advertised two-channel LPCM at 48 kHz |
| Comparison level | HDMI media volume 12/15, master mute off, track gain −3.8 dB |

## What Android saw

Asterwake had audio focus, an active AAudio track, increasing frame counts and a nonzero mixer signal. The user heard silence at the TV. Disconnecting restored handheld sound. On reconnect Android created a new HDMI port and moved playback to it, yet the TV remained silent. YouTube then played audibly on that same port.

| AudioFlinger observation | Asterwake | YouTube |
| --- | --- | --- |
| Client | AAudio | AudioTrack |
| Mixer on this boot | Primary / FAST, handle 13 | Deep buffer, handle 29 |
| Rate and channels | 48 kHz stereo | 48 kHz stereo |
| Internal HAL format | PCM16 | PCM32 |
| HAL frame count | 192 | 1,920 |
| TV sound when playing alone | Silent | Audible |

The HAL values describe internal buffers. They do not establish the HDMI wire encoding or end-to-end latency. Mixer handles and port IDs can change between boots.

Cocoon needs a qualification. Its short menu effects used the primary path, but its music also appeared on the deep-buffer path. When inspected after YouTube took focus, its music player was paused. That observation cannot explain the earlier missing music. The owner later reported working Cocoon audio with the helper stream.

## A misleading clue

At game startup the Qualcomm platform audio logs included these lines.

```text
PAL: DisplayPort: isSupportedSR: Returns false for sample rate [48000]
PAL: DisplayPort: getHighestSupportedSR: info is NULL
```

The same lines appeared within milliseconds of **audible YouTube playback**. A reconnect also produced a device connection error with status -22. These are useful leads for firmware engineers, but the warnings alone cannot tell a working session from a silent one. Replacing the cable, changing sample rates or upgrading firmware was never shown to fix this case.

## Listening tests

We ran short generated stereo tones through Android AudioTrack at 48 kHz, PCM16, using a 38,400-byte buffer. The low tone was about 500 Hz and the high tone about 1 kHz. Each played for about three seconds. The tests requested low-latency and power-saving modes and checked the assigned mixer in AudioFlinger. No audio was recorded.

| Condition | Low tone on FAST | High tone on deep buffer |
| --- | --- | --- |
| YouTube playing | Heard | Heard |
| YouTube paused, both mixer threads initially idle | Silent | Heard |
| Same idle test repeated | Silent | Heard |
| Zero-filled deep-buffer playback already running | Heard twice | No high tone played |

The low tone was identical between the silent and audible conditions. This controls for frequency when testing the effect of adding the second stream. The two paths were tested with different pitches and in a fixed order, so this was not a complete frequency-by-path experiment. A follow-up should swap pitches, randomize order and test other docks and displays.

## What changed in practice

The prototype used `AudioTrack.PERFORMANCE_MODE_POWER_SAVING` with a zero-filled stereo buffer. The owner heard Cocoon and Asterwake without YouTube playing. After removing the temporary stream, Android showed the installed helper on the deep-buffer mixer and Asterwake retaining focus. On the next undock the helper entered its waiting state. About 15 seconds later it started on the new HDMI route, and the owner confirmed TV sound returned.

Android describes the [performance mode as a request](https://developer.android.com/reference/android/media/AudioTrack.Builder#setPerformanceMode(int)). Other firmware can honor it differently. A driver state change, mixer behavior or downstream link behavior could each contribute. We have no HDMI capture or vendor trace establishing which one did.

## Inspecting another device

For developers with authorized ADB access, compare the same section of a game with monitoring off and on. Use the same TV level and pause all other media first.

```sh
adb shell dumpsys audio
adb shell dumpsys media.audio_policy
adb shell dumpsys media.audio_flinger
adb shell pidof local.thor.dockaudio
adb shell logcat -d -s ThorDockAudio
```

Look for the active client PID, audio focus holder, output device, mixer flags and frame counters. Verify audibility separately. Keep full dumps private because they can contain unrelated app and device information.
