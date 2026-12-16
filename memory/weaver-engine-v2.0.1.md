FILE: weaver-engine-v2.0.1.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 2.0.1
================================================================================

Description:
PREVIOUS VERSION — reference only. The Weaver Engine v2.0.1 had THREE pillars.
Our current system (v4.0.1) has FOUR pillars: Gateway/TGS, Modules Weaver,
Memory Weaver/The Library, Lollipop. This document is kept as the baseline to
identify what features/components V2.0.1 specified that our four-pillar system
still needs to implement. See weaver-engine-gaps.md for the gap analysis.

================================================================================

# The Weaver Engine — Core Architecture v2.0.1

**Document type:** Core architecture and operating specification
**Scope:** The Weaver Engine only
**Status:** Canonical design baseline; implementation status is stated per subsystem.

---

## 0. Purpose and Scope

The Weaver Engine is a metamorphic multi-agent runtime framework designed for
resilient, zero-drift execution.

Three immutable pillars:

1. **Network** — how information moves.
2. **Actions** — what the system can do.
3. **State** — what the system remembers.

A continuous background Weaver process provides cryptographic integrity
monitoring and automatic self-healing.

---

## 1. Foundational Philosophy

### 1.5 Core Inversion

```
DURABLE CAPABILITY
+
DURABLE STATE
+
VALIDATED NETWORK
↓
TEMPORARY WORKER
↓
RESULT
↓
STATE + LINEAGE
↓
WORKER DISSOLVES
```

---

## 2. The Three Universal Pillars

```
WEAVER RUNTIME
│
├── universal_modules_weaver/     ACTIONS
│
├── universal_memory_weaver/      STATE
│
└── universal_gateway_server/     NETWORK
```

### 2A. Canonical Architecture Flow

```
[External / User Input: CLI • Client • Service • Nested Runtime]
                              │
                              ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│ WEAVER RUNTIME (Isolated runtime_root)                                       │
│                                                                              │
│ ┌──────────────────────────────────────────────────────────────────────────┐ │
│ │    NETWORK — Universal Gateway Server                                    │ │
│ │    [Gateway / JSON-RPC 2.0] → [Validate + Queue] → [Dispatch]            │ │
│ │    → [Memory Search / Module Adapter] → [Response Channel / Lineage]     │ │
│ └─────────────────────────────────────┬────────────────────────────────────┘ │
│                                       ▼                                      │
│ ┌──────────────────────────────────────────────────────────────────────────┐ │
│ │ ORCHESTRATION — Central Coordinator                                      │ │
│ │    [Decomposition] → [Skill Resolution] → [Spawn Ephemeral Workers]      │ │
│ │    → [Parallel Execution] → [Collect Results]                            │ │
│ └───────────────┬─────────────────────────────────┬────────────────────────┘ │
│                 ▼                                 ▼                          │
│ ┌───────────────────────────────┐   ┌────────────────────────────────────┐   │
│ │    ACTIONS — Universal        │   │    STATE — Universal Memory Weaver │   │
│ │    Modules Weaver             │   │    • blackboard.json               │   │
│ │    • skills/ (Playbooks)      │   │    • lineage_tree.json             │   │
│ │    • hooks/ (Wrappers)        │   │    • vector_nodes/                 │   │
│ │    • mcps/ (Definitions)      │   │    • memory_store.db (SQLite+FTS5) │   │
│ │    • engine_core/             │   │    • config_matrix.json (Masks)    │   │
│ └───────────────┬───────────────┘   └─────────────────┬──────────────────┘   │
│                 └───────────────────┬─────────────────┘                      │
│                                     ▼                                        │
│ ┌──────────────────────────────────────────────────────────────────────────┐ │
│ │ SELF-HEALING — Cryptographic Integrity                                   │ │
│ │    [Loom State (Known-Good Snapshot)] ──(Warp Thread 2s interval)──┐    │ │
│ │                                                                     │    │ │
│ │    [Weave Loop (Restore Exact Content)] <──(Mutation/Drift Detected)┘    │ │
│ └──────────────────────────────────────────────────────────────────────────┘ │
│                                                                              │
│ Fail-Closed Guardrails / Perimeter Boundary                                  │
└─────────────────────────────────────┬────────────────────────────────────────┘
                                      │
                                      ▼
                  [Validated Result / Response / Lineage]
                                      ▼
                  [Recursive Composition: Nested Weaver Runtimes]
```

---

## 3. Pillar 1 — Universal Modules Weaver (ACTIONS)

```
universal_modules_weaver/
├── skills/        Markdown playbooks (data_parser.md, security_scanner.md)
├── hooks/         Native executables (crypto_sign.py, polyglot_wrapper_cleanLogs.py)
├── mcps/          MCP connection definitions
└── engine_core/   Loader → Language Converter → Adapter → Uniform capability
```

### Action Lifecycle

```
Capability Identity → Capability Contract → Authorization
→ Binary/Typed Representation → Validation → Execution → Result + Lineage
```

---

## 4. Pillar 2 — Universal Memory Weaver (STATE) = The Library

```
universal_memory_weaver/
├── blackboard.json       Live multi-agent scratchpad (system status, active swarms)
├── lineage_tree.json     Persistent audit: store/delete/mutation/swarm/task/repair events
├── vector_nodes/         Rolling metrics, performance history, ASCII telemetry surface
├── memory_store.db       SQLite + FTS5; scopes: system/episodic/semantic/procedural/user
└── config_matrix.json    Zero-touch path abstraction: logical mask → physical runtime path
```

**§8.2 State Authority**: The Memory Engine is the single source of truth for
long-term knowledge (The-Library) and zero-touch paths.

### Memory Engine Interface (weaver_memory_engine.py)

`store` · `recall` · `search` · `list` · `resolve` · `masks` · `set-mask` · `lineage` · `serve`

---

## 5. Pillar 3 — Universal Gateway Server (NETWORK) = TGS

```
universal_gateway_server/
├── stdio_channels/            Named-pipe / response-channel structures
│   ├── INPUT_STREAM_PIPE.fifo
│   ├── OUTPUT_STREAM_PIPE.fifo
│   └── response_*.json
├── proxy_router.py
└── weaver_gateway_pipeline.py
```

### Gateway Pipeline

```
External Frame → JSON-RPC Validation → Queue/Dispatch
→ Memory Search OR Module Adapter → Result → Response Channel → Lineage
```

---

## 6. The Weaver Core (weaver_core.py)

Responsibilities:
1. Bootstrap the three pillar directories.
2. Seed required files.
3. Build the Loom State.
4. Start the Warp Thread integrity monitor.
5. Detect mutation or deletion.
6. Invoke the Weave Loop.
7. Restore known-good content.
8. Maintain the runtime boundary.

### Self-Healing Triad

| Component | Role |
|-----------|------|
| **Loom State** | In-memory cryptographic blueprint: `{relative_path: {hash, content, binary/text}}` |
| **Warp Thread** | Walk tree → recompute SHA-256 → compare Loom State → detect drift |
| **Weave Loop** | DRIFT → Locate Loom Entry → Restore Exact Content → Record Repair |

**Active constraint**: Guardian interval = **2 seconds** (see operational rules table).

---

## 7. Central Coordinator (weaver_coordinator.py)

```
massive task → payload chunks → required skill → ensure skill exists
→ update blackboard → spawn ephemeral workers → parallel execution
→ collect results → write blackboard → write memory + lineage
```

### Ephemeral Workers

1. Receive assigned payload.
2. Load only required skill.
3. Perform assigned operation.
4. Produce result.
5. Write result through Weaver state path.
6. Dissolve.

The worker is NOT the permanent owner of capability or state.

---

## 8. Component Inventory (19 items)

| # | Component |
|---|-----------|
| 1 | weaver_core.py |
| 2 | weaver_coordinator.py |
| 3 | weaver_memory_engine.py |
| 4 | weaver_gateway_pipeline.py |
| 5 | proxy_router.py |
| 6 | weaver_logging_suite.py |
| 7 | weaver_system_extension.py |
| 8 | weaver_perimeter_setup.sh |
| 9 | test_weaver_memory.py |
| 10 | test_runtime_integration.py |
| 11 | integration runner |
| 12 | Loom State |
| 13 | Warp Thread |
| 14 | Weave Loop |
| 15 | Skills |
| 16 | Hooks |
| 17 | MCP definitions |
| 18 | Module Adapter |
| 19 | Polyglot Language Converter |
| 20 | Config Matrix |

**Note**: The core is strictly **3 pillars + 5 functional roles**. The 20-component
taxonomy is stopped. Everything else is a file or module housed within a pillar.

**5 Functional Roles**: Weaver Core · Central Coordinator · Memory Engine · Gateway Pipeline · Logging Suite

---

## 9. Lollipop Manifest and Concealment (§13)

Design concept only (not a pillar):
1. Encrypted sparseimage / virtual volume for sensitive pillars.
2. `.metadata_never_index` plus hidden filesystem treatment.

---

## 10. Nested Weaver Runtime Model

```
Project Root
├── weaver_runtime_A/   (own root, pillars, memory, Loom State, swarm, gateway)
├── weaver_runtime_B/   (own root, pillars, memory, Loom State, swarm, gateway)
└── top_level_coordinator
```

**Rule**: Nested runtimes are isolated black boxes. They **never share a database**.

---

## 11. Zero-Touch Configuration

```
Component → resolve_path("path_001") → Memory/Config Matrix → Actual Runtime Location
```

No hard-coded physical paths anywhere.

---

## 12. Core Invariants

1. Actions, State, and Network remain structurally separated.
2. Executable capability belongs in the Actions pillar.
3. Persistent state belongs in the State pillar.
4. External transport enters through the Network / Gateway boundary.
5. Agents are ephemeral execution shells, not permanent capability containers.
6. Runtime paths resolved through configuration, not hard-coded.
7. The runtime maintains a known-good cryptographic blueprint.
8. Runtime drift is detectable.
9. Detected drift triggers restoration from known-good state.
10. Significant runtime activity is recorded in lineage.
11. Weaver runtimes can be nested and composed.
12. Polyglot implementations adapted behind a common execution contract.
13. Binary representation is an encoding mechanism, not authority.
14. Boundary violations fail closed.
15. Unfinished mechanisms must not be represented as completed implementation.

---

## 13. Operational Rules Table — Live Contract

| Item | Rule / Status |
|------|--------------|
| 20-Component Taxonomy | **Stopped.** Core is strictly 3 pillars + 5 functional roles. |
| 08b Encoding | **Deferred.** JSON + SQLite remain live store. Future binary must round-trip to existing memory rows. |
| GAP_BUFFER | **Deferred.** Future insert optimization, not an architectural pillar. |
| Librarian Algorithm | **Deferred.** FTS5 + `last_lesson` is the permanent live stand-in. No secondary memory engine. |
| Binary Record Grammar | **Deferred.** When 08b is built: One record = One memory row + One lineage event. |
| Cryptographic Attestation | **Scoped down.** SHA-256 in Loom State + lineage hash is the complete bar. |
| Polyglot Compiler | **Deferred.** Foreign code becomes a hook only by passing the standard allowlist. |
| Distributed Network | **Deferred.** Single runtime, single machine, loopback or local socket only. |
| Runtime Federation | **Defined.** Nested runtimes are isolated black boxes with their own root and memory. Never share a database. |
| Self-Healing Benchmark | **Active constraint.** Guardian interval = 2 seconds until local chaos tests measure actual recovery time. |
| Evolutionary Pipeline | **Excluded from core.** Errors flow through lineage and `last_lesson` recall. Five-team factory is out of scope. |

---

## 14. Final Core Definition

> The Weaver Engine is a recursively composable runtime fabric that separates
> executable capabilities, persistent state, and validated transport; materializes
> temporary workers against durable resources; maintains a cryptographic known-good
> runtime blueprint; detects and repairs drift; abstracts physical locations through
> state-backed configuration; adapts heterogeneous implementations behind common
> execution contracts; and records runtime activity as durable lineage.

```
SEPARATE → ABSTRACT → COMPOSE → EXECUTE → RECORD → VERIFY → REPAIR → REUSE
```

**Three immutable pillars**: ACTIONS · STATE · NETWORK  
**Self-healing triad**: LOOM STATE + WARP THREAD + WEAVE LOOP  
**Execution model**: DURABLE CAPABILITIES + DURABLE STATE + VALIDATED NETWORK → EPHEMERAL WORKERS → RESULTS → LINEAGE
