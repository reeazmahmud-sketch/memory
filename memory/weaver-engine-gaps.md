FILE: weaver-engine-gaps.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine v4.0.1
VERSION: 1.0.0
================================================================================

Description:
Gap analysis — what V2.0.1 specifies that our four-pillar v4.0.1 system still
needs to build. V2.0.1 had three pillars; v4.0.1 adds Lollipop as the fourth.
Every item in this document is a concrete component or file from V2.0.1 that
does not yet exist in this repository.

================================================================================

# The Weaver Engine — V2.0.1 → V4.0.1 Gap Analysis

> **Our four pillars** (v4.0.1):
> 1. Gateway / TGS (Universal Gateway Server)
> 2. Universal Modules Weaver
> 3. Universal Memory Weaver / The Library
> 4. Lollipop (fourth pillar — expanded from V2.0.1's §13 concealment concept)

---

## What V2.0.1 Established (Already Covered in v4.0.1)

| V2.0.1 Component | Our v4.0.1 Equivalent |
|-------------------|-----------------------|
| Universal Gateway Server | TGS — agentmemory MCP (`agentmemory-mcp`) registered in settings.json |
| Memory Engine state authority | memory-api-server.py (Flask REST API, 14 endpoints) |
| Universal Memory Weaver / The Library | memory/ files in git + TGS semantic index |
| Ephemeral workers | 55 Memory Bots (memory-bots.py) with Universal Learning Contract |
| Skills (Markdown playbooks) | 02-SKILLS/ on Mac workspace |
| MCP definitions | TGS + agentmemory-mcp globally installed |
| Session memory (T1) | universal-memory-weaver.py (daily log) + handoff plugin + anchor plugin |
| Long-term memory (T2) | memory/ .md files committed to git |
| Semantic memory (T3) | TGS BM25+vector+graph via agentmemory |
| Vault / T4 Binary | memory-api-server.py vault (AES-256-GCM) |
| Zero-touch configuration | env vars only (no hard-coded paths) |

---

## Gaps — What V2.0.1 Has That We Still Need to Build

### Gap 1 — Core State Files (Universal Memory Weaver)

These files are specified by V2.0.1 §4.1 as the core artifacts of the State pillar.
None exist in our repository yet.

| File | Purpose | Priority |
|------|---------|----------|
| `blackboard.json` | Live multi-agent scratchpad — runtime status, active swarms, last swarm output | HIGH |
| `lineage_tree.json` | Persistent audit trail — every store/delete/mutation/task/repair event | HIGH |
| `config_matrix.json` | Zero-touch path resolution — logical mask → physical runtime path | HIGH |
| `vector_nodes/` | Rolling metrics, performance history, ASCII telemetry surface | MEDIUM |
| `memory_store.db` | SQLite + FTS5 long-term store; scopes: system/episodic/semantic/procedural/user | MEDIUM |

**Note on memory_store.db**: V2.0.1 specifies SQLite+FTS5 as the live store. Our
current implementation uses flat .md files in git + agentmemory vector store. These
are compatible approaches — the SQLite store would add structured querying. Operational
rule from V2.0.1: `Librarian Algorithm = Deferred; FTS5 + last_lesson is the live stand-in`.

---

### Gap 2 — Self-Healing Daemon (The Weaver Core)

V2.0.1 §6 specifies the continuous self-healing triad. Nothing like this exists in our repo.

| Component | What it does | File to create |
|-----------|-------------|----------------|
| **Loom State** | In-memory cryptographic blueprint: `{relative_path: {hash, content}}` | `tools/weaver-core.py` |
| **Warp Thread** | Walk tree → recompute SHA-256 → compare Loom State → detect drift | (inside weaver-core.py) |
| **Weave Loop** | DRIFT detected → restore exact content → record repair in lineage | (inside weaver-core.py) |

**Active constraint** (from V2.0.1 operational rules table):
- Guardian interval = **2 seconds** (not 500ms — that was the spec draft)
- SHA-256 in Loom State + lineage hash = complete cryptographic attestation bar
- No unverified signature claims

---

### Gap 3 — Central Coordinator

V2.0.1 §7 specifies the decomposition engine. We have no coordinator yet.

| Component | What it does | File to create |
|-----------|-------------|----------------|
| **weaver_coordinator.py** | Decomposes tasks → resolves skills → spawns ephemeral workers → collects results | `tools/weaver-coordinator.py` |

Coordinator responsibilities:
- Break a massive task into payload chunks
- Ensure required skill exists (forge if missing)
- Update blackboard.json
- Spawn ephemeral workers in parallel
- Collect results → write blackboard + memory_store + lineage_tree

---

### Gap 4 — Logging and Telemetry Suite

V2.0.1 §9 specifies an observability surface.

| Component | What it does | File to create |
|-----------|-------------|----------------|
| **weaver_logging_suite.py** | Harvests blackboard → rolling history → vector_nodes/ → uptime_dashboard.txt | `tools/weaver-logging-suite.py` |

---

### Gap 5 — Gateway Pipeline (formalized)

TGS is registered and running, but we have no formal pipeline file.

| Component | What it does | File to create |
|-----------|-------------|----------------|
| **weaver_gateway_pipeline.py** | JSON-RPC validation → queue/dispatch → memory search OR module adapter → response channel → lineage | `tools/weaver-gateway-pipeline.py` |

---

### Gap 6 — Perimeter Setup Script

V2.0.1 §11 specifies a bootstrap script.

| Component | What it does | File to create |
|-----------|-------------|----------------|
| **weaver_perimeter_setup.sh** | Creates directory tree, FIFO channels, initial config_matrix.json, .metadata_never_index marker | `tools/weaver-perimeter-setup.sh` |

---

### Gap 7 — Polyglot / System Extension (Deferred per V2.0.1)

V2.0.1 §10 specifies a language converter. The operational rules table says:
> `Polyglot Compiler: Deferred. Foreign code becomes a hook only by passing the standard allowlist.`

**No action required yet.** Record here for future build.

---

### Gap 8 — Fourth Pillar: Lollipop (Our Addition Beyond V2.0.1)

V2.0.1 §13 described Lollipop as a concealment *concept* only.
Our v4.0.1 promotes it to a full fourth pillar.

What still needs definition and build:
- Encrypted sparseimage / virtual volume structure for sensitive pillars
- `.metadata_never_index` marker (mention in perimeter setup)
- Integration with T4 Binary Vault (already partially built in memory-api-server.py)
- Full Lollipop pillar spec document

---

## V2.0.1 Operational Rules — Live Constraints for Our Build

These apply to our v4.0.1 system unchanged:

| Rule | Constraint |
|------|-----------|
| 20-Component Taxonomy | Stopped. Core = 3 pillars + 5 functional roles. (Our 4th pillar = Lollipop.) |
| 08b Encoding | Deferred. JSON + SQLite remain live store. |
| GAP_BUFFER | Deferred. Future insert optimization only. |
| Librarian Algorithm | Deferred. FTS5 + `last_lesson` is live stand-in. |
| Binary Record Grammar | Deferred. When built: One record = One memory row + One lineage event. |
| Cryptographic Attestation | SHA-256 in Loom State + lineage hash. No extras. |
| Polyglot Compiler | Deferred. Foreign code → hook via allowlist only. |
| Distributed Network | Deferred. Single runtime, loopback/local socket only. |
| Runtime Federation | Nested runtimes isolated. **Never share a database.** |
| Self-Healing Benchmark | Guardian interval = **2 seconds** (active constraint). |
| Evolutionary Pipeline | Excluded from core. |

---

## Build Priority Order

Based on dependencies and what unblocks the most:

| Phase | Item | Depends on |
|-------|------|-----------|
| **Phase 1** | `blackboard.json` + `lineage_tree.json` + `config_matrix.json` (seed files) | Nothing |
| **Phase 1** | `weaver-perimeter-setup.sh` (bootstraps the directory tree) | Nothing |
| **Phase 2** | `weaver-core.py` (Loom State + Warp Thread + Weave Loop) | Phase 1 files |
| **Phase 2** | `memory_store.db` schema + initial seed | Phase 1 files |
| **Phase 3** | `weaver-coordinator.py` (task decomposition + worker dispatch) | weaver-core.py + blackboard |
| **Phase 3** | `weaver-gateway-pipeline.py` (formalized ingress) | config_matrix |
| **Phase 4** | `weaver-logging-suite.py` (telemetry) | blackboard + vector_nodes/ |
| **Phase 4** | Lollipop pillar spec + implementation | Phase 1-3 complete |

---

## Summary

| Category | Count | Status |
|----------|-------|--------|
| Already built (v4.0.1 equivalents) | 11 | ✓ |
| Missing core state files | 5 | Gap 1 |
| Missing self-healing daemon | 1 file (3 components) | Gap 2 |
| Missing coordinator | 1 file | Gap 3 |
| Missing telemetry suite | 1 file | Gap 4 |
| Missing gateway pipeline | 1 file | Gap 5 |
| Missing perimeter setup | 1 file | Gap 6 |
| Deferred (V2.0.1 rule) | 4 items | Intentional |
| Fourth pillar (Lollipop) | Full spec needed | Our addition |
