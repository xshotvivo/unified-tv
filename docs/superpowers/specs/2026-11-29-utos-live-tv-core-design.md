# UTOS Live TV Core Milestone Design

## Intent
Turn the first buildable M3U playback slice into a useful first TV client by reusing the supplied playlist and EPG ecosystem. The immediate user value is importing common M3U/TXT subscriptions, combining sources, retaining source addresses, and showing XMLTV now/next data by exact channel ID.

## Goals
- Parse M3U/M3U8 and common TXT playlist formats.
- Aggregate imported sources without duplicate stream URLs.
- Persist source URLs and the selected XMLTV EPG URL locally.
- Parse XMLTV incrementally, including gzip input, and match programmes by exact `tvg-id` to XMLTV `channel id`.
- Display now/next programme information for the selected channel.
- Keep Android TV D-pad navigation and Media3 playback.

## Non-goals for this milestone
- No scraping or automatic discovery of third-party sources.
- No bundling of third-party playlist data, credentials, or personal-use subscriptions.
- No fuzzy EPG channel-name matching that can silently attach the wrong programme.
- No claim of R700 playback acceptance until this APK is installed and exercised on the Toshiba REGZA 75R700SF.

## Constraints
- Android minSdk 23, compileSdk 35, Kotlin, JDK 17, AndroidX Media3.
- Use Android/JDK XML and compression primitives; avoid unnecessary parsing dependencies.
- Keep network operations off the main thread and bound downloaded data.
- Preserve the existing branch and Draft PR; do not merge to main before acceptance.
- Distinguish CI build/test evidence from target-device playback evidence.

## Approaches
1. Add a broad third-party IPTV framework: rejected for this first integration slice because it adds dependency and migration risk before the current app has a stable core.
2. Keep the current one-file parser and bolt on ad-hoc string checks: rejected because M3U/TXT and XMLTV edge cases become difficult to test independently.
3. Add focused parser/model/store units using JDK/Android primitives, then connect them to the existing Media3 screen: selected for low dependency cost and testability.

## Acceptance
- Unit tests cover M3U metadata, comma/quote handling, TXT genre groups, URL de-duplication, XMLTV gzip-independent XML parsing, explicit timezone conversion, and exact ID matching.
- GitHub Actions runs unit tests and assembles a debug APK successfully.
- R700 install and playback remain a separate B-level device acceptance step.
