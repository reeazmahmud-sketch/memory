FILE: agent-registry.md
DATE: 12-24-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine v4.0.1 / Agent Integrity System
VERSION: 1.0.0
================================================================================

Description:
Global registry of all agents in The Weaver Engine Agent Integrity System.
Used by external agents and API callers to discover agent names, roles, and
API intents. This is the canonical source of truth for agent naming — consult
this before creating any new agent to avoid name collisions.

================================================================================

# The Weaver Engine — Agent Registry

## Agent Integrity System

These agents form the command intake and completion verification layer.
They run on every task issued by the admin.

---

### Witness

| Field | Value |
|-------|-------|
| **File** | `memory/agents/witness.md` |
| **Role** | Shadow command listener — independent intake |
| **Runs** | At command intake, in parallel with Lead Agent |
| **API intent** | `POST /agents/witness/intake` |
| **Executes tasks?** | No |
| **Communicates with Lead Agent?** | No — fully independent |

---

### Lead Agent Task Completion Verifier (LATCV)

| Field | Value |
|-------|-------|
| **File** | `memory/agents/lead-agent-task-completion-verifier.md` |
| **Role** | Post-task auditor — compares Witness record vs Lead Agent execution |
| **Runs** | After Lead Agent signals task complete |
| **API intent** | `POST /agents/latcv/verify` |
| **Executes tasks?** | No |
| **Modifies records?** | No — read-only comparison |

---

## Reserved Names (Do Not Reuse)

The following names are taken. Do not create new agents with these names:

| Name | Owner |
|------|-------|
| Witness | Agent Integrity System — shadow listener |
| LATCV | Agent Integrity System — task completion verifier |
| Task Planner | Existing Weaver Engine agent (separate system) |
| Verifier | Existing Weaver Engine agent (separate system) |
| TGS | The Gateway Server — MCP server, not an agent |

---

## Task Flow (How All Three Work Together)

```
Admin issues command
        ↓
  [Witness] ←────────────────────── receives command independently
  [Lead Agent] ←─────────────────── receives same command independently
        │
  Lead Agent executes task
        │
  Lead Agent posts completion record
        │
  [LATCV] reads Witness record + Lead Agent record
        │
  ✓ Match  → "Task complete, all items confirmed"
  ✗ Gap    → "Gap found: [details] — returning to admin"
```

---

## Adding New Agents

Before creating a new agent:
1. Check this registry for name conflicts
2. Add the new agent here before writing its definition file
3. Place the agent file in `memory/agents/`
4. Follow the file header template in `memory/file-creation-headers-template.md`

================================================================================
