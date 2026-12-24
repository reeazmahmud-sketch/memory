FILE: agent-android-deployment-limits.md
DATE: 12-24-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine v4.0.1 / ALO Android App
VERSION: 1.0.0
================================================================================

Description:
Documents what cloud AI agents (Claude Code Remote) can and cannot do when
building and deploying Android apps. Created after the ALO app build session
where the agent could not push the APK to the user's physical device.

================================================================================

# Agent Android Deployment: What Works, What Doesn't, How to Fix It

## What a Cloud Agent CAN Do

- Write, edit, and commit all Android source code (Kotlin, XML, Gradle)
- Trigger GitHub Actions builds via git push
- Verify build success/failure via `gh run list`
- Read build logs and fix compilation errors automatically
- Resize and generate all mipmap icon sizes using Python/Pillow
- Manage the full git lifecycle (branch, commit, push)

## What a Cloud Agent CANNOT Do (and Why)

### 1. Download APK Artifacts from GitHub Actions
- **Why**: GitHub stores artifact ZIPs on `productionresultssa19.blob.core.windows.net`.
  This host is not in this cloud environment's network allowlist.
- **Error**: `Forbidden (agent proxy: no rule or network setting allows this host)`
- **Fix A**: Allow the host in the cloud environment's network settings.
- **Fix B**: Use Desktop Commander (Remote Control) connected to the user's Mac,
  then run `gh run download` there.

### 2. Push APK to a Physical Android Phone
- **Why**: `adb` (Android Debug Bridge) requires either:
  - A physical USB cable between computer and phone, OR
  - Wireless ADB on the same local network as the phone
  A cloud container in a data centre has neither.
- **Fix**: Connect the user's Mac via Desktop Commander (Remote Control).
  The agent can then run `adb install` on the Mac, which IS on the same
  network/USB as the phone.

### 3. Use Desktop Commander When Not Attached
- **Why**: Remote Control must be actively running on the user's Mac AND
  the folder must be shared in Claude Code settings.
- **Check**: `mcp__claude-code-remote__list_computer_folders` returns
  `{"folders":[],"cannot_be_used":[]}` when not connected.
- **Fix**: On the Mac, open Claude desktop app → Settings → Claude Code →
  Remote Control → share the working folder. Then re-ask the agent.

## The Correct Flow for End-to-End Android Deployment

```
1. Agent writes/edits code  →  git push  →  GitHub Actions builds APK
2. Agent verifies build success via gh run list
3. [REQUIRES MAC CONNECTED] Agent runs on Mac:
      gh run download --repo <repo> --name ALO-app-debug
      adb install -r ~/Downloads/ALO-app-debug/app-debug.apk
```

## Alternative: Manual Steps for the User

If Desktop Commander is not connected, the user runs these two commands
on their own Mac:

```bash
cd ~/Downloads && rm -rf ALO-app-debug 2>/dev/null
gh run download --repo reeazmahmud-sketch/memory --name ALO-app-debug
adb install -r ~/Downloads/ALO-app-debug/app-debug.apk
```

## Action Items to Enable Full Autonomy

| # | Action | Who | One-time? |
|---|--------|-----|-----------|
| 1 | Open Claude desktop app on Mac → Settings → Claude Code → Remote Control → share the Downloads/workspace folder | User | One-time setup |
| 2 | Keep Claude desktop app running on Mac during build sessions | User | Per session |
| 3 | Allow `productionresultssa19.blob.core.windows.net` in cloud environment network settings (optional — Desktop Commander approach is cleaner) | User / org admin | One-time |

## Notes

- Once Remote Control is active, the agent can detect it automatically via
  `list_computer_folders` and proceed without asking the user.
- The agent should always check `list_computer_folders` BEFORE telling the
  user to run commands manually.
- This limitation applies to ALL cloud agent sessions, not just this one.

================================================================================
