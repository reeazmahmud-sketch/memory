FILE: universal-memory-system-api.md
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
API reference for memory_system_02-14_2026.py. Documents all public functions,
configuration variables, private helpers, log file format, and known issues.

================================================================================

# Universal Memory System — API Reference

> Source: `tools/memory_system_02-14_2026.py`  
> Created by: Gemini AI, 2026-02-14  
> Documented: 2026-12-16  
> Memory tier: Session (Tier 1) — daily flat log files

---

## Module Overview

The Universal Memory System records everything that happens in a Claude Code session to a plain-text file. One file per day. Each new session in the same day gets a numbered block appended to that file.

This is a **write-and-read log**, not a search engine. It is best used for same-day context recovery when a session compacts or restarts.

**File naming pattern**: `{AGENT_NAME}-memory-{YYYY-MM-DD}.txt`  
**Default location**: `~/sandbox/UNIVERSAL_MEMORY_SYSTEM/` or `$UNIVERSAL_MEMORY_ROOT`  
**Agent name**: `kilocode` (default, hardcoded in module)

---

## Import

```python
# Standard import — works only if the filename has no hyphens
import memory_system_02-14_2026  # SYNTAX ERROR — hyphen parsed as minus

# Correct approach: use importlib
import importlib
memory_system = importlib.import_module("memory_system_02-14_2026")
```

> **Known issue**: The filename `memory_system_02-14_2026.py` contains hyphens.
> Python treats hyphens as minus operators, making `import` and `from ... import`
> fail with a SyntaxError. Use `importlib.import_module()` or rename the file
> with underscores: `memory_system_02_14_2026.py`.

**Logger dependency**: The module imports `get_logger` from `logger_02-14_2026`
(also hyphenated). It appends to `sys.path`:
```
<UNIVERSAL_MEMORY_ROOT>/UniversalReusableModules/mod-universal-logging-02-14-2026/src/
```
If this path does not exist, the logger import fails silently and the module uses
Python's built-in `print()` as a fallback.

---

## Configuration

| Variable | Type | Default | Description |
|----------|------|---------|-------------|
| `MEMORY_DIR` | `str` | `~/sandbox/UNIVERSAL_MEMORY_SYSTEM/` | Root directory for log files. Set `$UNIVERSAL_MEMORY_ROOT` env var to override. |
| `AGENT_NAME` | `str` | `"kilocode"` | Prefix used in log filenames. Change in source to match your agent. |

**Override at runtime** (before first function call):
```python
import os
os.environ["UNIVERSAL_MEMORY_ROOT"] = "/your/path/here"
```

---

## Public Functions

### `initialize_session()`

Creates a new session block in today's log file. If the file does not exist, creates it with a header. Auto-called on module import via `_STARTUP_CONTEXT`.

```python
result = memory_system.initialize_session()
# Returns: dict — {"session_number": int, "memory_file": str, "status": "new"|"existing"}
```

**Side effects**: 
- Creates `MEMORY_DIR` if it does not exist.
- Appends a session header block to the daily file.
- Sets module-level `_CURRENT_SESSION_NUMBER`.

---

### `log_command(command, result=None, status="success")`

Records a shell command and its outcome.

```python
memory_system.log_command(
    command="git push origin main",
    result="Branch pushed successfully",  # optional
    status="success"                       # "success" | "error" | "warning"
)
```

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `command` | `str` | Yes | The command that was run |
| `result` | `str` | No | Output or outcome text |
| `status` | `str` | No | "success", "error", or "warning". Default: "success" |

---

### `log_task_started(task_name, description=None)`

Records the beginning of a named task.

```python
memory_system.log_task_started(
    task_name="Deploy to staging",
    description="Building Docker image and pushing to ECR"  # optional
)
```

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `task_name` | `str` | Yes | Short name for the task |
| `description` | `str` | No | Additional context |

---

### `log_task_completed(task_name, outcome=None)`

Records the completion of a named task.

```python
memory_system.log_task_completed(
    task_name="Deploy to staging",
    outcome="Deployment succeeded. Version 1.4.2 live at staging.example.com"
)
```

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `task_name` | `str` | Yes | Must match the name used in `log_task_started` |
| `outcome` | `str` | No | What was accomplished |

---

### `log_file_change(file_path, change_type, description=None)`

Records a file creation, modification, or deletion.

```python
memory_system.log_file_change(
    file_path="memory/FACTS.md",
    change_type="modified",           # "created" | "modified" | "deleted"
    description="Added TGS to architecture section"
)
```

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `file_path` | `str` | Yes | Absolute or relative path |
| `change_type` | `str` | Yes | "created", "modified", or "deleted" |
| `description` | `str` | No | What changed and why |

---

### `log_error(error_message, context=None, stack_trace=None)`

Records an error with optional context.

```python
memory_system.log_error(
    error_message="ImportError: No module named 'logger_02-14_2026'",
    context="Attempting to initialize logging subsystem",
    stack_trace="Traceback (most recent call last):\n  ..."
)
```

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `error_message` | `str` | Yes | The error or exception message |
| `context` | `str` | No | What was being attempted |
| `stack_trace` | `str` | No | Full traceback text |

---

### `log_session_end(summary=None)`

Records the end of the current session block.

```python
memory_system.log_session_end(
    summary="Completed: memory architecture map, API reference. Committed 4 files."
)
```

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `summary` | `str` | No | What was accomplished this session |

---

### `read_memory(date=None)`

Reads the log file for a given date.

```python
# Read today's log
content = memory_system.read_memory()

# Read a specific date
content = memory_system.read_memory(date="2026-12-15")

# Returns: str — full text of the log file, or error message if not found
```

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `date` | `str` | No | "YYYY-MM-DD" format. Defaults to today. |

**Returns**: Full text content of the file as a string, or an error string if the file does not exist.

---

### `auto_read_memory_on_startup()`

Reads and prints today's log on startup. Called automatically on import. Provides last-session context to a newly started session.

```python
# Called automatically — no need to call manually
# To suppress: comment out the call at the bottom of the module
context = memory_system.auto_read_memory_on_startup()
# Returns: dict — {"date": str, "content": str, "sessions_found": int}
```

---

## Private Helpers (reference only — do not call directly)

| Function | Purpose |
|----------|---------|
| `get_today_date()` | Returns today as `"YYYY-MM-DD"` |
| `get_memory_filename()` | Builds filename: `{AGENT_NAME}-memory-{date}.txt` |
| `get_memory_path()` | Returns full absolute path to today's log file |
| `file_exists_for_today()` | Returns `True` if today's log file exists |
| `get_current_session_number()` | Counts existing session blocks in today's file |
| `get_all_sessions_info()` | Returns list of session metadata dicts from today's file |
| `create_session_header()` | Builds the header string for a new session block |
| `create_context_summary()` | Builds a summary string from past sessions in today's file |
| `create_memory_header()` | Builds the top-of-file header for a new log file |
| `log_entry(entry_type, content)` | Low-level write: appends a formatted line to today's file |

---

## Log File Format

```
================================================================================
UNIVERSAL MEMORY SYSTEM - kilocode
Date: 2026-12-16
Created: 2026-12-16 10:00:00
================================================================================

--- SESSION 1 ---
Started: 2026-12-16 10:00:01
Agent: kilocode

[10:00:05] TASK_STARTED: Set up The Weaver Engine
[10:00:06] COMMAND: git status → success
[10:00:10] FILE_CHANGE: memory/FACTS.md → created
[10:01:00] TASK_COMPLETED: Set up The Weaver Engine
  Outcome: TGS wired, FACTS.md and decisions.md created

--- SESSION END ---
Ended: 2026-12-16 10:01:30
Summary: TGS gateway initialized, long-term memory files created.

--- SESSION 2 ---
Started: 2026-12-16 11:00:00
...
```

---

## Usage in The Weaver Engine

This module lives in the **Session Tier (Tier 1)** of The Weaver Engine memory stack:

```
Tier 0 — Context window (in-turn)
Tier 1 — Session files (.handoff, .anchor, daily log) ← THIS MODULE
Tier 2 — Long-term git files (memory/*.md)
Tier 3 — Semantic (TGS / agentmemory vector store)
Tier 4 — Binary vault (planned)
```

Call it at the start of a Claude Code session to have a text record of everything that happens that day. Pair it with TGS (`memory_smart_search`) for cross-day semantic recall.

---

## Known Issues

| Issue | Description | Workaround |
|-------|-------------|-----------|
| Hyphenated filename | `import memory_system_02-14_2026` raises SyntaxError | Use `importlib.import_module()` |
| Hyphenated logger dep | `logger_02-14_2026` has the same issue | Same workaround, or rename files with underscores |
| MEMORY_DIR must exist | Module tries to create it; fails if parent path is missing | Create the parent directory first |
| No cross-day context | `read_memory()` reads one day at a time | Call with explicit `date=` for older logs |
| Agent name hardcoded | `AGENT_NAME = "kilocode"` affects all filenames | Edit the constant at the top of the file |

---

## See Also

- `memory/universal-memory-system-guide.md` — Plain English explanation of what this tool does
- `memory/memory-architecture-map.md` — Full Weaver Engine memory tier diagram
- `memory/FACTS.md` — Where this tool fits in the overall architecture
