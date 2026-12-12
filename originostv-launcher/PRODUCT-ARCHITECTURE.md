# OriginOSTV Launcher: Product Architecture

## Product definition

A remote-first, offline-capable home experience for Android TV. The launcher is the presentation and orchestration shell, not a replacement operating system.

## Experience layers

1. **Home Surface**: calm viewing-first canvas; apps, favorites and user-owned shortcuts.
2. **Navigation**: deterministic D-pad focus graph, focus restoration, accessibility labels and no hidden focus jumps.
3. **App Catalog**: PackageManager discovery, pinned apps, categories and launch telemetry stored locally.
4. **Media Entry**: stable hand-off contracts to UTV Live TV, Media Center and AI Media Engine. The launcher does not duplicate playback engines.
5. **Device Adapter Layer**: capability detection for settings, input sources, CEC and vendor services. Unsupported controls remain hidden rather than simulated.
6. **Ambient Layer**: optional Aerial-style screensaver, weather and wallpaper, all non-blocking and independently disableable.
7. **AI Layer**: local intent routing first; cloud AI optional. AI failure must never block Home, app launch, live TV or local playback.

## Runtime budgets (design targets, not measurements)

- Cold start: < 1.5 s on target hardware.
- Home idle memory: < 120 MB PSS.
- D-pad response: < 100 ms p95.
- No network dependency for core launcher.
- Background work: opt-in, bounded and battery/thermal aware.

## Release gates

PROPOSED -> DESIGNED -> IMPLEMENTED -> UNIT_TESTED -> BUILD_VERIFIED -> INTEGRATION_TESTED -> APK_INSTALLED -> DEVICE_TESTED -> ACCEPTED.

No stage is inferred from the previous stage. Retail firmware compatibility must be demonstrated on the Toshiba 75R700SF.
