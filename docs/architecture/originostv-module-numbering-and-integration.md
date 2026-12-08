# OriginOSTV Unified Module Numbering & Integration Architecture

**Status:** DESIGNED / PROPOSED  
**Created:** 2026-12-08  
**Branch:** `chore/origin-engineering-baseline-2026-12-08`  
**Scope:** Product-wide module identity, capability ownership, adapters, contracts and integration rules.  
**Evidence note:** This is an architecture proposal. It does not claim that the listed modules, interfaces or runtime connections are implemented or tested.

## 1. Decision

Adopt one product-wide numbered module taxonomy and one contract-first integration model.

The system is:

`NUMBER → DOMAIN → MODULE → CONTRACT → ADAPTER → CORE SERVICES → VERIFICATION`

- **Number** gives every capability a stable identity.
- **Domain** groups related capabilities.
- **Module** owns one coherent responsibility.
- **Contract** defines typed inputs, outputs, errors, permissions and lifecycle.
- **Adapter** converts between different platform/protocol formats and the canonical contract.
- **Core services** provide shared capabilities without duplicating implementations.
- **Verification** proves that the connection works at the required level.

Numbering is an index, not an execution order and not a dependency graph. A module must never infer that it can call another module merely because its number is adjacent.

## 2. Top-level domain registry

| Domain ID | Domain | Scope |
|---|---|---|
| 00 | Core & Orchestration | Module registry, lifecycle, event routing, capability discovery and policy enforcement |
| 01 | Experience & Launcher | Home screen, navigation, D-pad focus, accessibility and remote interaction |
| 02 | App Ecosystem | App discovery, launch, compatibility, installation handoff and app metadata |
| 03 | Live TV | Playlist ingestion, channel catalogue, EPG, live playback coordination and favorites |
| 04 | Video & Media Center | Local media library, metadata, video playback and media browsing |
| 05 | Music | Music library, search, queue, lyrics, audio playback and music metadata |
| 06 | Files & Downloads | File manager, transfer jobs, download queue and storage access |
| 07 | Multi-screen & Device Connectivity | Phone remote, casting, device discovery, pairing and LAN sharing |
| 08 | AI & Intelligent Interaction | Assistant, AI Browser, voice/text intent interpretation and cross-domain search |
| 09 | Settings & Device Control | Network, display, sound, input, device information and user preferences |
| 10 | Data & Personalization | Configuration, profiles, favorites, history, metadata and backup/restore |
| 11 | Security & Permissions | Permission policy, secrets, trust boundaries, privacy and audit |
| 12 | Update & Operations | Update coordination, diagnostics, logs, recovery and rollback |
| 13 | Quality & Acceptance | Unit, contract, integration, performance, security and device verification |
| 14 | Engineering Intelligence & Automation | Internal runtime observation, deterministic mechanism selection, safety gateway and adaptive execution; distinct from end-user AI Assistant |

## 3. Stable module ID convention

Use `OTV-<DOMAIN>-<MODULE>` as the canonical machine-readable ID and `DD.MM` as the human-readable short code.

Examples:

| Short code | Canonical ID | Module |
|---|---|---|
| 00.01 | OTV-CORE-REGISTRY | Module registry and capability catalogue |
| 00.02 | OTV-CORE-ROUTER | Event and command routing |
| 00.03 | OTV-CORE-POLICY | Runtime policy and permission enforcement |
| 01.01 | OTV-EXP-LAUNCHER | TV Launcher |
| 01.02 | OTV-EXP-FOCUS | D-pad focus and navigation |
| 02.01 | OTV-APP-DISCOVERY | Installed-app discovery |
| 02.02 | OTV-APP-LAUNCH | App launch and return lifecycle |
| 02.03 | OTV-APP-CATALOG-LIFECYCLE | Application catalog, provenance, compatibility and lifecycle |
| 03.01 | OTV-LIVE-SOURCE | Playlist/source ingestion |
| 03.02 | OTV-LIVE-CHANNEL | Channel catalogue and categories |
| 03.03 | OTV-LIVE-EPG | Programme guide |
| 03.04 | OTV-LIVE-PLAYBACK | Live playback coordination |
| 03.05 | OTV-LIVE-SPORTS | Sports event/live center using authorized sources |
| 04.01 | OTV-MEDIA-INDEX | Local media indexing |
| 04.02 | OTV-MEDIA-BROWSER | Media browsing and details |
| 04.03 | OTV-MEDIA-PLAYBACK | Video playback client |
| 04.04 | OTV-MEDIA-ONLINE | Online video provider adapters and aggregation |
| 04.05 | OTV-MEDIA-SERVER | NAS/home-media-server client integration |
| 04.06 | OTV-MEDIA-PROFILES | Media experience profiles and playback preferences |
| 05.01 | OTV-MUSIC-LIBRARY | Music library |
| 05.02 | OTV-MUSIC-QUEUE | Queue and playback session |
| 05.03 | OTV-MUSIC-AUDIO | Audio playback client |
| 06.01 | OTV-FILE-MANAGER | File management |
| 06.02 | OTV-DOWNLOAD | Download task engine |
| 06.03 | OTV-CLOUD-DRIVE | Cloud drive and resource-sharing adapters |
| 06.04 | OTV-GAME-LIBRARY | Legal game catalog and emulator/runtime adapters |
| 07.01 | OTV-DEVICE-REMOTE | Phone remote and keyboard |
| 07.02 | OTV-DEVICE-CAST | Casting / receiver integration |
| 07.03 | OTV-DEVICE-LAN | Local-network transfer and sharing |
| 07.04 | OTV-DEVICE-HUB | Device identity, pairing and cross-device coordination |
| 08.01 | OTV-AI-ASSISTANT | Assistant and intent interpretation |
| 08.02 | OTV-AI-BROWSER | TV browser experience |
| 08.03 | OTV-AI-SEARCH | Cross-domain search |
| 08.04 | OTV-AI-CONFIG | AI configuration assistant with policy-gated actions |
| 09.01 | OTV-SETTINGS-HUB | Unified settings |
| 09.02 | OTV-NETWORK-MANAGEMENT | Home network, DNS and connectivity management |
| 10.01 | OTV-DATA-CONFIG | Configuration store |
| 10.02 | OTV-DATA-PERSONAL | Favorites, history and preferences |
| 11.01 | OTV-SEC-PERMISSION | Permission and capability policy |
| 11.02 | OTV-SEC-TRUST-PRIVACY | Application provenance, trust and privacy integration |
| 12.01 | OTV-OPS-DIAGNOSTICS | Logs and diagnostics |
| 12.02 | OTV-OPS-UPDATE | Update and rollback |
| 12.03 | OTV-OPS-HOME-SERVER | Docker and home-server operations |
| 13.01 | OTV-QA-CONTRACT | Contract test suite |
| 13.02 | OTV-QA-DEVICE | R700 device acceptance suite |
| 13.03 | OTV-QA-EVIDENCE | Evidence ledger and acceptance traceability |

IDs are permanent. If a module is renamed, its ID remains stable. If responsibilities split, create child IDs and record the supersession/migration relationship. Never recycle a retired ID.

## 4. Shared capability services

Modules should reuse shared services rather than implementing their own incompatible versions.

| Shared service | Owner domain | Consumers |
|---|---|---|
| Playback Session Service | 00 / 04 | Live TV, Video, Music |
| Media Metadata Service | 00 / 10 | Live TV, Media Center, Music, Search |
| Source Connector Framework | 00 / 03 | IPTV sources, local folders, NAS and approved online providers |
| Configuration Service | 10 | All modules |
| Device Discovery & Pairing | 07 | Phone remote, casting, LAN transfer |
| Network Connectivity Service | 09 / 07 | Source adapters, discovery, downloads |
| Permission & Policy Service | 11 | File access, network access, install handoff, AI tools |
| Diagnostics & Telemetry | 12 | All modules |
| Update & Recovery Service | 12 | Launcher and installable product modules |
| Search Index & Query Service | 10 / 08 | Apps, channels, videos, music and settings |

A shared service has one canonical owner, one contract, one compatibility policy and one test suite. Consumers use its public contract, not its private database or internal classes.

## 5. The unified conversion and connection model

Different systems speak different languages. Do not force them to become identical. Convert them at the boundary.

`External Format → Source Adapter → Canonical Model → Domain Service → Consumer Adapter/UI`

Examples:

- M3U / M3U8 / TXT → Live Source Adapter → Canonical Channel Model → Live TV catalogue.
- XMLTV → EPG Adapter → Canonical Programme Model → EPG service and guide UI.
- Android PackageManager / Leanback intents → Android App Adapter → Canonical App Model → App Library and Launcher.
- Local filesystem / USB / SMB → Storage Adapters → Canonical File/Media Model → File Manager and Media Center.
- Phone input protocols → Device Protocol Adapter → Canonical Remote Input Events → Focus and navigation service.
- AI provider response → Provider Adapter → Validated Intent/Action Model → Policy Gate → approved module contract.

Conversion rules:
1. Preserve original source identifiers and provenance.
2. Validate and normalize before data enters the canonical model.
3. Keep provider/platform-specific fields in adapter-owned metadata, not in shared domain logic.
4. Version canonical schemas and contracts.
5. Reject malformed or unauthorized input safely.
6. Apply timeouts, bounded retries, cancellation and clear error mapping.
7. Do not silently downgrade security, DRM or permission controls.
8. Keep offline/local paths available when optional cloud or AI adapters fail.

## 6. Contract envelope

Every cross-module command or event must define, at minimum:

- `contract_id` and `schema_version`
- `request_id` / `correlation_id`
- `producer_module_id` and `consumer_module_id`
- typed payload and validated fields
- permission/capability requirement
- deadline/timeout and cancellation behavior
- success result or typed error code
- retryability and idempotency behavior
- source/provenance where applicable

Illustrative envelope (design example, not an implemented API):

```json
{
  "contract_id": "otv.app.launch",
  "schema_version": "1.0",
  "request_id": "generated-request-id",
  "producer_module_id": "OTV-EXP-LAUNCHER",
  "consumer_module_id": "OTV-APP-LAUNCH",
  "payload": {
    "package_name": "example.package",
    "launch_mode": "LEANBACK"
  }
}
```

The example package name is illustrative only. Real implementations must validate installed-package identity, launchability and permission boundaries.

## 7. Integration patterns

Use the simplest pattern that fits the capability:

- **Direct typed interface:** synchronous, local, bounded calls between modules in one process.
- **Event contract:** asynchronous state changes such as download progress or device connection.
- **Adapter boundary:** protocol, provider, OEM or Android API conversion.
- **Repository boundary:** controlled access to module-owned data.
- **Policy-mediated action:** security-sensitive actions, especially app installation, file export and AI-triggered operations.

Do not introduce a message broker, microservice network or agent swarm just to make the diagram look impressive. Android TV has 4 GB RAM; architecture should respect the device, not audition for a cloud conference.

## 8. Required module registry fields

The canonical module register must contain:

| Field | Meaning |
|---|---|
| Domain ID / Module ID | Stable identity |
| Name / User outcome | What it does and why it exists |
| Lifecycle state | Proposed, designed, implemented, tested, accepted, released |
| Evidence grade | A / B / C / D / UNKNOWN |
| Repository path / branch / PR | Actual implementation location |
| Accountable owner | One responsible owner |
| Public contracts | Published inputs, outputs and versions |
| Upstream / downstream | Explicit dependency graph |
| Adapter(s) | Input/output conversion boundaries |
| Data ownership | Canonical store and schema |
| Permissions / risk | Access and threat boundary |
| Offline fallback | Behavior without network/cloud/AI |
| Tests / evidence | Reproducible proof and environment |
| Recovery / rollback | Safe failure and restoration path |

The numbered catalogue is the index. The dependency graph is the connection map. The evidence register is the proof. Keep these separate but linked.

## 9. Integration sequence for OriginOSTV

Do not integrate every module simultaneously. Establish shared contracts in this order:

1. **Host shell contract:** Launcher ↔ App Discovery ↔ App Launch ↔ Android platform adapter.
2. **Configuration and diagnostics:** Settings ↔ Configuration ↔ Diagnostics.
3. **Playback contract:** Live TV / Video / Music clients ↔ Playback Session Service ↔ Media3/platform adapters.
4. **Media model:** Live TV / Media Center / Music ↔ Metadata and source connector services.
5. **Multi-screen contract:** Phone Remote / Cast / LAN ↔ Device Discovery, Pairing and Permission services.
6. **AI action contract:** Assistant / Browser ↔ Search and capability interfaces ↔ Policy Gate.
7. **Update and recovery:** all installable modules ↔ Update, diagnostics and rollback.

First vertical slice remains Launcher → discover app → launch → return, with D-pad focus and a reproducible build. Do not declare the integration architecture implemented until contract tests and end-to-end evidence exist.

## 10. Compatibility with existing repository work

This taxonomy classifies existing projects; it does not erase, rename or automatically merge historical branches and PRs.

During reconciliation:
- map each existing branch, PR, document and code path to one or more stable module IDs;
- identify duplicate implementations and competing contracts;
- retain provenance and current evidence;
- select one canonical implementation only after source, license, build, test and device review;
- record superseded work rather than silently deleting it.

The existing module status register is a dated snapshot (2026-11-09). It must be reconciled against current repository evidence before it is treated as a current implementation inventory.

## 11. Acceptance criteria for this architecture

This proposal reaches **IMPLEMENTED** only when:
- the canonical module register contains stable IDs for all in-scope modules;
- existing branches, PRs and docs are mapped to those IDs;
- shared service owners and versioned contracts are recorded;
- dependency edges and adapter boundaries are documented;
- contract tests exist for the first vertical slice;
- CI validates the relevant contracts;
- no module bypasses another module's public interface for shared data/actions.

It reaches **INTEGRATION_TESTED** only after reproducible end-to-end tests pass in a declared environment. R700-specific acceptance remains separate and requires actual device evidence.

## 12. Current state

- Numbering taxonomy: **DESIGNED / PROPOSED**.
- Canonical module registry migration: **NOT DONE**.
- Shared contracts implemented: **NOT VERIFIED**.
- Adapter implementations: **NOT VERIFIED by this document**.
- Contract tests / CI enforcement: **NOT VERIFIED**.
- R700 integration acceptance: **NOT DONE**.
