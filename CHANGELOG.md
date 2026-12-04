# Changelog

Changes introduced by this revival port. The original project's own history lives in the original repository ([System-Glitch/MaintenanceManager](https://github.com/System-Glitch/MaintenanceManager)) and in this fork's git history.

## [2.2-lakuna.2] — 2026-12-04

### Fixes
- The bundled maintenance icon is now loaded via the absolute resource
  path (`/maintenance-icon.png`). The previous relative path always
  returned null, so the icon file was created empty (0 bytes) and the
  server icon was never applied.

## [2.2-lakuna.1] — 2026-12-03

Unofficial port of [System-Glitch/MaintenanceManager](https://github.com/System-Glitch/MaintenanceManager) to Paper 1.21.1 / Java 21. License: Apache-2.0 (unchanged from the original).

### Port changes
- Maven build added; Paper API 1.21.1; Java 21; sources converted from Latin-1 to UTF-8. Commons Compress / Commons IO are shaded.
- CPU/RAM metrics: the discontinued SIGAR native library was replaced with the JDK's OperatingSystemMXBean, so /cpu and /ram are always available.
- Fixed an enable-time NPE: maintenance-icon.png was missing from the original repository; a null guard was added and a 64x64 icon is now bundled.

### Verification
- Built successfully and verified running on a Paper 1.21.1 test server (survival2).
