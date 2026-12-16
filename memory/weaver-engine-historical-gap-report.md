FILE: weaver-engine-historical-gap-report.md
DATE: 12-16-2026
CREATED BY: OpenAI ChatGPT (preliminary research) / saved by Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 0.1.0
STATUS: Preliminary evidence-based recovery report — historical repository audit
        incomplete
================================================================================

Description:
Historical Feature Recovery & Architecture Gap Report for The Weaver Engine v4.0.1.
Identifies capabilities that may have been lost, weakened, renamed, merged, or left
behind during architectural consolidation into v4.0.1. Based on accessible project
Library documents; NOT a substitute for actual repository source inspection.
New document only — no existing project file or source code was modified.

================================================================================

# WEAVER ENGINE — HISTORICAL FEATURE RECOVERY & ARCHITECTURE GAP REPORT

---

## 1. Executive Summary

This report begins a controlled recovery of important capabilities from earlier Weaver
Engine and related RAAL architecture documents. Its purpose is to identify capabilities
that may have been lost, weakened, renamed, merged, or left behind during architectural
consolidation into Weaver Engine v4.0.1.

Ten highest-priority recovery candidates:

1. **Universal Message Bus (UMB) / messaging semantics** — priority, routing, delivery
   guarantees, broadcast/multicast/anycast, retries, identity, authorization and
   tracing.
2. **Durable orchestration and task continuity** — task state, checkpoints,
   pause/resume, cancellation, handoff, dead-letter handling and recovery after
   interruption.
3. **Capability and agent lifecycle registries** — identity, discovery, registration,
   version compatibility, health, lifecycle and revocation.
4. **Persistent oversight and resilience** — heartbeat, anomaly detection, quarantine,
   circuit breakers, reconstruction, degraded-mode operation and recovery evidence.
5. **Controlled evolution and knowledge distillation** — discovery, synthesis,
   blueprinting, candidate generation, testing, approval, canary, promotion and
   rollback.
6. **Recursive runtime composition** — a complete Weaver runtime can be isolated and
   treated as a capability inside another runtime.
7. **Agent Operating Framework and autonomy profiles** — common agent contracts,
   bounded delegation, scoped context, role profiles, resource budgets and autonomy
   levels.
8. **Memory specialization and continuity** — working, episodic, knowledge, graph and
   chronological functions, plus problem-solution memory and lineage.
9. **Observability and verification honesty** — correlated traces, task ownership,
   health, audit, PASS/FAIL/DEGRADED/NOT RUN states and measurable tests.
10. **Interaction and accessibility capabilities** — voice, bilingual interaction,
    natural conversation, terminal/browser interfaces and optional dashboards.

These are **recovery candidates**, not a decision to reintroduce every historical
component. Each must be assigned to the correct layer and reconciled with v4.0.1
invariants.

### Key Conclusion

The principal risk is not simply a missing feature list. It is possible loss of
**system-level behavior** when earlier architectures were simplified into a smaller
set of pillars and components. Messaging guarantees, durable task state, lifecycle
management, oversight and controlled evolution are especially important because they
connect otherwise independent modules into a reliable runtime.

---

## 2. Scope and Evidence Boundary

### 2.1 Materials Reviewed

- `THE_WEAVER_ENGINE_CORE_v2.0.0_R2026.md`
- `RAAL_WHITEPAPER_V7.md`
- `RAAL_V7_CONSOLIDATION_LEDGER.md`
- `Weaver-Agent-Module-Inventory.md`
- `Weaver_Engine_Reusable_Agent_Modules_and_Language_Choices.md`
- `Weaver_Engine_Autonomous_Escalation_and_Research_Module.md`
- `Deep Research Report: Universal Reusable Modules for THE-WEAVER-ENGINE V4.0.1`
- `WEAVER-ENGINE-V4.0.1-ARCHITECTURE-ENHANCEMENT-ADDENDUM.md`
- Historical reusable module and loader material.
- v4.0.1 Unified Master Specification and plain-English guide.

### 2.2 Important Scope Distinction

The v2.0.0 core document defines itself as **Weaver Engine only**, separate from the
wider RAAL Civilization architecture. This report classifies evidence as:

- **WEAVER-DIRECT** — explicitly in a Weaver Engine specification or module design.
- **RAAL-LINEAGE** — found in the wider RAAL history; candidate for Weaver only if it
  serves the runtime's responsibilities.
- **CURRENT-V4** — present in the current v4.0.1 specification or addendum.
- **EXTERNAL-PATTERN** — a modern engineering pattern to evaluate, not a recovered
  historical feature.
- **UNVERIFIED** — requires local source, Git history, tests, or more complete
  original document.

### 2.3 What Has NOT Been Inspected

The Mac project folders and Git history for historical Weaver versions are NOT
currently accessible. The following have NOT been independently enumerated:

- V2.0.0 implementation and all associated source files
- V2.0.9 / V2.09, if present as a distinct repository snapshot
- V3.0 / V3.00
- V3.01
- V4.0.0
- the exact active V4.0.1 repository and test suite

The accessible Library documents provide architecture evidence, not a substitute for
the actual repositories. This report must NOT claim a complete version-by-version
source audit until these locations, commits, tags, manifests and tests are inspected.

---

## 3. Historical Lineage at a Glance

### 3.1 Weaver Engine v2.0.0-R2026 — Direct Weaver Evidence

The v2.0.0 core document describes:

- Three immutable pillars: Actions, State and Network.
- Universal Modules Weaver with `skills/`, `hooks/`, `mcps/` and `engine_core/`.
- Loader → Language Converter → Adapter execution pipeline.
- Universal Memory Weaver with blackboard, lineage, memory store, vector nodes and
  configuration/path masks.
- Universal Gateway Server with JSON-RPC/stdio ingress, validation, queueing,
  dispatch and response channels.
- Central Coordinator for task decomposition, skill resolution, worker creation,
  parallel execution and result convergence.
- Ephemeral workers that load only the capability needed, execute, commit results
  and dissolve.
- Weaver Daemon with Loom State, Warp Thread and Weave Loop.
- Cryptographic integrity monitoring and restoration of known-good content.
- Zero-touch path resolution through logical path masks and a configuration matrix.
- Logging, telemetry, rolling metrics and an ASCII dashboard.
- Fail-closed guards and sandbox boundaries.
- **Recursive/nested Weaver runtimes**, each with its own Actions, State and Network
  pillars.
- A whole Weaver runtime usable as a capability within another Weaver runtime.

**Interpretation:** v2 already describes more than a module loader. It describes a
complete runtime with coordination, persistent state, networking, integrity monitoring,
telemetry and recursive composition.

### 3.2 RAAL V1–V3 — Wider Ecosystem Lineage

The RAAL V3 whitepaper records:

- Universal Message Bus (UMB) over local IPC.
- Structured message envelopes and routing.
- Priority queues and delivery guarantees.
- Agent lifecycle and capability registration.
- Recursive Command Framework: Squad, Platoon and Battalion.
- Five memory types: Working, Episodic, Knowledge, GraphBrain and Chronos.
- Seven-layer zero-trust security concept.
- Swarm Constitution and resource-governance laws.
- Persistent Oversight Network and reconstruction concepts.
- Consensus and context-aware alert routing.
- Atomic Matrix testing.
- Bilingual English/Bengali interaction and voice-related modules.

These are RAAL-lineage items. NOT all should be copied into Weaver. The key question
is whether Weaver needs the underlying generic runtime service (reliable message
delivery, agent lifecycle contracts) without inheriting RAAL's domain-specific agent
identities or civilization hierarchy.

### 3.3 RAAL V4–V6/V6.1 — Later Lineage Summarized by V7

- V4: operational heartbeat, immutable/adaptive split, governance zones, Guardian
  Protocol, natural conversation, modules-on-demand, browser automation, living
  dashboard, version-combine law.
- V5: Arkiv, Evolution Engine Swarm, Guardian escalation, Global Civilization Manifest
  and distributed runtime scenarios.
- V6/V6.1: concrete C++/Python/Node architecture, 24 C++ subsystems, provider routing,
  catalogs, schemas, native callsigns, resilience and civilization-scale continuity.

---

## 4. Historical Feature Recovery Matrix

Status terms are deliberately conservative:
- **Visible in current v4 spec** = concept appears in supplied v4.0.1 documents.
- **Partially represented** = related mechanism exists but historical behavior not
  clearly specified.
- **Not established** = available v4 material does not prove capability exists.
- **RAAL-only candidate** = must not be imported without architectural justification.
- **Repository verification required** = actual implementation and test evidence must
  be checked.

| Feature / Capability | Historical Source | v4.0.1 Evidence Status | Preliminary Finding |
|---|---|---|---|
| Actions / State / Network separation | Weaver v2.0.0 | Retained | Preserve as a core invariant. |
| Universal Modules Weaver | Weaver v2.0.0 | Retained | Current taxonomy and loader architecture continue this role. |
| Universal Memory Weaver | Weaver v2.0.0 | Retained / renamed in places | Confirm exact memory API and authoritative store. |
| Universal Gateway Server | Weaver v2.0.0 | Retained / evolved | Confirm whether message semantics survived, not just ingress validation. |
| Loader → Converter → Adapter | Weaver v2.0.0 | Retained / expanded | Preserve; verify each stage has an enforceable contract. |
| Skills, hooks and MCP modules | Weaver v2.0.0 | Retained | Add formal module type distinctions and manifests. |
| Central Coordinator | Weaver v2.0.0 | Recast as LORD | Verify task state, recovery and execution contracts. |
| Ephemeral workers | Weaver v2.0.0 | Retained | Confirm parent-child identity, checkpoint and cancellation behavior. |
| Loom State / Warp Thread / Weave Loop | Weaver v2.0.0 | Retained | Verify recovery safety, rollback and atomicity in code. |
| Zero-touch logical paths | Weaver v2.0.0 | Retained | Verify containment, indirection and no hardcoded fallback paths. |
| Telemetry / rolling metrics / dashboard | Weaver v2.0.0 | Partially represented | Make observability a first-class cross-cutting contract. |
| Recursive nested Weaver runtimes | Weaver v2.0.0 | Not clearly established in v4 summary | **High-priority recovery candidate.** |
| Whole runtime as a capability | Weaver v2.0.0 | Not clearly established | Define isolation, lifecycle and boundary contract. |
| UMB priority queues and delivery semantics | RAAL V1–V3 | Not clearly established | Recover generic messaging guarantees if UGS does not provide them. |
| Broadcast / multicast / anycast | RAAL V3 | Not established | Evaluate against actual routing requirements; do not add by default. |
| Agent Operating Framework | RAAL V2 and Weaver module research | Partially represented | Formalize shared agent contract, roles and autonomy policy. |
| Agent identity and capability registry | RAAL V2–V3; Weaver module research | Partially represented | Registry/lifecycle gap candidate. |
| Five specialized memory types | RAAL V3 | Consolidated / not mapped one-to-one | Recover required functions, not necessarily five separate databases. |
| Persistent Oversight Network | RAAL V2–V6 | Partially represented by Weaver daemon | Map heartbeat, quarantine, alerting and reconstruction to current mechanisms. |
| Evolution Engine | RAAL V3–V6 | Not fully mapped in v4 summary | Recover as governed proposal-to-promotion pipeline, not self-modifying core. |
| Phoenix / reconstruction | RAAL V2–V5 | Partially represented by Weave Loop | Compare recovery scope, restore source, rollback and disaster recovery. |
| Atomic Matrix test framework | RAAL V3 | Current v4 acceptance tests proposed | Consider reusable test matrix, but preserve current TDD and CI conventions. |
| Consensus engine / multi-agent court | RAAL V1–V3 | Not established | RAAL-lineage candidate; use only for tasks where independent evidence improves reliability. |
| Recursive Command Framework | RAAL V1–V3 | Not established | May be useful as a scaling/coordination policy; avoid fixed military hierarchy. |
| Voice / bilingual interaction | RAAL V1–V3 and current voice proposal | Voice proposed in addendum; bilingual behavior not fully specified | Add a language/accessibility policy and voice adapters, with authorization safeguards. |
| Browser automation / natural conversation | RAAL V4–V5 | Not established as core runtime feature | Likely adapters or client capabilities, not kernel responsibilities. |
| Global Civilization Manifest / cosmic vision | RAAL V5–V7 | Out of Weaver core scope | Keep in RAAL documentation, not Weaver kernel. |

---

## 5. Highest-Priority Recovery Candidates

### P0 — Resolve Before Further Architectural Promotion

#### 5.1 Messaging and Delivery Contract

A gateway is not automatically a complete message bus. The current architecture must
explicitly answer:

- Is communication request/response only, or are events and asynchronous messages
  first-class?
- Are messages addressed to agents, capabilities, workers, runtimes, topics or groups?
- What delivery guarantees exist: at-most-once, at-least-once, or effectively-once
  through idempotency?
- How are message ordering, priority, expiry, retries and dead-letter handling defined?
- How are duplicate deliveries detected?
- How are cancellation and backpressure propagated?
- How are correlation IDs, causation IDs, task IDs, trace IDs and lineage connected?
- Are broadcast/multicast/anycast required, or unnecessary complexity?

**Recommendation:** recover UMB's useful semantics as a transport-neutral messaging
contract. Do not automatically restore an old UMB implementation or socket layout.
UGS can remain the perimeter while a message/event layer provides explicit delivery
semantics.

#### 5.2 Durable Task and Workflow State

The v2 coordinator and worker design needs a complete task lifecycle:

`CREATED → VALIDATED → QUEUED → RUNNING → WAITING/BLOCKED → CHECKPOINTED →
RESUMING → VERIFYING → COMMITTED → COMPLETED`

Terminal alternatives: `FAILED`, `CANCELLED`, `EXPIRED`, `NEEDS_HUMAN`.

The contract must cover:
- Durable task IDs and ownership.
- Checkpoint format and compatibility.
- Pause/resume across process restart.
- Cancellation propagation to workers and tools.
- Idempotency for side effects.
- Retry policy and dead-letter state.
- Human approval wait states and expiry.
- Recovery of interrupted tasks without duplicate external actions.

**Recommendation:** treat durable orchestration as a core runtime service. A task must
NOT vanish merely because its worker process exits.

#### 5.3 Capability / Agent Identity and Lifecycle

Every module, agent, worker and nested runtime should have a stable identity distinct
from its process ID or file path.

Required lifecycle events: discovered → validated → registered → enabled → starting →
healthy → degraded → paused → draining → stopped → quarantined → revoked → archived.

The registry must distinguish:
- discovered vs. trusted
- registered vs. enabled
- enabled vs. currently healthy

**Recommendation:** define one canonical identity/manifest/lifecycle contract. Keep
physical module implementations independent and avoid a monolithic registry.

### P1 — Major Resilience and Evolution Capabilities

#### 5.4 Persistent Oversight and Anomaly Response

Map old PON / Guardian / Phoenix concepts to current Weaver components:

- heartbeat and liveness; readiness and capability health
- anomaly detection; crash-loop detection
- quarantine; circuit breaking
- known-good snapshots; restoration and rollback
- incident lineage; degraded-mode reporting

Loom/Warp/Weave may cover integrity monitoring and repair, but that alone does NOT
prove complete runtime oversight. Integrity restoration, process supervision, task
recovery and security incident response are different responsibilities.

**Recommendation:** define a resilience control plane with explicit failure classes and
recovery authority. No automatic repair should overwrite a legitimate upgrade or restore
a compromised baseline.

#### 5.5 Controlled Evolution and Knowledge Distillation

The older evolution concepts should be retained as a governed pipeline:

`DISCOVER → COLLECT EVIDENCE → ANALYZE → DISTILL → PROPOSE → BUILD CANDIDATE →
TEST → REVIEW → CANARY → PROMOTE → MONITOR → ROLLBACK`

Rules:
- No direct self-editing of protected core, governance, memory authority or security
  controls.
- Candidate artifacts are isolated from production.
- Tests and provenance are mandatory.
- Human approval required for protected changes.
- Promotion is versioned and reversible.
- Failed experiments remain recorded as evidence, not silently deleted.
- Learned knowledge does not automatically become executable code.

**Recommendation:** preserve controlled evolution as an optional, policy-governed
capability rather than an unrestricted autonomous subsystem.

#### 5.6 Recursive Runtime Composition

A parent Weaver should be able to invoke a child Weaver through a narrow contract:
- child runtime identity and version
- declared input/output schemas
- capability and resource budgets
- isolated memory and filesystem boundaries
- network and model egress policy
- cancellation and deadline
- lineage propagation
- health and lifecycle state
- result verification and shutdown behavior

**Recommendation:** recover this as a first-class composition model. A nested Weaver
must NOT inherit parent secrets, paths or permissions implicitly.

### P2 — Useful Capabilities Requiring Scope Decisions

#### 5.7 Memory Specialization

The RAAL five-memory model may represent functions rather than five mandatory stores:

- Working: active task context.
- Episodic: event and experience history.
- Knowledge: validated reusable facts and procedures.
- Graph: relationships and dependency structure.
- Chronological: time-ordered history and temporal reasoning.

The correct recovery is functional: prove retrieval, retention, isolation, provenance,
expiry and query behavior. Do NOT create duplicate databases merely to preserve old
labels.

#### 5.8 Agent Operating Framework and Autonomy Levels

Recover the common agent contract:
- stable identity and version; role and purpose
- allowed capabilities; input/output schemas
- memory scopes; model/provider policy
- resource budgets; task ownership
- delegation/handoff rules; lifecycle and health events
- structured result, error and uncertainty

Autonomy expressed as policy on task effects, not a permanent status badge. The same
agent may perform low-risk work autonomously and require approval for a high-impact
action.

#### 5.9 Consensus and Conflict Resolution

Selective — it can add latency and correlated error. Apply only when:
- requiring independent evidence sources, not merely multiple model opinions
- distinguishing consensus from authorization
- preserving minority objections and uncertainty
- defining quorum, timeout and tie handling
- never letting a consensus vote replace human approval where policy requires it

#### 5.10 Voice, Speech and Multilingual Interaction

Recover:
- push-to-talk and optional wake-word modes
- speech-to-text and text-to-speech adapters
- language detection and explicit language preferences
- interruption and cancellation
- visible microphone state
- no raw-audio retention by default
- local-first processing where available
- confirmation for consequential actions

Voice recognition or a wake word must NOT replace administrator authentication or
approval. English/Bengali support should be a declared capability with quality tests,
not an assumption based on the model.

---

## 6. Proposed Architecture Placement

| Capability | Proposed Home | Boundary |
|---|---|---|
| Message/event contract | Network / UGS-facing transport layer | Transport-neutral delivery semantics |
| Durable task engine | Orchestration control plane | Coordinates; does not bypass policy |
| Agent/module identity registry | Actions control plane, backed by authoritative state | Registry records identity and lifecycle, not arbitrary authority |
| Runtime health and oversight | Weaver daemon / resilience control plane | Detects and reports; repair actions are governed |
| Controlled evolution | Optional evolution subsystem | Candidate → test → approval → promotion |
| Recursive Weaver composition | Runtime composition interface | Child runtime is isolated and invoked as a capability |
| Memory types | State / Library logical services | One authoritative storage design |
| Consensus | Orchestration policy service | Evidence aggregation, not authorization |
| Voice and speech | Client/interaction adapters | Same gateway and policy path as typed input |
| Browser and desktop UX | Client adapters | Must not become kernel dependencies |

### Architecture View (Proposed Placement)

```text
                   USER / CLIENTS
       Terminal · Desktop · Browser · Voice · API
                         |
                         v
              UNIVERSAL GATEWAY SERVER
       Identity · Validation · Rate Limits · Ingress
                         |
                         v
              GOVERNANCE / POLICY GATE
       Memory-first · Scope · Risk · Approval · Audit
                         |
                         v
             DURABLE ORCHESTRATION ENGINE
       Task State · Checkpoints · DAG · Cancellation
                         |
              +----------+----------+
              |                     |
              v                     v
       CAPABILITY REGISTRY     MESSAGE / EVENT LAYER
       Identity · Version     Routing · Priority · Retry
       Lifecycle · Health     Ordering · Idempotency
              |                     |
              +----------+----------+
                         |
                         v
                 EPHEMERAL WORKERS
       Skills · Hooks · MCP · Providers · Adapters
                         |
                         v
                VALIDATE / COMMIT
        Result · State Update · Lineage · Evidence
                         |
             +-----------+-----------+
             |                       |
             v                       v
       LIBRARY / STATE          OVERSIGHT / RESILIENCE
       Memory · Config          Heartbeat · Anomaly
       Checkpoints · History    Quarantine · Recovery
             |                       |
             +-----------+-----------+
                         |
                         v
                CONTROLLED EVOLUTION
       Discover · Distill · Test · Approve · Promote
                         |
                         v
              VERSIONED / REVERSIBLE RELEASES

      A complete isolated Weaver runtime may be exposed
      to another runtime through a declared capability contract.
```

This diagram is a **proposed placement model**, not a claim that the components already
exist.

---

## 7. Cross-Cutting Requirements to Strengthen

1. **One identity model:** stable IDs for tasks, agents, workers, modules, runtimes
   and messages.
2. **One trace chain:** correlation, causation, parent task and lineage IDs propagate
   across boundaries.
3. **One authorization model:** capability grants are scoped, time-bounded where
   appropriate and checked at execution time.
4. **One structured result model:** success, failure, partial result, uncertainty,
   evidence and side-effect status are distinct fields.
5. **One lifecycle vocabulary:** modules, workers, agents and runtimes expose
   consistent health and shutdown states.
6. **One resource policy:** deadlines, memory, concurrency, retries, model usage and
   network egress are bounded.
7. **One compatibility policy:** manifests declare API/protocol versions and migration
   behavior.
8. **One recovery policy:** retry, replay, rollback, restore and resume are separate
   operations with distinct safety rules.
9. **One evidence standard:** documented, implemented, tested and live are never
   conflated.
10. **One promotion path:** no candidate module or self-generated change enters
    production without required validation and approval.

---

## 8. Verification Plan for the Historical Repositories

### 8.1 Required Source Collection

For each available version (V2.0.0, V2.0.9/V2.09, V3.0, V3.01, V4.0.0, V4.0.1):
- exact repository root and version label
- Git branch, tags, commit hash and dirty state
- complete file inventory, including hidden files and symlinks
- manifests, schemas and configuration
- source code and build files
- tests, fixtures, CI workflows and reports
- architecture documents and diagrams
- change logs, migration notes and deprecation notices
- generated files versus authored source
- dependencies and runtime versions

### 8.2 Comparison Procedure

1. Establish an immutable read-only snapshot of each version.
2. Hash the files and record repository metadata.
3. Compare filenames and content, not only folder structure.
4. Extract public interfaces, manifests, schemas, configuration keys and lifecycle
   events.
5. Build a feature-to-source map with exact file and symbol references.
6. Identify renames, replacements, splits, merges and deletions.
7. Run existing tests ONLY in a safe, isolated environment after reviewing side
   effects.
8. Distinguish test existence from test execution and passing evidence.
9. Compare the resulting feature inventory with v4.0.1.
10. Produce a separate recovery proposal. Do NOT modify canonical sources during
    discovery.

### 8.3 Feature Evidence Record

```text
FEATURE_ID:
FEATURE_NAME:
SOURCE_VERSION:
SOURCE_FILE:
SOURCE_SYMBOL_OR_SECTION:
EVIDENCE_TYPE:
ORIGINAL_PURPOSE:
ORIGINAL_CONTRACT:
DEPENDENCIES:
CURRENT_V4_COUNTERPART:
CHANGE_CLASS:
IMPLEMENTATION_STATUS:
TEST_EVIDENCE:
SECURITY_IMPLICATIONS:
RECOVERY_RECOMMENDATION:
OPEN_DECISIONS:
```

### 8.4 Change Classes

Exactly one primary classification per feature:

- RETAINED — current architecture preserves the behavior and contract.
- MERGED — combined into another component; verify no behavior was lost.
- RENAMED — same capability under a new name.
- REPLACED — a different mechanism intentionally supersedes it.
- WEAKENED — concept remains but important guarantees are missing.
- REMOVED — explicitly removed with evidence.
- MISSING — absent from the current specification or implementation evidence.
- UNVERIFIED — evidence is insufficient.
- OUT_OF_SCOPE — belongs to RAAL or a client application, not Weaver core.
- DEFERRED — explicitly postponed.

Do NOT label a feature REMOVED merely because it is not found in one search result.

---

## 9. Initial Priority Ranking

| Priority | Recovery Work | Reason |
|---|---|---|
| P0 | Historical source and Git audit | Prevents decisions based on incomplete documentation |
| P0 | Messaging semantics and delivery guarantees | Foundation for reliable distributed execution |
| P0 | Durable task state, checkpoint and cancellation | Prevents lost or duplicated work |
| P0 | Identity, capability registry and lifecycle | Makes discovery and authority enforceable |
| P1 | Oversight, anomaly response and recovery | Protects long-running runtime behavior |
| P1 | Recursive runtime composition | Preserves a distinctive v2 capability |
| P1 | Controlled evolution and promotion | Enables safe future growth |
| P1 | End-to-end observability and verification | Makes behavior inspectable and claims testable |
| P2 | Memory specialization mapping | Preserve useful semantics without duplicate storage |
| P2 | Agent autonomy and delegation profiles | Improves reusable agents and worker safety |
| P2 | Selective consensus and conflict resolution | Useful for specific high-value decisions |
| P2 | Voice, speech and bilingual support | Valuable interaction capability with separate safety controls |
| P3 | Dashboard, marketplace and ecosystem distribution | Product-level or RAAL-level scope; not a kernel priority |

---

## 10. Decisions Intentionally Left Open

This report does NOT silently decide:

1. Whether UMB should be restored as a named subsystem, or only its transport-neutral
   semantics.
2. Whether asynchronous events require a separate broker or can be implemented over
   existing local IPC.
3. Which task/checkpoint store is authoritative.
4. Whether the registry is a table in `config_matrix`/Library or a separate service
   backed by the same authoritative state.
5. Which historical memory types are required as distinct logical services.
6. Whether recursive runtimes are required in v4.0.1 or staged for a later version.
7. Which parts of PON/Guardian belong inside Weaver versus RAAL.
8. Whether controlled evolution is part of the core distribution or an optional
   module.
9. Which voice processing is local and which optional provider adapters are allowed.
10. Whether consensus is needed beyond evidence-based independent verification.

These decisions require the historical source comparison and current implementation
inspection.

---

## 11. Immediate Next Step

The preliminary Library review is complete enough to establish the audit plan and the
first recovery candidates. The **complete historical comparison is NOT complete**
because the Mac source folders and Git metadata have not been inspected.

To finish the source audit: reconnect the Mac's Desktop Commander remote session and
confirm that the device is online. Then the next operation should be read-only
inventory and Git metadata collection for the historical Weaver version folders. No
source changes, builds, migrations or cleanup should be performed during that first
pass.

---

## 12. Source Register

### Primary Project Sources

- `THE_WEAVER_ENGINE_CORE_v2.0.0_R2026.md` — direct Weaver v2.0.0 core architecture
  and runtime model.
- `RAAL_WHITEPAPER_V7.md` — consolidated RAAL V1–V6/V6.1 lineage; useful for
  identifying wider ecosystem features and separating them from Weaver core.
- `RAAL_V7_CONSOLIDATION_LEDGER.md` — source inventory and lineage boundaries for
  the supplied RAAL archive.
- `Weaver-Agent-Module-Inventory.md` — historical module and swarm inventory; presence
  in an inventory is not proof of current readiness.
- `Weaver_Engine_Reusable_Agent_Modules_and_Language_Choices.md` — reusable agent
  contracts and module responsibilities.
- `Weaver_Engine_Autonomous_Escalation_and_Research_Module.md` — escalation, risk,
  memory and verification workflow.
- `Deep Research Report: Universal Reusable Modules for THE-WEAVER-ENGINE V4.0.1`
  — capability package, manifest and adapter architecture research.
- `WEAVER-ENGINE-V4.0.1-ARCHITECTURE-ENHANCEMENT-ADDENDUM.md` — current enhancement
  proposal, including voice, EnvelopeAdapter and MCPBridge.
- `WEAVER-ENGINE-V4.0.1-UNIFIED-MASTER-SPECIFICATION.md` — current architecture as
  supplied in the conversation.

### Evidence Caveat

The report's historical descriptions are based on accessible documents and summaries.
Exact implementation status, source-level changes, and test results for each named
version remain unverified until the corresponding repository snapshots are inspected.
