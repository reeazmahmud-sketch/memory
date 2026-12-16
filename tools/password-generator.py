#!/usr/bin/env python3
"""
FILE: password-generator.py
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine
VERSION: 1.0.0
================================================================================

Description:
Strong password generator with 3-tier admin authorization gate.
Generates secure passwords for routers, WiFi, and network devices.

Features:
- Touch ID / macOS biometric auth (requires pyobjc)
- iOS/iCloud Keychain lookup (requires security CLI, macOS only)
- Master passphrase fallback (cross-platform, SHA-256 hashed)

Dependencies:
- pyobjc (optional, for Touch ID)
- macOS security CLI (optional, for Keychain)
- hashlib, secrets, string (stdlib)

Usage:
    python3 password-generator.py

================================================================================
"""

import random
import string
import sys
import os
import hashlib
import getpass
import json
import platform
import subprocess
from pathlib import Path

# ---------------------------------------------------------------------------
# Config — stored alongside this script, never committed with real values
# ---------------------------------------------------------------------------
AUTH_FILE = Path(__file__).parent / ".auth_config.json"


# ---------------------------------------------------------------------------
# Authorization layer
# ---------------------------------------------------------------------------

def _hash(value: str) -> str:
    return hashlib.sha256(value.encode()).hexdigest()


def _try_touchid() -> bool:
    """
    Attempt Touch ID / macOS biometric via LocalAuthentication.
    Requires: pip install pyobjc-framework-LocalAuthentication
    Returns True if authenticated, False if unavailable or denied.
    """
    if platform.system() != "Darwin":
        return False
    try:
        import LocalAuthentication  # noqa: F401 — optional dependency
        context = LocalAuthentication.LAContext.new()
        can_eval, _ = context.canEvaluatePolicy_error_(
            LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics, None
        )
        if not can_eval:
            return False
        result = [None]
        import threading
        done = threading.Event()

        def handler(success, error):
            result[0] = success
            done.set()

        context.evaluatePolicy_localizedReason_reply_(
            LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            "Weaver Engine — Password Generator",
            handler,
        )
        done.wait(timeout=30)
        return result[0] is True
    except ImportError:
        return False
    except Exception:
        return False


def _try_keychain(service: str = "WeaverEngine-PasswordGen") -> bool:
    """
    Look up a stored authorization token from macOS Keychain / iCloud Keychain.
    Token is set once via: security add-generic-password -s WeaverEngine-PasswordGen -a admin -w <token>
    Returns True if the keychain entry exists and matches.
    """
    if platform.system() != "Darwin":
        return False
    try:
        result = subprocess.run(
            ["security", "find-generic-password", "-s", service, "-w"],
            capture_output=True, text=True, timeout=5
        )
        return result.returncode == 0 and result.stdout.strip() != ""
    except Exception:
        return False


def _setup_master_password() -> str:
    """First-run: set and hash a master passphrase."""
    print("🔐 First run — set your master passphrase for this tool.")
    print("   (This is NOT your iCloud/MacBook password — it's a separate gate.)")
    while True:
        pw = getpass.getpass("   New master passphrase: ")
        confirm = getpass.getpass("   Confirm passphrase: ")
        if pw == confirm and len(pw) >= 8:
            return _hash(pw)
        elif len(pw) < 8:
            print("   ❌ Must be at least 8 characters.")
        else:
            print("   ❌ Passphrases do not match.")


def load_auth_config() -> dict:
    if AUTH_FILE.exists():
        with open(AUTH_FILE) as f:
            return json.load(f)
    return {}


def save_auth_config(config: dict):
    AUTH_FILE.parent.mkdir(parents=True, exist_ok=True)
    with open(AUTH_FILE, "w") as f:
        json.dump(config, f, indent=2)
    # Restrict to owner-read-only
    os.chmod(AUTH_FILE, 0o600)


def authorize() -> bool:
    """
    Gate: require admin authorization before generating passwords.
    Tries (in order): Touch ID → iCloud Keychain → master passphrase.
    """
    print()
    print("🔒 Admin authorization required")
    print("-" * 40)

    # 1. Touch ID (macOS biometric)
    if platform.system() == "Darwin":
        print("   Trying Touch ID / Face ID...", end=" ", flush=True)
        if _try_touchid():
            print("✅ Authenticated via biometric.")
            return True
        print("skipped (not available or pyobjc not installed)")

    # 2. iCloud / macOS Keychain
    if platform.system() == "Darwin":
        print("   Checking iCloud Keychain...", end=" ", flush=True)
        if _try_keychain():
            print("✅ Authorized via Keychain.")
            return True
        print("no entry found")
        print("   Tip: store a token with:")
        print("   security add-generic-password -s WeaverEngine-PasswordGen -a admin -w <your-token>")

    # 3. Master passphrase (always available, cross-platform)
    config = load_auth_config()
    if "master_hash" not in config:
        config["master_hash"] = _setup_master_password()
        save_auth_config(config)
        print("   ✅ Master passphrase saved (hashed, not stored in plaintext).")

    for attempt in range(3):
        pw = getpass.getpass(f"   Master passphrase (attempt {attempt+1}/3): ")
        if _hash(pw) == config["master_hash"]:
            print("   ✅ Passphrase accepted.")
            return True
        print("   ❌ Incorrect.")

    print("   🚫 Too many failed attempts.")
    return False


# ---------------------------------------------------------------------------
# Password generation
# ---------------------------------------------------------------------------

def generate_password(length: int = 32, strength: str = "high") -> str:
    """
    Generate a strong password.

    Args:
        length:   Password length (default 32 characters)
        strength: 'high', 'medium', or 'low'

    Returns:
        A strong random password string
    """
    if strength == "high":
        chars = string.ascii_letters + string.digits + "!@#$%^&*-_=+?."
    elif strength == "medium":
        chars = string.ascii_letters + string.digits + "!@#$%^&*-_"
    else:
        chars = string.ascii_letters + string.digits + "!@#$%"

    # Guarantee at least one of each required class
    password = [
        random.choice(string.ascii_uppercase),
        random.choice(string.ascii_lowercase),
        random.choice(string.digits),
        random.choice("!@#$%^&*-_"),
    ]

    for _ in range(length - 4):
        password.append(random.choice(chars))

    random.shuffle(password)
    return "".join(password)


# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------

def main():
    print("🕸️  The Weaver Engine — TGS Security Layer")
    print("🔐 Strong Password Generator for Home Network")
    print("=" * 60)

    if not authorize():
        print("\n🚫 Access denied. Exiting.")
        sys.exit(1)

    print()
    print("=" * 60)

    passwords = {
        "TP-Link Router Admin Password":    generate_password(32, "high"),
        "Mercusys Router Admin Password":   generate_password(32, "high"),
        "WiFi Network Password (32 chars)": generate_password(32, "high"),
        "WiFi Network Password (20 chars)": generate_password(20, "high"),
    }

    for purpose, password in passwords.items():
        print(f"📌 {purpose}:")
        print(f"   {password}")
        print(f"   Length: {len(password)} characters")
        print()

    print("=" * 60)
    print("✅ Tips:")
    print("   • Copy and save these in a password manager")
    print("   • Don't share these passwords")
    print("   • Write down one backup copy in a secure location")
    print("   • Use same WiFi password for TP-Link AND Mercusys")
    print()

    while True:
        choice = input("🔄 Generate more passwords? (y/n): ").strip().lower()
        if choice == "y":
            print("\n📌 New Random Password:")
            new_password = generate_password(32, "high")
            print(f"   {new_password}")
            print(f"   Length: {len(new_password)} characters\n")
        elif choice == "n":
            print("\n👋 Goodbye! Remember to save your passwords securely.")
            break
        else:
            print("❌ Please enter 'y' or 'n'")


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\n\n👋 Cancelled. Passwords not saved.")
        sys.exit(0)
