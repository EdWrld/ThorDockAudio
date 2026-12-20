# AYN support report · Docked low-latency audio silent until a second output runs

**Device** AYN Thor running Android 13, build `Thor_V1.0.0.377_20260206_165408_user`, USB-C dock and Samsung TV. The TV advertises stereo 48 kHz PCM. The dock and TV model numbers were not captured.

**Impact** Games can be silent on the TV while video works. Unplugging restores the handheld speakers. This was observed with Asterwake 1.3.4 and affected Cocoon 3.13 menu audio. YouTube was audible.

## Reproduction on the affected setup

1. Disable any silent-stream helper. Stop media playback and let the audio outputs enter standby.
2. Connect the dock and select the display as the media output. Check HDMI media volume.
3. Play a scene with continuous audio in Asterwake, or a generated low-latency stereo AudioTrack.
4. Check the selected HDMI device and active tracks in AudioFlinger. Compare handheld playback and reconnect to the same dock.
5. Start a second stereo AudioTrack with the power-saving performance mode, 48,000 Hz, PCM16, 38,400-byte buffer and all samples zero. Keep writing without requesting audio focus. Repeat the low-latency test.

**Expected** A single active game track should be audible through HDMI.

**Observed** The game held focus and its mixer showed nonzero signal on HDMI, yet the TV was silent. A low-latency tone was also silent twice when played from idle. It became audible twice while the second zero-filled track ran. YouTube used the deep-buffer path and worked independently.

## Areas to inspect

Please compare the primary FAST and deep-buffer output paths when starting from standby. In particular, check DisplayPort endpoint initialization and routing during a switch between speaker and HDMI, with and without a concurrent deep-buffer stream.

The platform audio layer reported missing sample-rate information for 48 kHz during both failed and successful playback. A separate hotplug log reported an invalid device connection state and status -22. The role of these messages is unknown.

[Detailed measurements and limitations](investigation.md)
