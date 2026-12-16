FILE: weaver-engine-memory-flow.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
End-to-end flow of The Weaver Engine memory system. Covers how information
enters the system, how it is saved across all tiers, who owns each feature,
and how retrieval works across sessions.

================================================================================

# The Weaver Engine — Full Memory Flow

---

## 1. The Big Picture

```
Information arrives
        │
        ▼
  ┌─────────────┐
  │   Claude    │  ← the reasoning engine (cloud AI)
  │   (session) │
  └──────┬──────┘
         │ routes to all tiers simultaneously
         ▼
┌────────────────────────────────────────────────────────┐
│  TIER 0  Context Window      (in-turn, seconds)        │
│  TIER 1  Session Files       (same day, hours)         │
│  TIER 2  Git / Long-term     (permanent, forever)      │
│  TIER 3  TGS Semantic Store  (per-container, days)     │
│  TIER 4  Binary Vault        (permanent) ← PLANNED     │
└────────────────────────────────────────────────────────┘
```

Nothing is saved automatically. Each tier has an owner — a specific tool,
agent, plugin, or hook — that is responsible for writing to it and reading
from it. If the owner is not running, that tier is not updated.

---

## 2. Information Intake — What Types Come In

| Type | Example | Who produces it |
|------|---------|----------------|
| User instruction | "integrate this module" | Human |
| File change | edit to memory/FACTS.md | Claude (tool call) |
| Shell command | `git push`, `npm install` | Claude (Bash tool) |
| Decision | "name it TGS" | Human |
| Error | ImportError, test failure | System |
| Survey / document | 08-AGENTS survey | Human (pasted) |
| Session context | previous handoff state | Hook (auto) |

---

## 3. Who Owns What — Responsibility Map

```
┌─────────────────────────────────────────────────────────────────┐
│  OWNER              TIER    TOOL / FILE            STATUS       │
├─────────────────────────────────────────────────────────────────┤
│  anchor-memory      T1      .anchor/session-state.md  ACTIVE   │
│  plugin (63003d0a)          writes on PreCompact hook           │
├─────────────────────────────────────────────────────────────────┤
│  context-auto-      T1      .handoff/handoff.md        ACTIVE   │
│  handoff plugin             .handoff/handoff.json               │
│  (96328962)                 writes on /handoff-save             │
│                             updates CLAUDE.md learnings         │
├─────────────────────────────────────────────────────────────────┤
│  Universal Memory   T1      tools/memory_system_       ACTIVE   │
│  System (Python)            02-14_2026.py              (manual) │
│                             daily .txt log files                │
├─────────────────────────────────────────────────────────────────┤
│  Claude (manual     T2      memory/*.md               ACTIVE    │
│  git commit)                committed Markdown files            │
├─────────────────────────────────────────────────────────────────┤
│  Stop hook          T2      stop-hook-git-check.sh    ACTIVE    │
│                             blocks exit on dirty tree           │
├─────────────────────────────────────────────────────────────────┤
│  TGS / Librarian    T3      agentmemory vector store  ACTIVE    │
│  (@agentmemory/mcp)         memory_save                         │
│                             memory_smart_search                 │
│                             memory_recall                       │
├─────────────────────────────────────────────────────────────────┤
│  Agent Lord         T2+T3   routes tasks to agents    PLANNED   │
│                             enforces memory class               │
├─────────────────────────────────────────────────────────────────┤
│  Ollama Gateway     T3      local model proxy         PLANNED   │
│                             routes Ollama ↔ Claude              │
├─────────────────────────────────────────────────────────────────┤
│  Binary Vault       T4      encrypted store           PLANNED   │
│                             fingerprint/key locked              │
└─────────────────────────────────────────────────────────────────┘
```

---

## 4. Session Lifecycle — Step by Step

### 4a. Session Starts

```
Container boots
       │
       ├─① CLAUDE.md loads as system-reminder
       │     → implicit rules (branch, naming, file header rule)
       │     → key decisions (TGS name, Ollama deferred, etc.)
       │
       ├─② SessionStart hook fires
       │     → reads .handoff/handoff.md
       │     → restores: task goal, blockers, failed approaches,
       │                  modified files, next steps
       │
       ├─③ TGS (agentmemory-mcp) starts serving
       │     → semantic vector store ready for memory_smart_search
       │
       └─④ Universal Memory Weaver auto-reads today's log
             → prints today's session history to Claude's context
             → auto_read_memory_on_startup() fires on import
```

### 4b. During the Session — Information Saves

```
Something happens
       │
       ├─ User gives instruction
       │     → Claude processes it in context window (T0)
       │     → If decision: Claude commits to memory/decisions.md (T2)
       │     → If ground truth: Claude commits to memory/FACTS.md (T2)
       │
       ├─ File is created or modified
       │     → Universal Memory Weaver: log_file_change() writes to daily .txt (T1)
       │     → git add + commit + push → memory/ files persist to GitHub (T2)
       │     → TGS: memory_save() indexes the content semantically (T3)
       │
       ├─ Shell command runs
       │     → Universal Memory Weaver: log_command() writes to daily .txt (T1)
       │
       ├─ Task starts / completes
       │     → Universal Memory Weaver: log_task_started() / log_task_completed() (T1)
       │
       ├─ Error occurs
       │     → Universal Memory Weaver: log_error() writes to daily .txt (T1)
       │
       └─ Context window fills (PreCompact hook fires)
             → anchor-memory writes .anchor/session-state.md (T1)
             → snapshot: branch, uncommitted files, recent commits, resume cue
```

### 4c. Session Ends

```
User finishes / Claude is about to stop
       │
       ├─ /handoff-save fires (or user triggers it)
       │     → context-auto-handoff writes .handoff/handoff.md + .json (T1)
       │     → upserts CLAUDE.md session learnings block (T2)
       │     → archives timestamped copy to .handoff/handoffs/ (T1)
       │
       ├─ Universal Memory Weaver: log_session_end() (T1)
       │
       ├─ All changes must be committed + pushed (T2)
       │
       └─ Stop hook fires (/root/.claude/stop-hook-git-check.sh)
             → checks git status
             → if dirty: blocks exit, forces commit + push
             → if clean: allows container to tear down
                └─ only T2 (GitHub) and T3-state-in-handoff survive teardown
```

---

## 5. Retrieval — How Information Comes Back

### New session, same project

```
Priority order Claude reads on startup:

  1. CLAUDE.md system-reminder    ← rules, naming, decisions (always loaded)
  2. .handoff/handoff.md           ← full context from last session
  3. .anchor/session-state.md      ← last checkpoint state
  4. memory/FACTS.md               ← ground truth (on demand)
  5. TGS memory_smart_search()     ← semantic search across all indexed memories
  6. memory/decisions.md           ← ADL (on demand)
  7. Universal Memory Weaver       ← today's log auto-read on import
```

### Targeted search

| Need | Tool | Tier |
|------|------|------|
| "What did we decide about X?" | grep memory/decisions.md | T2 |
| "What was happening last session?" | read .handoff/handoff.md | T1 |
| "Find anything related to TITANS" | TGS memory_smart_search | T3 |
| "What happened today?" | memory_system.read_memory() | T1 |
| "What is true about TGS?" | read memory/FACTS.md | T2 |

---

## 6. The Four Pillars and Their Memory Roles

```
┌──────────────────────────────────────────────────────────────────┐
│  PILLAR              MEMORY ROLE                                 │
├──────────────────────────────────────────────────────────────────┤
│  Gateway (TGS)       Tier 3 owner — semantic index + retrieval   │
│                      agentmemory-mcp, BM25+vector+graph          │
│                      Tools: memory_save, memory_smart_search,    │
│                             memory_recall                        │
├──────────────────────────────────────────────────────────────────┤
│  Modules Weaver      Tier 2 contributor — module docs, surveys,  │
│                      agent workspace files committed to git      │
│                      (08-AGENTS, SKILLS, TOOLS workspaces)       │
├──────────────────────────────────────────────────────────────────┤
│  Memory Weaver /     Tier 1+2 owner — session handoff, anchor,   │
│  The Library         long-term Markdown files, FACTS, decisions  │
│                      Librarian = TGS + memory/*.md combined      │
│                      NOTE: Library gateway on Mac down           │
│                      since 2026-11-24                            │
├──────────────────────────────────────────────────────────────────┤
│  Lollipop            Role TBD — not yet defined in memory context│
└──────────────────────────────────────────────────────────────────┘
```

---

## 7. What Is NOT Yet Wired

| Feature | Status | Blocker |
|---------|--------|---------|
| Ollama local model gateway | Planned | Needs LiteLLM or Express proxy |
| Binary vault (Tier 4) | Planned | Needs encryption implementation |
| AI Agent Lord | Planned | Needs agent framework decision |
| Library gateway (Mac-side) | Down | Down since 2026-11-24, manual restart needed |
| TGS live tool test | Untested | Needs new session with MCP active to verify |
| Cross-day semantic recall | Partial | TGS is per-container; loses index on teardown |

---

## 8. Summary Table — Full Stack

```
TIER  NAME          OWNER                  WRITES VIA              READS VIA
────  ────────────  ─────────────────────  ──────────────────────  ──────────────────
T0    Context       Claude (implicit)      Any tool call           Automatic
T1    Session       anchor-memory          PreCompact hook         SessionStart hook
                    context-auto-handoff   /handoff-save           /handoff-resume
                    Universal Mem Sys      log_*() functions       read_memory()
T2    Long-term     Claude + stop hook     git commit + push       git read / grep
T3    Semantic      TGS / Librarian        memory_save()           memory_smart_search()
T4    Binary vault  (planned)              (planned)               (planned)
```

---

## See Also

- `memory/memory-architecture-map.md` — visual tier diagrams and component map
- `memory/FACTS.md` — ground truth identity and architecture
- `memory/decisions.md` — why each architectural choice was made
- `memory/universal-memory-weaver-guide.md` — plain English guide to daily log tool
- `memory/universal-memory-weaver-api.md` — API reference for the log tool
