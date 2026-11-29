# UTOS Live TV MVP 0.3

## Implemented
1. Import HTTP(S) M3U/M3U8 and common TXT subscriptions.
2. Parse M3U channel names, group-title, tvg-id and tvg-logo; parse TXT `name,url` rows and `,#genre#` group headers.
3. Aggregate multiple subscriptions, de-duplicate identical stream URLs, and merge channel variants by normalized exact `tvg-id` (or group + name when no ID exists).
4. Preserve ordered primary and backup stream URLs for each merged channel.
5. Persist imported subscription URLs, restore them on app launch, and remember the last playlist and EPG URL.
6. Load XMLTV EPG from HTTP(S), including gzip files. The default EPG URL points to the public myEPG compressed output; users can replace it.
7. Match EPG programmes only by exact M3U `tvg-id` ↔ XMLTV `channel id`, then show current/next programme for the selected channel.
8. Play selected channels through AndroidX Media3 / ExoPlayer with HLS support.
9. On a Media3 playback error, automatically try the next configured backup stream. Log channel, stream index and Media3 error code without logging signed stream URLs.

## Build
Requirements: JDK 17, Android SDK platform 35 and Gradle 8.9.

```bash
gradle --no-daemon testDebugUnitTest assembleDebug
```

GitHub Actions runs unit tests and assembles a debug APK. Artifacts are retained for 7 days.

## Subscription workflow
- On compact/phone-width screens the app switches to a vertical layout; on TV-width screens it uses a landscape sidebar/player layout.
- Paste a direct HTTP(S) M3U/TXT file URL into the subscription field, then press **添加并导入 M3U / TXT**. A GitHub repository homepage is HTML, not a playlist file.
- **管理已添加订阅** lists saved subscription URLs and allows removing one; remaining sources are reloaded.
- If a URL returns an HTML page or a playlist with no parseable channels, the app reports that distinction instead of silently leaving the counters at zero.

## Current limitations
- No third-party channel URLs, private credentials, or personal-use subscriptions are bundled.
- TXT parser currently targets common `name,url` and `,#genre#` formats; provider-specific variants may need adapters.
- No favorites, channel search/filter, local-file import, persistent EPG cache, source health checks, latency ranking, or manual line selection yet.
- Backup switching is reactive to Media3 playback errors; it does not proactively probe or rank stream health.
- EPG association is intentionally exact-ID only; channels without `tvg-id` do not receive guessed programme data.
- Playback compatibility depends on the stream format, Android MediaCodec and device firmware.
- A successful CI build is not proof of R700 playback acceptance; the exact APK still needs installation and testing on Toshiba REGZA 75R700SF (Android 12 / ARM64).

## Evidence status
- A: Android project, M3U/TXT parser, XMLTV reader, source preference store, channel catalog and Media3 fallback path are committed on the feature branch.
- B: GitHub Actions run `46208620117` passed unit tests and APK assembly for commit `cd4050bb`; APK artifact SHA-256: `6aeeafaeefaf2445b50f6e94ed9e9c0d8f8b9b4f89ac8610fbb55ef0c725c3b0`.
- NOT RUN: Installation and playback of this UTOS APK on R700; Media3 backup failover also still needs a controlled device test.
- B (user-reported prior evidence): Existing third-party IPTV apps and sources already play on the user's R700; this is not treated as a test of the new UTOS APK.
