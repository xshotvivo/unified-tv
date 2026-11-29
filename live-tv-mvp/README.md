# UTOS Live TV MVP 0.2

## Implemented
1. Import HTTP(S) M3U/M3U8 and common TXT subscriptions.
2. Parse M3U channel names, group-title, tvg-id and tvg-logo; parse TXT `name,url` rows and `,#genre#` group headers.
3. Aggregate multiple imported subscriptions and de-duplicate identical stream URLs.
4. Persist imported subscription URLs, restore them on app launch, and remember the last playlist and EPG URL.
5. Load XMLTV EPG from HTTP(S), including gzip files. The default EPG URL points to the public myEPG compressed output; users can replace it.
6. Match EPG programmes only by exact M3U `tvg-id` ↔ XMLTV `channel id`, then show current/next programme for the selected channel.
7. Play selected channels through AndroidX Media3 / ExoPlayer with HLS support.

## Build
Requirements: JDK 17, Android SDK platform 35 and Gradle 8.9.

```bash
gradle --no-daemon testDebugUnitTest assembleDebug
```

GitHub Actions runs unit tests and assembles a debug APK. Artifacts are retained for 7 days.

## Current limitations
- No third-party channel URLs, private credentials, or personal-use subscriptions are bundled.
- TXT parser currently targets common `name,url` and `,#genre#` formats; provider-specific variants may need adapters.
- No favorites, channel search/filter, local-file import, persistent EPG cache, source health checks, automatic backup failover, or channel logo rendering yet.
- EPG association is intentionally exact-ID only; channels without `tvg-id` do not receive guessed programme data.
- Playback compatibility depends on the stream format, Android MediaCodec and device firmware.
- A successful CI build is not proof of R700 playback acceptance; the exact APK still needs installation and testing on Toshiba REGZA 75R700SF (Android 12 / ARM64).

## Evidence status
- A: Android project, parser, XMLTV reader, source preference store and CI workflow are committed on the feature branch.
- B: GitHub Actions run `46208255352` passed unit tests and APK assembly for commit `73798972`; integrated screen changes after that commit still require the latest CI run.
- NOT RUN: Installation and playback of this UTOS APK on R700.
- B (user-reported prior evidence): Existing third-party IPTV apps and sources already play on the user's R700; this is not treated as a test of the new UTOS APK.
