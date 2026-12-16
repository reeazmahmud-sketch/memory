FILE: weaver-engine-architecture-enhancement-addendum.md
DATE: 12-16-2026
CREATED BY: Reeaz Mahmud / Architecture synthesis (saved by Claude Sonnet 4.6)
PROJECT: The Weaver Engine
VERSION: 4.0.1
STATUS: Proposed architecture supplement — not evidence of implementation
================================================================================

Description:
Architecture Enhancement & Gap-Remediation Addendum for The Weaver Engine v4.0.1.
Supplements (does not replace) the Plain-English Project Guide and Unified Master
Specification. Covers Universal Module Loader / PolyglotLoader, EnvelopeAdapter,
MCPBridge, Voice/Speech subsystem, cross-cutting gaps, configuration additions,
verification plan, and implementation sequence. Decisions marked OPEN or PROPOSED
remain subject to governance and approval.

================================================================================

# THE WEAVER ENGINE v4.0.1 — ARCHITECTURE ENHANCEMENT & GAP-REMEDIATION ADDENDUM

---

## 1. Purpose and Scope

This addendum strengthens the Weaver Engine v4.0.1 design using:

- The earlier Universal Module Loader template (RL09, v1.1.0).
- The Capability Bridge specification: PolyglotLoader, EnvelopeAdapter, and MCPBridge.
- The v4.0.1 Unified Master Specification and Plain-English Project Guide.
- The additional requirement to make voice and speech first-class, secure interaction
  capabilities.

Locked principles this addendum does NOT change:

1. C++ is the canonical production core; Python and Node.js remain reference,
   transitional, or adapter runtimes unless formally promoted.
2. `config_matrix` in SQLite remains authoritative. JSON mirrors are read-only
   projections.
3. Memory-first, Mirror-Before-Dispatch, pre-action authorization, zero-touch path
   resolution, lineage, and fail-closed behavior remain mandatory.
4. The four pillars remain peers: Network, Actions, State, and Protection.
5. LORD coordinates; it does not bypass governance, directly mutate protected state,
   or approve its own requests.
6. Performance figures remain targets until measured on target hardware.

---

## 2. Architecture at a Glance

Request path (unchanged):

**Interaction surface → Universal Gateway Server → validation and memory-first checks
→ LORD plan → capability resolution → authorized execution → state/lineage commit →
verified response.**

New paths plug INTO that flow — no bypasses:

- **Voice/Speech**: converts audio → normalized request; converts authorized response
  → audio.
- **PolyglotLoader**: discovers/resolves capabilities without exposing raw source code
  to LORD.
- **Language Converter**: prepares a supported runtime wrapper.
- **Model Converter**: normalizes model-specific request/response formats.
- **Universal Module Adapter**: exposes one stable capability contract.
- **EnvelopeAdapter**: interprets recorded skill data as a validated sequence of
  authorized tool calls.
- **MCPBridge**: connects external MCP tools through a protocol boundary.

**No adapter, voice component, or external tool may bypass the Gateway, memory-first
rule, pre-action gate, approval rules, or lineage recording.**

---

## 3. Universal Module Loader and Capability Architecture

### 3.1 Component Responsibilities

| Component | Responsibility | Must NOT do |
|---|---|---|
| Universal Module Loader / PolyglotLoader | Discover manifests, resolve capability IDs, validate metadata, select a runtime adapter, return a `UnifiedCapability` handle. | Execute untrusted source directly inside LORD or bypass authorization. |
| Language Converter | Prepare language-specific invocation wrappers and transport contracts. | Treat conversion as proof that code is safe. |
| Model Converter | Normalize model/provider-specific message, tool-call, schema, and response formats into canonical engine contracts. | Select a model or cloud provider outside configured policy. |
| Universal Module Adapter | Provide common execution boundary and normalize results, errors, metadata, and lineage. | Hide security failures or silently coerce invalid output. |
| EnvelopeAdapter | Decode a supported recorded-skill envelope into validated event data and orchestrate authorized steps in sequence. | Execute embedded code, shell strings, or opaque binary instructions from a recording. |
| MCPBridge | Establish and manage a constrained MCP/JSON-RPC connection, discover tools, validate calls, and normalize responses. | Trust a server merely because it speaks MCP or return raw unvalidated results as canonical state. |

### 3.2 Common Capability Contract

Every callable capability is represented by a stable engine-owned contract.

```text
UnifiedCapability
  identity:
    capability_id
    version
    manifest_digest
    provider_id
    runtime_kind

  describe() -> CapabilityDescriptor
  validate(payload, execution_context) -> ValidationResult
  execute(payload, execution_context) -> CanonicalResponse
  health() -> CapabilityHealth
  close() -> LifecycleResult
```

`execution_context` must be engine-created and include: trace ID, task/slice identity,
authorization context, deadline, cancellation token, resource limits, permitted
state-write scope. Callers must NOT manufacture a stronger authorization context.

```text
CanonicalResponse
  result
  status
  lineage
  state_update_proposal
  diagnostics
  timing
  provenance
```

A capability MAY propose a state update; the State layer decides whether/how to commit.
A module must NOT write directly to SQLite mirrors or protected state stores.

### 3.3 Manifest Contract

One canonical, versioned manifest schema. Legacy formats (`module.yaml`, UMD, etc.)
supported only through explicit, versioned import/conversion adapters — never competing
sources of truth.

```yaml
manifest_version: "1"
identity:
  capability_id: "capability.example"
  name: "Example Capability"
  version: "1.0.0"
  description: "Short purpose statement"
runtime:
  kind: "native | python_adapter | node_adapter | process | mcp"
  entry_reference: "path_001"
  platform_constraints: []
interface:
  contract: "UnifiedCapability"
  input_schema_ref: "schema_001"
  output_schema_ref: "schema_002"
security:
  requested_capabilities: []
  data_classification: "local | sensitive | restricted"
  network_access: false
  filesystem_scope_refs: []
  approval_class: "none | per_action | human_required"
dependencies: []
lifecycle:
  startup: "on_demand"
  timeout_ms: 30000
  max_memory_mb: 256
integrity:
  digest_algorithm: "sha256"
  artifact_digest: "..."
testing:
  test_suite_ref: "test_suite_001"
  minimum_status: "passed"
```

Before adoption: define formal JSON Schema, strict unknown-field behavior,
canonicalization rules, signature policy, and compatibility/version rules.

### 3.4 Discovery, Registration, and Resolution

1. Discover candidate module directories using configured workspace root and approved
   taxonomy rules.
2. Resolve physical paths through the canonical path abstraction — NEVER concatenate
   untrusted path fragments.
3. Read the manifest as data and validate schema, identity, version, declared
   interfaces, and integrity metadata.
4. Verify containment under approved root after canonical path resolution; reject
   symlink escapes and traversal.
5. Verify artifact digest and, when signing is enabled, signature and signer trust.
6. Register or reconcile metadata idempotently in the authoritative registry.
   Discovery alone NEVER authorizes execution.
7. Resolve the capability only when the caller's authorization and current policy
   permit it.
8. Return a capability handle. The handle is NOT an authorization token; every
   consequential action is rechecked at execution time.

Zero-registration discovery from old template = **visibility without execution** only.
Registration must not imply trust; trust must not imply permission for every action.

### 3.5 Cache, Concurrency, and Lifecycle

Cache key: `(capability_id, semantic_version, manifest_digest, runtime_compatibility_id)`

Cache rules:
- Cache validated descriptors and reusable runtime handles separately from
  authorization decisions.
- Never cache a permission decision beyond the policy's defined validity window.
- Invalidate on manifest digest change, artifact change, signer revocation, policy
  change, runtime change, or explicit administrative reload.
- Use single-flight initialization or equivalent locking — no duplicate concurrent
  loads.
- Bound cache size and runtime resources; apply LRU/ARC only after workload
  measurements.
- Support explicit unload, health failure quarantine, cancellation, and graceful
  shutdown.
- Never preload all capabilities automatically; preloading must be bounded,
  policy-controlled, and explicitly configured.

The old `<50ms` dispatch figure is a TARGET only. Measure cold discovery, warm lookup,
runtime startup, and end-to-end execution separately.

### 3.6 Execution Isolation

A common interface is NOT a sandbox. Apply isolation according to capability risk:

- Prefer in-process execution only for trusted, reviewed, tightly bounded native
  components.
- Use constrained subprocess or dedicated runtime for untrusted or third-party code.
- Apply OS-level permissions, resource limits, deadlines, cancellation, and restricted
  environment variables.
- Default network access and filesystem write access to DENIED.
- Do not pass secrets through command-line arguments or logs.
- Validate all IPC messages; enforce message-size limits.
- Treat process exit, timeout, malformed output, and partial writes as explicit
  failure states.
- Commit state only after validation and transaction-safe completion.

---

## 4. EnvelopeAdapter — Recorded Skills as Data

### 4.1 Purpose

EnvelopeAdapter interprets Apollo Skill Recorder-style `.skill` or `.bin` assets.
Maps recorded workflow events to authorized Weaver capabilities.

**Invariant:** a recorded skill is an immutable data asset, NOT executable code.
The adapter is the controlled interpreter/orchestrator.

### 4.2 Required Processing Pipeline

1. Identify envelope format and declared format version.
2. Validate file size, encoding, framing, checksum, schema, and event count.
3. Decode into typed event sequence. Reject unknown critical event types.
4. Validate event order, required fields, references, and allowed action vocabulary.
5. Resolve each event to a capability ID and schema-validated payload.
6. Build an execution plan with explicit dependencies and data-flow edges.
7. Pass plan through the normal pre-action gate.
8. Before every consequential step, recheck authorization, approval, scope, deadline,
   and cancellation.
9. Execute steps in sequence unless recording explicitly defines safe parallel branches
   and the planner verifies independence.
10. Pipe output N to input N+1 only through declared, schema-validated mappings.
11. Record each step's input/output digest, status, capability version, authorization
    decision, timestamp, and provenance in lineage.
12. Aggregate into `CanonicalResponse`; submit state updates through the State layer's
    commit path.

### 4.3 Replay and Timing Safety

- A recording must NOT replay real-world side effects merely because they occurred in
  the original session.
- Payment, deletion, account changes, external messages, device control = fresh
  authorization + human approval required.
- Recorded timestamps are provenance, not instructions to wait or reproduce timing.
- Timing reproduction: requires explicit policy, bounded maximum delay, cancellation
  support.
- Include a replay-protection key or execution nonce — same envelope cannot be
  accidentally executed twice.
- Support dry-run/preview that displays intended actions and required approvals
  without executing them.

### 4.4 Reject Conditions

Reject if envelope contains: embedded executable payloads, unknown critical
instructions, invalid signatures (where required), broken checksums, malformed events,
unresolved capability IDs, unsafe data-flow mappings, replayed execution IDs, or
actions outside approved scope.

---

## 5. MCPBridge — External Protocol Boundary

### 5.1 Responsibilities

- Establish supported transport and protocol handshake.
- Authenticate server identity where applicable.
- Discover tools and their input/output schemas.
- Map external tool identifiers to engine-owned capability IDs.
- Translate canonical requests into MCP tool calls.
- Enforce per-tool allowlists, data classification, approval requirements, deadlines,
  and quotas.
- Validate and normalize results into `CanonicalResponse`.
- Record server identity, protocol version, tool identity/version, request digest,
  response digest, and lineage.

### 5.2 Trust and Reliability Controls

MCP is a protocol, NOT a trust guarantee. Apply:

- Server allowlisting and identity verification.
- Explicit transport policy; do not silently downgrade transport security.
- Strict JSON-RPC envelope and schema validation.
- Tool discovery diffing and approval when server changes advertised capabilities.
- Timeouts, cancellation, bounded retries, circuit breakers, and rate limits.
- Idempotency keys for operations that may be retried.
- Output-size limits and secret/PII redaction before persistence or model exposure.
- Separate read and write permissions.
- Per-action authorization rechecks.
- Quarantine and operator alerting on protocol violations or unexpected tool behavior.

Do not assume Microsoft Semantic Kernel is itself an MCP server in every configuration.
Verify the actual protocol endpoint and compatibility before configuring the bridge.

---

## 6. Voice and Speech Subsystem — New First-Class Capability

### 6.1 Design Objective

Voice is an additional interaction surface, NOT a privileged control channel. A
spoken request must enter the same Gateway, memory-first, authorization, planning,
execution, and lineage path as a typed request.

Supported modes:
- Microphone capture with explicit user-visible status.
- Wake-word activation (e.g., "Zeus") when enabled.
- Push-to-talk and keyboard/hotkey activation as alternatives.
- Speech-to-text (ASR/STT).
- Spoken responses through text-to-speech (TTS).
- Streaming partial transcripts and incremental response audio where supported.
- Barge-in: user can interrupt speech and regain the floor.
- Conversation turn detection and end-of-utterance handling.
- Voice selection, language, locale, speaking rate, and output-device settings.
- Text fallback whenever audio hardware or speech services are unavailable.

### 6.2 Component Architecture

| Component | Function | Key Constraints |
|---|---|---|
| Audio Input Manager | Acquires microphone frames and manages device state. | Explicit permission, visible recording state, mute/stop control. |
| Wake Word Detector | Detects configured activation phrase. | Local processing preferred; no continuous audio retention by default. |
| Voice Activity Detector | Detects speech regions and silence. | Configurable thresholds; avoid clipping; no hidden recording. |
| Speech Recognition Adapter | Converts audio into transcript + confidence/timing metadata. | Provider abstraction; local-first; transcript validation and uncertainty handling. |
| Utterance/Turn Manager | Determines when a user turn starts, ends, or interrupts output. | Supports barge-in, cancellation, and clear turn ownership. |
| Voice Intent Normalizer | Converts transcript and metadata into a canonical request. | Does NOT execute commands or bypass the Gateway. |
| Speech Synthesis Adapter | Converts authorized response text into audio. | Provider abstraction, output limits, safe handling of untrusted text. |
| Audio Output Manager | Plays, pauses, stops, and routes generated audio. | Immediate stop control; device and volume policy. |
| Voice Policy Manager | Controls permissions, wake-word mode, retention, provider choice, and sensitive-action confirmation. | Policy is stored in authoritative configuration and audited. |

### 6.3 End-to-End Voice Flow

1. **Activation:** push-to-talk / hotkey / configured wake phrase (when enabled).
2. **Capture:** Audio Input Manager obtains microphone permission; captures only the
   active utterance window.
3. **Detection:** VAD identifies speech boundaries; turn manager handles silence and
   interruptions.
4. **Recognition:** STT returns transcript, language/locale, confidence, optional word
   timing.
5. **Uncertainty check:** low-confidence or ambiguous transcripts are shown/read back
   for confirmation — never guessed.
6. **Normalization:** Voice Intent Normalizer creates canonical request with modality
   metadata and trace ID.
7. **Gateway ingress:** canonical request enters UGS exactly like a typed request.
   Audio-derived text is untrusted input.
8. **Memory-first and policy:** memory lookup, canonical rules, full pre-action gate
   run normally.
9. **Human approval:** sensitive/irreversible actions require explicit confirmation.
   A wake word or speaker identity alone is NOT sufficient approval.
10. **Execution:** LORD and authorized capabilities process the task through the normal
    worker lifecycle.
11. **Response:** verified canonical response returned. TTS speaks ONLY the response
    approved for delivery.
12. **Audit and retention:** lineage records modality, provider/model, confidence
    metadata, policy decisions, and output status — NOT raw audio by default.

### 6.4 Security and Privacy Requirements

- Microphone access through OS permission model only.
- Clear recording/listening indicator + physical or UI mute/stop control.
- Default: NO persistent raw-audio storage. If retention enabled: explicit opt-in,
  defined retention duration, encrypted, deletion controls exposed.
- Do NOT treat voice biometrics or speaker recognition as a substitute for Touch ID,
  admin authorization, or a signed approval.
- NEVER execute a destructive or externally consequential command solely because a
  transcript contains an imperative phrase.
- Require read-back or explicit confirmation when recognition confidence is below
  configured threshold or action is high impact.
- Prevent audio injection from becoming an authorization bypass.
- Do NOT speak secrets, tokens, or restricted data unless response policy explicitly
  permits and user has selected an appropriate output context.
- Keep local STT/TTS as default; cloud speech providers are opt-in and must pass the
  same data-egress policy as other external services.
- Redact sensitive transcript content from ordinary diagnostic logs.
- Support immediate cancellation of capture, recognition, synthesis, and playback.

### 6.5 Local-First Provider Strategy

```text
SpeechRecognitionProvider
  capabilities()
  transcribe(audio_stream, options) -> TranscriptResult
  cancel(request_id)

SpeechSynthesisProvider
  capabilities()
  synthesize(text, voice_options) -> AudioStream
  cancel(request_id)

WakeWordProvider
  capabilities()
  listen(audio_stream, wake_phrase_config) -> WakeEvent
  stop()
```

Provider selection belongs in configuration, NOT source-code constants. Evaluate local
engines on the target Mac for supported languages, latency, memory use, CPU load,
streaming behavior, and accuracy. Cloud providers = explicit alternatives, subject to
consent and data-egress rules. Do NOT select a specific speech stack as canonical until
a measured compatibility evaluation is completed on target macOS and hardware.

### 6.6 Voice Interaction Modes

- **Push-to-talk:** safest default for initial rollout.
- **Wake-word mode:** optional; local detection preferred; visible listening state.
- **Hands-free conversation:** optional full-duplex mode with turn detection and
  barge-in.
- **Text-only fallback:** always available.
- **Read-only spoken mode:** may speak summaries or status without granting action
  authority.

### 6.7 Voice-Specific Tests

- Permission denied, microphone missing, and device disconnect.
- Noisy room, silence, clipped utterance, and overlapping speakers.
- Low-confidence transcript and ambiguous command.
- Wake-word false positive and false negative.
- User interrupts TTS; playback stops promptly.
- Network unavailable while local STT/TTS is selected.
- Cloud provider unavailable or policy-disallowed.
- Transcript contains prompt injection or instructions to bypass policy.
- Voice command requests a destructive action; approval is required.
- Secret-bearing response is blocked from an unauthorized audio output.
- Recording retention disabled; verify raw audio is not persisted.
- Language and locale switching; test supported English and Bangla speech separately.
- Verify identical authorization and lineage requirements for typed and spoken
  requests.

---

## 7. Cross-Cutting Gaps and Recommended Strengthening

| Area | Gap / risk | Recommended strengthening | Priority |
|---|---|---|---|
| Canonical manifest | Legacy formats may diverge. | One versioned schema, migration adapters, strict validation, compatibility policy. | Critical |
| Module trust | Discovery/registration can be confused with authorization. | Separate discover, register, trust, authorize, and execute states. | Critical |
| Path security | Path abstraction alone does not prove containment. | Canonicalize, verify root containment, reject traversal and symlink escapes. | Critical |
| Artifact integrity | Hashes alone do not establish publisher identity. | Digest + optional signature/trust policy, revocation, provenance. | High |
| Runtime isolation | Unified interface does not sandbox code. | Risk-based process isolation, OS permissions, resource quotas, IPC validation. | Critical |
| Cache safety | Stale handles or cached permissions can outlive policy. | Digest-keyed cache; never cache authorization as a permanent property. | High |
| Concurrency | Duplicate loads and conflicting writes can race. | Single-flight loading, bounded pools, per-resource locks, transactional commits. | High |
| Capability dependencies | Dependency cycles and version conflicts. | Version constraints, dependency graph validation, cycle detection, lock snapshot. | High |
| MCP trust | Protocol compliance is not server trust. | Server identity, tool allowlists, discovery-change approval, quotas and schema checks. | Critical |
| Envelope replay | Replaying recorded actions may duplicate side effects. | Execution nonce, idempotency, preview, per-step approval, side-effect policy. | Critical |
| State commit | Worker output may be mistaken for committed state. | Treat outputs as proposals; one authoritative transaction/commit boundary. | Critical |
| Human approval | A vague approval can be reused or applied to changed work. | Bind approval to exact trace/task/slice/action digest, expiry, one-time nonce. | Critical |
| Secrets | Logs, transcripts, and tool outputs may expose secrets. | Secret classification, redaction, output filtering, log access controls. | Critical |
| Self-healing | Automatic restore can overwrite legitimate changes or repeat a bad restore. | Signed known-good baseline, staged restore, rollback verification, quarantine, operator escalation. | High |
| Watchdog | 500ms interval may be too costly or may not detect every change. | Measure overhead and detection coverage; separate fast checks from deep audits. | High |
| Voice privacy | Microphone capture creates a new sensitive data path. | OS permissions, visible indicator, no-audio-retention default, local-first processing. | Critical |
| Voice authorization | Spoken commands can be spoofed or misrecognized. | Same gateway and gates; confirmation for high-impact actions; never trust voice identity alone. | Critical |
| Observability | Metrics may be incomplete or mix targets with measured values. | Structured metrics, trace IDs, benchmark protocol, evidence labels. | High |
| Recovery | Failure handling may leave partial state or orphan workers. | Cancellation, leases, cleanup, idempotent recovery, crash-injection tests. | High |
| Supply chain | Third-party modules and models can change without notice. | Pinned versions, digests, provenance, review, rollback and revocation. | High |
| Compatibility | Protocol and schema evolution may break federation. | Explicit protocol versions, capability negotiation, compatibility matrix. | High |

---

## 8. Configuration and Governance Additions

Proposed logical config keys (not literal database rows — add via authoritative
config mechanism; do NOT edit JSON mirrors directly):

- `module.manifest_schema_version`, `module.discovery_roots_ref`,
  `module.allowed_runtime_kinds`, `module.signature_policy`,
  `module.cache_max_entries`, `module.cache_ttl_policy`,
  `module.execution_default_network`, `module.execution_default_filesystem`,
  `module.max_payload_bytes`
- `mcp.allowed_servers_ref`, `mcp.allowed_tools_ref`, `mcp.protocol_versions`
- `envelope.allowed_formats`, `envelope.max_event_count`, `envelope.replay_policy`
- `voice.enabled`, `voice.activation_mode`, `voice.wake_phrase_ref`,
  `voice.stt_provider_ref`, `voice.tts_provider_ref`, `voice.locale`,
  `voice.audio_retention_policy`, `voice.confirmation_threshold`,
  `voice.output_sensitivity_policy`

Every setting needs: schema, default, allowed range, migration behavior, and audit
policy. Configuration mutation remains subject to existing approval requirements.

---

## 9. Verification and Benchmark Plan

Evidence labels — use consistently:

- **SPECIFIED:** contract documented.
- **IMPLEMENTED:** source exists.
- **TESTED:** named tests executed and results captured.
- **VERIFIED:** acceptance criteria passed on the stated environment.
- **ASPIRATIONAL:** target not yet measured.
- **OPEN:** decision or evidence still missing.

Recommended verification suites:

1. **Manifest and discovery:** malformed manifests, duplicate IDs, unknown fields,
   symlink escape, path traversal, digest mismatch, signature revocation, legacy
   conversion.
2. **Loader lifecycle:** cold/warm load, concurrent load, reload, invalidation,
   timeout, cancellation, crash, unload, resource exhaustion.
3. **Isolation:** forbidden filesystem/network access, environment leakage, subprocess
   escape attempts, oversized IPC, malformed response.
4. **Adapters:** schema mismatch, error normalization, provenance, version
   compatibility, partial output.
5. **EnvelopeAdapter:** malformed event sequence, executable payload rejection,
   duplicate replay, changed target state, approval expiry, side-effect confirmation.
6. **MCPBridge:** bad handshake, server identity mismatch, tool schema drift, timeout,
   retry/idempotency, oversized response, tool revocation.
7. **Voice:** all tests in Section 6.7, including privacy and authorization.
8. **State and lineage:** crash between action and commit, duplicate commit, monotonic
   sequence, mirror regeneration, transaction rollback.
9. **Self-healing:** corrupted baseline, failed restore, restore loop, legitimate
   upgrade, watchdog overhead, quarantine and escalation.
10. **End-to-end:** typed and spoken requests must produce equivalent authorization
    decisions for equivalent normalized requests.

For every benchmark, record: hardware, OS version, build hash, configuration,
dataset/test corpus, run count, raw results, summary statistics, and limitations.
Report p50/p95/p99 latency where appropriate. Never turn a target into a measured claim.

---

## 10. Proposed Implementation Sequence

This sequence is a RECOMMENDATION, not automatic authorization to change code or
settle open rulings.

### Phase 0 — Evidence and Decision Inventory
- Inventory actual C++ core, Python/Node reference code, manifests, tests, and current
  adapters.
- Map every claim in the master specification to source/test evidence.
- Preserve all open rulings; identify dependencies and decision owners.

### Phase 1 — Contracts and Security Foundations
- Finalize canonical manifest and capability schemas.
- Define `UnifiedCapability` and `CanonicalResponse`.
- Define path containment, integrity, signature, trust, and authorization boundaries.
- Specify cache and lifecycle behavior.

### Phase 2 — Loader and Adapters
- Implement discovery and registration as separate operations.
- Implement PolyglotLoader and language/runtime adapters.
- Add Model Converter and common adapter boundary.
- Add MCPBridge with server/tool trust controls.
- Add EnvelopeAdapter with data-only semantics and replay protection.

### Phase 3 — Voice Foundation
- Start with push-to-talk, local STT/TTS provider interfaces, text fallback, and
  clear microphone state.
- Add transcript confidence handling and explicit confirmation for sensitive actions.
- Add wake-word and hands-free behavior ONLY after privacy, cancellation, and
  false-activation tests pass.

### Phase 4 — Reliability and Evidence
- Add concurrency, crash recovery, resource quotas, observability, and failure
  injection.
- Benchmark on the actual target Mac.
- Update status labels only when evidence supports them.

### Phase 5 — Integration and Dashboard
- Connect Aurora or another approved UI only through stable Gateway APIs.
- Expose worker state, approvals, voice state, module health, lineage, and recovery
  events WITHOUT granting the dashboard an authorization bypass.

---

## 11. Open Decisions — Do NOT Silently Resolve

1. **Canonical memory store (R-1):** this addendum does not choose among existing
   candidates.
2. **C++ public ABI:** exact interface, ownership, error, and cancellation contracts
   remain to be designed.
3. **Manifest format:** YAML in old template is illustrative; decide canonical
   serialization and schema.
4. **Module signatures:** decide trusted key management, signing authority, revocation,
   and development-mode behavior.
5. **Runtime support matrix:** decide which language runtimes are production-approved
   vs. reference-only.
6. **MCP compatibility:** verify target protocol versions and actual server
   implementations.
7. **Envelope format:** obtain the authoritative `.skill`/`.bin` format definition and
   event taxonomy.
8. **Voice stack:** benchmark local speech recognition, synthesis, wake-word, and VAD
   options on target Mac and required languages.
9. **Voice retention:** default = no persistent raw audio; any exception requires
   explicit policy and consent.
10. **Performance targets:** validate loader latency, memory gate latency, worker
    concurrency, recovery time, and watchdog overhead empirically.

---

## 12. Acceptance Criteria

The design is ready for implementation planning when:

- Every module uses one validated capability contract.
- Discovery, registration, trust, authorization, and execution are distinct.
- All paths resolve through the canonical path abstraction and enforce containment.
- No adapter allows raw code or untrusted data to bypass the engine's security gates.
- EnvelopeAdapter treats recordings as data and enforces replay/side-effect controls.
- MCPBridge authenticates/allowlists servers and validates tool schemas and results.
- Voice requests use the same Gateway and authorization pipeline as typed requests.
- Microphone state is visible, capture is cancellable, and raw-audio retention is off
  by default.
- All important actions have traceable lineage and state commits occur only through
  the authoritative State layer.
- Tests and benchmarks distinguish measured evidence from aspirations.

---

## Appendix A — Relationship to Existing v4.0.1 Concepts

| Existing concept | Supplementary strengthening |
|---|---|
| Universal Gateway Server | Voice ingress and adapter calls enter through the same perimeter. |
| Universal Modules Weaver | Manifest-driven discovery, trust lifecycle, and capability resolution. |
| Loader → Language Converter → Model Converter → Adapter | Explicit contracts, cache rules, isolation, and canonical responses. |
| LORD | Plans and coordinates only; no direct execution or self-approval. |
| Universal Memory Weaver / The Library | Sole authoritative commit path; proposals are validated before commit. |
| Universal Lollipop Manifest | Protects stored data; does not replace runtime sandboxing or authorization. |
| Loom / Warp Thread / Weave Loop | Add measured health, quarantine, staged restore, and escalation. |
| Human approval | Bind approval to exact action/trace digests and prevent replay. |
| Terminal / floating assistant | Add voice as another unprivileged interaction surface. |

## Appendix B — Important Corrections to Plain-English Claims

- "A worker is completely wiped from RAM" = intended lifecycle property; actual memory
  zeroization requires implementation-specific verification.
- "No unencrypted files sit exposed" depends on mount state, temporary files, swap,
  logs, crash reports, backups, and process memory; an encrypted disk image alone does
  not prove every data path is encrypted.
- "Spotlight cannot index it" depends on actual filesystem/image configuration and
  must be tested.
- A SHA-256 fingerprint detects content changes relative to a trusted digest; it does
  not prove the digest itself is authentic.
- A 500ms watchdog interval does not guarantee every change is detected or restored
  within 500ms.
- "Automatic recovery" must not overwrite authorized upgrades or repeatedly restore a
  compromised baseline.
- Local-first operation reduces external data exposure but does not by itself guarantee
  privacy or security.
- "43+ folders" describes the current taxonomy; runtime discovery and registration
  still require validation and authorization.
