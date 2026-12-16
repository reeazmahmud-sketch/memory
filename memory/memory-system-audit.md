FILE: memory-system-audit.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine — Universal Memory Weaver
VERSION: 1.0.0
================================================================================

Description:
Full audit of The Weaver Engine memory system. Two definitive lists:
(1) every entity/item that needs memory, (2) every memory type that needs
to exist. This is the foundation for building the complete memory system.

================================================================================

# The Weaver Engine — Memory System Full Audit

> Date: 2026-12-16  
> Purpose: Stop guessing. This is the complete list of what needs memory and
> what types of memory need to exist. Build from this.

---

## PART 1 — Everything That Needs Memory

These are the entities, agents, systems, and concepts the memory system
must be able to store and retrieve information about.

---

### A. Active Agents (from 08-AGENTS + Mac)

| # | Entity | Status | Priority |
|---|--------|--------|----------|
| 1 | TITANS | Live daemon on Mac (127.0.0.1:8766) | CRITICAL |
| 2 | ZEUS | Working, one surface deployed | HIGH |
| 3 | LORD (Central Coordinator) | Alias only — real code = lord.py in Weaver Engine | HIGH |
| 4 | THE LIBRARIAN | Memory agent — code gone since 2026-11-25 | CRITICAL |
| 5 | CLAUDE sessions | Cloud sessions (this one + all future) | CRITICAL |

### B. Agents in Build (partial code, need production memory)

| # | Entity | What it does |
|---|--------|-------------|
| 6 | AETHERIS | Civilization ecosystem (v11 spine active) |
| 7 | APOLLO | Modular goal-and-tool agent |
| 8 | ARES | Terminal agent (fail-closed, provider-agnostic) |
| 9 | ATHENA | Local conversational AI (browser chat) |
| 10 | CRONUS | Multi-agent software engineering framework |
| 11 | GAIA / RALPS | Security DevOps CLI (Rust, prototype) |
| 12 | HERA | Sentient agent (Weaver-integrated) |
| 13 | JARVIS | Conversational AI assistant (local + cloud) |
| 14 | JINN | Multi-surface agent (CLI/Desktop/Browser/SDK) |
| 15 | LIFE-OS | Life operating system |
| 16 | LOOM | macOS home agent (Swift, Phase 2 done) |
| 17 | ODIN | Orchestration + macOS guardian |
| 18 | RAAL / Aurora | Civilization ecosystem, Aurora Phase 5 done |
| 19 | SOMA | Bengali conversational agent |
| 20 | THEMIS | URT compliance/workspace-integrity guardian |

### C. Blueprint / Planned Agents (need memory design before build)

| # | Entity | What it does |
|---|--------|-------------|
| 21 | HADES | Proactive personal assistant (GOAP) |
| 22 | HERMES | Communication/routing agent (ex-Alaina) |
| 23 | JOLT | LLM post-training framework (PyTorch/DeepSpeed/vLLM) |
| 24 | LEOPARD | Multi-agent security framework |
| 25 | MEDUSA | Gemini-like voice-first agent (MCP) |
| 26 | OWL | DevSecOps agent system (4 specialized sub-agents) |
| 27 | SENTINEL | SRE browser agent |
| 28 | THEA / Ava | General agent |
| 29 | WATCHER / DarkMoon | Autonomous AI pentest platform |
| 30 | AI Agent Lord | Orchestration agent (Weaver Engine planned) |
| 31 | Ollama Gateway | Local model proxy (Weaver Engine planned) |

### D. Sub-agent and Bot Libraries (agent definitions, not workspaces)

| # | Entity | What it is |
|---|--------|-----------|
| 32 | 08a-sub-agents | Sub-agent definition catalog |
| 33 | 08b-bots | Bot definition catalog |
| 34 | 08c-universal-catalog | Cross-system agent catalog |
| 35 | 08d-subsystems | Subsystem definitions |
| 36 | .agents symlink | 4,151-file shared agent library |
| 37 | CHATGPT-CLOUD-WORKSPACE | Codex subagent definition library |
| 38 | CLAUDE-CLOUD-WORKSPACE | Claude Code subagent definition library |
| 39 | OPENCODE-AI-AGENTS | 135 OpenCode agent definitions |
| 40 | TYPHON / The Agency | 283 agent definition files (MIT) |

### E. The Weaver Engine Itself

| # | Entity | Role |
|---|--------|------|
| 41 | Gateway (TGS) | MCP server — semantic memory indexing + retrieval |
| 42 | Modules Weaver | Module orchestration + workspace management |
| 43 | Memory Weaver / The Library | Session + long-term memory ownership |
| 44 | Lollipop | Role not yet defined in memory context |

### F. Users and Identity

| # | Entity | What needs memory |
|---|--------|------------------|
| 45 | The User (reeazmahmud) | Preferences, decisions, recurring patterns, communication style |
| 46 | Agent personas | HERA (sentient), SOMA (Bengali), TITANS (executor) — identity contexts |

### G. Projects and Workspaces

| # | Entity | What needs memory |
|---|--------|------------------|
| 47 | The Weaver Engine v4.0.1 | Project goals, decisions, version state |
| 48 | 08-AGENTS workspace | 40 workspaces, 0 production-ready — survey filed |
| 49 | 02-SKILLS workspace | Skills library on Mac |
| 50 | TOOLS workspace | Tools library |
| 51 | Each of 40 agent workspaces | Per-workspace state, install status, build status |

### H. External Systems and Services

| # | Entity | What needs memory |
|---|--------|------------------|
| 52 | Mac (127.0.0.1:8766) | TITANS running, Library gateway down |
| 53 | GitHub repos | Repo state, branch state, PR state |
| 54 | Claude API | Model IDs, costs, session IDs |
| 55 | iCloud Keychain | Auth credential locations (not values) |
| 56 | Ollama (local) | Model list, availability |
| 57 | ChatGPT / OpenAI | Used by some agents |
| 58 | Gemini | Used by MEDUSA design |

---

## PART 2 — All Memory Types That Must Exist

What we have today is only 5 tiers (T0-T4). That is a storage architecture,
not a memory type taxonomy. The types below are what actually needs to live
inside those tiers.

---

### TIER 1: Session Memory Types (T1 — same day, ephemeral)

| # | Memory Type | What it stores | Owner | Status |
|---|-------------|---------------|-------|--------|
| 1 | **Activity log** | Commands, tasks, file changes, errors per session | Universal Memory Weaver | ACTIVE |
| 2 | **Handoff state** | Full session context — goal, blockers, decisions, next steps | context-auto-handoff plugin | ACTIVE |
| 3 | **Anchor checkpoint** | Branch state, uncommitted files, recent commits | anchor-memory plugin | ACTIVE |
| 4 | **Conversation transcript** | The actual turns of dialogue with the user | NOT STORED | MISSING |
| 5 | **Context window budget** | How much context has been used, what was compacted | NOT STORED | MISSING |

---

### TIER 2: Long-Term Memory Types (T2 — permanent, git-committed)

| # | Memory Type | What it stores | Owner | Status |
|---|-------------|---------------|-------|--------|
| 6 | **Ground truth facts** | Identity, architecture, install dates, canonical names | FACTS.md | ACTIVE |
| 7 | **Architecture decisions** | Why each technical choice was made (ADL) | decisions.md | ACTIVE |
| 8 | **Agent workspace survey** | Per-agent: state, files, production gaps | 08-AGENTS-production-readiness.md | ACTIVE |
| 9 | **Agent state memory** | Current state of each agent (phase, gates open, blockers) | NOT STORED | MISSING |
| 10 | **Agent lifecycle memory** | Created date, last run, last success/failure, version | NOT STORED | MISSING |
| 11 | **Project memory** | High-level goals, vision, milestones per project | NOT STORED | MISSING |
| 12 | **Approval / gate memory** | Which human approvals are pending, which have been given | NOT STORED | MISSING |
| 13 | **Skill memory** | What skills exist, what they do, which agents use them | NOT STORED | MISSING |
| 14 | **Model / provider memory** | Available models, costs, capabilities, which agents use which | NOT STORED | MISSING |
| 15 | **Environment memory** | Container config, installed packages, env vars (non-secret) | NOT STORED | MISSING |
| 16 | **Health / status memory** | Real-time state of services (TITANS up, Library down, etc.) | NOT STORED | MISSING |
| 17 | **Scheduled task memory** | Recurring jobs, crons, their history and outcomes | NOT STORED | MISSING |
| 18 | **Version / history memory** | File and config history queryable by agent/date/topic | NOT STORED | MISSING (git only) |

---

### TIER 3: Semantic Memory Types (T3 — vector+BM25+graph, per-container)

| # | Memory Type | What it stores | Owner | Status |
|---|-------------|---------------|-------|--------|
| 19 | **Semantic working memory** | Key facts indexed for cross-session search | TGS / agentmemory | ACTIVE (ephemeral) |
| 20 | **Episodic memory** | Specific past events with narrative context ("that time X happened") | NOT STORED | MISSING |
| 21 | **Code / solution memory** | Specific code patterns, fixes, indexed for reuse | NOT STORED | MISSING |
| 22 | **Knowledge / research memory** | Research findings, documents, PDFs ingested and indexed | NOT STORED | MISSING |
| 23 | **Error memory** | Structured errors — what failed, why, what fixed it — semantically searchable | Partial (log only) | INCOMPLETE |
| 24 | **Decision memory (queryable)** | ADL entries queryable by agent, date, or topic (not just grep) | NOT STORED | MISSING |
| 25 | **Relationship / graph memory** | How agents relate — dependencies, calls, data flows | NOT STORED | MISSING |
| 26 | **Failure pattern memory** | Repeated failure patterns across sessions | NOT STORED | MISSING |
| 27 | **Inter-agent communication memory** | Messages between agents, their outcomes | NOT STORED | MISSING |
| 28 | **User preference memory** | User's recurring choices, communication style, preferences | NOT STORED | MISSING |

---

### TIER 4: Vault Memory Types (T4 — encrypted, locked, planned)

| # | Memory Type | What it stores | Owner | Status |
|---|-------------|---------------|-------|--------|
| 29 | **Secret / credential memory** | API keys, tokens, passwords, SSH keys | Binary Vault (Flask API — partial) | INCOMPLETE |
| 30 | **Sensitive agent context** | Personally identifiable data, confidential instructions | Vault | MISSING |
| 31 | **Auth token memory** | Active sessions, refresh tokens, expiry | Vault | MISSING |

---

### CROSS-TIER Memory Types (span multiple tiers)

| # | Memory Type | What it stores | Tiers | Status |
|---|-------------|---------------|-------|--------|
| 32 | **Task memory** | Structured task records — started, running, completed, failed, by whom | T1+T2+T3 | INCOMPLETE |
| 33 | **Tool call memory** | Which tools were called, in which order, what they returned | T1+T3 | MISSING |
| 34 | **File change memory** | File edits indexed — what changed, when, by which agent, what was the intent | T1+T2+T3 | PARTIAL |
| 35 | **Performance memory** | Timing, latency, success rates per agent/tool/task | T2+T3 | MISSING |
| 36 | **Checkpoint / resume memory** | Mid-task state so agents can resume after interruption | T1+T2 | PARTIAL |
| 37 | **Goal / objective memory** | High-level goals — what the user is building, what the vision is | T2+T3 | MISSING |
| 38 | **Persona / identity memory** | Agent personas (HERA sentient, SOMA Bengali) — consistent across sessions | T2+T3 | MISSING |
| 39 | **Bengali / multilingual memory** | Language-tagged memory for SOMA and multilingual agents | T2+T3 | MISSING |
| 40 | **Audio / media memory** | Transcriptions and summaries from voice/video agents (MEDUSA, etc.) | T2+T3 | MISSING |

---

## PART 3 — Summary: What We Have vs. What We're Missing

### What is ACTIVE today

```
✓ T0  Context window (implicit)
✓ T1  Session handoff (.handoff/)
✓ T1  Anchor checkpoint (.anchor/)
✓ T1  Daily activity log (universal-memory-weaver.py)
✓ T2  FACTS.md — ground truth
✓ T2  decisions.md — ADL
✓ T2  08-AGENTS survey
✓ T3  TGS semantic store (agentmemory-mcp, ephemeral)
✓     Flask API server (memory-api-server.py — written, not running)
✓     Password generator (3-tier admin auth)
```

### What is MISSING or INCOMPLETE

```
✗ Conversation transcript storage
✗ Context window budget tracking
✗ Agent state memory (per-agent phase, gates, blockers)
✗ Agent lifecycle memory (created, last run, version)
✗ Project memory (goals, milestones, vision)
✗ Approval/gate memory (pending human decisions)
✗ Skill memory (catalog + usage)
✗ Model/provider memory (available models, costs)
✗ Environment memory (config, packages)
✗ Health/status memory (live service states)
✗ Scheduled task memory (crons, history)
✗ Episodic memory (past events with narrative)
✗ Code/solution memory (reusable patterns)
✗ Knowledge/research memory (ingested docs)
✗ Error memory (structured + searchable)
✗ Queryable decision memory (by agent/date/topic)
✗ Relationship/graph memory (inter-agent dependencies)
✗ Failure pattern memory (repeated failure tracking)
✗ Inter-agent communication memory
✗ User preference memory
✗ T4 Binary Vault (credential memory)
✗ Sensitive/PII memory (vault-locked)
✗ Auth token memory
✗ Task memory (fully structured records)
✗ Tool call memory (call sequence + returns)
✗ Performance memory (timing, success rates)
✗ Goal/objective memory (high-level vision)
✗ Persona/identity memory (agent character, consistent)
✗ Multilingual/Bengali memory (tagged)
✗ Audio/media memory (transcriptions)
```

### Count

| Category | Count |
|----------|-------|
| Entities needing memory | 58 |
| Memory types (total) | 40 |
| Memory types ACTIVE | 10 |
| Memory types MISSING or INCOMPLETE | 30 |

---

## PART 4 — Build Priority (Recommended Order)

### Phase 1 — Critical (blocks everything else)

1. **Agent state memory** — every agent build needs to know what phase it's in
2. **Health/status memory** — TITANS is running, Library is down — need a live status store
3. **T4 Binary Vault** — secrets are needed before any agent can connect to external services
4. **Approval/gate memory** — 40 agents have pending rulings, they need a queryable gate store

### Phase 2 — High Value

5. **Task memory** (structured) — the daily log is a flat text file; tasks need structured records
6. **Error memory** (structured + semantic) — errors are logged but not queryable by pattern
7. **Project memory** — each of the 40 agents has a project; we need to track goals and milestones
8. **User preference memory** — the user's recurring choices should not have to be re-taught

### Phase 3 — Semantic Expansion

9. **Episodic memory** — past events with narrative
10. **Knowledge/research memory** — indexed documents and research
11. **Relationship/graph memory** — inter-agent dependency graph
12. **Code/solution memory** — reusable implementation patterns
13. **Failure pattern memory** — cross-session failure tracking

### Phase 4 — Full Agent Support

14. **Persona/identity memory** — agent character, consistent across sessions
15. **Inter-agent communication memory**
16. **Performance memory**
17. **Audio/media memory** (for MEDUSA and voice agents)
18. **Multilingual memory** (for SOMA and Bengali agents)
