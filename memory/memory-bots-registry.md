FILE: memory-bots-registry.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine — Universal Memory Weaver
VERSION: 1.0.0
================================================================================

Description:
Registry of all memory bots for The Weaver Engine. 40 bots for the 40
memory types (from the audit) plus 15 Library feature bots from §9/§10
of the Unified Master Specification. All bots share one long-term memory
store. Names are exact copies of the audit table rows.

================================================================================

# The Weaver Engine — Memory Bots Registry

> Total bots: 55 (40 memory type bots + 15 Library feature bots)  
> Shared store: `POST /memory/longterm` on the Memory API server (port 8767)  
> Implementation: `tools/memory-bots.py`

---

## Shared Long-Term Memory Store

Every bot writes to the **same** destination:

| Channel | Endpoint | Purpose |
|---------|----------|---------|
| Long-term store | `POST /memory/longterm` | Durable T2 Markdown files in git |
| Semantic index | `POST /memory/semantic/save` | T3 TGS vector search index |

Both are called on every `save()`. The bot's name and memory type are stamped
onto every record so the store knows which bot wrote it.

---

## Universal Learning Contract

**Every bot — regardless of tier, type, or task — MUST record using these five methods.**
No exceptions. This is how the system learns, grows, and never repeats the same mistake.

| Method | When to call | What it records |
|--------|-------------|-----------------|
| `record_task(task, outcome)` | After any task attempt | What was tried, what happened |
| `record_learning(learning, context)` | When something new is understood | Insight available to all agents |
| `record_mistake(mistake, cause, resolution)` | When something goes wrong | The error + how it was fixed |
| `record_success(what_worked, why)` | When something works well | Proven pattern for reuse |
| `record_confusion(confusion, user_resolution)` | When uncertain what to do | The question + user's answer |

**Principle**: Mistakes are successes. They teach the whole system.  
**Rule**: If an agent was confused and the user resolved it, that resolution is recorded — the agent never asks the same question twice.  
**Scope**: All 55 bots share one store, so a mistake learned by `ErrorMemoryBot` is visible to `EpisodicMemoryBot`, `KnowledgeResearchBot`, and every other bot.

Records are tagged `record_type: task | learning | mistake | success | confusion` and written to both the long-term store and the semantic index so they are searchable by any agent.

---

## Part 1 — 40 Memory Type Bots

Named exactly from the audit table in `memory/memory-system-audit.md`.

### T1 — Session Memory Bots

| Bot Name | Memory Type | What it saves | Status |
|----------|------------|---------------|--------|
| `ActivityLogBot` | activity-log | Commands, tasks, file changes, errors per session | ACTIVE |
| `HandoffStateBot` | handoff-state | Full session context — goal, blockers, decisions, next steps | ACTIVE |
| `AnchorCheckpointBot` | anchor-checkpoint | Branch state, uncommitted files, recent commits | ACTIVE |
| `ConversationTranscriptBot` | conversation-transcript | Actual turns of dialogue with the user | MISSING → build |
| `ContextWindowBudgetBot` | context-window-budget | Context usage, compaction events | MISSING → build |

### T2 — Long-Term Memory Bots

| Bot Name | Memory Type | What it saves | Status |
|----------|------------|---------------|--------|
| `GroundTruthFactsBot` | ground-truth-facts | Identity, architecture, install dates, canonical names | ACTIVE |
| `ArchitectureDecisionsBot` | architecture-decisions | Why each technical choice was made (ADL) | ACTIVE |
| `AgentWorkspaceSurveyBot` | agent-workspace-survey | Per-agent: state, files, production gaps | ACTIVE |
| `AgentStateBot` | agent-state | Current state of each agent (phase, gates open, blockers) | MISSING → build |
| `AgentLifecycleBot` | agent-lifecycle | Created date, last run, last success/failure, version | MISSING → build |
| `ProjectMemoryBot` | project-memory | High-level goals, vision, milestones per project | MISSING → build |
| `ApprovalGateBot` | approval-gate | Which human approvals are pending, which have been given | MISSING → build |
| `SkillMemoryBot` | skill-memory | What skills exist, what they do, which agents use them | MISSING → build |
| `ModelProviderBot` | model-provider | Available models, costs, capabilities, which agents use which | MISSING → build |
| `EnvironmentMemoryBot` | environment-memory | Container config, installed packages, env vars (non-secret) | MISSING → build |
| `HealthStatusBot` | health-status | Real-time state of services (TITANS up, Library down, etc.) | MISSING → build |
| `ScheduledTaskBot` | scheduled-task | Recurring jobs, crons, their history and outcomes | MISSING → build |
| `VersionHistoryBot` | version-history | File and config history queryable by agent/date/topic | MISSING → build |

### T3 — Semantic Memory Bots

| Bot Name | Memory Type | What it saves | Status |
|----------|------------|---------------|--------|
| `SemanticWorkingMemoryBot` | semantic-working-memory | Key facts indexed for cross-session search | ACTIVE |
| `EpisodicMemoryBot` | episodic-memory | Past events with narrative context | MISSING → build |
| `CodeSolutionBot` | code-solution | Specific code patterns and fixes, indexed for reuse | MISSING → build |
| `KnowledgeResearchBot` | knowledge-research | Research findings, documents, PDFs ingested and indexed | MISSING → build |
| `ErrorMemoryBot` | error-memory | Structured errors — what failed, why, what fixed it | PARTIAL → extend |
| `DecisionQueryBot` | decision-query | ADL entries queryable by agent, date, or topic | MISSING → build |
| `RelationshipGraphBot` | relationship-graph | How agents relate — dependencies, calls, data flows | MISSING → build |
| `FailurePatternBot` | failure-pattern | Repeated failure patterns across sessions | MISSING → build |
| `InterAgentCommunicationBot` | inter-agent-communication | Messages between agents and their outcomes | MISSING → build |
| `UserPreferenceBot` | user-preference | User's recurring choices, communication style | MISSING → build |

### T4 — Vault Memory Bots (admin auth required)

| Bot Name | Memory Type | What it saves | Status |
|----------|------------|---------------|--------|
| `SecretCredentialBot` | secret-credential | API keys, tokens, passwords, SSH keys | PARTIAL → start vault |
| `SensitiveContextBot` | sensitive-context | PII, confidential instructions | MISSING → build |
| `AuthTokenBot` | auth-token | Active sessions, refresh tokens, expiry | MISSING → build |

### Cross-Tier Memory Bots

| Bot Name | Memory Type | Tiers | What it saves | Status |
|----------|------------|-------|---------------|--------|
| `TaskMemoryBot` | task-memory | T1+T2+T3 | Structured task records — started, running, completed, failed | PARTIAL |
| `ToolCallBot` | tool-call | T1+T3 | Which tools were called, in which order, what they returned | MISSING → build |
| `FileChangeBot` | file-change | T1+T2+T3 | File edits — what changed, when, by which agent | PARTIAL |
| `PerformanceMemoryBot` | performance-memory | T2+T3 | Timing, latency, success rates per agent/tool/task | MISSING → build |
| `CheckpointResumeBot` | checkpoint-resume | T1+T2 | Mid-task state so agents can resume after interruption | PARTIAL |
| `GoalObjectiveBot` | goal-objective | T2+T3 | High-level goals — what the user is building, vision | MISSING → build |
| `PersonaIdentityBot` | persona-identity | T2+T3 | Agent personas (HERA sentient, SOMA Bengali) across sessions | MISSING → build |
| `MultilingualMemoryBot` | multilingual-memory | T2+T3 | Language-tagged memory for SOMA and multilingual agents | MISSING → build |
| `AudioMediaBot` | audio-media | T2+T3 | Transcriptions and summaries from voice/video agents | MISSING → build |

---

## Part 2 — 15 Library Feature Bots (§9 / §10 of Unified Spec)

These bots serve the internal mechanics of The Library itself — indexing,
caching, encoding, routing. They are infrastructure bots, not user-facing.

| Bot Name | Library Feature | §Reference | What it does |
|----------|----------------|------------|--------------|
| `IndexerBot` | Indexer | §9 UMYW | Indexes new memories as they arrive into the search store |
| `SemanticSearchBot` | Semantic Search | §9 UMYW | Handles BM25+vector+graph queries from agents |
| `ClassifierBot` | Classifier | §9 UMYW | Classifies incoming memory by type and tier before routing |
| `RouterBot` | Router | §9 UMYW | Routes each incoming memory to the correct tier (T1/T2/T3/T4) |
| `ArchiveBot` | Archive | §9 UMYW | Moves cold T1 memories to T2 git store after session ends |
| `GarbageCollectorBot` | Garbage Collector | §9 UMYW | Purges expired T1 session memories; keeps T2/T3 clean |
| `SynchronizerBot` | Synchronizer | §9 UMYW | Syncs T3 semantic index with T2 git store (T2→T3 rehydration) |
| `RehydratorBot` | Rehydrator | §9 UMYW | On container restart, restores T3 semantic index from T2 |
| `DeduplicatorBot` | Deduplicator | §9 UMYW | Prevents duplicate memory entries across the store |
| `VersionTrackerBot` | Version Tracker | §9 UMYW | Tracks memory record versions; supports diff and rollback |
| `AccessControlBot` | Access Control | §9 UMYW | Enforces per-agent read/write permissions on memory tiers |
| `GapBufferBot` | GAP_BUFFER | §10 Binary Librarian | Buffer for high-frequency streaming writes; prevents write conflicts |
| `AdaptiveReplacementCacheBot` | ARC | §10 Binary Librarian | Adaptive replacement cache — keeps hot memories in fast retrieval |
| `BinaryEncoderBot` | Binary Encoder (08b) | §10 Binary Librarian | Encodes memory records into 8-bit control plane binary protocol |
| `EightBitControlPlaneBot` | 8-Bit Control Plane | §10 Binary Librarian | Manages the binary control signals between Library components |

---

## Bot Count Summary

| Group | Count |
|-------|-------|
| T1 Session bots | 5 |
| T2 Long-term bots | 13 |
| T3 Semantic bots | 10 |
| T4 Vault bots | 3 |
| Cross-tier bots | 9 |
| **Total memory type bots** | **40** |
| Library feature bots | 15 |
| **Grand total** | **55** |

---

## Shared Memory Write Contract

Every bot — regardless of tier — calls the same two methods when saving:

```
bot.save(content, metadata)
  │
  ├─ SharedMemoryStore.write_longterm(bot.name, bot.memory_type, content, metadata)
  │     → POST /memory/longterm
  │     → writes to memory/<bot.memory_type>/<timestamp>.json in git
  │
  └─ SharedMemoryStore.write_semantic(bot.name, bot.memory_type, content, metadata)
        → POST /memory/semantic/save
        → indexes into TGS vector+BM25+graph store
```

T4 Vault bots additionally call:
```
  └─ SharedMemoryStore.write_vault(bot.name, content, metadata)
        → POST /memory/vault/store   [admin auth required]
        → AES-256-GCM encrypted
```
