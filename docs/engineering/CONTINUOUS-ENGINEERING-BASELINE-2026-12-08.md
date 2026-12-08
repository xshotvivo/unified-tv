# OriginTV / OriginOSTV Continuous Engineering Baseline

**Snapshot date:** 2026-12-08  
**Repository:** `xshotvivo/unified-tv`  
**Base:** `main`  
**Working branch:** `chore/origin-engineering-baseline-2026-12-08`  
**Purpose:** Record the first evidence-based operating baseline for continuous product engineering. This document does not claim that planned modules are implemented or accepted.

## 1. Executive status

The repository is an established architecture, research and engineering workspace with project governance already present. The next step is not to recreate governance from scratch; it is to reconcile existing feature branches, module contracts, implementation evidence and release gates into one traceable delivery stream.

**Current evidence-based classification:**
- Repository and product direction: **A — inspected**.
- Root engineering instructions: **A — inspected** (`AGENTS.md`).
- Roadmap and module status register: **A — inspected**, but the module register snapshot is dated 2026-11-09 and needs reconciliation.
- Production deployment / R700 acceptance: **Unknown / not established by this inspection**.
- Main-branch Android buildability: **Unknown**. No root-level `settings.gradle`, `settings.gradle.kts`, `build.gradle` or `build.gradle.kts` was found in the inspected paths. This does not rule out nested Gradle projects or Android projects on feature branches.

## 2. Existing governance to preserve

The repository already has:
- Root `AGENTS.md` with evidence discipline, skill routing, safety rules and completion reporting.
- `ROADMAP.md` with foundation, Live TV, R700 capability, playback, experience, AI and portability phases.
- `UTV-Engineering-Skills/README.md` with 12 governed engineering skills and task-routing modes.
- `docs/modules/module-status-register.md`, separating architecture, deployment, repeatable device testing and production acceptance.

Do not create duplicate versions of these documents. Update their existing sources of truth when reconciliation is complete.

## 3. Branch inventory observed

The following branches were visible during this inspection:
- `main`
- `v1.0/r700-delivery`
- `feat/utos-live-tv-mvp-2026-11-29`
- `feat/utv-live-mobile-v1`
- `feat/music-media-center-foundation`
- `feat/super-player-foundation`
- `feat/universal-media-integration-foundation`
- `feat/originostv-aic-core`
- `feat/aic-runtime-observation-foundation`
- `feat/aic-safety-gateway-foundation`
- `feat/originostv-adaptive-runtime-control`
- `feat/originostv-application-config-ecosystem`
- `feat/umi-strict-json-schema-validation`
- `research/2026-11-09-utv-ecosystem`
- `research/2026-11-16-utv-cloud-music`

Branch existence is not proof of mergeability, build success, feature completion or device acceptance. Each branch must be audited before integration.

## 4. Product delivery order

Preserve the established priority:
1. **P0 — Engineering foundation:** branch/commit baseline, module ownership, dependency and build reproducibility, CI and evidence archive.
2. **P1 — TV core:** launcher / experience shell, app library, remote-first focus behavior, playback foundation and R700 capability baseline.
3. **P2 — Media:** Live TV, Media Center, video playback and music.
4. **P3 — Resource services:** downloader, application/resource catalog and storage integrations.
5. **P4 — Multi-device:** phone remote, casting, LAN transfer and device coordination.
6. **P5 — AI services:** assistant, browser, voice and intelligent search behind bounded typed interfaces.
7. **P6 — Automation / environment integration:** only after permission, rollback and observability contracts exist.

AI must remain an enhancement layer. Core launcher, app launch, local media and essential playback paths must continue to work when AI or network services are unavailable.

## 5. Immediate engineering gates

| Gate | Required output | State at this snapshot |
|---|---|---|
| G0 Repository baseline | Record main HEAD, all active branch HEADs, recent commits and branch ancestry | PARTIAL |
| G1 Branch audit | Per-branch file inventory, build entry points, tests, CI and divergence | NOT RUN |
| G2 Integration map | Identify duplicate modules, shared contracts and safe merge sequence | NOT RUN |
| G3 Build baseline | Reproducible Gradle/JDK/Android SDK build on CI | NOT ESTABLISHED |
| G4 Module evidence | Update module register with implementation and test evidence | OUTDATED REGISTER |
| G5 R700 baseline | Exact model/firmware, ADB, capability and recovery evidence | NOT ESTABLISHED |
| G6 Release acceptance | APK install, remote navigation, playback soak and regression evidence | NOT ESTABLISHED |

## 6. Known test evidence and limits

A repository commit dated 2026-11-22 records a successful Kotlin/JVM-only UMI CI run: 7 tests passed on a GitHub-hosted Ubuntu runner with JDK 17 and Gradle 8.14.3. The same report explicitly states that this does **not** prove Android app build/install, real source reachability, Media3/VLC playback, or R700 behavior.

Treat this as historical, scoped evidence for that tested commit only. Re-run the relevant pipeline against the current branch before using it as current release evidence.

## 7. Required next actions

1. Capture exact HEAD SHA and last commit for `main` and every listed feature branch.
2. Audit each branch read-only: file tree, module boundaries, Gradle wrapper/build files, dependencies, tests, workflows, APK outputs and security findings.
3. Compare branches against `main`; identify cherry-pick candidates, duplicates, conflicts and abandoned work.
4. Select one vertical slice for delivery. Recommended first slice: a buildable Android TV host + launcher shell + deterministic remote focus + app launch, with a reproducible CI build.
5. Reconcile `docs/modules/module-status-register.md` from evidence, not branch names or planning documents.
6. Only then implement or merge code. Preserve feature branches and use a dedicated integration branch with focused tests and rollback.

## 8. Evidence and completion policy

Every milestone must record:
- source / commit SHA and inspection date;
- scope and environment;
- exact commands and test results;
- PASS / FAIL / BLOCKED / NOT RUN;
- known limitations and next acceptance gate.

A design is not implementation. Implementation is not a passing test. A passing hosted test is not a device test. A successful APK build is not R700 acceptance.

## 9. Hardware and safety boundary

Target device remains Toshiba REGZA 75R700SF, Android 12 / ARM64 / 4 GB RAM as the user-provided target baseline; exact firmware and live device capabilities still require measurement.

No root, ROM/firmware flashing, system-partition modification, factory reset, destructive package operations or irreversible device changes. Preserve DRM/HDCP, CEC, tuner, OTA and OEM display/audio paths. Device operations require a reversible recovery procedure.

---
**Snapshot status:** BASELINE RECORDED — NOT A RELEASE, NOT A MODULE ACCEPTANCE.


## Governance follow-up

A separate unified governance proposal has been added at [docs/architecture/unified-engineering-governance.md](../architecture/unified-engineering-governance.md). It defines organization/accountability, layered product architecture, a single task lifecycle, contract-first integration, change-control classes, quality/evidence gates and a closed feedback loop. It remains **PROPOSED** until explicit product-owner approval; it is not yet an enforced runtime process.

## 10. Branch comparison findings (2026-12-08)

A GitHub compare was run for each visible feature/research branch against `main`. These are commit-graph and changed-file observations, not code-quality or test verdicts.

| Branch | Relation to main | Ahead | Behind | Changed files |
|---|---:|---:|---:|---:|
| `v1.0/r700-delivery` | Diverged | 56 | 2 | 22 |
| `feat/utos-live-tv-mvp-2026-11-29` | Ahead | 47 | 0 | 18 |
| `feat/utv-live-mobile-v1` | Ahead | 9 | 0 | 9 |
| `feat/music-media-center-foundation` | Diverged | 55 | 7 | 24 |
| `feat/super-player-foundation` | Diverged | 4 | 7 | 4 |
| `feat/universal-media-integration-foundation` | Diverged | 38 | 2 | 20 |
| `feat/originostv-aic-core` | Diverged | 42 | 2 | 22 |
| `feat/aic-runtime-observation-foundation` | Diverged | 45 | 2 | 24 |
| `feat/aic-safety-gateway-foundation` | Diverged | 58 | 2 | 28 |
| `feat/originostv-adaptive-runtime-control` | Diverged | 41 | 2 | 21 |
| `feat/originostv-application-config-ecosystem` | Diverged | 41 | 2 | 23 |
| `feat/umi-strict-json-schema-validation` | Diverged | 40 | 2 | 20 |
| `research/2026-11-09-utv-ecosystem` | Behind | 0 | 8 | 0 |
| `research/2026-11-16-utv-cloud-music` | Diverged | 44 | 7 | 18 |

### Important branch relationships

- `v1.0/r700-delivery` contains an Android application path including `app/build.gradle.kts`, an Android manifest, `MainActivity.kt`, Live TV model/parser files and a Media3 playback implementation. This is a strong candidate for the first app/build audit, not yet a release candidate.
- `feat/utos-live-tv-mvp-2026-11-29` is a separate Live TV implementation with its own `live-tv-mvp/` Android project and CI workflow. It diverges materially from `v1.0/r700-delivery`; do not merge wholesale without duplicate-module and contract review.
- `feat/utv-live-mobile-v1` is another separate Android app path and should be checked for whether it is a mobile companion or an alternative host app.
- AIC branches form a progression: `feat/aic-safety-gateway-foundation` is 20 commits ahead of `feat/universal-media-integration-foundation` in the direct comparison. The AIC core and strict-schema branches are ancestors/older states relative to the safety-gateway branch in the comparisons made. Prefer auditing the most advanced coherent branch first, then cherry-pick only independently validated deltas.
- `feat/music-media-center-foundation` and `research/2026-11-16-utv-cloud-music` share a substantial documentation change set and have diverged from `main`; reconcile their overlapping architecture and roadmap edits before integration.

### Integration decision

**No branch was merged and no production code was changed in this audit.** The next safe step is a read-only audit of `v1.0/r700-delivery` and `feat/utos-live-tv-mvp-2026-11-29`: inspect complete source trees, Gradle wrapper/configuration, dependency versions, CI workflows, unit tests and generated APK artifacts. Then select one canonical Android host and one Live TV implementation path.


## 11. First vertical-slice source audit

### `v1.0/r700-delivery` — Android TV host candidate

Inspected files:
- `settings.gradle.kts` includes `:app`.
- Root `build.gradle.kts` pins Android Gradle Plugin 8.7.3 and Kotlin Android plugin 2.0.21.
- `app/build.gradle.kts` uses compileSdk 35, minSdk 23, targetSdk 35, Java/Kotlin 17 and Media3 1.8.1 (ExoPlayer + HLS).
- `app/src/main/AndroidManifest.xml` declares a Leanback launcher entry and a separate HOME/DEFAULT intent filter. The comment says OEM launcher replacement is opt-in; this must be verified on R700 before any HOME selection.
- `MainActivity.kt` implements a user-space remote-first home, app discovery/launch, clock and navigation. Live TV and Media Center cards are explicitly disabled as not yet connected.
- CI workflow installs JDK 17 and Gradle 8.9, then runs `clean lintDebug testDebugUnitTest assembleDebug` and uploads a debug APK.

Risks / gaps observed:
- No Gradle wrapper properties file was found at `gradle/wrapper/gradle-wrapper.properties`; CI therefore depends on its pinned external Gradle setup rather than a checked-in wrapper.
- No `MainActivityTest.kt` exists at the expected conventional path. This is not a full test-tree inventory.
- Manifest currently sets `android:allowBackup="true"`; backup/data classification needs review before credentials, private playlists or user configuration are stored.
- Static source inspection does not prove focus correctness, app launch reliability, Android 12 compatibility, build success or R700 behavior.

### `feat/utos-live-tv-mvp-2026-11-29` — Live TV implementation candidate

Inspected files:
- Separate Android project under `live-tv-mvp/`, with compileSdk 35, minSdk 23, targetSdk 32, Java/Kotlin 17 and Media3 1.5.1.
- Branch README describes M3U/M3U8 and common TXT ingestion, source aggregation/deduplication, XMLTV EPG, Media3 playback and reactive backup-stream fallback.
- The branch includes its own GitHub Actions workflow to run unit tests and assemble a debug APK.
- The branch README records a hosted CI run ID `46208620117` and APK artifact checksum `6aeeafaeefaf2445b50f6e94ed9e9c0d8f8b9b4f89ac8610fbb55ef0c725c3b0`; these claims should be independently checked against the actual workflow run and artifact before release use.
- The same README explicitly marks R700 installation/playback as NOT RUN and lists missing favorites, search/filter, local-file import, persistent EPG cache, source health checks and proactive ranking.

### Decision after source inspection

The most defensible first integration direction is:
1. Treat `v1.0/r700-delivery` as the **host shell candidate**.
2. Treat `feat/utos-live-tv-mvp-2026-11-29` as the **Live TV domain candidate**, not as a second launcher/application to install alongside the host by default.
3. Define a module boundary and typed playback/source contracts before moving Live TV code into the host.
4. Align Media3 versions only after dependency compatibility and device constraints are checked.
5. Keep all work on feature/integration branches; do not merge either candidate into `main` until CI and regression evidence are current.

**Audit status:** source-level first pass complete for selected files; full tree, workflow run, APK artifact and device audits remain open.
