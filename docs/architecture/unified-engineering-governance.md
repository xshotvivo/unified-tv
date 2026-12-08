# OriginTV Unified Engineering Governance

**Status:** PROPOSED — awaiting product-owner approval  
**Created:** 2026-12-08  
**Applies to:** UNIFIED TV / OriginTV / OriginOSTV repository and its engineering workflows  
**Authority:** This document proposes one operating model. It does not claim that all roles, automation or controls are already deployed.

## 1. Purpose

Create one coherent system for product direction, architecture, engineering execution, quality control, release, feedback and continuous improvement.

The objective is not to maximize the number of agents, documents, services or lines of code. The objective is to maximize verified product progress while minimizing duplication, integration risk, regressions, wasted work and untraceable decisions.

**Operating invariant:** one product vision, one portfolio backlog, one canonical architecture, one module registry, one evidence model, one release gate and one feedback loop.

## 2. Governance principles

1. **One product, one source of truth.** All modules belong to the same product portfolio and use the same terminology, identifiers, evidence labels and lifecycle states.
2. **Centralize decisions; distribute execution.** Product priorities, architecture boundaries, security policy and release acceptance are governed centrally. Implementation is delegated to bounded domain teams.
3. **Single accountable owner per outcome.** A task may have many contributors but exactly one accountable owner.
4. **Interfaces before parallel implementation.** Teams may work in parallel only after inputs, outputs, ownership, failure semantics and compatibility rules are agreed.
5. **Evidence controls status.** Branch names, plans, generated code and agent claims are not acceptance evidence.
6. **Fail safely and recoverably.** Offline operation, bounded retries, rollback, data protection and least privilege are design requirements, not late polish.
7. **Independent verification.** The authoring agent cannot be the sole authority for accepting its own high-risk work.
8. **Improve the system, not just the feature.** Every incident, failed test, integration conflict and user correction feeds a documented improvement loop.
9. **Human authority remains explicit.** Product-owner decisions, external submissions, spending, privacy-sensitive actions, destructive operations and irreversible device changes require explicit human approval.
10. **Avoid premature complexity.** Do not create microservices, agents, abstractions or automation unless a demonstrated need justifies their maintenance cost.

## 3. Organization and accountability

The organization is a responsibility map, not a requirement to run one permanent AI agent for every box. One agent may temporarily fill several roles on low-risk work; high-risk work requires independent review.

| Layer / function | Accountable responsibility | Typical roles / agents | Decision boundary |
|---|---|---|---|
| Product owner | Product vision, user priorities, scope trade-offs and final acceptance | Human owner | Final authority for product direction and approval gates |
| L0 Portfolio command | Convert vision into a coherent roadmap, resolve priority conflicts, assign one accountable owner | Chief orchestrator / portfolio manager | May schedule and delegate; cannot waive quality or safety gates |
| L1 Governance and architecture | Product requirements, architecture standards, module boundaries, shared contracts, ADRs | Product architect, requirements analyst, architecture reviewer | Approves cross-module contracts and architectural changes |
| L2 Domain groups | Deliver domain outcomes within approved contracts | Launcher/UI, Live TV, Media/Playback, Music, AI, Multi-device, Platform/Store | Own domain implementation and domain-level design within boundaries |
| L3 Shared platform services | Provide common capabilities used by multiple domains | Build/CI, identity/configuration, storage, observability, networking, update/diagnostics | Own shared libraries and platform contracts; prevent duplicate implementations |
| L4 Quality and security assurance | Independently verify requirements, security, reliability, compatibility and evidence | QA, security reviewer, test engineer, release auditor | Can block promotion when evidence or safety criteria fail |
| L5 Release and operations | Package, sign, publish, monitor, support, rollback and maintain release records | Release manager, operations / device validation | Release only after gates; no unapproved destructive device action |
| Intelligence function | Research upstream projects, licenses, vulnerabilities and ecosystem changes | Research analyst / dependency auditor | Recommends; cannot silently introduce dependencies or claim production readiness |

### Domain ownership

Each module in the module registry must have:
- one accountable domain owner;
- one architecture/interface owner when shared contracts exist;
- one verification owner independent of the primary implementation for major changes;
- named upstream/downstream dependencies;
- a fallback/maintenance owner if the primary contributor becomes unavailable.

A role may be human or AI-assisted. Accountability does not disappear because work was delegated to an agent.

## 4. Layered architecture and control planes

Use a layered product architecture. Do not confuse organizational layers with runtime software layers.

### 4.1 Product/runtime layers

| Layer | Responsibility | Examples |
|---|---|---|
| Experience | User interaction, navigation, focus, accessibility | TV Launcher, app library, player UI |
| Domain capabilities | User-visible product functions | Live TV, Media Center, Music, Downloader, Multi-screen |
| Shared platform services | Reusable capabilities and stable contracts | Playback, metadata, source catalog, configuration, diagnostics |
| Device/platform adapters | Encapsulate Android/OEM/platform differences | Android TV APIs, MediaCodec, package manager, network discovery |
| Infrastructure and external systems | Build, distribution, connected services and optional AI providers | CI, artifact store, NAS, remote AI APIs |

### 4.2 Three logical planes

- **Experience plane:** screens, remote input, accessibility and user-visible state.
- **Capability/data plane:** playback, catalogs, source ingestion, local media, device discovery and domain operations.
- **Control/governance plane:** policy, permissions, task orchestration, configuration, audit, telemetry, release and rollback.

AI belongs in the control/assistance layer and may call only approved typed capability interfaces. It must not become a hidden dependency for core launcher, app launch, local media or essential playback. Core user paths must remain usable when the network or AI provider is unavailable.

## 5. One task system and one lifecycle

Every meaningful engineering task receives a stable ID and records:
- user outcome and business priority;
- requirement IDs and module ownership;
- accountable owner and contributors;
- scope, exclusions and assumptions;
- dependencies and affected contracts;
- risk/severity and approval class;
- planned tests and acceptance criteria;
- code branch / PR / commit references;
- evidence links, decision record and release target.

### Task state machine

`INBOX → TRIAGED → SPECIFIED → READY → IN_PROGRESS → REVIEW → VERIFIED → ACCEPTED → RELEASED`

Exception states: `BLOCKED`, `REJECTED`, `DEFERRED`, `CANCELLED`, `ROLLED_BACK`.

Rules:
- Only the portfolio owner moves work into `READY`.
- `IN_PROGRESS` requires a named accountable owner, branch and acceptance criteria.
- `REVIEW` requires a reviewable diff and self-test report.
- `VERIFIED` requires independent checks appropriate to risk.
- `ACCEPTED` requires all required gates and recorded evidence.
- `RELEASED` requires a traceable artifact, release notes and rollback path.
- Blocked work records the blocking dependency, owner and next action; it is not silently left active.
- A task is not closed because an agent says it is done.

### Work-in-progress constraints

Start with a small limit: one active cross-cutting architecture change and no more than two active implementation streams touching shared contracts. Domain-only tasks can run in parallel when their interfaces are stable and their file ownership does not overlap. Adjust limits using measured cycle time and conflict rate, not intuition.

## 6. Contract-first module integration

Every module must publish a concise module contract containing:

1. Purpose, user journeys and non-goals.
2. Accountable owner and support owner.
3. Public inputs/outputs and typed interface definitions.
4. Data ownership, schema/version and migration rules.
5. Permissions, secrets and privacy classification.
6. Dependencies, consumers and compatibility range.
7. Failure modes, timeouts, retry budgets and safe fallback.
8. Offline/degraded behavior.
9. Observability events and diagnostic fields.
10. Unit, contract, integration, performance, security and device tests.
11. Rollback, data recovery and deprecation plan.

No module may directly reach into another module's private implementation or persistent store. Cross-module communication uses versioned contracts/adapters. Shared libraries require an explicit owner and compatibility policy.

### Integration rules

- One canonical implementation per shared capability.
- New dependency requires license, maintenance, security, footprint and exit-path review.
- Schema/API changes require compatibility and migration analysis.
- Parallel work touching the same contract must be serialized or coordinated through an approved interface change.
- Integration occurs through focused pull requests; no blind branch merges.
- Preserve the OEM system boundary: no root, ROM/firmware flashing, system-partition changes or destructive package operations.

## 7. Decision rights and change control

| Change class | Examples | Required control |
|---|---|---|
| Routine / local | Copy, isolated UI, low-risk bug | Domain owner, focused tests, normal review |
| Domain architecture | New internal module, persistence model, player lifecycle | Domain owner + architecture review + regression plan |
| Cross-module | Shared API, schema, playback contract, app lifecycle | Architecture approval + consumer review + contract tests |
| Security / privacy | Credentials, network exposure, permissions, AI tools, telemetry | Security review + data-flow/threat analysis + explicit policy |
| Release / device | Signing, rollout, launcher default, device configuration | Release QA + recovery/rollback + user approval where applicable |
| Destructive / irreversible | Factory reset, firmware flash, deletion, external submission, spending | Explicit informed user approval; do not autonomously execute |

All material architecture decisions are recorded as ADRs with context, options, decision, consequences, owner, date and superseded decision link.

## 8. Quality gates and evidence

Use one common promotion chain:

`PROPOSED → DESIGNED → IMPLEMENTED → UNIT_TESTED → BUILD_VERIFIED → INTEGRATION_TESTED → SECURITY_REVIEWED → DEVICE_TESTED → ACCEPTED → RELEASED`

Not every low-risk change needs every gate, but omitted gates must be justified and recorded. A design document cannot satisfy an implementation gate. A JVM test cannot satisfy an Android integration gate. A hosted build cannot satisfy device acceptance.

Evidence labels:
- **A:** authoritative source or directly inspected artifact.
- **B:** reproducible test/measurement with environment, method and result.
- **C:** evidence-based inference with assumptions and falsification path.
- **D:** design target or intended behavior.
- **UNKNOWN:** not established.

Each evidence item records source/commit, date, scope, environment, procedure, result, reviewer and limitations.

### Quality dimensions

- Functional correctness and requirement traceability.
- Reliability: crash-free behavior, recovery, bounded retries, lifecycle safety.
- Compatibility: exact Android version, ABI, firmware, remote-control and OEM services.
- Performance: startup, focus latency, memory, CPU, frame pacing, playback metrics.
- Security/privacy: least privilege, secret handling, data minimization, input validation.
- Maintainability: module cohesion, dependency health, documentation and reproducibility.
- User experience: remote-first focus, clear state, accessibility and user control.

Thresholds must be set from measured baselines and product requirements; do not invent pass percentages before measurement.

## 9. Feedback and continuous-improvement loop

The system operates as a closed control loop:

`SENSE → CLASSIFY → PRIORITIZE → PLAN → EXECUTE → VERIFY → LEARN → STANDARDIZE`

1. **Sense:** collect CI results, test failures, crashes, performance, user reports, integration conflicts, dependency/security alerts and research findings.
2. **Classify:** assign severity, affected module, reproducibility, evidence grade and user impact.
3. **Prioritize:** rank by safety/data integrity, reliability, compatibility, user impact, security, then performance and polish.
4. **Plan:** create a traceable corrective task with an accountable owner, root-cause hypothesis and acceptance test.
5. **Execute:** fix the root cause where possible; avoid symptom-only patches.
6. **Verify:** reproduce the failure, run regression tests and confirm no new failure.
7. **Learn:** record cause, contributing conditions, detection gap and why existing controls failed.
8. **Standardize:** update tests, module contracts, skills, CI rules, runbooks or architecture so the same failure is less likely to recur.

### Required feedback channels

| Signal | Destination | Required response |
|---|---|---|
| CI/build/test failure | Owning module + QA | Triage, reproduce, repair or record blocker |
| Device failure | Device validation + owning module | Capture exact device/build/logs and reproduce |
| Cross-module conflict | Architecture / integration owner | Contract review and ownership resolution |
| User correction / dissatisfaction | Product backlog | Convert into observable requirement or decision |
| Security/dependency alert | Security + dependency owner | Assess exposure, mitigation and upgrade/rollback |
| New upstream technology | Intelligence register | Evaluate relevance, license, maturity and trial plan |
| Repeated incident | Governance review | Root-cause analysis and systemic corrective action |

## 10. Operating cadence

Cadence is a proposed operating rhythm, not a claim of background execution.

- **Each task:** update task state, branch, tests, evidence and next action.
- **Each integration:** review contract impact, CI, regression and rollback.
- **Each release candidate:** run release checklist, security review, device matrix and recovery validation.
- **Weekly review:** reconcile roadmap, module status, blocked tasks, branch drift, dependency alerts, incidents and evidence freshness.
- **Monthly improvement review:** identify recurring failure patterns, excessive WIP, duplicate capabilities, flaky tests and process friction; approve a small number of systemic improvements.

If no automation or scheduled task is configured, reviews happen when an authorized work session runs; do not claim unattended monitoring.

## 11. Shared metrics

Establish baselines first, then set targets. Track:
- Lead time from `READY` to `ACCEPTED`.
- Work-item aging and blocked time.
- Rework rate and escaped defects.
- CI pass rate and flaky-test rate.
- Integration conflict rate and duplicate capability count.
- Percentage of accepted requirements linked to reproducible evidence.
- Device-test coverage by model/firmware.
- Recovery/rollback success.
- Incident recurrence after corrective action.

Do not optimize a metric in isolation. For example, faster task closure is not improvement if escaped defects or rollback frequency rise.

## 12. Initial implementation plan

| Step | Work | Exit evidence |
|---|---|---|
| G0 | Approve this governance model and assign accountable human owner | Recorded approval / ADR |
| G1 | Reconcile existing README, ROADMAP, AGENTS, skill catalog and module register | One canonical link map; no duplicate source of truth |
| G2 | Add module owner, interface owner, status, dependencies and evidence fields to module register | Complete ownership/contract inventory |
| G3 | Create a single task template and lifecycle labels | First tasks use stable IDs and named owners |
| G4 | Define shared contracts for app launch, playback, configuration, diagnostics and multi-device | Reviewed contract documents and contract tests |
| G5 | Configure branch/PR/CI protection and artifact evidence | Enforced build/test/review gates |
| G6 | Run one vertical slice end-to-end | Accepted build with test and device evidence |
| G7 | Start weekly feedback review and monthly improvement review | Recorded decisions and closed corrective actions |

### First vertical slice

Use one bounded, user-visible path: Android TV host shell → discover installed app → launch app → return to host, with deterministic D-pad focus and a reproducible CI build. Keep Live TV integration as a subsequent vertical slice after the host contract is stable. This reduces simultaneous unknowns and gives the product a verified foundation.

## 13. Relationship to existing repository sources

This document is the proposed governance model. It does not replace existing sources of truth:
- `AGENTS.md`: repository-wide execution instructions and safety.
- `README.md`: product vision, scope and entry points.
- `ROADMAP.md`: prioritized product/engineering work.
- `docs/modules/module-status-register.md`: authoritative module state and acceptance status.
- `docs/modules/*.md`: module requirements and contracts.
- `docs/decisions/*.md`: approved architecture decisions.
- `UTV-Engineering-Skills/` and `.agents/skills/`: reusable execution workflows.
- `docs/engineering/evidence-and-validation.md`: evidence and validation rules.
- CI workflows and `evidence/`: executable results and retained proof.

If two documents conflict, do not silently choose one. Record the conflict, identify the owner, reconcile the canonical source and link the decision.

## 14. Current implementation state

- Governance model: **DESIGNED / PROPOSED**.
- Human owner approval: **NOT RECORDED**.
- Role assignments: **NOT RECORDED**.
- Unified task system / automation: **NOT ESTABLISHED by this document**.
- Contract inventory and CI enforcement: **NOT ESTABLISHED by this document**.
- Continuous background operation: **NOT CLAIMED**.

This proposal becomes an operating standard only after owner approval and staged implementation.
