# OriginOSTV Unified Module Registry

**Registry snapshot:** 2026-12-08  
**Status:** INITIAL INVENTORY / EVIDENCE-BOUNDED  
**Canonical taxonomy:** `docs/architecture/originostv-module-numbering-and-integration.md`  
**Repository:** `xshotvivo/unified-tv`

> This registry maps currently visible branches and open pull requests to stable module IDs. It is not a declaration that these modules are integrated, released or accepted. PR descriptions are contributor-reported scope; source inspection and CI/device evidence are tracked separately.

## 1. Registry rules

1. One stable ID per coherent responsibility. IDs are not branch names and never change when branches are renamed.
2. One canonical implementation per shared capability. Parallel candidate implementations remain explicitly marked until reviewed.
3. A branch or PR can touch multiple module IDs, but every changed path must have an accountable module mapping.
4. A module is not `IMPLEMENTED` merely because a branch exists. Status is based on inspected source and evidence.
5. A passing JVM test does not prove Android build, app integration or R700 device behavior.
6. No merge to `main` is authorized by this registry. Draft PRs remain isolated pending review and required gates.
7. Historical research branches are retained as provenance, not treated as production modules.

## 2. Domain registry

| Domain ID | Domain | Primary responsibility |
|---|---|---|
| 00 | Core & Shared Platform | Module registry, typed contracts, shared playback/configuration/metadata/diagnostics services |
| 01 | Experience & Launcher | TV home, remote-first navigation, focus and accessibility |
| 02 | App Ecosystem | App discovery, launch, app library and install/update handoff |
| 03 | Live TV | Playlist/source ingestion, channel catalogue, EPG and live playback flow |
| 04 | Video & Media Center | Local media discovery, metadata, browsing and video playback |
| 05 | Music | Music library, queue, lyrics and audio playback |
| 06 | Files & Downloads | File manager, storage providers and download task engine |
| 07 | Multi-screen & Device Connectivity | Phone remote, casting, pairing, LAN sharing and device handoff |
| 08 | AI User Experience | Assistant, AI Browser, voice/text intent and cross-domain search |
| 09 | Settings & Device Control | Device settings, network/display/audio and input preferences |
| 10 | Data & Personalization | Configuration, profiles, favorites, history and backup |
| 11 | Security & Permissions | Permission policy, privacy, secrets and trust boundaries |
| 12 | Update & Operations | Diagnostics, update, recovery, rollback and runtime health |
| 13 | Quality & Acceptance | Contract, integration, performance, security and device verification |
| 14 | Engineering Intelligence & Automation | Internal AIC orchestration, runtime observation, mechanism selection and execution safety; distinct from end-user AI Assistant |

## 3. Stable module catalogue

| Module ID | Short code | Module | Initial scope |
|---|---|---|---|
| OTV-CORE-REGISTRY | 00.01 | Module Registry | Canonical IDs, ownership and lifecycle |
| OTV-CORE-CONTRACTS | 00.02 | Contract & Schema Registry | Versioned APIs, event schemas and compatibility |
| OTV-CORE-POLICY | 00.03 | Shared Policy Gate | Permission-checked cross-module actions |
| OTV-CORE-PLAYBACK | 00.04 | Playback Session Service | Shared playback lifecycle and engine abstraction |
| OTV-CORE-CONFIG | 00.05 | Shared Configuration Service | Typed settings and configuration access |
| OTV-CORE-METADATA | 00.06 | Media Metadata Service | Canonical channel/video/music metadata |
| OTV-CORE-ADAPTERS | 00.07 | Adapter & Source Connector Framework | Format/protocol/platform conversion boundaries |
| OTV-EXP-LAUNCHER | 01.01 | TV Launcher | Home shell and navigation |
| OTV-EXP-FOCUS | 01.02 | D-pad Focus | Focus graph, restoration and remote semantics |
| OTV-APP-DISCOVERY | 02.01 | App Discovery | Installed app catalogue |
| OTV-APP-LAUNCH | 02.02 | App Launch & Return | Launch intent selection and host return |
| OTV-LIVE-SOURCE | 03.01 | Live Source Ingestion | M3U/M3U8/TXT source parsing and validation |
| OTV-LIVE-CHANNEL | 03.02 | Channel Catalogue | Normalization, merge, categories and variants |
| OTV-LIVE-EPG | 03.03 | EPG | XMLTV ingestion and programme lookup |
| OTV-LIVE-PLAYBACK | 03.04 | Live Playback Client | Channel-to-playback handoff and recovery |
| OTV-MEDIA-INDEX | 04.01 | Local Media Index | File discovery and indexing |
| OTV-MEDIA-BROWSER | 04.02 | Media Browser | Library navigation and metadata display |
| OTV-MEDIA-PLAYBACK | 04.03 | Video Playback Client | Video playback UI and session integration |
| OTV-MUSIC-LIBRARY | 05.01 | Music Library | Music discovery, metadata and collections |
| OTV-MUSIC-QUEUE | 05.02 | Music Queue | Queue, history and session state |
| OTV-MUSIC-PLAYBACK | 05.03 | Audio Playback Client | Audio-specific playback experience |
| OTV-FILE-MANAGER | 06.01 | File Manager | Local/USB/network file operations |
| OTV-DOWNLOAD | 06.02 | Download Engine | Queue, resume, progress and integrity |
| OTV-DEVICE-REMOTE | 07.01 | Phone Remote | Remote keys, keyboard and touchpad |
| OTV-DEVICE-CAST | 07.02 | Casting | Sender/receiver protocol adapters |
| OTV-DEVICE-LAN | 07.03 | LAN Sharing | Device-to-device transfer and shared media |
| OTV-AI-ASSISTANT | 08.01 | AI Assistant | Intent interpretation and approved actions |
| OTV-AI-BROWSER | 08.02 | AI Browser | TV-adapted browsing and input |
| OTV-AI-SEARCH | 08.03 | Unified Search | Cross-domain search and result ranking |
| OTV-SETTINGS-HUB | 09.01 | Settings Hub | Unified TV settings |
| OTV-DATA-CONFIG | 10.01 | Configuration Store | Persistent settings and migrations |
| OTV-DATA-PERSONAL | 10.02 | Personal Data Store | Favorites, history and profiles |
| OTV-SEC-PERMISSION | 11.01 | Permission Service | Capability grants and access policy |
| OTV-OPS-DIAGNOSTICS | 12.01 | Diagnostics | Logs, crash and performance evidence |
| OTV-OPS-UPDATE | 12.02 | Update & Recovery | Update state and rollback |
| OTV-QA-CONTRACT | 13.01 | Contract Tests | Schema and interface compatibility tests |
| OTV-QA-DEVICE | 13.02 | R700 Acceptance | Exact-device regression and soak tests |
| OTV-ENG-OBSERVE | 14.01 | Engineering Runtime Observation | Bounded metrics and trace context |
| OTV-ENG-SELECT | 14.02 | Mechanism Selection | Deterministic failure-stage/mechanism selection |
| OTV-ENG-SAFETY | 14.03 | Engineering Safety Gateway | Risk-tiered authorization and audit |
| OTV-ENG-ADAPT | 14.04 | Adaptive Runtime Control | Evidence-gated mechanism adaptation and rollback |

## 4. Current branch and pull-request mapping

Status vocabulary: `DESIGN` = specification only; `CODE_CANDIDATE` = source exists but full gates not passed; `CI_PASS_AT_CHECKPOINT` = a specifically identified earlier commit passed; `CI_FAIL_CURRENT_CHECKPOINT` = inspected current commit failed; `RESEARCH` = research/documentation; `STALE` = no new delta against main at this snapshot; `UNREVIEWED` = branch mapping inferred from its name or prior project notes and requires source audit.

| Branch | PR | Module mapping | Evidence-bounded status | Required next action |
|---|---:|---|---|---|
| `v1.0/r700-delivery` | #5 | 01.01, 01.02, 02.01, 02.02, 00.04, 03.01-03.03 | BUILD_VERIFIED for debug artifact at commit `598027f`: workflow #83 passed `clean lintDebug testDebugUnitTest assembleDebug`; APK SHA-256 `c2f791c8032d99b475b23c866a689e183760cbe5a3d991d425582f54ff63123b`. Still not integrated/device accepted. | Audit host shell behavior; implement playback screen/navigation and live-source repository; then perform R700 install, D-pad, playback and recovery tests |
| `feat/utos-live-tv-mvp-2026-11-29` | #13 | 03.01-03.04, 00.07 | CI_PASS for current PR head `5ea80f7`: workflow #58 completed successfully, including unit tests and debug APK assembly/upload. R700 test not run. | Add missing favorites/search/local import/cache and R700 playback/failover tests; reconcile shared parser/catalog with PR #5 |
| `feat/utv-live-mobile-v1` | #11 | Mobile companion for 03; potential future 07.01 | CODE_CANDIDATE scaffold. Workflow #4 failed during Android SDK setup because the action requested removed package `tools`; first workflow correction commit had malformed YAML and did not produce a build. A corrected YAML commit `cdf1a21` now explicitly installs platform-tools, Android 36 and build-tools 36.0.0; CI result not yet observed. | Verify workflow #84 failure reason and wait for CI on `cdf1a21`; then clarify app role and run V2157A device tests. Do not equate this Live TV companion with phone-remote implementation |
| `feat/music-media-center-foundation` | none observed | 05.01 (canonical music resource model); future 05.02-05.03; planned 04.x | CODE_CANDIDATE for domain model only; README marks provider/resolver, catalog, playback integration and Android TV/mobile integration pending. Local Kotlin CLI smoke test is reported in branch README, not independently reproduced here. | Inspect model invariants and test script; establish CI; then implement provider API/catalog vertical slice and reuse 00.04 playback contract |
| `feat/super-player-foundation` | #2 | 00.04, 13.01 | DESIGN / RESEARCH per PR; no implementation/build/device validation claimed | Compare its playback contracts with PR #5's PlaybackEngine; reconcile one canonical contract |
| `feat/universal-media-integration-foundation` | #6 is child PR | 00.07, source/resource adapters for 03-06 | CODE_CANDIDATE: platform-neutral Kotlin core includes canonical source/resource/candidate/diagnostic contracts, bounded M3U/TXT parsing, TVBox JSON adapter and unit tests. Network fetching, credential handling, provider execution, persistence, resolution and player integration are explicitly not included. | Verify current CI and tests; preserve no-arbitrary-code execution boundary; add contract versioning and approved resource-resolution flow |
| `feat/umi-strict-json-schema-validation` | #6 | 00.07 | CODE_CANDIDATE; PR reports hosted CI was in progress at creation, not verified here | Recheck current workflow result; retain strict required-string validation and compatibility tests |
| `feat/originostv-application-config-ecosystem` | none observed | OACE cross-cutting scope: 02, 09, 10, 11, 12; UMI files are inherited in its history | DESIGN only for OACE per its module document and ADR; no OACE implementation/device validation claimed. Branch also contains inherited UMI source files, so do not attribute them to OACE. | Extract OACE's canonical contracts and settings/config ownership; audit persistence, migration, privacy, permissions and rollback before implementation |
| `feat/originostv-aic-core` | #8 | 14.02 | CODE_CANDIDATE; deterministic mechanism selector source and unit tests are present; PR says CI pending at creation | Verify current CI; keep this as engineering control logic, not user-facing AI Assistant |
| `feat/aic-runtime-observation-foundation` | #9 | 14.01 | CODE_CANDIDATE; backend-neutral metric model and bounded in-memory observation store; PR says latest CI not observed | Verify CI; assess bounded storage, freshness, export and actual runtime instrumentation |
| `feat/aic-safety-gateway-foundation` | #10 | 14.03 | CODE_CANDIDATE; deterministic gateway and tests are present; PR explicitly not build/CI verified; audit chain is in-memory only | Verify build/tests; durable authenticated audit and mandatory executor routing remain blockers |
| `feat/originostv-adaptive-runtime-control` | #7 | 14.04 | DESIGN only per PR; architecture specification only | Keep as design until selection, observation, safety and rollback contracts are integrated |
| `research/2026-11-16-utv-cloud-music` | #3 | Multiple domains; research inputs for 03-12 | RESEARCH; broad documentation PR, no deployment or device operation claimed | Extract findings into domain records and assign stable IDs; avoid treating research candidates as dependencies |
| `research/2026-11-09-utv-ecosystem` | none observed | Cross-domain research provenance | STALE relative to main at comparison snapshot (0 ahead / 8 behind / 0 changed files) | Archive as historical provenance; do not use as active implementation base |
| `chore/origin-engineering-baseline-2026-12-08` | none observed | 00.01, 00.02, 13.01 governance/docs | Documentation proposal only; module numbering architecture and governance documents added | Continue registry reconciliation; owner approval and executable contracts remain outstanding |

### Comparison snapshot

The following branch comparisons were checked against `main` on 2026-12-08. Counts indicate Git history/file delta only, not code quality or readiness.

| Branch | Ahead | Behind | Changed files | Interpretation |
|---|---:|---:|---:|---|
| `v1.0/r700-delivery` | 56 | 2 | 22 | Diverged |
| `feat/utos-live-tv-mvp-2026-11-29` | 47 | 0 | 18 | Ahead |
| `feat/utv-live-mobile-v1` | 9 | 0 | 9 | Ahead |
| `feat/music-media-center-foundation` | 55 | 7 | 24 | Diverged |
| `feat/super-player-foundation` | 4 | 7 | 4 | Diverged |
| `feat/universal-media-integration-foundation` | 38 | 2 | 20 | Diverged |
| `feat/originostv-aic-core` | 42 | 2 | 22 | Diverged |
| `feat/aic-runtime-observation-foundation` | 45 | 2 | 24 | Diverged |
| `feat/aic-safety-gateway-foundation` | 58 | 2 | 28 | Diverged |
| `feat/originostv-adaptive-runtime-control` | 41 | 2 | 21 | Diverged |
| `feat/originostv-application-config-ecosystem` | 41 | 2 | 23 | Diverged |
| `feat/umi-strict-json-schema-validation` | 40 | 2 | 20 | Diverged |
| `research/2026-11-09-utv-ecosystem` | 0 | 8 | 0 | Behind / no delta |
| `research/2026-11-16-utv-cloud-music` | 44 | 7 | 18 | Diverged |

## 5. Confirmed integration conflicts and risks

### 5.1 Branch ancestry and inherited files

Several branches form a parent/child chain rather than independent parallel implementations:

- `feat/universal-media-integration-foundation` is the UMI foundation.
- `feat/umi-strict-json-schema-validation` is PR #6 on top of UMI.
- `feat/originostv-aic-core` is PR #8 based on the UMI validation branch.
- `feat/aic-runtime-observation-foundation` is PR #9 based on the AIC selector branch.
- `feat/aic-safety-gateway-foundation` is PR #10 based on the observation branch.
- `feat/originostv-adaptive-runtime-control` is PR #7, a separate design branch based on the UMI validation branch.

Therefore, compare-to-main file lists include inherited ancestor changes. Do not count those repeated files as multiple independent implementations or add their line counts together. The OACE branch also contains UMI files in its ancestry; OACE's own contribution remains architecture documentation until separately implemented.

### 5.2 Playback contract duplication risk

- PR #2 proposes an engine-neutral Super Player contract.
- PR #5 contains a `PlaybackEngine` interface and Media3 adapter.
- The music/media foundation branch may contain another player foundation, but it has not yet been audited in this pass.

**Decision required:** designate `OTV-CORE-PLAYBACK` as the sole canonical playback session contract. Domain clients may add domain-specific presentation/metadata, but may not create competing playback lifecycle abstractions.

### 5.3 Live TV implementation overlap

- PR #5 contains Live TV parsing/catalog/EPG code in the R700 app branch.
- PR #13 is a separate Live TV MVP app with overlapping playlist, channel and EPG responsibilities.

**Decision required:** compare source-level behavior and tests. Extract reusable parser/domain code behind `OTV-LIVE-SOURCE`, `OTV-LIVE-CHANNEL` and `OTV-LIVE-EPG`; retain one TV host integration path. Do not merge two complete apps into one APK merely to eliminate duplication.

### 5.4 Mobile app versus multi-screen

PR #11 is a mobile Live TV scaffold. It is not evidence that phone remote, keyboard, touchpad, casting or LAN sharing exists. Keep `OTV-DEVICE-REMOTE`, `OTV-DEVICE-CAST` and `OTV-DEVICE-LAN` separate until implemented.

### 5.5 AI UX versus engineering automation

AIC branches #7-#10 are internal runtime governance/automation foundations. They are not the end-user AI Assistant or AI Browser. They belong in domain 14 and must not be used to inflate domain 08 completion.

### 5.6 Configuration and persistence

The application-config branch must be audited for ownership, schema versioning, migration, backup, access control and consumers before any domain adopts it as canonical storage.

## 6. Dependency and integration graph

The intended dependency direction is:

```text
01 Launcher ──→ 02 App Discovery / Launch ──→ Android Platform Adapter
      │
      ├──────→ 09 Settings ──→ 10 Configuration
      │
03 Live TV ──┐
04 Media ────┼──→ 00 Playback Session + Metadata + Source Adapters
05 Music ────┘
      │
07 Phone / Cast / LAN ──→ 00 Device & Network Contracts + 11 Permission Policy
      │
08 Assistant / Browser ──→ 00 Search & Capability Contracts ──→ 11 Policy Gate
      │
14 Engineering Automation ──→ 14.01 Observation → 14.02 Selection → 14.03 Safety
                                             └──→ 14.04 Adaptation / rollback
All domains ──→ 12 Diagnostics / Update / Recovery ──→ 13 Verification
```

This is a target dependency map, not a claim that runtime connections already exist.

## 7. Immediate work queue

| Priority | Task ID | Work | Exit evidence |
|---|---|---|---|
| P0 | OTV-INT-001 | Repair PR #5 lint failure and rerun full CI | **DONE:** workflow #83 passed lint + unit tests + debug APK assembly; APK checksum recorded below |
| P0 | OTV-INT-002 | Audit PR #5 host shell path | Source-reviewed app discover → launch → return + focus test coverage |
| P0 | OTV-INT-003 | Reconcile PR #5 and PR #13 Live TV source overlap | One canonical parser/catalog/EPG contract with contract tests |
| P0 | OTV-INT-004 | Reconcile PR #2 and PR #5 playback contracts | One canonical playback session interface and compatibility tests |
| P1 | OTV-INT-005 | Audit music/media foundation branch | File-level module map, tests, dependencies and duplicate report |
| P1 | OTV-INT-006 | Audit application config branch | Canonical schema, migration, privacy and backup assessment |
| P1 | OTV-INT-007 | Audit UMI base and PR #6 | Source adapter registry and schema validation CI evidence |
| P1 | OTV-INT-008 | Audit AIC PR #7-#10 as domain 14 | Typed integration contracts, durability/security gaps and CI evidence |
| P1 | OTV-INT-009 | Define multi-screen contracts | Phone remote, casting and LAN sharing protocol adapters and threat model |
| P2 | OTV-INT-010 | Create first end-to-end contract test slice | Host shell and app lifecycle contract test in CI |

## 8. Current evidence snapshot

- Open PR inventory: 10 open draft PRs observed on 2026-12-08.
- Branch inventory: 16 primary branches returned in the first page; the branch search returned a continuation cursor, so this is not claimed to be an exhaustive repository branch listing.
- PR #5 previous failing head: `bc66102e394bb193f6fbb332e08a251e1ec9b615`; workflow #82 failed because Media3 `UnstableApi` was annotated using Kotlin `@OptIn`, which Android Lint rejected.
- Corrective commit on `v1.0/r700-delivery`: `598027f87fcc9e146c31a43d5a197d793bd50cfd`, replacing it with `@UnstableApi`.
- PR #5 workflow #83: **SUCCESS** for commit `598027f`; `clean lintDebug testDebugUnitTest assembleDebug` completed successfully.
- Debug APK SHA-256: `c2f791c8032d99b475b23c866a689e183760cbe5a3d991d425582f54ff63123b`.
- Artifact ID: `16172935390`; uploaded ZIP SHA-256: `a43979ed79c98caf6781de43fdc46adb64755517fb58f1bcc20222747ddedffa`; artifact is retained by GitHub through 2027-03-08. [Workflow run #83](https://github.com/xshotvivo/unified-tv/actions/runs/48070635181).
- This is hosted CI/build evidence only. No R700 installation, playback or device acceptance is implied.
- PR #13 current head: `5ea80f745359f557a4f17bac7ea99a43744098e2`; workflow #58 on this exact commit completed successfully, with the build/test and artifact-upload steps passing. No R700 test is recorded.
- PR #11 workflow #4 failed before Gradle because the Android SDK setup action attempted to install the obsolete `tools` package. A first workflow patch accidentally wrote literal escape sequences into YAML; that patch did not produce a runnable job. The YAML was corrected in commit `cdf1a21bd76be16034d793873e5425e5f93127ee` to install explicit SDK packages. CI for this corrected commit is not yet visible.
- No R700 installation, playback, remote-control, long-run, recovery or production acceptance is recorded by this registry.
- No PR was merged and `main` was not modified by this registry work.

## 9. Promotion rules

A module moves through:

`PROPOSED → DESIGNED → IMPLEMENTED → UNIT_TESTED → BUILD_VERIFIED → INTEGRATION_TESTED → SECURITY_REVIEWED → DEVICE_TESTED → ACCEPTED → RELEASED`

A module may skip a gate only with a documented, risk-justified exception. Evidence must identify exact commit, environment, test procedure, result, reviewer and limitations.

The registry is updated only when evidence changes. Branch age, commit count, PR title and roadmap language are not completion evidence.
