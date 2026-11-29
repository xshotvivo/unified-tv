# UTOS Live TV Core Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add TXT playlist import, multi-source persistence, and exact-ID XMLTV now/next display to the current UTOS Live TV Android MVP.

**Architecture:** Keep Media3 as the playback engine. Separate playlist parsing, XMLTV parsing, and local source settings into small Kotlin units; wire them into the existing Activity after parser tests pass.

**Tech Stack:** Kotlin, AndroidX Media3 1.5.1, JDK SAX XML parser, GZIPInputStream, SharedPreferences, JUnit 4.

**Spec:** `docs/superpowers/specs/2026-11-29-utos-live-tv-core-design.md`

## Global Constraints
- minSdk 23; compileSdk 35; JDK 17.
- Do not bundle third-party playlist contents or credentials.
- EPG association is exact `tvg-id` ↔ XMLTV `channel id`; no silent fuzzy matching.
- Network calls run on Dispatchers.IO with bounded response sizes and timeouts.
- Do not merge the Draft PR or claim R700 acceptance without target-device evidence.

## Review Focus
- M3U titles and attributes containing commas or escaped quotes.
- TXT files with genre headings, blank lines, malformed rows, and duplicate URLs.
- XMLTV timestamps with explicit offsets and missing/invalid date fields.
- EPG channel IDs that do not exactly match `tvg-id`.
- Compressed EPG responses that exceed the decompressed byte cap.

---

### Task 1: Playlist parser coverage

**Files:**
- Modify: `live-tv-mvp/app/src/main/java/com/originostv/livetv/Channel.kt`
- Modify: `live-tv-mvp/app/src/test/java/com/originostv/livetv/M3uParserTest.kt`

**Interfaces:**
- Produce `PlaylistParser.parse(text: String): List<Channel>`.
- Keep `Channel(name, url, group, tvgId, logo)` stable for the Activity.

- [ ] Add failing tests for TXT genre headers, comma-in-title M3U, and mixed-source de-duplication.
- [ ] Run CI and confirm the new tests fail for the missing behavior.
- [ ] Implement parser behavior using a quote-aware EXTINF delimiter and first-comma TXT rows.
- [ ] Run all unit tests and assemble the APK.

### Task 2: XMLTV exact-ID parser

**Files:**
- Create: `live-tv-mvp/app/src/main/java/com/originostv/livetv/XmlTvParser.kt`
- Create: `live-tv-mvp/app/src/test/java/com/originostv/livetv/XmlTvParserTest.kt`

**Interfaces:**
- `Programme(channelId: String, startMillis: Long, stopMillis: Long, title: String)`
- `XmlTvParser.parse(input: InputStream): List<Programme>`
- `XmlTvParser.nowNext(channelId: String, programmes: List<Programme>, nowMillis: Long): Pair<Programme?, Programme?>`

- [ ] Add failing tests for programme parsing, timezone offsets, exact ID matching, and now/next boundaries.
- [ ] Run CI and confirm tests fail before implementation.
- [ ] Implement streaming SAX parsing and date parsing with explicit offsets.
- [ ] Run all unit tests and assemble the APK.

### Task 3: Persist and connect sources/EPG

**Files:**
- Create: `live-tv-mvp/app/src/main/java/com/originostv/livetv/LiveTvPreferences.kt`
- Modify: `live-tv-mvp/app/src/main/java/com/originostv/livetv/MainActivity.kt`
- Modify: `live-tv-mvp/README.md`

**Interfaces:**
- Store playlist URLs and EPG URL in app-private SharedPreferences.
- Importing a playlist appends channels and de-duplicates URLs across sources.
- Load XMLTV from a user-entered URL; support gzip by URL suffix or response content type.
- Display now/next only when `Channel.tvgId` exactly matches XMLTV `channelId`.

- [ ] Add preference serialization tests where practical; otherwise isolate pure encode/decode behavior and test it.
- [ ] Add EPG URL field/button and selected-channel now/next text.
- [ ] Bound compressed and decompressed EPG sizes; keep network and parsing off main thread.
- [ ] Run the complete CI workflow.

### Task 4: Evidence and delivery

**Files:**
- Modify: `live-tv-mvp/README.md`
- Modify: `live-tv-mvp/CI.md`

- [ ] Record the exact CI run, APK artifact and SHA-256.
- [ ] State clearly that R700 install/playback is pending until device ADB access is available.
- [ ] Keep PR in Draft until device acceptance.

### Task 5: Merge channel variants and fail over

**Files:**
- Modify: `live-tv-mvp/app/src/main/java/com/originostv/livetv/Channel.kt`
- Modify: `live-tv-mvp/app/src/main/java/com/originostv/livetv/MainActivity.kt`
- Create: `live-tv-mvp/app/src/test/java/com/originostv/livetv/ChannelCatalogTest.kt`

**Interfaces:**
- Add `Channel.backupUrls: List<String>` and `Channel.streamUrls: List<String>`.
- Add `ChannelCatalog.merge(channels: List<Channel>): List<Channel>`.
- Merge by exact normalized `tvg-id`; when absent, use normalized group + channel name.
- Preserve first stream as primary and retain unique subsequent streams in source order.

- [ ] Verify grouping tests fail before implementation.
- [ ] Implement deterministic merge and update imports/restores to use it.
- [ ] On Media3 playback error, attempt the next stream URL once in order; stop after all candidates fail.
- [ ] Log channel name, stream index and Media3 error code without logging potentially signed stream URLs.
- [ ] Run all unit tests and assemble the APK.
