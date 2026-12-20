# Changelog

## 1.0.0-rc1 · Local release candidate

- Added live HDMI, connection, retry and disabled states with controller navigation.
- Added bounded retry delays for stalled tracks and missing or different routes.
- Preserved the prototype package, preferences and release certificate. Increased version code to 2.
- Migrated to Gradle and added automated tests, permission checks and build documentation.

## 1.0 · Private prototype

- Detected HDMI and played a zero-filled power-saving AudioTrack while connected.
- Added an ongoing notification, disable action and startup receiver.
- Restored game sound on one AYN Thor and Samsung TV setup, including a reconnect.
