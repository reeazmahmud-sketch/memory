FILE: decisions.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
Architecture Decision Log for The Weaver Engine. Immutable record of why
things are built the way they are.

================================================================================

# DECISIONS — Architecture Decision Log

> Immutable record of why things are built the way they are.

---

## 2026-12-16 — Use git repo as primary durable store

**Decision**: Store all memory in this GitHub repo, not an external DB.
**Reason**: Git survives container teardown; no extra infra needed; version history is free.
**Trade-off**: No real-time vector search; mitigated by agentmemory semantic layer on top.

---

## 2026-12-16 — Add agentmemory as semantic retrieval layer

**Decision**: Install `@agentmemory/mcp` as MCP server in Claude Code settings.
**Reason**: Git keyword search is insufficient for cross-session memory recall. agentmemory provides hybrid BM25+vector+graph search without requiring a separate database.
**Config**: `TGS` — The Gateway Server (agentmemory-mcp) registered in `/root/.claude/settings.json`.

---

## 2026-12-16 — Name the system "The Weaver Engine"

**Decision**: Name the overall agent+memory orchestration system "The Weaver Engine".
**Reason**: User-designated name. The system weaves together short-term, long-term, semantic, and git-based memory with an agent layer.

---

## 2026-12-16 — Defer Ollama local model integration

**Decision**: Ollama integration planned but not yet wired.
**Reason**: Requires a gateway server (API proxy) to route between local Ollama and cloud Claude. The gateway is part of The Weaver Engine roadmap.
**Next step**: Stand up a lightweight gateway (e.g. LiteLLM or custom Express proxy) that routes to both.

---

## 2026-12-16 — Stop hook enforces clean git state

**Decision**: Claude cannot stop until all changes are committed and pushed.
**Reason**: Container is ephemeral; any uncommitted work is lost on teardown.
**Implementation**: `/root/.claude/stop-hook-git-check.sh` exits 2 on dirty state.

---

## 2026-12-22 — No dates or numbers in filenames or folder names

**Decision**: Filenames and folder names are descriptive only. No dates, timestamps, version numbers, or numeric prefixes.
**Reason (dates)**: Dates in filenames become stale and break references. Dates belong in the file header only.
**Reason (numbers)**: Numbers like "08-AGENTS" are the user's personal workspace reference labels — they never appear in actual folder names. Numbers become meaningless when structure changes; descriptive names survive.
**Wrong**: `android-build-fixer-2026-12-22.md`, `08-agents/`, `03-memory/`
**Correct**: `android-build-fixer.md`, `agents/`, `memory/`
**Reported by**: User — 2026-12-22
**Rule enforced in**: CLAUDE.md, memory/FACTS.md

---

## 2026-12-22 — Wrong wake word used in voice assistant

**What went wrong:** Set the default wake word to "zeus" (a Weaver Engine internal agent name) in the voice assistant bot.

**Correct way:** The app is named ALO (আলো, Bengali for "light") — that is the product identity and the wake word must match. Default wake word = "alo". The app says "ALO is ready."

**Why it matters:** The wake word is the user's first interaction with the app every single time. Getting it wrong breaks the entire brand identity — especially for a Bengali-language product. Never default to internal system names (Zeus, LORD, TITANS) for user-facing features.
