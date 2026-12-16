FILE: weaver-engine-plain-english-guide.md
DATE: 12-16-2026
CREATED BY: Reeaz Mahmud (plain-English overview) / saved by Claude Sonnet 4.6
PROJECT: The Weaver Engine v4.0.1
VERSION: 1.0.0
================================================================================

Description:
Plain-English project guide for The Weaver Engine v4.0.1, authored by Reeaz
Mahmud (12-12-2026). This is the owner's authoritative plain-English description
of what the system is, how it works end-to-end, and what needs to be built next.
When this guide conflicts with other documents, this guide wins.

================================================================================

# THE WEAVER ENGINE (v4.0.1) — PLAIN-ENGLISH PROJECT GUIDE

---

## 1. What Is the Weaver Engine?

The Weaver Engine is a private, self-healing operating environment where many
small, temporary AI helpers work together on your computer to get jobs done
safely without ever messing up your system.

**The core inversion:**
- AI helpers are **temporary ("ephemeral")**. A helper appears for one specific
  job, picks up only the single tool it needs, finishes the job, writes what it
  learned into a shared memory vault, and immediately disappears.
- **Tools and memories stay permanent.** Knowledge and tools live outside the
  helpers in a guarded central system — nothing is ever lost when a helper
  disappears, and every future helper benefits from what previous helpers learned.
- **You stay in total control.** Runs local-first on your MacBook, locks
  sensitive data behind biometric/Touch ID protection, never lets any AI helper
  change important rules or create new agents without your explicit approval.

---

## 2. The Four Building Blocks ("Pillars")

A secure workshop divided into four departments that talk to each other constantly.

### Pillar 1 — The Front Door (Universal Gateway Server — Network)
Every request must pass through this single guarded entrance. It checks that the
request is safe, valid, and allowed before letting it inside.

### Pillar 2 — The Toolbox (Universal Modules Weaver — Actions)
Where all capabilities live, sorted into **43+ numbered folders** (000–40+ plus
Lord). Contains:
- Templates, skills, tools, prompts, rules, LLM settings, tests, and more
- **Lord** — the Master Coordinator who plans work (never writes code or edits
  files directly; strictly a project manager)
- Temporary ephemeral workers who carry out the work

### Pillar 3 — The Library (Universal Memory Weaver — State)
The single source of truth for everything the system knows and remembers. Holds:
- **blackboard** — live shared scratchpad for runtime state
- **lineage** — step-by-step permanent audit log
- Fast searchable database
- **The Library** itself, managed by **The Librarian Agent**
- Every final answer delivered to the user comes directly from here

### Pillar 4 — The Vault Wrapper (Universal Lollipop Manifest — Security & Protection)
Wraps the entire system in an encrypted, invisible container on your Mac.
- When locked: no unencrypted files exposed on drive, Spotlight cannot index them
- Unlocking requires Touch ID or admin approval
- Can be switched off in settings to run visibly
- Integrates with T4 Binary Vault (AES-256-GCM)

---

## 3. End-to-End Flow (What Happens When You Send a Request)

### Step 1 — Knocking at the Front Door (Ingress & Validation)
You send a task. The Front Door (Gateway) catches it first. Converts your
request into a **clean, compact binary packet** and checks for dangerous file
paths or broken formatting.

### Step 2 — Checking Memory & Passing the Safety Gate (Memory-First & Pre-Action Gate)
Before anyone lifts a finger:
1. System checks The Library (Memory) for what it already knows
2. Verifies canonical rules (e.g., the Apple Rule)
3. Every participant passes the **8-point Pre-Action Gate**:
   - Is the request valid?
   - Is the worker staying strictly inside its assigned boundary?
   - Does the required skill exist?
   - Are fewer than 8 workers active in this slice?
   - Does this action require human approval?
   - _(3 more checks)_
4. If **any single check fails** → system stops immediately and logs why. Never
   guesses or bypasses rules.

### Step 3 — Mirror-Before-Dispatch + Lord Planning
The Front Door writes a copy of the request into Memory first
(**"Mirror-Before-Dispatch"**), then hands it to **Lord** (Universal Central
Coordinator).

Lord responsibilities:
- Breaks the big goal into smaller pieces
- Decides which pieces run in parallel vs. in sequence
- Assigns pieces to the Swarm Fabric
- **Never writes code or edits files directly**

### Step 4 — Spawn, Load, Act, Commit, Dissolve (Ephemeral Workers)
For each piece of work:
1. **Spawn** — fresh blank worker appears in memory
2. **Load** — grabs only the one skill it needs from the Toolbox
3. **Act** — executes that single task within strict boundaries
4. **Commit** — writes result to blackboard + records step in lineage
5. **Dissolve** — completely wiped from RAM; nothing left behind

### Step 5 — Self-Healing Triad (Constant Background Watchdog)

| Component | What it does |
|-----------|-------------|
| **Loom State** | SHA-256 cryptographic fingerprint of how every core file should look |
| **Warp Thread** | Scans every **500 milliseconds** — detects drift, breakage, or unauthorized changes |
| **Weave Loop** | If anything goes wrong: isolates problem, restores clean version, writes to log |

### Step 6 — Delivering Your Answer (Verified Output)
Once Lord gathers all worker results and saves the final answer into State
(Memory), the answer is delivered from State back through the Front Door,
stamped with a complete record of every step taken to produce it.

---

## 4. Three Deployment Modes

| Mode | Description |
|------|-------------|
| **Mode A** — Single AI Agent Brain | Give a personal assistant the Weaver Engine as its internal brain |
| **Mode B** — Project Workspace Harness | Wrap an entire software project; coordinator manages a team of workers |
| **Mode C** — Nested Weaver Inside Weaver | Multiple Weaver Engines connected via the same binary protocol |

**Three terminal surfaces**: embedded chat pane · full desktop terminal tab · safe read-only web viewer  
**Floating assistant**: hotkey assistant that sends clean requests to the engine  
**Local + Cloud hybrid**: Ollama/LM Studio by default; cloud APIs only when chosen

---

## 5. Benefits

| Benefit | Mechanism |
|---------|-----------|
| Zero hardcoding | File paths, folder names, model names live in `config_matrix` only |
| No context overload | Workers load one skill at a time, then vanish |
| Total privacy & stealth | Local Mac, encrypted disk image, hidden from Spotlight, Touch ID |
| Automatic recovery | 500ms watchdog detects and restores corrupted state automatically |
| Easy growth | 43+ numbered folders; any new numbered folder (41+) auto-discovered |
| Complete accountability | Every action has a numbered lineage trail; risky actions blocked until approved |

---

## 6. Next Steps (Highest-Impact Improvements)

| # | Task | Detail |
|---|------|--------|
| 1 | **Port core to C++** (Task T-CORE-010) | Gateway packet parser, bitwise checks, binary memory handler (08b + GAP_BUFFER) |
| 2 | **Lock 17 open rulings (R-1 through R-17)** | Most critical: **R-1** — choose single canonical memory database base |
| 3 | **Run Lord model benchmark** (225 trials) | 5 models × 15 tasks × 3 runs; targets: JSON accuracy ≥98%, gate compliance 100% |
| 4 | **Replace aspirational targets with real benchmarks** | Recovery time, Librarian Gate latency (<15ms target), swarm throughput on MacBook M2 |
| 5 | **Automate folder registration (41+ auto-discovery)** | Startup sync scans UNIVERSAL-MODULES-WEAVER, registers new folders in config_matrix with SHA-256 |
| 6 | **Connect Aurora Command Center** | Visual dashboard: approve requests, inspect live blackboard, monitor worker swarms |

---

## Notes for Implementation

- **Warp Thread interval**: 500ms (this guide is authoritative over V2.0.1 operational rules table)
- **Lord**: Universal Central Coordinator. Project manager only. Never writes code or edits files.
- **Librarian Agent**: Manages The Library (Pillar 3). Single source of truth.
- **Mirror-Before-Dispatch**: Gateway MUST write to Memory before dispatching to workers.
- **8-point Pre-Action Gate**: Any single failure = full stop + log. No bypass.
- **Aurora Command Center**: Future visual dashboard. Not in current scope.
- **Task T-CORE-010**: C++ port. Future. Python/Node.js remain live reference.
- **43+ folders**: 000 through 40 + Lord. New folders (41+) auto-discovered at startup.
