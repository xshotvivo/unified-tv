# UTOS Live TV MVP 0.1

First executable implementation slice:
1. Enter a user-controlled HTTP(S) M3U/M3U8 playlist URL.
2. Download it with bounded timeouts and a 15 MiB size cap.
3. Parse channel names, groups, tvg-id and logo metadata.
4. Display a D-pad-friendly channel list.
5. Play the selected channel through AndroidX Media3 / ExoPlayer with HLS support.

Build requirements: JDK 17, Android SDK platform 35 and Gradle 8.9. Run: gradle --no-daemon assembleDebug.

The GitHub Actions workflow builds the debug APK and uploads it as a 7-day artifact.

Limitations:
- No bundled playlist or third-party channel URLs. Add only sources you are entitled to use.
- No local-file picker, XMLTV/EPG, favorites, persistent catalog, source health checks or failover yet.
- Only HTTP(S) playlist and stream URLs are accepted by the importer.
- Playback compatibility depends on stream format, Android MediaCodec and device firmware.
- A successful build is not proof of R700 playback acceptance; device testing remains required.

Evidence:
- A: Android project and source files are committed in this branch.
- NOT RUN: Gradle build, APK installation and R700 playback. CI will provide the first build result after workflow execution.
- B: Existing user-confirmed playback in other apps is not a test result for this new UTOS APK.
