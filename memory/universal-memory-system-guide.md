FILE: universal-memory-system-guide.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
Plain English guide to the Universal Memory System (memory_system_02-14_2026.py).
Explains what it is, why it exists, how it works, and how it fits into the
Weaver Engine memory tier stack.

================================================================================

# Universal Memory System — Plain English Guide

**File:** memory_system_02-14_2026.py  
**Created by:** Gemini (OpenCode AI Assistant)  
**Date:** 2026-02-14  
**Version:** 1.0.0  
**Part of:** The Weaver Engine — Memory Layer

---

## What is this?

The Universal Memory System is the part of The Weaver Engine that gives AI agents a continuous memory across multiple sessions in the same day. Without it, every time an AI agent starts a new conversation or task, it starts completely fresh — it has no idea what it did an hour ago, what tasks it finished, or what errors it ran into. This module fixes that.

Think of it like a notepad that an AI agent keeps open all day. Every time it starts a new conversation, it reads the notepad to catch up. Every time it does something, it writes it down. When the day ends, it starts a fresh page the next morning.

---

## Why does it exist?

AI agents run in sessions. A "session" is one continuous conversation or task run. The problem is that sessions end — the agent stops, restarts, the user opens a new chat — and the agent loses everything it knew.

The Universal Memory System solves this by writing a log file to disk that persists between sessions. The file is tied to a single day (one file per day), so context stays fresh and relevant without piling up forever.

This is different from the TGS (The Gateway Server / agentmemory MCP), which does semantic search across all memories. The Universal Memory System is a **simpler, flat daily log** — structured text, easy to read, appended to throughout the day.

---

## How does it work?

### One file per day

Every day gets its own file, named like:

```
kilocode_memory_14_02_2026
```

The file is stored in a folder defined by the `UNIVERSAL_MEMORY_ROOT` environment variable, or falls back to `~/sandbox/UNIVERSAL_MEMORY_SYSTEM/` if that variable is not set.

### Sessions within the day

Within a single day's file, each session gets a clearly marked section:

```
=== [SESSION_START] ===
Session Number: 3
Date: 14_02_2026
Start Time: 14.02.2026 14:33:12
```

When a new session starts, it reads all previous sessions from today's file and generates a plain-text summary — "here is what happened before you." That summary is returned to the agent (or any code that called `initialize_session()`) so it can pick up where it left off.

### What gets logged

The system logs five categories of events:

| Category | What it records |
|---|---|
| `COMMAND` | Shell commands run by the agent |
| `TASK_STARTED` | When a task begins |
| `TASK_COMPLETED` | When a task finishes, with the result |
| `FILE_CHANGE` | Files created, modified, or deleted |
| `ERROR` | Any errors, with context |
| `SESSION_END` | End of a session, with a summary |

Each log entry has a timestamp and is separated by a dashed line, making the file human-readable as well as machine-parseable.

### Auto-startup

When the module is imported (even just `import memory_system`), it immediately checks whether a file exists for today. If it does, it reads the previous sessions and prepares a context summary. The agent gets this context automatically — no manual call needed.

---

## How to use it

### Starting a session

```python
from memory_system_02-14_2026 import initialize_session

context = initialize_session("Working on the Weaver Engine gateway setup")
print(context)  # Shows what happened in earlier sessions today
```

### Logging work

```python
from memory_system_02-14_2026 import (
    log_task_started, log_task_completed,
    log_command, log_file_change, log_error
)

log_task_started("Install agentmemory MCP", "Setting up TGS gateway server")
log_command("npm install -g @agentmemory/mcp")
log_file_change("created", "/root/.claude/settings.json", "Registered TGS MCP server")
log_task_completed("Install agentmemory MCP", "Installed v0.9.37, binary verified")
```

### Ending a session

```python
from memory_system_02-14_2026 import log_session_end

log_session_end("Completed TGS setup, all files committed and pushed")
```

### Reading everything

```python
from memory_system_02-14_2026 import read_memory

full_log = read_memory()
print(full_log)
```

---

## Configuration

| Setting | How to set it | Default |
|---|---|---|
| Memory file directory | `export UNIVERSAL_MEMORY_ROOT=/your/path` | `~/sandbox/UNIVERSAL_MEMORY_SYSTEM/` |
| Agent name (in filenames) | Edit `AGENT_NAME` in the source | `kilocode` |

---

## Where it fits in The Weaver Engine

```
The Weaver Engine
├── TGS (The Gateway Server)       ← semantic search across ALL memories
├── Universal Memory System        ← flat daily log, session-to-session context
├── memory/FACTS.md                ← permanent ground truth (never changes)
├── memory/decisions.md            ← architecture decisions log
└── .anchor/session-state.md      ← auto-updated per session by anchor-memory plugin
```

The Universal Memory System sits in the **Session tier** of the memory architecture. It is not a replacement for TGS — it is a faster, simpler layer that gives agents a quick "what happened today" without requiring a semantic search query.

---

## Known issues

### Hyphenated module name

The file is named `memory_system_02-14_2026.py` and the logger dependency is `logger_02-14_2026.py`. Python module names with hyphens cannot be imported using the standard `from X import Y` syntax (Python treats the hyphen as a minus operator). To import this module, use `importlib`:

```python
import importlib
memory_mod = importlib.import_module("memory_system_02-14_2026")
memory_mod.initialize_session("My session")
```

Or rename the file to use underscores: `memory_system_02_14_2026.py`.

### MEMORY_DIR must exist

The directory at `UNIVERSAL_MEMORY_ROOT` (or the default path) must exist before the module is imported. The module does not create it automatically. If it does not exist, `log_entry()` will raise a `FileNotFoundError`.

### No cross-day context

Each day's file is independent. The context summary only covers sessions within the current day. For longer-term memory across days, use TGS (`memory_smart_search`).

---

## File format example

```
=== KILOCODE MEMORY LOG ===
Date: 14_02_2026
Created: 14.02.2026 09:00:00
========================================
[This file persists across multiple sessions - content is never deleted]

========================================
=== [SESSION_START] ===
Session Number: 1
Date: 14_02_2026
Start Time: 14.02.2026 09:00:00
========================================

Session Description: Morning setup

=== [TASK_STARTED] ===
Timestamp: 14.02.2026 09:01:00
Task: Install TGS
Description: Setting up agentmemory MCP
----------------------------------------

=== [TASK_COMPLETED] ===
Timestamp: 14.02.2026 09:05:00
Task: Install TGS
Result: Installed v0.9.37, binary verified at agentmemory-mcp
----------------------------------------

=== [SESSION_END] ===
Timestamp: 14.02.2026 09:30:00
Session Summary: TGS installed and registered
----------------------------------------
```
