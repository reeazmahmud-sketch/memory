# CLAUDE.md

<!-- handoff:learnings:begin -->
## Session Learnings (auto-updated by handoff)

### Implicit Rules
- Dev branch: claude/magical-dirac-ymv599 — never push to main
- Every new file must start with header from memory/file-creation-headers-template.md
- Mistake logging mandatory in memory/decisions.md before moving on
- No dates/versions in filenames — metadata in header only
- No numbers in folder names
- MCP server canonical name: TGS (The Gateway Server)
- minSdk 26, targetSdk 34, Android Go Edition (RealMe RMX3231 API 30)
- GitHub Actions builds APK on every push — artifact name ALO-app-debug
- Stop hook enforces no uncommitted/unpushed files always

### Key Decisions
- Decision: AloWakeWordService uses FOREGROUND_SERVICE_MICROPHONE + START_STICKY — Reason: Android 14 requires microphone foreground type; START_STICKY ensures service restarts if killed.
- Decision: EXTRA_SPEECH_INPUT_MAXIMUM_LENGTH_MILLIS as raw string not constant — Reason: constant is API 33 only; raw string works all API levels.
- Decision: FreeSerifBoldItalic.ttf for icon signature — Reason: Google Fonts URL returned HTML redirect not TTF; system font at /usr/share/fonts/truetype/freefont/ worked reliably.
- Decision: incident doc in memory/incidents/ — Reason: permanent reference for all future agents on what cloud containers can/cannot do for Android deployment.
- Decision: always call list_computer_folders before handing manual work to user — Reason: mistake logged; Desktop Commander may be attached and can run commands autonomously on user Mac.

<!-- handoff:learnings:end -->
