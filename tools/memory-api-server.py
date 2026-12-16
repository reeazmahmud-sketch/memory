#!/usr/bin/env python3
"""
FILE: memory-api-server.py
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
REST API server for The Weaver Engine memory system. Exposes all memory tiers
(Session T1, Long-term T2, Semantic T3, Binary Vault T4) as HTTP endpoints.
All agents, sub-agents, and applications use this server to read and write
memories. Admin operations require 3-tier auth (fingerprint → keychain →
passphrase). Agent operations require an API key.

Features:
- POST/GET endpoints for all four memory tiers
- 3-tier admin auth: Touch ID → iCloud Keychain → SHA-256 passphrase
- API key auth for agent-to-agent calls
- AES-256-GCM binary vault for SECRET-class memories
- /health and /status endpoints for diagnostics
- /agents endpoint listing all known agents and their capabilities

Dependencies:
- flask (pip install flask)
- cryptography (pip install cryptography)
- pyobjc (optional, macOS Touch ID)

Usage:
    # Set env vars first (see Configuration section below)
    python3 memory-api-server.py
    python3 memory-api-server.py --port 8767
    python3 memory-api-server.py --host 0.0.0.0 --port 8767

Configuration (environment variables):
    MEMORY_API_PORT          Server port (default: 8767)
    MEMORY_API_HOST          Bind host (default: 127.0.0.1)
    WEAVER_MEMORY_DIR        Absolute path to the memory/ git directory
    UNIVERSAL_MEMORY_ROOT    Absolute path to Universal Memory System log dir
    MEMORY_API_KEY_HASH      SHA-256 hex of the agent API key
    MEMORY_ADMIN_HASH        SHA-256 hex of the admin passphrase
    VAULT_KEY_B64            Base64-encoded 32-byte AES-256 key for the vault

================================================================================
"""

import argparse
import base64
import hashlib
import json
import os
import sys
import time
from datetime import datetime
from pathlib import Path

try:
    from flask import Flask, request, jsonify
except ImportError:
    print("ERROR: flask not installed. Run: pip install flask", file=sys.stderr)
    sys.exit(1)

try:
    from cryptography.hazmat.primitives.ciphers.aead import AESGCM
    VAULT_AVAILABLE = True
except ImportError:
    VAULT_AVAILABLE = False
    print("WARNING: cryptography not installed — vault tier disabled. Run: pip install cryptography")

# ── Configuration (from env, never hardcoded) ────────────────────────────────

def _get_env(key, default=None, required=False):
    val = os.environ.get(key, default)
    if required and not val:
        print(f"ERROR: environment variable {key} is required but not set.", file=sys.stderr)
        sys.exit(1)
    return val

API_PORT          = int(_get_env("MEMORY_API_PORT", "8767"))
API_HOST          = _get_env("MEMORY_API_HOST", "127.0.0.1")
WEAVER_MEMORY_DIR = _get_env("WEAVER_MEMORY_DIR")
UNIVERSAL_ROOT    = _get_env("UNIVERSAL_MEMORY_ROOT", str(Path.home() / "sandbox" / "UNIVERSAL_MEMORY_SYSTEM"))
API_KEY_HASH      = _get_env("MEMORY_API_KEY_HASH")   # SHA-256 hex of agent API key
ADMIN_HASH        = _get_env("MEMORY_ADMIN_HASH")      # SHA-256 hex of admin passphrase
VAULT_KEY_B64     = _get_env("VAULT_KEY_B64")          # base64-encoded 32-byte AES key

VAULT_PATH = Path(UNIVERSAL_ROOT) / ".vault" if UNIVERSAL_ROOT else None

app = Flask(__name__)
START_TIME = time.time()

# ── Auth helpers ──────────────────────────────────────────────────────────────

def _sha256(value: str) -> str:
    return hashlib.sha256(value.encode()).hexdigest()

def _verify_api_key(req) -> bool:
    """Verify agent API key from Authorization header or X-API-Key header."""
    if not API_KEY_HASH:
        return False
    key = req.headers.get("X-API-Key") or req.headers.get("Authorization", "").removeprefix("Bearer ")
    return bool(key) and _sha256(key) == API_KEY_HASH

def _verify_admin_passphrase(passphrase: str) -> bool:
    """Verify admin passphrase (Tier 3 auth fallback)."""
    if not ADMIN_HASH:
        return False
    return _sha256(passphrase) == ADMIN_HASH

def _try_touchid() -> bool:
    """Attempt Touch ID auth (macOS only). Returns True on success."""
    try:
        import LocalAuthentication
        ctx = LocalAuthentication.LAContext.alloc().init()
        ok, _ = ctx.canEvaluatePolicy_error_(
            LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics, None
        )
        if not ok:
            return False
        result = {"success": False}
        def handler(success, error):
            result["success"] = success
        ctx.evaluatePolicy_localizedReason_reply_(
            LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            "Weaver Engine vault access",
            handler,
        )
        return result["success"]
    except Exception:
        return False

def _try_keychain(service: str = "WeaverEngineVault") -> bool:
    """Check macOS Keychain for vault access token."""
    try:
        import subprocess
        result = subprocess.run(
            ["security", "find-generic-password", "-s", service, "-w"],
            capture_output=True, text=True
        )
        return result.returncode == 0 and bool(result.stdout.strip())
    except Exception:
        return False

def _admin_auth(req) -> tuple[bool, str]:
    """
    3-tier admin auth.
    Returns (authorized: bool, method_used: str).
    Checks: Touch ID → iCloud Keychain → passphrase in request body.
    """
    # Tier 1: Touch ID
    if _try_touchid():
        return True, "touchid"
    # Tier 2: Keychain
    if _try_keychain():
        return True, "keychain"
    # Tier 3: Passphrase in request body
    body = req.get_json(silent=True) or {}
    passphrase = body.get("admin_passphrase", "")
    if passphrase and _verify_admin_passphrase(passphrase):
        return True, "passphrase"
    return False, "none"

def _require_agent_auth(f):
    """Decorator: require valid API key."""
    from functools import wraps
    @wraps(f)
    def wrapper(*args, **kwargs):
        if not _verify_api_key(request):
            return jsonify({"error": "unauthorized", "hint": "set X-API-Key header"}), 401
        return f(*args, **kwargs)
    return wrapper

def _require_admin_auth(f):
    """Decorator: require admin auth (3-tier)."""
    from functools import wraps
    @wraps(f)
    def wrapper(*args, **kwargs):
        ok, method = _admin_auth(request)
        if not ok:
            return jsonify({
                "error": "admin_auth_required",
                "hint": "provide admin_passphrase in request body, or use Touch ID / Keychain on macOS"
            }), 403
        return f(*args, **kwargs)
    return wrapper

# ── Vault helpers ─────────────────────────────────────────────────────────────

def _get_vault_key() -> bytes | None:
    if not VAULT_KEY_B64:
        return None
    try:
        return base64.b64decode(VAULT_KEY_B64)
    except Exception:
        return None

def _vault_encrypt(plaintext: str) -> dict:
    key = _get_vault_key()
    if not key or not VAULT_AVAILABLE:
        raise RuntimeError("vault not configured")
    aesgcm = AESGCM(key)
    nonce = os.urandom(12)
    ct = aesgcm.encrypt(nonce, plaintext.encode(), None)
    return {
        "nonce": base64.b64encode(nonce).decode(),
        "ciphertext": base64.b64encode(ct).decode(),
    }

def _vault_decrypt(nonce_b64: str, ct_b64: str) -> str:
    key = _get_vault_key()
    if not key or not VAULT_AVAILABLE:
        raise RuntimeError("vault not configured")
    aesgcm = AESGCM(key)
    nonce = base64.b64decode(nonce_b64)
    ct = base64.b64decode(ct_b64)
    return aesgcm.decrypt(nonce, ct, None).decode()

# ── Utility ───────────────────────────────────────────────────────────────────

def _memory_dir() -> Path | None:
    if WEAVER_MEMORY_DIR:
        return Path(WEAVER_MEMORY_DIR)
    return None

def _now_iso() -> str:
    return datetime.utcnow().isoformat() + "Z"

# ══════════════════════════════════════════════════════════════════════════════
# ENDPOINTS
# ══════════════════════════════════════════════════════════════════════════════

# ── System ────────────────────────────────────────────────────────────────────

@app.get("/health")
def health():
    """Public. Returns server uptime and tier availability."""
    return jsonify({
        "status": "ok",
        "uptime_seconds": round(time.time() - START_TIME, 1),
        "tiers": {
            "T1_session": bool(UNIVERSAL_ROOT and Path(UNIVERSAL_ROOT).exists()),
            "T2_longterm": bool(_memory_dir() and _memory_dir().exists()),
            "T3_semantic": False,   # TGS runs as separate MCP process
            "T4_vault": bool(_get_vault_key() and VAULT_AVAILABLE),
        },
        "auth": {
            "api_key_configured": bool(API_KEY_HASH),
            "admin_passphrase_configured": bool(ADMIN_HASH),
            "vault_key_configured": bool(VAULT_KEY_B64),
        },
        "timestamp": _now_iso(),
    })


@app.get("/status")
@_require_agent_auth
def status():
    """Agent auth. Full system status including file counts and vault path."""
    md = _memory_dir()
    longterm_files = list(md.glob("*.md")) if md and md.exists() else []
    return jsonify({
        "server": "weaver-engine-memory-api",
        "version": "1.0.0",
        "tiers": {
            "T1_session": {
                "active": bool(UNIVERSAL_ROOT),
                "root": UNIVERSAL_ROOT,
            },
            "T2_longterm": {
                "active": bool(md and md.exists()),
                "directory": str(md) if md else None,
                "file_count": len(longterm_files),
                "files": [f.name for f in longterm_files],
            },
            "T3_semantic": {
                "active": False,
                "note": "TGS runs as MCP process — use agentmemory-mcp tools directly",
                "tools": ["memory_save", "memory_smart_search", "memory_recall"],
            },
            "T4_vault": {
                "active": bool(_get_vault_key() and VAULT_AVAILABLE),
                "path": str(VAULT_PATH) if VAULT_PATH else None,
            },
        },
        "timestamp": _now_iso(),
    })


@app.get("/agents")
@_require_agent_auth
def list_agents():
    """Agent auth. Lists all known agents, their roles, and which endpoints they use."""
    return jsonify({
        "agents": [
            {
                "id": "librarian",
                "name": "Librarian (TGS)",
                "role": "Semantic memory indexing and retrieval",
                "status": "active",
                "tier": "T3",
                "endpoints": ["MCP: memory_save", "MCP: memory_smart_search", "MCP: memory_recall"],
                "auth": "MCP (no HTTP auth required)",
            },
            {
                "id": "claude",
                "name": "Claude (primary reasoning engine)",
                "role": "Session orchestration, long-term memory commits",
                "status": "active",
                "tiers": ["T0", "T1", "T2", "T3"],
                "endpoints": ["POST /memory/session/log", "POST /memory/longterm", "POST /memory/semantic/save"],
                "auth": "api_key",
            },
            {
                "id": "anchor_memory",
                "name": "anchor-memory plugin",
                "role": "Session checkpoint on PreCompact hook",
                "status": "active",
                "tier": "T1",
                "endpoints": ["writes .anchor/session-state.md directly (no HTTP)"],
                "auth": "none (local file write)",
            },
            {
                "id": "context_auto_handoff",
                "name": "context-auto-handoff plugin",
                "role": "Session handoff on /handoff-save",
                "status": "active",
                "tier": "T1",
                "endpoints": ["writes .handoff/handoff.md directly (no HTTP)"],
                "auth": "none (local file write)",
            },
            {
                "id": "agent_lord",
                "name": "Agent Lord",
                "role": "Task orchestration, sub-agent routing, memory classification",
                "status": "planned",
                "tiers": ["T1", "T2", "T3"],
                "endpoints": ["all POST endpoints"],
                "auth": "api_key",
            },
            {
                "id": "ollama_gateway",
                "name": "Ollama Gateway",
                "role": "Local model proxy routing between Ollama and Claude",
                "status": "planned",
                "tier": "T3",
                "endpoints": ["POST /memory/semantic/save"],
                "auth": "api_key",
            },
            {
                "id": "titans",
                "name": "TITANS daemon",
                "role": "Live agent daemon on Mac",
                "status": "running (Mac: 127.0.0.1:8766)",
                "note": "Library gateway down since 2026-11-24",
            },
        ],
        "timestamp": _now_iso(),
    })


# ── Tier 1 — Session Memory ───────────────────────────────────────────────────

@app.post("/memory/session/log")
@_require_agent_auth
def session_log():
    """
    Agent auth. Append a log entry to today's session file.

    Body (JSON):
        entry_type  : str  — "command" | "task_started" | "task_completed" |
                             "file_change" | "error" | "note"
        content     : str  — the log message
        status      : str  — (optional) "success" | "error" | "warning"
        agent_id    : str  — (optional) which agent is logging

    Returns:
        {"logged": true, "file": "<path>", "timestamp": "..."}
    """
    body = request.get_json(silent=True) or {}
    entry_type = body.get("entry_type", "note")
    content    = body.get("content", "")
    status     = body.get("status", "info")
    agent_id   = body.get("agent_id", "unknown")

    if not content:
        return jsonify({"error": "content is required"}), 400

    root = Path(UNIVERSAL_ROOT)
    root.mkdir(parents=True, exist_ok=True)
    today = datetime.utcnow().strftime("%Y-%m-%d")
    fname = root / f"memory-{today}.txt"
    ts = datetime.utcnow().strftime("%H:%M:%S")
    line = f"[{ts}][{agent_id}] {entry_type.upper()}: {content}"
    if status and status != "info":
        line += f" [{status}]"

    with open(fname, "a") as f:
        f.write(line + "\n")

    return jsonify({"logged": True, "file": str(fname), "timestamp": _now_iso()})


@app.get("/memory/session/today")
@_require_agent_auth
def session_today():
    """
    Agent auth. Read today's full session log.

    Returns:
        {"date": "YYYY-MM-DD", "content": "<file text>", "exists": bool}
    """
    root = Path(UNIVERSAL_ROOT)
    today = datetime.utcnow().strftime("%Y-%m-%d")
    fname = root / f"memory-{today}.txt"
    if not fname.exists():
        return jsonify({"date": today, "content": "", "exists": False})
    return jsonify({"date": today, "content": fname.read_text(), "exists": True})


@app.get("/memory/session/date/<date>")
@_require_agent_auth
def session_by_date(date: str):
    """
    Agent auth. Read session log for a specific date.
    date param: YYYY-MM-DD

    Returns:
        {"date": "...", "content": "...", "exists": bool}
    """
    root = Path(UNIVERSAL_ROOT)
    fname = root / f"memory-{date}.txt"
    if not fname.exists():
        return jsonify({"date": date, "content": "", "exists": False})
    return jsonify({"date": date, "content": fname.read_text(), "exists": True})


# ── Tier 2 — Long-term Memory (Git) ──────────────────────────────────────────

@app.get("/memory/longterm")
@_require_agent_auth
def longterm_list():
    """
    Agent auth. List all long-term memory files.

    Returns:
        {"files": [{"name": "...", "size_bytes": N, "modified": "..."}]}
    """
    md = _memory_dir()
    if not md or not md.exists():
        return jsonify({"error": "WEAVER_MEMORY_DIR not configured or missing"}), 503
    files = []
    for f in sorted(md.glob("*.md")):
        stat = f.stat()
        files.append({
            "name": f.name,
            "size_bytes": stat.st_size,
            "modified": datetime.utcfromtimestamp(stat.st_mtime).isoformat() + "Z",
        })
    return jsonify({"files": files, "count": len(files)})


@app.get("/memory/longterm/<filename>")
@_require_agent_auth
def longterm_read(filename: str):
    """
    Agent auth. Read a specific long-term memory file.
    filename: e.g. FACTS.md, decisions.md

    Returns:
        {"filename": "...", "content": "...", "size_bytes": N}
    """
    md = _memory_dir()
    if not md:
        return jsonify({"error": "WEAVER_MEMORY_DIR not configured"}), 503
    # Safety: prevent path traversal
    target = (md / filename).resolve()
    if not str(target).startswith(str(md.resolve())):
        return jsonify({"error": "invalid filename"}), 400
    if not target.exists():
        return jsonify({"error": f"{filename} not found"}), 404
    content = target.read_text()
    return jsonify({"filename": filename, "content": content, "size_bytes": len(content)})


@app.post("/memory/longterm")
@_require_agent_auth
def longterm_write():
    """
    Agent auth. Write or append to a long-term memory file.
    NOTE: This writes the file on disk only. The caller must git commit+push
    to make it durable. The stop hook enforces this before session end.

    Body (JSON):
        filename    : str  — target file name (e.g. "decisions.md")
        content     : str  — full file content (replaces file)
        append      : bool — (optional) if true, append instead of replace
        agent_id    : str  — (optional) which agent is writing

    Returns:
        {"written": true, "filename": "...", "bytes": N, "mode": "replace|append"}
    """
    body = request.get_json(silent=True) or {}
    filename = body.get("filename", "")
    content  = body.get("content", "")
    append   = body.get("append", False)
    agent_id = body.get("agent_id", "unknown")

    if not filename or not content:
        return jsonify({"error": "filename and content are required"}), 400

    md = _memory_dir()
    if not md:
        return jsonify({"error": "WEAVER_MEMORY_DIR not configured"}), 503

    target = (md / filename).resolve()
    if not str(target).startswith(str(md.resolve())):
        return jsonify({"error": "invalid filename"}), 400

    mode = "a" if append else "w"
    with open(target, mode) as f:
        f.write(content)

    return jsonify({
        "written": True,
        "filename": filename,
        "bytes": len(content),
        "mode": "append" if append else "replace",
        "note": "file written to disk — git commit+push required for durability",
        "agent_id": agent_id,
        "timestamp": _now_iso(),
    })


# ── Tier 3 — Semantic Memory (TGS proxy hints) ───────────────────────────────

@app.post("/memory/semantic/save")
@_require_agent_auth
def semantic_save():
    """
    Agent auth. Save a memory to TGS semantic store.
    NOTE: TGS runs as an MCP process (agentmemory-mcp). This endpoint
    documents the interface and logs the intent, but actual indexing
    requires the MCP process to be running in the Claude Code session.

    Body (JSON):
        content     : str  — the memory text to index
        tags        : list — (optional) string tags
        agent_id    : str  — (optional) which agent is saving
        tier_hint   : str  — (optional) "facts" | "decision" | "session" | "error"

    Returns:
        {"queued": true, "note": "...", "mcp_tool": "memory_save"}
    """
    body = request.get_json(silent=True) or {}
    content  = body.get("content", "")
    tags     = body.get("tags", [])
    agent_id = body.get("agent_id", "unknown")

    if not content:
        return jsonify({"error": "content is required"}), 400

    # Log to session tier so the intent is recorded even if MCP isn't running
    root = Path(UNIVERSAL_ROOT)
    root.mkdir(parents=True, exist_ok=True)
    today = datetime.utcnow().strftime("%Y-%m-%d")
    fname = root / f"memory-{today}.txt"
    ts = datetime.utcnow().strftime("%H:%M:%S")
    with open(fname, "a") as f:
        f.write(f"[{ts}][{agent_id}] SEMANTIC_SAVE_REQUESTED: {content[:120]}\n")

    return jsonify({
        "queued": True,
        "mcp_tool": "memory_save",
        "note": "To complete: call TGS memory_save() in an active Claude Code session with agentmemory-mcp running",
        "tags": tags,
        "agent_id": agent_id,
        "timestamp": _now_iso(),
    })


@app.get("/memory/semantic/search")
@_require_agent_auth
def semantic_search():
    """
    Agent auth. Semantic search hint endpoint.
    Returns instructions for using TGS search since MCP runs out-of-process.

    Query params:
        q  : str — search query

    Returns:
        {"note": "...", "mcp_tool": "memory_smart_search", "query": "..."}
    """
    q = request.args.get("q", "")
    return jsonify({
        "note": "Semantic search runs through TGS (agentmemory-mcp). Call memory_smart_search() in an active Claude Code session.",
        "mcp_tool": "memory_smart_search",
        "query": q,
        "mcp_server": "TGS",
        "timestamp": _now_iso(),
    })


# ── Tier 4 — Binary Vault (AES-256-GCM) ──────────────────────────────────────

@app.post("/memory/vault/store")
@_require_admin_auth
def vault_store():
    """
    ADMIN AUTH REQUIRED (3-tier: Touch ID → Keychain → passphrase).
    Encrypt and store a SECRET-class memory in the binary vault.

    Body (JSON):
        key             : str  — unique identifier for this secret
        value           : str  — the secret content to encrypt
        admin_passphrase: str  — (Tier 3 auth fallback)

    Returns:
        {"stored": true, "key": "...", "vault_path": "..."}
    """
    if not _get_vault_key() or not VAULT_AVAILABLE:
        return jsonify({
            "error": "vault_not_available",
            "hint": "set VAULT_KEY_B64 env var and install cryptography package"
        }), 503

    body = request.get_json(silent=True) or {}
    secret_key = body.get("key", "")
    value       = body.get("value", "")

    if not secret_key or not value:
        return jsonify({"error": "key and value are required"}), 400

    encrypted = _vault_encrypt(value)
    VAULT_PATH.mkdir(parents=True, exist_ok=True)
    record = {
        "key": secret_key,
        "nonce": encrypted["nonce"],
        "ciphertext": encrypted["ciphertext"],
        "created": _now_iso(),
    }
    vault_file = VAULT_PATH / f"{secret_key}.vault"
    vault_file.write_text(json.dumps(record, indent=2))

    return jsonify({
        "stored": True,
        "key": secret_key,
        "vault_path": str(vault_file),
        "timestamp": _now_iso(),
    })


@app.post("/memory/vault/retrieve")
@_require_admin_auth
def vault_retrieve():
    """
    ADMIN AUTH REQUIRED (3-tier: Touch ID → Keychain → passphrase).
    Decrypt and return a SECRET-class memory from the binary vault.

    Body (JSON):
        key             : str  — identifier of the secret to retrieve
        admin_passphrase: str  — (Tier 3 auth fallback)

    Returns:
        {"key": "...", "value": "<decrypted content>"}
    """
    if not _get_vault_key() or not VAULT_AVAILABLE:
        return jsonify({
            "error": "vault_not_available",
            "hint": "set VAULT_KEY_B64 env var and install cryptography package"
        }), 503

    body = request.get_json(silent=True) or {}
    secret_key = body.get("key", "")

    if not secret_key:
        return jsonify({"error": "key is required"}), 400

    vault_file = VAULT_PATH / f"{secret_key}.vault"
    if not vault_file.exists():
        return jsonify({"error": "not_found", "key": secret_key}), 404

    record = json.loads(vault_file.read_text())
    try:
        value = _vault_decrypt(record["nonce"], record["ciphertext"])
    except Exception as e:
        return jsonify({"error": "decryption_failed", "detail": str(e)}), 500

    return jsonify({"key": secret_key, "value": value, "created": record.get("created")})


@app.get("/memory/vault/list")
@_require_admin_auth
def vault_list():
    """
    ADMIN AUTH REQUIRED. List all keys stored in the binary vault.

    Body (JSON):
        admin_passphrase: str — (Tier 3 auth fallback)

    Returns:
        {"keys": ["key1", "key2", ...], "count": N}
    """
    if not VAULT_PATH or not VAULT_PATH.exists():
        return jsonify({"keys": [], "count": 0})
    keys = [f.stem for f in VAULT_PATH.glob("*.vault")]
    return jsonify({"keys": keys, "count": len(keys)})


@app.delete("/memory/vault/<key>")
@_require_admin_auth
def vault_delete(key: str):
    """
    ADMIN AUTH REQUIRED. Delete a secret from the binary vault.

    Body (JSON):
        admin_passphrase: str — (Tier 3 auth fallback)
    """
    if not VAULT_PATH:
        return jsonify({"error": "vault not configured"}), 503
    vault_file = VAULT_PATH / f"{key}.vault"
    if not vault_file.exists():
        return jsonify({"error": "not_found", "key": key}), 404
    vault_file.unlink()
    return jsonify({"deleted": True, "key": key, "timestamp": _now_iso()})


# ── Error handlers ────────────────────────────────────────────────────────────

@app.errorhandler(404)
def not_found(e):
    return jsonify({"error": "not_found", "hint": "GET /health to see available endpoints"}), 404

@app.errorhandler(405)
def method_not_allowed(e):
    return jsonify({"error": "method_not_allowed"}), 405

@app.errorhandler(500)
def server_error(e):
    return jsonify({"error": "internal_server_error", "detail": str(e)}), 500


# ── Entry point ───────────────────────────────────────────────────────────────

def main():
    p = argparse.ArgumentParser(prog="memory-api-server", description="Weaver Engine Memory API")
    p.add_argument("--host", default=API_HOST)
    p.add_argument("--port", type=int, default=API_PORT)
    p.add_argument("--debug", action="store_true")
    args = p.parse_args()

    print(f"Weaver Engine Memory API starting on {args.host}:{args.port}")
    print(f"  T1 session root : {UNIVERSAL_ROOT}")
    print(f"  T2 memory dir   : {WEAVER_MEMORY_DIR or '(not set)'}")
    print(f"  T3 semantic     : TGS MCP process (external)")
    print(f"  T4 vault        : {'enabled' if _get_vault_key() and VAULT_AVAILABLE else 'disabled'}")
    print(f"  API key auth    : {'configured' if API_KEY_HASH else 'NOT SET — agents cannot authenticate'}")
    print(f"  Admin auth      : {'configured' if ADMIN_HASH else 'NOT SET — vault endpoints blocked'}")

    app.run(host=args.host, port=args.port, debug=args.debug)

if __name__ == "__main__":
    sys.exit(main())
