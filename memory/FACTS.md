FILE: facts.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
Persistent ground truth for The Weaver Engine. Long-term facts that remain
true across sessions. Each entry is immutable until explicitly superseded.

================================================================================

# FACTS — Persistent Ground Truth

> Long-term facts that remain true across sessions. Each entry is immutable until explicitly superseded.

## Identity

- **Repo**: `reeazmahmud-sketch/memory` on GitHub
- **Branch**: `claude/sleepy-darwin-rutj75`
- **Engine name**: The Weaver Engine
- **Purpose**: Durable memory and agent orchestration layer for Claude Code sessions

## Architecture

- **Storage layer**: This git repo (GitHub) — survives container teardown
- **Semantic layer**: `@agentmemory/mcp` v0.9.37 — hybrid BM25+vector+graph search
- **Hook layer**: context-auto-handoff plugin + anchor-memory plugin
- **MCP server**: `TGS` — The Gateway Server (agentmemory-mcp) registered in `/root/.claude/settings.json`

## Agents & Models

- **Cloud AI**: Claude (via Claude Code) — primary reasoning engine
- **Local AI**: Ollama integration — planned, not yet wired
- **Librarian**: The agentmemory MCP server — indexes, retrieves, and crosslinks memories
- **Agent Lord**: Orchestration agent — coordinates sub-agents (planned)

## Memory Tiers

| Tier | Storage | Lifetime | Search |
|------|---------|----------|--------|
| Short-term | Context window | Current session | — |
| Session | `.handoff/handoff.md` + `.anchor/session-state.md` | Until committed | — |
| Long-term | `memory/` files in git | Permanent | Keyword |
| Semantic | agentmemory vector store | Per-container | BM25+vector+graph |

## Security

- Git repo access: GitHub token (session-scoped)
- Memory encryption: plaintext (fingerprint/binary lock — planned)
- Stop hook enforces no uncommitted/unpushed state before Claude exits

## File Naming Rules

- **NEVER** put a date, timestamp, or version number in a filename
- All metadata (date, version, author) goes in the file header only
- Filenames are descriptive names only: `android-build-fixer.md`, `facts.md`, `build-config.gradle`
- This rule applies to every file created in this project, forever

## Installed on

- Date: 2026-12-16
- Container: Claude Code cloud (ephemeral)
- Node: v22, npm global install of `@agentmemory/mcp`
