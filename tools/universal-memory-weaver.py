"""
===============================================================================
FILE: universal-memory-weaver.py
CREATED BY: Gemini (OpenCode AI Assistant)
DATE: 2026-02-14
PROJECT: The Weaver Engine — Universal Memory Weaver
VERSION: 1.0.0
===============================================================================

Description:
Core logic for the Universal Memory System. Provides automated daily memory
management, session tracking, and context awareness for AI agents. It
automatically reads previous context on startup to provide continuous memory
across sessions.

Features:
- Automated Daily Memory File Management (One file per day)
- Session tracking and history parsing
- Automated context summary generation
- Comprehensive action logging (Commands, Tasks, File changes, etc.)
- Integrated standardized logging via UniversalLogger

Dependencies:
- os
- datetime
- typing
- sys
- pathlib
- logger_02-14_2026 (via mod-universal-logging)

Usage:
import importlib
memory = importlib.import_module("universal-memory-weaver")
context = memory.initialize_session("Project initialization")

===============================================================================
"""

import importlib
import os
import sys
from datetime import datetime
from pathlib import Path
from typing import List, Dict

# Import UniversalLogger
# The module filename contains hyphens, which a regular "from ... import ..."
# statement cannot express. importlib accepts arbitrary module names instead.
_LOGGING_MODULE_DIR = (
    Path(__file__).parent.parent.parent
    / "UniversalReusableModules"
    / "mod-universal-logging-02-14-2026"
    / "src"
)
sys.path.append(str(_LOGGING_MODULE_DIR))

try:
    _logger_module = importlib.import_module("logger_02-14_2026")
    get_logger = _logger_module.get_logger
except (ImportError, AttributeError):
    # Fallback when the external logging module is not installed.
    import logging

    logging.basicConfig(level=logging.INFO)

    def get_logger(name: str):
        return logging.getLogger(name)

# Configuration
MEMORY_DIR = os.environ.get("UNIVERSAL_MEMORY_ROOT") or str(Path.home() / "sandbox" / "UNIVERSAL_MEMORY_SYSTEM")
AGENT_NAME = "kilocode"

# Initialize Logger
logger = get_logger("UniversalMemorySystem")

# Global session context
SESSION_CONTEXT = {
    "initialized": False,
    "session_number": 0,
    "previous_sessions": 0,
    "recent_tasks": [],
    "last_activity": None,
    "context_summary": "",
}


def get_today_date() -> str:
    """Get today's date in MM_DD_YYYY format."""
    return datetime.now().strftime("%d_%m_%Y")


def get_memory_filename() -> str:
    """Generate memory filename with current date."""
    return f"{AGENT_NAME}_memory_{get_today_date()}"


def get_memory_path() -> str:
    """Get full path to today's memory file."""
    return os.path.join(MEMORY_DIR, get_memory_filename())


def file_exists_for_today() -> bool:
    """Check if memory file exists for today."""
    return os.path.exists(get_memory_path())


def get_current_session_number() -> int:
    """Get the current session number for today (1-based)."""
    if not file_exists_for_today():
        return 1

    content = read_memory()
    count = content.count("=== [SESSION_")
    return count + 1


def get_all_sessions_info() -> List[Dict]:
    """Extract information about all previous sessions."""
    if not file_exists_for_today():
        return []

    content = read_memory()
    sessions = []
    lines = content.split("\n")

    i = 0
    while i < len(lines):
        if "=== [SESSION_START] ===" in lines[i]:
            session = {"number": 0, "start_time": "", "description": "", "tasks": []}

            for j in range(i + 1, min(i + 20, len(lines))):
                if lines[j].startswith("Session Number:"):
                    session["number"] = lines[j].replace("Session Number:", "").strip()
                elif lines[j].startswith("Start Time:"):
                    session["start_time"] = lines[j].replace("Start Time:", "").strip()
                elif lines[j].startswith("Session Description:"):
                    session["description"] = (
                        lines[j].replace("Session Description:", "").strip()
                    )
                elif "=== [" in lines[j] and "SESSION_" not in lines[j]:
                    break
            sessions.append(session)
        i += 1

    return sessions


def create_session_header() -> str:
    """Create a session header with session number and timestamp."""
    session_num = get_current_session_number()
    timestamp = datetime.now().strftime("%d.%m.%Y %H:%M:%S")

    return f"""
========================================
=== [SESSION_START] ===
Session Number: {session_num}
Date: {get_today_date()}
Start Time: {timestamp}
========================================

"""


def create_context_summary() -> str:
    """Create a summary of previous sessions for context awareness."""
    if not file_exists_for_today():
        return "First session of the day. No previous context."

    content = read_memory()
    tasks = []
    lines = content.split("\n")
    i = 0
    while i < len(lines):
        if "=== [TASK_COMPLETED] ===" in lines[i]:
            task_info = {}
            for j in range(i + 1, min(i + 10, len(lines))):
                if lines[j].startswith("Task:"):
                    task_info["task"] = lines[j].replace("Task:", "").strip()
                elif lines[j].startswith("Result:") and "task" in task_info:
                    task_info["result"] = lines[j].replace("Result:", "").strip()
                    break
                elif lines[j].startswith("---"):
                    break
            if "task" in task_info:
                tasks.append(task_info)
        i += 1

    sessions = get_all_sessions_info()

    summary = f"""
╔══════════════════════════════════════════════════════════════╗
║               🔗 MEMORY CONTEXT SUMMARY                       ║
╚══════════════════════════════════════════════════════════════╝
📅 Date: {get_today_date()}
📊 Sessions Completed: {len(sessions)}
📝 Recent Activity: {len(tasks)} tasks completed

"""

    if sessions:
        summary += "--- SESSION HISTORY ---\n"
        for sess in sessions[-3:]:
            summary += f"  Session {sess['number']}: {sess['description']}\n"
        summary += "\n"

    if tasks:
        summary += "--- RECENT COMPLETED TASKS ---\n"
        for task in tasks[-5:]:
            summary += f"  ✅ {task['task']}\n"
            if "result" in task:
                summary += f"     └─ {task['result']}\n"

    summary += "\n" + "=" * 60 + "\n"
    return summary


def create_memory_header() -> str:
    """Create the memory file header."""
    current_date = datetime.now().strftime("%d.%m.%Y %H:%M:%S")
    return f"""=== {AGENT_NAME.upper()} MEMORY LOG ===
Date: {get_today_date()}
Created: {current_date}
========================================
[This file persists across multiple sessions - content is never deleted]
[Format: kilocode_memory_MM_DD_YYYY]

"""


def log_entry(category: str, content: str) -> None:
    """Append a new entry to the memory file."""
    timestamp = datetime.now().strftime("%d.%m.%Y %H:%M:%S")
    entry = f"""=== [{category.upper()}] ===
Timestamp: {timestamp}
{content}
----------------------------------------

"""
    with open(get_memory_path(), "a") as f:
        f.write(entry)


def log_command(command: str, description: str = "") -> None:
    """Log a shell command to the memory file."""
    content = f"Command: {command}\n"
    if description:
        content += f"Description: {description}\n"
    log_entry("COMMAND", content)


def log_task_started(task_name: str, description: str = "") -> None:
    """Log the start of a task."""
    content = f"Task: {task_name}\n"
    if description:
        content += f"Description: {description}\n"
    log_entry("TASK_STARTED", content)


def log_task_completed(task_name: str, result: str = "") -> None:
    """Log task completion with optional result."""
    content = f"Task: {task_name}\n"
    if result:
        content += f"Result: {result}\n"
    log_entry("TASK_COMPLETED", content)


def log_file_change(action: str, file_path: str, details: str = "") -> None:
    """Log a file system change."""
    content = f"Action: {action}\nFile: {file_path}\n"
    if details:
        content += f"Details: {details}\n"
    log_entry("FILE_CHANGE", content)


def log_error(error: str, context: str = "") -> None:
    """Log an error to memory and the standard logger."""
    content = f"Error: {error}\n"
    if context:
        content += f"Context: {context}\n"
    log_entry("ERROR", content)
    logger.error(f"Logged to memory: {error}")


def log_session_end(summary: str = "") -> None:
    """Log the end of a session."""
    timestamp = datetime.now().strftime("%d.%m.%Y %H:%M:%S")
    content = f"End Time: {timestamp}\n"
    if summary:
        content += f"Session Summary: {summary}\n"
    log_entry("SESSION_END", content)


def initialize_session(description: str = "") -> str:
    """Initialize a new memory session.

    If this is the first session of the day, creates a new memory file.
    Otherwise appends a new session block to the existing day's file and
    returns a context summary of previous sessions.

    Args:
        description: Human-readable description of this session's purpose.

    Returns:
        A context summary string (empty string on first session of the day).
    """
    global SESSION_CONTEXT

    if not file_exists_for_today():
        with open(get_memory_path(), "w") as f:
            f.write(create_memory_header())

        with open(get_memory_path(), "a") as f:
            f.write(create_session_header())
            f.write(f"Session Description: {description}\n\n")

        log_entry("SESSION_INIT", f"First session of {get_today_date()}")
        context = "First session of the day. No previous context."
    else:
        context = create_context_summary()
        with open(get_memory_path(), "a") as f:
            f.write(create_session_header())
            f.write(f"Session Description: {description}\n")
            f.write(f"\n{context}\n")

        log_entry("SESSION_RESUME", f"Session {get_current_session_number()} of {get_today_date()}")

    logger.info(f"Initialized session {get_current_session_number()} for {AGENT_NAME}")
    return context


def read_memory() -> str:
    """Read and return the full content of today's memory file."""
    if file_exists_for_today():
        with open(get_memory_path(), "r") as f:
            return f.read()
    return ""


def auto_read_memory_on_startup() -> dict:
    """Auto-detect and return startup context.

    Called automatically on module import. Returns a dict describing
    whether this is a new day or a resumed session.
    """
    if file_exists_for_today():
        context = create_context_summary()
        sessions = get_all_sessions_info()
        return {
            "status": "resumed",
            "today": get_today_date(),
            "file": get_memory_filename(),
            "path": get_memory_path(),
            "previous_sessions": len(sessions),
            "current_session": get_current_session_number(),
            "context": context,
        }
    else:
        return {
            "status": "new_day",
            "today": get_today_date(),
            "file": get_memory_filename(),
            "path": get_memory_path(),
            "message": "No memory file yet for today.",
        }


# AUTO-INITIALIZE ON IMPORT
_STARTUP_CONTEXT = auto_read_memory_on_startup()

if __name__ == "__main__":
    logger.info(f"📁 Memory File: {_STARTUP_CONTEXT['file']}")
    logger.info(f"📍 Location: {_STARTUP_CONTEXT['path']}")
    logger.info(f"📊 Status: {_STARTUP_CONTEXT['status'].upper()}")

    if _STARTUP_CONTEXT["status"] == "resumed":
        logger.info(f"📋 Previous Sessions: {_STARTUP_CONTEXT['previous_sessions']}")
        logger.info(f"📝 Current Session: {_STARTUP_CONTEXT['current_session']}")
        logger.info(f"\n{_STARTUP_CONTEXT['context']}")

    logger.info("✅ Memory system ready for logging!")
