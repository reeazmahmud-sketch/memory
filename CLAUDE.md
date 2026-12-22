# CLAUDE.md

<!-- handoff:learnings:begin -->
## Session Learnings (auto-updated by handoff)

### Implicit Rules
- File creation rule: every new file MUST start with the correct header from memory/file-creation-headers-template.md before any content. Regular files use the Regular File Header; Python CLI tools use the Python CLI Script Template. Lowercase filenames, no dates in filenames, version as MAJOR.MINOR.PATCH. Do not hardcode paths, model names, usernames, or port numbers.
- MISTAKE LOGGING — MANDATORY: Any time a mistake is caught and corrected, immediately add an entry to memory/decisions.md BEFORE moving on. Format: what went wrong, correct way, why it matters. Commit and push right after. This applies to all agents, all sessions, no exceptions. The library grows smarter with every mistake recorded.
- FILE NAMING — ABSOLUTE RULE: NEVER put a date, timestamp, or version number in a filename. No exceptions. All metadata (date created, version, author, description) belongs ONLY inside the file header at the top of the file. Filename = the name only (e.g. android-build-fixer.md, facts.md, build-config.gradle).
- FOLDER NAMING — ABSOLUTE RULE: NEVER use numbers in folder or subfolder names. Numbers like "08-AGENTS" are for the user's personal reference only and must never appear in actual folder names in the codebase or agent workspace. Each folder is named by what it IS, not a number (e.g. "agents/" not "08-agents/", "memory/" not "03-memory/"). If a structure changes later, a name survives — a number becomes meaningless.
- Dev branch: claude/sleepy-darwin-rutj75 — all commits go here, never main.
- MCP server canonical name: TGS (The Gateway Server) — never 'agentmemory' or 'gateway-server'.
- agentmemory-mcp globally installed at /opt/node22/lib/node_modules/@agentmemory/mcp.
- Stop hook enforces no uncommitted/unpushed files — always git add + commit + push before session end.
- tools/.auth_config.json is gitignored — never commit the hashed master passphrase.
- The Weaver Engine four pillars: Gateway, Modules Weaver, Memory Weaver / The Library, Lollipop.
- TITANS daemon runs on Mac at 127.0.0.1:8766; Library gateway has been down since Nov 24 2026.
- 08-AGENTS workspace lives on Mac at /Users/reeazmahmud/THE-WEAVER-ENGINE-WORKSPACE/THE-WEAVER-ENGINE-V4.0.1-LATEST/UNIVERSAL-MODULES-WEAVER/08-AGENTS.
- Survey rule: nothing is built, modified, or authorized by a survey document — each agent step needs explicit go.

### Key Decisions
- Decision: Name system 'The Weaver Engine' — Reason: User's chosen name for overall agent+memory orchestration.
- Decision: MCP server named TGS (The Gateway Server) — Reason: User rejected 'agentmemory' and 'gateway-server'; settled on TGS. Registered in /root/.claude/settings.json as mcpServers.TGS.
- Decision: agentmemory v0.9.37 as semantic backend (Librarian) — Reason: BM25+vector+graph hybrid search; globally installed via npm.
- Decision: memory/FACTS.md as persistent ground truth, memory/decisions.md as ADL — Reason: Broken startup hook references; now fixed by creating both files.
- Decision: 3-tier admin auth in password generator — Reason: User specified fingerprint/MacBook/iOS/iCloud auth. Implemented Touch ID (pyobjc) → iCloud Keychain (security CLI) → SHA-256 master passphrase in gitignored .auth_config.json.
- Decision: Deferred Ollama integration and AI Agent Lord — Reason: Marked as roadmap; not yet authorized.
- Decision: 08-AGENTS survey filed to memory/08-AGENTS-production-readiness.md — Reason: Scout's 12-04-2026 survey of 40 agent workspaces; 0 production-ready; critical context for Weaver Engine planning.

<!-- handoff:learnings:end -->
