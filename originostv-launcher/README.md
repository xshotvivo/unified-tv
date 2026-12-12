# OriginOSTV Launcher

Independent Android TV launcher foundation for the UTOS / OriginOSTV project.

## Current scope (0.1.0 foundation)

- Android 12+ launcher entry point (HOME / LEANBACK_LAUNCHER).
- Offline-first installed-app discovery through PackageManager.
- Remote-first Compose grid with visible focus treatment.
- No network permission, no root, no privileged system writes.
- Separate project folder so this prototype does not replace the existing UTOS architecture.

## Explicitly not implemented yet

- Actual tile launch action and robust focus restoration.
- Favorites, recent-app history, user-configurable categories.
- HDMI / CEC controls (must be validated against the exact retail firmware).
- Aerial screensaver and video-wallpaper pipeline.
- Weather, AI assistant, voice input, local media and live-TV integrations.
- Crash recovery / watchdog. ACPlus's vendor-specific revival behavior is not copied.
- Settings bridge and OEM-specific adapters.

## Build requirements

Android Studio with JDK 17, Android Gradle Plugin 8.7.3, SDK 35, and Android 12+ test target.

Build with:

```bash
gradle :app:assembleDebug
```

This repository foundation has not yet been built or installed. Do not treat source creation as build verification or device acceptance.

## Device safety

The launcher does not request WRITE_SECURE_SETTINGS, device-admin, accessibility, ADB, or HDMI vendor permissions. Do not add OEM-specific controls until their public/available API, permission model, fallback and rollback are documented.
