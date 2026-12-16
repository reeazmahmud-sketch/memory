FILE: agent-librarian.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
Master reference for all AI agents, sub-agents, bots, and applications
communicating with The Weaver Engine memory system. Covers which endpoint or
MCP tool to call for each operation, how to authenticate, what errors mean,
and which agent owns which feature.

================================================================================

# Agent Librarian — Master Reference

> Read this document first. Every agent operating inside The Weaver Engine
> must know this guide before writing or reading any memory.

---

## 1. Quick Decision Tree — What Do I Call?

```
I want to...
│
├─ Save something that happened THIS SESSION (command, task, error)
│     → POST /memory/session/log  [API key]
│
├─ Save a FACT or DECISION that must survive forever
│     → POST /memory/longterm      [API key]
│     → then: git commit + push (stop hook enforces this)
│
├─ Save something for SEMANTIC SEARCH later
│     → TGS MCP: memory_save()     [MCP, no HTTP]
│     → or: POST /memory/semantic/save [API key, queues intent]
│
├─ Save a SECRET (credential, key, sensitive data)
│     → POST /memory/vault/store   [admin auth required]
│
├─ READ today's session log
│     → GET /memory/session/today  [API key]
│
├─ READ a long-term memory file (FACTS.md, decisions.md, etc.)
│     → GET /memory/longterm/FACTS.md  [API key]
│
├─ SEARCH memories semantically
│     → TGS MCP: memory_smart_search() [MCP, no HTTP]
│
├─ RECALL a specific past memory by ID
│     → TGS MCP: memory_recall()   [MCP, no HTTP]
│
└─ Check if something is wrong
      → GET /health  [public, no auth]
      → GET /status  [API key]
```

---

## 2. Authentication

### For Agents (API Key)

All agent endpoints require an API key. Set it as an HTTP header:

```
X-API-Key: <your-api-key>
```

or as a Bearer token:

```
Authorization: Bearer <your-api-key>
```

The API key is configured by the admin via the `MEMORY_API_KEY_HASH`
environment variable (SHA-256 hash of the key). Never send the raw key to
any log or memory endpoint.

### For Admin Operations (3-Tier Auth)

Vault endpoints require admin authorization. The server attempts auth in order:

| Tier | Method | Platform |
|------|--------|----------|
| 1 | Touch ID / biometric | macOS only |
| 2 | iCloud Keychain (`WeaverEngineVault`) | macOS only |
| 3 | `admin_passphrase` in request body | All platforms |

For agents running cross-platform or in cloud containers, always use Tier 3:

```json
{
  "key": "my-secret",
  "value": "secret content here",
  "admin_passphrase": "<admin passphrase>"
}
```

---

## 3. Full Endpoint Reference

### System Endpoints

#### `GET /health` — Public, no auth

Check if the server is running and which tiers are available.

```
Response 200:
{
  "status": "ok",
  "uptime_seconds": 42.3,
  "tiers": {
    "T1_session": true,
    "T2_longterm": true,
    "T3_semantic": false,
    "T4_vault": false
  },
  "auth": {
    "api_key_configured": true,
    "admin_passphrase_configured": true,
    "vault_key_configured": false
  }
}
```

**Use when:** Agent startup check. If T2 is false, long-term writes will fail.
If T4 is false, vault is not available.

---

#### `GET /status` — API key required

Full system status including file counts and paths.

```
Response 200:
{
  "server": "weaver-engine-memory-api",
  "tiers": { ... detailed tier status ... },
  "timestamp": "2026-12-16T20:00:00Z"
}
```

---

#### `GET /agents` — API key required

Lists all known agents, their roles, status, and which endpoints they use.

```
Response 200:
{
  "agents": [
    {
      "id": "librarian",
      "name": "Librarian (TGS)",
      "role": "Semantic memory indexing and retrieval",
      "status": "active",
      ...
    },
    ...
  ]
}
```

---

### Tier 1 — Session Memory

#### `POST /memory/session/log` — API key required

Append a log entry to today's session file.

```
Request body:
{
  "entry_type": "command",          // command | task_started | task_completed
                                    // file_change | error | note
  "content": "git push succeeded",
  "status": "success",              // success | error | warning | info
  "agent_id": "claude"              // which agent is logging
}

Response 200:
{
  "logged": true,
  "file": "/path/to/memory-2026-12-16.txt",
  "timestamp": "2026-12-16T20:00:00Z"
}
```

**Use when:** Any agent completes a command, starts/finishes a task, changes a file, or hits an error. Log everything — the session log is the audit trail.

---

#### `GET /memory/session/today` — API key required

Read today's full session log.

```
Response 200:
{
  "date": "2026-12-16",
  "content": "[10:00:05][claude] COMMAND: git push ...\n...",
  "exists": true
}
```

---

#### `GET /memory/session/date/<YYYY-MM-DD>` — API key required

Read the session log for a specific past date.

```
GET /memory/session/date/2026-12-15

Response 200:
{
  "date": "2026-12-15",
  "content": "...",
  "exists": true
}
```

---

### Tier 2 — Long-term Memory

#### `GET /memory/longterm` — API key required

List all long-term memory files.

```
Response 200:
{
  "files": [
    {"name": "FACTS.md", "size_bytes": 1024, "modified": "2026-12-16T..."},
    {"name": "decisions.md", "size_bytes": 512, "modified": "..."}
  ],
  "count": 2
}
```

---

#### `GET /memory/longterm/<filename>` — API key required

Read a specific long-term memory file.

```
GET /memory/longterm/FACTS.md

Response 200:
{
  "filename": "FACTS.md",
  "content": "FILE: facts.md\n...",
  "size_bytes": 1024
}
```

**Key files every agent should know:**

| File | Purpose |
|------|---------|
| `FACTS.md` | Ground truth — engine identity, architecture, tiers |
| `decisions.md` | Why each architecture choice was made |
| `memory-architecture-map.md` | Full tier diagram and component map |
| `weaver-engine-memory-flow.md` | End-to-end flow: intake → save → retrieve |
| `agent-librarian.md` | This document |
| `08-AGENTS-production-readiness.md` | Agent workspace survey (Scout, 12-04-2026) |

---

#### `POST /memory/longterm` — API key required

Write or append to a long-term memory file.

```
Request body:
{
  "filename": "decisions.md",
  "content": "## 2026-12-17 — New decision\n...",
  "append": true,          // false = replace entire file
  "agent_id": "claude"
}

Response 200:
{
  "written": true,
  "filename": "decisions.md",
  "bytes": 128,
  "mode": "append",
  "note": "file written to disk — git commit+push required for durability"
}
```

> **CRITICAL:** Writing to disk is not enough. The stop hook blocks Claude
> from exiting until all changes are committed and pushed to GitHub.
> Every agent that writes long-term memory must trigger a git commit+push
> before the session ends, or the data is lost when the container tears down.

---

### Tier 3 — Semantic Memory (TGS / Librarian)

TGS runs as a separate MCP process (agentmemory-mcp). It is not reachable
via HTTP from outside the Claude Code session. Use MCP tools directly.

#### MCP: `memory_save` — via TGS

Save a memory for semantic retrieval.

```
Tool: memory_save
Input: { "content": "The memory text to index", "tags": ["optional", "tags"] }
```

#### MCP: `memory_smart_search` — via TGS

Hybrid BM25 + vector + graph search across all indexed memories.

```
Tool: memory_smart_search
Input: { "query": "what did we decide about TGS naming?" }
Output: list of matching memory entries with scores
```

#### MCP: `memory_recall` — via TGS

Recall a specific memory by ID.

```
Tool: memory_recall
Input: { "id": "<memory-id>" }
```

#### `POST /memory/semantic/save` — API key required (HTTP proxy hint)

For agents that cannot call MCP directly (external apps, bots). Logs the
save intent to the session tier and returns instructions.

```
Request body:
{
  "content": "The memory to index",
  "tags": ["decision", "tgs"],
  "agent_id": "external-bot"
}

Response 200:
{
  "queued": true,
  "mcp_tool": "memory_save",
  "note": "To complete: call TGS memory_save() in an active Claude Code session"
}
```

---

### Tier 4 — Binary Vault (AES-256-GCM)

For SECRET-class data only: credentials, API keys, sensitive agent context.
All vault endpoints require admin auth.

#### `POST /memory/vault/store` — Admin auth required

Encrypt and store a secret.

```
Request body:
{
  "key": "openai-api-key",
  "value": "sk-...",
  "admin_passphrase": "<passphrase>"
}

Response 200:
{
  "stored": true,
  "key": "openai-api-key",
  "vault_path": "/path/.vault/openai-api-key.vault",
  "timestamp": "..."
}
```

---

#### `POST /memory/vault/retrieve` — Admin auth required

Decrypt and return a secret.

```
Request body:
{
  "key": "openai-api-key",
  "admin_passphrase": "<passphrase>"
}

Response 200:
{
  "key": "openai-api-key",
  "value": "sk-...",
  "created": "2026-12-16T..."
}
```

---

#### `GET /memory/vault/list` — Admin auth required

List all secret keys in the vault (keys only, not values).

---

#### `DELETE /memory/vault/<key>` — Admin auth required

Permanently delete a secret from the vault.

---

## 4. Error Reference

| HTTP Code | Error | Meaning | Fix |
|-----------|-------|---------|-----|
| 400 | `content is required` | Missing required field in body | Add the field |
| 400 | `invalid filename` | Path traversal attempt | Use plain filenames only |
| 401 | `unauthorized` | Missing or wrong API key | Set `X-API-Key` header |
| 403 | `admin_auth_required` | Admin-only endpoint | Provide `admin_passphrase` in body |
| 404 | `not_found` | File or vault key doesn't exist | Check filename/key |
| 500 | `decryption_failed` | Wrong vault key or corrupt data | Verify `VAULT_KEY_B64` env var |
| 503 | `vault_not_available` | Vault not configured | Set `VAULT_KEY_B64` and install `cryptography` |
| 503 | `WEAVER_MEMORY_DIR not configured` | Long-term dir missing | Set `WEAVER_MEMORY_DIR` env var |

---

## 5. Agent Responsibility Matrix

| Agent | Tier | Writes To | Reads From | Auth Type | Status |
|-------|------|-----------|------------|-----------|--------|
| Claude (primary) | T0–T3 | All tiers | All tiers | API key + admin | Active |
| anchor-memory plugin | T1 | `.anchor/session-state.md` | — | Local (no HTTP) | Active |
| context-auto-handoff | T1 | `.handoff/handoff.md` | `.handoff/handoff.md` | Local (no HTTP) | Active |
| Universal Memory System | T1 | Daily `.txt` log files | Daily `.txt` log files | Local (no HTTP) | Active |
| TGS / Librarian | T3 | agentmemory vector store | agentmemory vector store | MCP | Active |
| Sub-agents | T1–T3 | `/memory/session/log`, `/memory/longterm` | `/memory/longterm/*`, TGS | API key | Active |
| External apps / bots | T1–T3 | `/memory/session/log`, `/memory/semantic/save` | `/memory/session/today`, `/memory/longterm/*` | API key | Active |
| Agent Lord | T1–T3 | All HTTP endpoints | All HTTP endpoints | API key + admin | Planned |
| Ollama Gateway | T3 | `/memory/semantic/save` | TGS search | API key | Planned |
| Binary Vault admin ops | T4 | `/memory/vault/store` | `/memory/vault/retrieve` | Admin (3-tier) | Active |

---

## 6. What Is Shared vs. What Is Not

```
SHARED across all agents (readable by any agent with API key):
  ✓ memory/FACTS.md
  ✓ memory/decisions.md
  ✓ All memory/*.md long-term files
  ✓ Today's session log
  ✓ TGS semantic search results

PRIVATE (admin auth only):
  ✗ Binary vault contents
  ✗ Admin passphrase hash

EPHEMERAL (lost on container teardown if not committed):
  ⚠ TGS semantic vector store (per-container, not persisted to git)
  ⚠ Session log files (unless committed to git)
  ⚠ .anchor/session-state.md (until committed)
  ⚠ .handoff/handoff.md (until committed)
```

---

## 7. Starting the API Server

```bash
# Minimum required env vars
export WEAVER_MEMORY_DIR="/path/to/memory/repo/memory"
export UNIVERSAL_MEMORY_ROOT="/path/to/universal-memory-system"
export MEMORY_API_KEY_HASH="$(echo -n 'your-api-key' | sha256sum | cut -d' ' -f1)"
export MEMORY_ADMIN_HASH="$(echo -n 'your-admin-passphrase' | sha256sum | cut -d' ' -f1)"

# Optional: vault
export VAULT_KEY_B64="$(python3 -c 'import os,base64; print(base64.b64encode(os.urandom(32)).decode())')"

# Start server
python3 tools/memory-api-server.py --port 8767
```

Default port: **8767** (set via `MEMORY_API_PORT`).
Binds to `127.0.0.1` by default (set via `MEMORY_API_HOST`).

---

## 8. Diagnostics — When Something Goes Wrong

```
Problem: Agent cannot authenticate
  → Check X-API-Key header is set
  → Verify MEMORY_API_KEY_HASH matches SHA-256 of your key
  → GET /health (no auth) to confirm server is running

Problem: Long-term write succeeded but data disappeared
  → git commit + push was not run before container teardown
  → The stop hook only warns — it does not auto-commit
  → Always commit immediately after writing

Problem: Vault returns 503
  → VAULT_KEY_B64 not set, or cryptography package not installed
  → pip install cryptography && set VAULT_KEY_B64

Problem: TGS search returns nothing
  → TGS semantic store is per-container — it resets on teardown
  → If TGS was not running when memory_save() was called, nothing was indexed
  → Long-term fallback: grep memory/*.md for keywords

Problem: Session log is missing
  → UNIVERSAL_MEMORY_ROOT not set or directory does not exist
  → Server auto-creates the directory on first write

Problem: Server not reachable from external agent
  → Default bind is 127.0.0.1 (localhost only)
  → Set MEMORY_API_HOST=0.0.0.0 to expose externally (use a firewall)
```

---

## 9. See Also

| File | Purpose |
|------|---------|
| `memory/weaver-engine-memory-flow.md` | End-to-end flow diagram |
| `memory/memory-architecture-map.md` | Tier stack and component map |
| `memory/FACTS.md` | Ground truth |
| `memory/decisions.md` | Architecture decision log |
| `tools/memory-api-server.py` | The API server source |
| `tools/memory_system_02-14_2026.py` | Session tier log tool |
| `tools/password-generator.py` | Admin auth password generator |
