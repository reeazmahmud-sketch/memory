FILE: memory-architecture-map.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
Full memory architecture map for The Weaver Engine. Covers all five memory
tiers, four pillars, component map, data flow diagram, and session lifecycle.

================================================================================

# The Weaver Engine — Memory Architecture Map

> Version: 2026-12-16  
> Branch: `claude/sleepy-darwin-rutj75`  
> Repo: `reeazmahmud-sketch/memory`

---

## Overview

The Weaver Engine is the memory and agent orchestration system that keeps context alive across Claude Code sessions, containers, and reboots. It is built on four pillars:

```
┌───────────────────────────────────────────────────────────────────┐
│                       THE WEAVER ENGINE                           │
│                                                                   │
│  ┌────────────┐  ┌─────────────────┐  ┌──────────────────────┐   │
│  │  Gateway   │  │ Modules Weaver  │  │  Memory Weaver /     │   │
│  │   (TGS)    │  │                 │  │  The Library         │   │
│  └────────────┘  └─────────────────┘  └──────────────────────┘   │
│                         ┌──────────┐                             │
│                         │ Lollipop │                             │
│                         └──────────┘                             │
└───────────────────────────────────────────────────────────────────┘
```

---

## Memory Tiers — Full Stack

```
┌─────────────────────────────────────────────────────────────────────────────┐
│  TIER 0 — SHORT-TERM (In-Session)                                           │
│  Storage:  Claude context window                                            │
│  Lifetime: Current turn only                                                │
│  Search:   None (direct access)                                             │
│  Notes:    Wiped when context compacts or session ends                      │
└─────────────────────────────────────────────────────────────────────────────┘
              │
              ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  TIER 1 — SESSION (Cross-compaction, same container)                        │
│  Storage:  .handoff/handoff.md + .anchor/session-state.md                  │
│  Lifetime: Until next git commit/push                                       │
│  Search:   None (file read)                                                 │
│  Plugins:  context-auto-handoff (96328962) + anchor-memory (63003d0a)      │
│  Also:     tools/memory_system_02-14_2026.py — flat daily log files        │
│            (one .txt file per day, session blocks appended)                 │
└─────────────────────────────────────────────────────────────────────────────┘
              │
              ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  TIER 2 — LONG-TERM (Durable, survives container teardown)                  │
│  Storage:  memory/ directory in GitHub repo                                 │
│  Lifetime: Permanent (git history)                                          │
│  Search:   Keyword (GitHub search, grep)                                    │
│  Key files:                                                                 │
│    memory/FACTS.md              — persistent ground truth                   │
│    memory/decisions.md          — architecture decision log                 │
│    memory/08-AGENTS-production-readiness.md — agent workspace survey        │
│    memory/universal-memory-system-guide.md  — plain English guide           │
│    memory/universal-memory-system-api.md    — API reference                 │
│    memory/memory-architecture-map.md        — this file                     │
└─────────────────────────────────────────────────────────────────────────────┘
              │
              ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  TIER 3 — SEMANTIC (Vector + BM25 + Graph, per-container)                   │
│  Storage:  agentmemory vector store (in-container)                          │
│  Lifetime: Per-container (not persisted to git)                             │
│  Search:   Hybrid BM25 + vector + graph                                     │
│  Server:   TGS — The Gateway Server                                         │
│  Binary:   agentmemory-mcp (global npm: @agentmemory/mcp v0.9.37)          │
│  Config:   /root/.claude/settings.json → mcpServers.TGS                    │
│  Tools:    memory_save, memory_smart_search, memory_recall                  │
└─────────────────────────────────────────────────────────────────────────────┘
              │
              ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  TIER 4 — BINARY VAULT (Planned)                                            │
│  Storage:  Encrypted, fingerprint/key locked                                │
│  Lifetime: Permanent                                                        │
│  Search:   None (sealed)                                                    │
│  Status:   Roadmap — not yet implemented                                    │
│  Purpose:  SECRET-class data, credentials, sensitive agent context          │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Component Map

### Storage Layer

```
GitHub Repo: reeazmahmud-sketch/memory
│
├── memory/              ← Long-term Tier 2 files (Markdown, committed)
│   ├── FACTS.md         ← Immutable ground truth
│   ├── decisions.md     ← Architecture decision log
│   └── *.md             ← Reference docs, surveys, guides
│
├── tools/               ← Scripts and utilities
│   ├── memory_system_02-14_2026.py  ← Session Tier 1 daily log tool
│   └── password-generator.py        ← 3-tier admin auth tool
│
├── .handoff/            ← Session handoff files (Tier 1)
│   ├── handoff.md
│   ├── handoff.json
│   └── handoffs/        ← Timestamped archive
│
└── .anchor/             ← Session state checkpoint (Tier 1)
    └── session-state.md
```

### Hook Layer

```
Claude Code Lifecycle Hooks
│
├── SessionStart  ── reads .handoff/handoff.md, restores context
├── PreCompact    ── saves anchor before context window compacts
└── Stop          ── /root/.claude/stop-hook-git-check.sh
                     • blocks Claude exit if uncommitted/unpushed files exist
                     • enforces durable state before container teardown
```

### MCP / Gateway Layer

```
Claude Code settings.json
└── mcpServers
    └── TGS (The Gateway Server)
        ├── command: agentmemory-mcp
        ├── binary: /opt/node22/lib/node_modules/@agentmemory/mcp/bin.mjs
        ├── package: @agentmemory/mcp v0.9.37
        └── tools: memory_save, memory_smart_search, memory_recall
```

### Agent Layer

```
Agents (current and planned)
│
├── Librarian         ← TGS / agentmemory — ACTIVE
│   • indexes and retrieves semantic memories
│   • BM25 + vector + graph hybrid search
│
├── Agent Lord        ← PLANNED (not yet wired)
│   • orchestrates sub-agents
│   • routes tasks, enforces memory classification
│
└── Ollama Gateway    ← PLANNED (not yet wired)
    • local model proxy
    • routes between Ollama (local) and Claude (cloud)
    • will wire to Librarian
```

---

## Data Flow

### Writing a Memory

```
Claude session
     │
     ├─ [Short-term] → context window (immediate)
     │
     ├─ [Session] ──→ .handoff/handoff.md (on /handoff-save)
     │             ─→ .anchor/session-state.md (on PreCompact hook)
     │             ─→ daily .txt log (via memory_system_02-14_2026.py)
     │
     ├─ [Long-term] → memory/*.md (git commit + push)
     │
     └─ [Semantic] ─→ TGS memory_save (indexes into agentmemory vector store)
```

### Reading a Memory

```
New Claude session starts
     │
     ├─ 1. SessionStart hook reads .handoff/handoff.md
     │      └─ restores: task, decisions, blockers, implicit rules
     │
     ├─ 2. CLAUDE.md system-reminder loads
     │      └─ restores: naming rules, dev branch, key decisions
     │
     ├─ 3. TGS memory_smart_search (semantic recall)
     │      └─ retrieves: relevant past facts via BM25+vector+graph
     │
     └─ 4. memory/*.md (keyword grep / direct read)
           └─ restores: FACTS, decisions, surveys, guides
```

---

## Universal Memory System Integration

The Universal Memory System (`tools/memory_system_02-14_2026.py`) is a **Tier 1 Session** tool. It writes flat `.txt` log files — one per day — that record every command, task, file change, and error within a session.

```
Relationship to other tiers:

Tier 1 (Session)                    Tier 3 (Semantic / TGS)
─────────────────────               ──────────────────────────────
memory_system_02-14_2026.py         @agentmemory/mcp (TGS)
• Flat .txt files                   • Vector store
• One file per day                  • BM25 + graph
• Human-readable                    • Cross-session semantic search
• Same-day context                  • Per-container (ephemeral)
• initialize_session()              • memory_save()
• log_command()                     • memory_smart_search()
• log_task_started()                • memory_recall()
```

They are **complementary, not competing**:
- Universal Memory System = detailed activity log for the current day
- TGS = semantic retrieval layer for cross-session recall and discovery

---

## Lifecycle: Session Start to Stop

```
1. Container starts
2. SessionStart hook fires
   └─ reads CLAUDE.md system-reminder (naming rules, branch, decisions)
   └─ reads .handoff/handoff.md (previous session context)
3. FACTS.md and decisions.md loaded on demand
4. TGS (agentmemory-mcp) starts serving semantic search
5. Work happens
   └─ memory_system_02-14_2026.py logs commands/tasks
   └─ TGS memory_save indexes key facts
6. PreCompact hook fires before context compaction
   └─ writes .anchor/session-state.md checkpoint
7. /handoff-save fires before session end
   └─ writes .handoff/handoff.md + handoff.json
   └─ updates CLAUDE.md session learnings block
8. Stop hook fires
   └─ stop-hook-git-check.sh blocks exit if dirty working tree
   └─ Claude must commit + push before container teardown
9. Container tears down — only git-committed data survives
```

---

## Security Notes

| Layer | Method | Status |
|-------|--------|--------|
| Git repo access | GitHub session-scoped token | Active |
| Memory files | Plaintext | Active |
| Password generator | 3-tier: Touch ID → iCloud Keychain → SHA-256 passphrase | Active |
| Auth config | tools/.auth_config.json — gitignored | Active |
| Binary vault | Fingerprint / encryption | Planned |
| Agent auth | Per-agent credentials | Planned |

---

## Mac-side Services (External to this Repo)

| Service | Location | Status |
|---------|----------|--------|
| TITANS daemon | 127.0.0.1:8766 (Mac) | Running |
| Library gateway | Mac | Down since 2026-11-24 |
| 08-AGENTS workspace | /Users/reeazmahmud/THE-WEAVER-ENGINE-WORKSPACE/... | 0 production-ready |

> Library gateway being down blocks TITANS Phase 0 exit and all agents needing shared memory.

---

## Related Documents

| File | Purpose |
|------|---------|
| `memory/FACTS.md` | Persistent ground truth (identity, arch, tiers) |
| `memory/decisions.md` | Architecture decision log |
| `memory/universal-memory-system-guide.md` | Plain English guide to the daily log tool |
| `memory/universal-memory-system-api.md` | API reference for memory_system_02-14_2026.py |
| `memory/08-AGENTS-production-readiness.md` | Scout's survey of 40 agent workspaces |
| `tools/memory_system_02-14_2026.py` | Universal Memory System source |
| `tools/password-generator.py` | Admin auth password generator |
