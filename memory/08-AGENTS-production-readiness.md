FILE: 08-AGENTS-PRODUCTION-READINESS.md
DATE: 12-04-2026
CREATED BY: Scout
PROJECT: The Weaver Engine v4.0.1 — 08-AGENTS
VERSION: 1.0.0
STATUS: DRAFT — survey only, read-only, VM draft

# 08-AGENTS — What it takes to bring every agent to production level

Survey of `/Users/reeazmahmud/THE-WEAVER-ENGINE-WORKSPACE/THE-WEAVER-ENGINE-V4.0.1-LATEST/UNIVERSAL-MODULES-WEAVER/08-AGENTS`, done 12-04-2026. Read-only: nothing was built, modified, moved, or created on the Mac. For each agent folder I listed the top level and read its main documents (README, blueprint, spec, status, plan). I went one or two levels deeper only where a folder's purpose was unclear. I did not read every file in every agent. File counts and sizes below are from a live count on 12-04-2026.

## 1. What "production level" means here

An agent is production level when ALL of these are true:

1. **It runs end to end as intended.** You can start it, give it its job, and it does the job and finishes — not a demo, not a scaffold, not a plan.
2. **It is finished, not a blueprint or draft.** The code exists and is complete for its stated purpose. A blueprint, a spec, a research document, or a prompt-definition file is not a finished agent.
3. **It is verified.** Its tests pass (and the test run was actually executed and recorded), or it has been shown working live and the working state was recorded. A claim in a README is not verification.
4. **It is documented.** A README that says what it is, how to run it, what it needs, and what its current version is.
5. **It follows the standing rules.** Weaver Engine as the core, all four pillars used (Gateway, Modules Weaver, Memory Weaver / The Library, Lollipop), no hardcoded paths or names (tokens + a mapping table instead), versioned.
6. **It is deployable and usable.** It can be started reliably (not a one-off run), its dependencies are declared, and its model/credential needs are named.

If an agent needs a deeper dive before its gaps can be named, I say so for that agent instead of inventing steps. If a folder is not an agent at all, I say so.

## 2. Inventory — every entry found

08-AGENTS holds **40 workspace directories**, **1 symlink** (`agents` → `/Users/reeazmahmud/.agents/agents`), **2 files** (`LORD-UNIVERSAL-CENTRAL-COORDINATOR`, `THE-LIBRARIAN alias` — both Finder alias/pointer files, no readable text), and a `.DS_Store`. Total across the 40 workspaces: roughly **271,000 files**. Most of that bulk is vendored code, dependencies, archives, and backups — not agent code. File counts below are the live counts; size is disk use.

| # | Agent folder | What it is (one line) | State | Files | Size |
|---|---|---|---|---|---|
| 1 | AETHERIS-WORKSPACE | Civilization ecosystem (v11 spine active per README, v10 archived) | Partial code — structure unclear, needs deeper dive | 129,729 | 1.1G |
| 2 | AGY-CLOUD-WORKSPACE | Unknown — tarball + config/tasks + one HTML doc, no identity | Empty / unidentified | 3 | 80K |
| 3 | APOLLO-WORKSPACE | Modular goal-and-tool agent, Muse-like, Weaver core | Partial code — no entrypoint, no model, gated on rulings | 23,606 | 314M |
| 4 | ARES-WORKSPACE | Terminal agent scaffold (provider-agnostic, fail-closed) | Partial code — real CLI, Phase 1 gates open | 45 | 408K |
| 5 | ARYEH-WORKSPACE | AutoBot — self-hosted AI platform (upstream open source) | Upstream code — role unruled | 13,710 | 193M |
| 6 | ATHENA-WORKSPACE | Local-first conversational AI agent (browser chat) | Partial code — first release, LTM bridge disabled | 1,229 | 22M |
| 7 | CHATGPT-CLOUD-WORKSPACE | Library of Codex subagent definitions + integrations | Not an agent — collection | 224 | 1.4M |
| 8 | CLAUDE-CLOUD-WORKSPACE | Library of Claude Code subagent definitions | Not an agent — collection | 238 | 3.7M |
| 9 | CLINE-CLOUD-WORKSPACE | Unknown — tarball + config/repos + one HTML doc | Empty / unidentified | 3 | 80K |
| 10 | CRONUS-WORKSPACE | Autonomous multi-agent software-engineering framework (7 roles) | Partial code — completeness unverified, needs deeper dive | 2,840 | 61M |
| 11 | GAIA-WORKSPACE | RALPS — security-hardened DevOps CLI agent (Rust, prototype) | Partial code — prototype | 11,952 | 1.9G |
| 12 | HADES-WORKSPACE | HADES proactive personal assistant (GOAP) — spec v1.0 | Blueprint / spec only — code unverified | 3,330 | 678M |
| 13 | HERA-WORKSPACE | HERA sentient agent (Weaver-integrated spec) | Partial code — spec + some code | 1,952 | 380M |
| 14 | HERMES-WORKSPACE | Hermes agent (ex-Alaina) — blueprint + entrypoint spec | Blueprint only | 10 | 228K |
| 15 | HYDRA-WORKSPACE | 10 PNG agent-pattern diagrams | Not an agent — reference images | 10 | 26M |
| 16 | JARVIS-WORKSPACE | Jarvis conversational AI assistant (local, cloud APIs) | Partial code — messy, "ACTIVE" claim unverified | 722 | 8.0G |
| 17 | JINN-WORKSPACE | JINN multi-surface agent (CLI/Desktop/Browser/SDK) | Partial code — staged CLI only, parked | 540 | 5.6M |
| 18 | JOLT-AI-AGET-WORKSPACE | JOLT LLM post-training framework (PyTorch/DeepSpeed/vLLM) | Blueprint / research only | 2 | 24K |
| 19 | LEOPARD-WORKSPACE | LEOPARD-AI multi-agent framework + security blueprints | Blueprint only | 10 | 232K |
| 20 | LIFE-OS-WORKSPACE | Life OS — spec v1.0 + Python code + tests | Partial code — repair plan ready, not authorized | 2,351 | 208M |
| 21 | LOOM-WORKSPACE | Loom macOS home agent (Swift, Weaver patterns) | Partial code — Phase 2 done, Xcode build pending | 359 | 12M |
| 22 | MEDUSA-WORKSPACE | MEDUSA Gemini-like voice-first agent (MCP) | Blueprint only | 14 | 244K |
| 23 | META-AI-CLOUD-WORKSPACE | Meta Segment Anything (upstream project copy) | Not an agent — upstream project | 91 | 40M |
| 24 | MUSE-CLOUD-WORKSPACE | Unknown — tarball + one HTML doc only | Empty / unidentified | 2 | 72K |
| 25 | ODIN-WORKSPACE | Odin, the Allfather — orchestration + macOS guardian | Partial code — v1 docs staged, awaiting review | 48 | 1.6M |
| 26 | OPENCODE-AI-AGENTS | 135 OpenCode agent definition files | Not an agent — definitions library | 135 | 2.1M |
| 27 | ORCA-WORKSPACE | Empty — one empty `workspaces` subfolder, 0 files | Empty / unidentified | 0 | 0B |
| 28 | OWL-DEVOPS-WORKSPACE | OWL DevSecOps agent system (4 specialized agents) | Blueprint only | 13 | 1.1M |
| 29 | PERSEUS-WORKSPACE | CSI/CAI agent roster + browser-use docs (research) | Not an agent — research collection | 5 | 48K |
| 30 | RAAL-CIVILIZATION-ECOSYSTEM-WORKSPACE | RAAL civilization ecosystem; Aurora Command Center is its face | Ecosystem — Aurora Phase 5 done, nothing live | 17,959 | 749M |
| 31 | SENTINEL-WORKSPACE | Sentinel human-like SRE browser agent | Research / map only — build gated | 13 | 308K |
| 32 | SOMA-WORKSPACE | SOMA Bengali agent | Partial code — Phase 2, 75–80% | 111 | 956K |
| 33 | TERMINATOR-WORKSPACE | Terminator desktop-automation ecosystem + hub build plan | Docs / design — no runnable agent | 8,131 | 404M |
| 34 | THEA-WORKSPACE | Thea agent (ex-Ava) — blueprint + map | Blueprint only | 6 | 160K |
| 35 | THEMIS-URT-AGENT-WORKSPACE | Themis URT compliance agent (guardian of workspace integrity) | Blueprint + early scaffolding | 2,773 | 54M |
| 36 | TITANS-WORKSPACE | TITANS autonomous local execution agent (daemon live) | Working — live daemon, not production-ready | 5,706 | 94M |
| 37 | TYPHON-WORKSPACE | The Agency — 283 agent definition files (MIT, downloaded) | Not an agent — definitions library | 421 | 11M |
| 38 | VERCEL-WORKSPACE | An "eve" agent scaffold (my-agent, eve init) | Scaffold / starter — identity unclear | 8,251 | 130M |
| 39 | WATCHER-WORKSPACE | Watcher / DarkMoon autonomous AI pentest platform | Blueprint only | 146 | 2.5M |
| 40 | ZEUS-WORKSPACE | Zeus all-purpose personal AI agent (multi-platform) | Working — one surface deployed, core partial | 20,200 | 3.9G |

Not workspaces (listed for completeness, no production steps of their own):
- `LORD-UNIVERSAL-CENTRAL-COORDINATOR` (1,024 B) — Finder alias/pointer file, no readable text. LORD's real code is `lord.py` in the Weaver Engine (Central-Coordinator). Its production path is the Weaver Engine's (v4.0.2 control plane).
- `THE-LIBRARIAN alias` (868 B) — Finder alias/pointer file, no readable text. The Librarian is the memory agent; its code was found gone 11-25-2026. Its production path runs through The Library (store rebuild + gateway restart rulings).
- `agents` (symlink → `/Users/reeazmahmud/.agents/agents`, 4,151 files, 28M) — a shared agent-definitions library (08a-sub-agents, 08b-bots, 08c-universal-catalog, 08d-subsystems, 1-terminal-agent, 3-agent-hub, plus .md definitions). Not a workspace and not an agent. It needs cataloguing and verification as a library, not a production build.

## 3. Per-agent: what it is, current state, steps to production

### 3.1 AETHERIS-WORKSPACE
**What it is:** The AETHERIS civilization ecosystem. Its README (10-21-2026) says two projects, deliberately separated: v11 `spine` is ACTIVE (working core: 17 modules, 12 agents, CLI, 43 tests, version 11.0.0) and v10 is ARCHIVED (specification + generator, no runtime, no tests). v10 is kept as design evidence; v11 is the product.
**Current state:** Partial code, structure unclear. The live tree has `aetheris-1`, `aetheris_main`, `agents`, `modules`, `cli.py`, `model_manager.py`, `dashboard`, `test-cases`, and many documents — but the `aetheris-v11/` and `aetheris-v10/` folders the README points to do NOT exist in this workspace (checked, top 2 levels). So the README's claim about v11 cannot be verified from this tree. The Oct 21 audit holds v10 as reference only, and the Aetheris deep-research reports are reference documents being filed, not a build source.
**Steps to production:**
1. Deeper dive first: find where v11 actually lives (or confirm it was lost in the moves), and verify the 43 tests exist and pass.
2. Reconcile the README with the live tree — either restore the v11/v10 layout or correct the README.
3. Rule v10's status (reference only — already held) and v11's role in the federation.
4. Prove the CLI runs end to end; wire Weaver core + four pillars; remove hardcoded paths/names; document; version.

### 3.2 AGY-CLOUD-WORKSPACE
**What it is:** Cannot identify. The folder holds a Weaver Engine v3 architecture tarball, a `config` folder, a `tasks` folder, and one HTML document. No README, no agent code, no name or purpose stated anywhere in it.
**Current state:** Empty / unidentified (3 files).
**Steps to production:**
1. Rule what this is — an agent, a stub, or a leftover. If it is not an agent, remove it from 08-AGENTS (to legacy, never delete) or file it where it belongs.
2. If it is an agent: give it a name, a purpose, and a blueprint before any build.

### 3.3 APOLLO-WORKSPACE
**What it is:** Apollo, a modular goal-and-tool agent (Muse-like, Weaver as core). Blueprint v1.1 verified; a build plan and a 1,691-line comprehensive specification were placed in `docs/apollo/`.
**Current state:** Partial code, gated. No live entrypoint, no configured model, cloud disabled, LTM unwired. The 23,606 files are dominated by `weaver_runtime` (313M) — a vendored Weaver runtime copy; `apollo-muse-alike` is only 172K. Phase 0 execution report (11-13-2026): 0 of 10 steps ran, every step gated; 9 rulings A-1–A-9 await answers. v2 documentation, integration maps, and a production implementation plan exist as VM drafts; he chose to review the plan first. A `weaver_brain.py` source was since found live in `weaver_runtime/`, so the A-6 restore-or-remove ruling needs re-examination.
**Steps to production:**
1. Rule A-1–A-9 (model choice, Bengali routing, memory substrate, MCP scope, permission strictness, voice/platform scope, backup dependency, identity/memory-grant, go on the next phase).
2. Re-examine A-6 against the found `weaver_brain.py` (restore it or remove it — do not leave it ambiguous).
3. Remove the hardcoded Soma reference and the two dead absolute paths in the conversational layer; make Apollo independent (no dependencies on other agents).
4. Build the entrypoint, wire a model backend (provider/endpoint/credential named), wire LTM, prove it runs end to end.
5. Run the production implementation plan's phases 0–5; verify tests; document; version.

### 3.4 ARES-WORKSPACE
**What it is:** Ares, a terminal agent scaffold (by Cline, v0.1.1): provider-agnostic, folder-scoped, fail-closed, CLI with plan/build modes, JSON-RPC gateway, SQLite memory/lineage, config-driven swarm, offline provider default.
**Current state:** Partial code — real and runnable as a scaffold. Python stdlib package (13 modules). Phase 1 (11-13-2026) ran 3 passed, 4 stopped at gates. 9 decisions R-1–R-9 await rulings; role and alike-model unruled. The install path is marked unproven until Phase 2 proves it.
**Steps to production:**
1. Rule R-1–R-9 (role, alike-model, and the rest).
2. Finish the 4 Phase 1 gates that stopped.
3. Prove the install path (Phase 2) — the scaffold must install and run outside its source tree.
4. Add a model backend, wire Weaver memory, hardcode sweep, document, version.

### 3.5 ARYEH-WORKSPACE
**What it is:** AutoBot — a self-hosted AI platform ("Your data. Your AI."), GitHub `mrveiss/AutoBot-AI`, Apache 2.0. Full multi-service stack: backend, frontend, database, monitoring, NPU worker, SLM backend, TTS worker, plugins. This is a CLONED upstream open-source project, not a Reeaz-built agent.
**Current state:** Upstream code present (13,710 files). Completeness and buildability unverified in this survey. No record on file of what role ARYEH/AutoBot should play in the federation, and no ruling adopting it.
**Steps to production:**
1. Rule first: adopt AutoBot as a platform (and name its role), keep it as reference only, or remove it from 08-AGENTS. Do not build before this ruling.
2. If adopted: verify licence + attribution, verify it builds and runs from this copy, integrate Weaver core + four pillars, remove hardcoded paths/names, document, version.

### 3.6 ATHENA-WORKSPACE
**What it is:** Athena, a local-first conversational AI agent (browser chat interface, local JSON conversation storage, model-provider adapter: mock, OpenAI-compatible, or Ollama; optional Weaver long-term-memory bridge, disabled until both verified endpoints are configured).
**Current state:** Partial code — first release included (`src/`, `forge/`, `package.json`, `test/`, product blueprint). Category awaiting his ruling.
**Steps to production:**
1. Rule its category/role.
2. Prove the first release runs end to end (chat, storage, provider adapter with a real model).
3. Enable and verify the Weaver LTM bridge (currently disabled).
4. Hardcode sweep, document, version.

### 3.7 CHATGPT-CLOUD-WORKSPACE
**What it is:** A library, not an agent: `agents/` + `awesome-codex-subagents` (a library of Codex subagent definitions) + `integrations`.
**Current state:** Collection (224 files). No runnable agent.
**Steps to production:** None as an agent. Decide its home: catalogue the subagent definitions, verify each one, and place the library where libraries live (marketplace/library, not 08-AGENTS) — or file it as reference.

### 3.8 CLAUDE-CLOUD-WORKSPACE
**What it is:** A library, not an agent: `awesome-claude-code-subagents` (a library of Claude Code subagent definitions) + `projects/` + `sessions/` + tar extracts.
**Current state:** Collection (238 files). No runnable agent.
**Steps to production:** None as an agent. Same as ChatGPT-Cloud: catalogue, verify, and place it where libraries live — not 08-AGENTS.

### 3.9 CLINE-CLOUD-WORKSPACE
**What it is:** Cannot identify. A tarball, a `config` folder, a `repos` folder, and one HTML document. No README, no agent code, no purpose stated.
**Current state:** Empty / unidentified (3 files).
**Steps to production:**
1. Rule what this is. If it is not an agent, move it out of 08-AGENTS (to legacy, never delete).
2. If it is an agent: name, purpose, and blueprint first — no build before that.

### 3.10 CRONUS-WORKSPACE
**What it is:** Cronus, an autonomous multi-agent software-engineering framework: 7 specialized roles (orchestrator, script writer, error detector, gap finder, and 3 more), Weaver v3 + universal swarm + deterministic CI/CD merge strategies. A detailed architectural blueprint is present, plus a `Cronus-Autonomous-Agent` directory and a `voltagent` directory.
**Current state:** Partial code — blueprint + code present, but what code exists and whether it runs was not verified in this survey.
**Steps to production:**
1. Deeper dive first: inventory the code, verify what runs, and confirm whether Cronus is a separate framework or part of the Weaver Engine.
2. Rule its role in the federation.
3. Integrate Weaver core + four pillars, add tests and prove they pass, document, version.

### 3.11 GAIA-WORKSPACE
**What it is:** RALPS — a security-hardened DevOps CLI agent in Rust (CLI + TUI + MCP crates + autopilot daemon with PID/heartbeat tracking). Its own README badges it "Status: Prototype". Note: the workspace is named GAIA but the project inside is RALPS — the names do not match.
**Current state:** Partial code — prototype. Category awaiting his ruling.
**Steps to production:**
1. Rule its identity (GAIA or RALPS?) and its category/role.
2. Prove it builds (`cargo build`) and runs (`ralps agent run`, autopilot daemon).
3. Finish the prototype into a finished CLI: tests, error handling, documented commands.
4. Integrate Weaver core, hardcode sweep, document, version.

### 3.12 HADES-WORKSPACE
**What it is:** HADES, a proactive personal assistant — technical specification + implementation guide v1.0 (Goal-Oriented Action Planning: goal state, world state, action library). A `langchain` directory is present.
**Current state:** Blueprint / spec only. Whether any HADES code exists was not verified — the `langchain` directory may be a vendored library, not HADES code. Category awaiting his ruling.
**Steps to production:**
1. Deeper dive first: verify whether any HADES code exists in the tree.
2. If none: rule its category, then build from the spec (goal planner, action library, world state, learning loop) — a full build.
3. If code exists: verify it runs, add tests, integrate Weaver core, document, version.

### 3.13 HERA-WORKSPACE
**What it is:** HERA, a sentient agent (Weaver-integrated spec, Phase 1A–4 structure, `Synthetic_Heart`, a `cortex` nervous/immune module, a production-cleanup plan).
**Current state:** Partial code — spec + some code. Category awaiting his ruling.
**Steps to production:**
1. Rule its category/role.
2. Verify what code runs (what is `Synthetic_Heart`? what does the cortex module do?).
3. Build the phases, add tests, integrate Weaver memory, document, version.

### 3.14 HERMES-WORKSPACE
**What it is:** Hermes, the agent renamed from Alaina (10-31-2026). Blueprint v1.0.1 + project map + entrypoint specification + independence baseline (all 11-13-2026).
**Current state:** Blueprint only — no code. Phase A (11-13-2026) passed 6/6 steps (workspace verification only). Phase B needs H-1–H-9 ruled.
**Steps to production:**
1. Rule H-1–H-9 (model choice — Hermes 4.3 36B is proposed only — Bengali routing, memory substrate, MCP scope, permission-ledger strictness, voice/platform scope, backup dependency, identity/memory-grant, go on Phase B).
2. Build Phase B: entrypoint, model backend, memory substrate, MCP scope.
3. Prove it runs end to end, add tests, document, version.

### 3.15 HYDRA-WORKSPACE
**What it is:** Not an agent. Ten PNG images: agent-pattern diagrams (Composite, Coordinator/Dispatcher, Generator and Critic, Hierarchical Task Decomposition, Human-in-the-loop, Iterative Refinement, Parallel Fan-Out, Sequential Pipeline).
**Current state:** Reference images only (10 files, 26M).
**Steps to production:** None as an agent. Decide: file the diagrams as reference material where reference lives, or rule HYDRA as an agent to be built from these patterns (then name its role and build it).

### 3.16 JARVIS-WORKSPACE
**What it is:** Jarvis, a conversational AI assistant that runs locally and talks in natural language (free cloud APIs). README claims "Status: ACTIVE" but points at `/Users/reeazmahmud/Desktop/Jarvis/` — a path that may not exist now. Has `jarvis_conversational.py`, `jarvis_safe_logging.py`, `jarvis_terminal.sh`, a `JARVIS/` directory, docs, and a test plan.
**Current state:** Partial code, messy. The workspace is 8.0G, dominated by backup zips (JARVIS.zip, JARVIS_02-25-2026.zip, two JARVIS_AIA_BACKUP zips, JARVIS_BOT_SYSTEM_BACKUP, FROM_EXTERNAL.zip). The "ACTIVE" claim is unverified. The Jarvis authority question (asked 11-26-2026) is still open.
**Steps to production:**
1. Verify it actually runs — prove or drop the "ACTIVE" claim.
2. Clean out the backup zips (move them to legacy, never delete) so the workspace is the live project, not an archive.
3. Rule Jarvis's authority (bounded delegation via the security framework — tiers, standing grants, revocable, logged; Tier 3 stays fingerprint-only).
4. Integrate Weaver core, add tests, document, version.

### 3.17 JINN-WORKSPACE
**What it is:** JINN, a multi-surface agent (CLI/Desktop/Browser/SDK blueprints v4.2, `JINN_AI`, tools, runtime, sessions). Its README claims "PRODUCTION READY v4.1-r34".
**Current state:** Partial code — staged CLI only, parked. The README's production claim is contradicted by the Oct 31 finish assessment: NOT finished, NOT production-ready. Only real CLI is `main.py` (templated chat backend only); fabric SPAWN/DISSOLVE in code, LOAD narrow, ACT caller-supplied handlers + a labelled v3 digest stub, WRITE-BACK local runtime only, never to shared LTM; missing import (`universal_gateway_server.gateway.WeaveGateway` — dead gateway mode); hardcoded paths one level too shallow.
**Steps to production:**
1. Correct the README's production claim (it is not verified).
2. Rule the 11 decisions from the Oct 31 finish report (finish ruling, promotion, count/banner correction — 1,814 skills unenumerated; `02-skills/`, `08-agents/`, `engine_core/` EMPTY; LTM gateway URL + Mac-side start; ZEUS/SOMA roles; duplicate-manifest; live-fix scope; deployment scope; mask-mapping; backup dependency).
3. Fix the broken gateway import and the hardcoded paths; fill the empty directories; wire LTM (gateway URL + Mac-side start).
4. Prove the CLI runs end to end; add tests; document; version.

### 3.18 JOLT-AI-AGET-WORKSPACE
**What it is:** JOLT (Joint On-Policy Learning and Teaching) — a blueprint for a local-first distributed LLM post-training framework (PyTorch / DeepSpeed / vLLM), derived from the research paper "A Good Self-Teacher Meets the Student Where They Are" (Perplexity & NVIDIA, October 2026). Spelled AGET in the folder name.
**Current state:** Blueprint / research only — 2 documents, no code.
**Steps to production:**
1. Rule its purpose: a training framework to build, or research to file? If research, file it as reference — it is not an agent.
2. If build: implement the training loop from the blueprint (teacher/student joint training on shared weights) — a large build — then tests, documentation, versioning.

### 3.19 LEOPARD-WORKSPACE
**What it is:** LEOPARD-AI, a multi-agent framework — a blueprint (by Leo, v1.0.0) for recreating or extending LEOPARD-AI from a repository-page excerpt, plus 8 more security-platform blueprints (ThreatFox, AnyRun, MISP, OTX, Talos, urlscan, YARA-X, SentinelGrid-style).
**Current state:** Blueprint only — 10 files, no code.
**Steps to production:**
1. Rule its role (security agent? platform? reference?).
2. If build: implement the framework from the blueprint, add tests, document, version. If reference: file the blueprints as reference material.

### 3.20 LIFE-OS-WORKSPACE
**What it is:** Life OS — canonical spec v1.0 (Aug 7, 2026) + Python code (`api_server.py`, `domain_agents.py`, `lifeos_api_server.py`, `lifeos_store.py`, `lifeos_adapters.py`, `tests/`, `pytest.ini`, `requirements.txt`) + many blueprint PDFs.
**Current state:** Partial code. A damage survey + repair plan exist but are NOT authorized (12 repair decisions await his go). "Version 11" was NOT FOUND anywhere searched — open question: where did he last see version 11?
**Steps to production:**
1. Rule the 12 repair decisions; answer the version-11 question.
2. Run the authorized repair plan.
3. Prove the tests pass (`pytest`), prove the API server runs, document, version.

### 3.21 LOOM-WORKSPACE
**What it is:** Loom, a macOS home agent (Swift-native port of Weaver patterns): record-save-run skills, device-first execution, Weaver-engine logic inside.
**Current state:** Partial code — Phase 2 done Oct 2026 (149/149 tests), copied to the Mac Oct 26. The Mac Xcode build is still pending.
**Steps to production:**
1. Fix the JSONValue stub in `Skills/Skill.swift` and add `Agent/Learning.sql` to Copy Bundle Resources (the two known blockers).
2. Run the Mac Xcode build and prove it builds clean.
3. Prove it runs on the Mac (record-save-run a skill end to end), document, version.

### 3.22 MEDUSA-WORKSPACE
**What it is:** MEDUSA, a Gemini-like voice-first AI agent (MCP integration, model options). Blueprint v1.0.1 (by Scout, 10-31-2026) + project map + implementation blueprint + a `medusa-ai-agent` directory.
**Current state:** Blueprint only. The blueprint states explicitly: "Design document only. It is not code, not a test report, not a promotion, and not a finish claim. Nothing in this blueprint authorizes any step listed in §10; each of those needs its own explicit go."
**Steps to production:**
1. Deeper dive first: check what is inside `medusa-ai-agent/` — if it holds code, verify what runs.
2. Rule its role/category (it is a name in his Oct 20 portfolio; category awaiting ruling).
3. Build from the blueprint (voice-first dialogue, MCP, model options), add tests, document, version.

### 3.23 META-AI-CLOUD-WORKSPACE
**What it is:** Not an agent. It holds Meta's Segment Anything project (`segment-anything`) plus a tarball and an HTML document — a copy of an upstream open-source project.
**Current state:** Upstream project copy (91 files).
**Steps to production:** None as an agent. Decide its role: is Segment Anything a capability to integrate (as a module, not an agent), or reference? If integrated, verify licence, wire it as a module, document. It likely does not belong in 08-AGENTS.

### 3.24 MUSE-CLOUD-WORKSPACE
**What it is:** Cannot identify. Only a tarball and one HTML document. No agent code, no README, no purpose stated.
**Current state:** Empty / unidentified (2 files).
**Steps to production:**
1. Rule what this is. If it is not an agent, move it out of 08-AGENTS (to legacy, never delete).
2. If it is an agent: name, purpose, and blueprint first — no build before that.

### 3.25 ODIN-WORKSPACE
**What it is:** Odin, the Allfather — an AI agent orchestration system + macOS guardian. Has `odin_cli.py`, `daemon/`, `guardian_enterprise/`, `weaver_bridge.py`, `config.yaml`, `tests/`, and `docs/` (v1 docs staged Oct 26, diff addendum Oct 31).
**Current state:** Partial code — staged. His review + looks-good on the staged v1 set (14 files) is still awaited before v2/v3; GitHub push is a separate approval; the paused "run all versions" request is unanswered; the "work with odin ai agent" clarification is unanswered.
**Steps to production:**
1. His review of the staged v1 set; answer the "work with Odin" clarification.
2. Then v2/v3, prove it runs (CLI + daemon + guardian), integrate Weaver, add tests, document, version.

### 3.26 OPENCODE-AI-AGENTS
**What it is:** Not an agent. 135 agent definition `.md` files (academic, engineering, design, GIS, specialized, and more) — prompt definitions for OpenCode agents, not running code.
**Current state:** Definitions library (135 files).
**Steps to production:** None as an agent. Decide its home (marketplace/library, not 08-AGENTS) and whether to adopt/verify the definitions. Note the OpenCode ~119-agent registration cap (from the TYPHON inventory): not all 135 can register at once.

### 3.27 ORCA-WORKSPACE
**What it is:** Cannot identify. The folder is empty — one empty `workspaces` subfolder, 0 files. Nothing in it states a name, purpose, or plan.
**Current state:** Empty / unidentified.
**Steps to production:**
1. Rule what ORCA is meant to be — a planned agent, a placeholder, or a leftover.
2. If a planned agent: name, purpose, and blueprint first. If a leftover: move it out of 08-AGENTS (to legacy, never delete).

### 3.28 OWL-DEVOPS-WORKSPACE
**What it is:** OWL, a DevSecOps agent system — a blueprint for an AI-native DevSecOps system (4 specialized agents: Security Scan, Compliance Audit, SQL Security, Architecture Risk) based on the OWL Claude Code plugin, plus a production blueprint and a future-task-to-do.
**Current state:** Blueprint only — 13 files, no code.
**Steps to production:**
1. Build the 4 agents from the blueprints (or adopt the OWL plugin they are based on) — a full build.
2. Add tests, prove the scans run, document, version.

### 3.29 PERSEUS-WORKSPACE
**What it is:** Not an agent. A research/roster collection: the full agent roster (CSI/CAI framework agents, Alias Robotics — 14 named agents + Custom) + browser-use SDK/API docs + a Patronus security blueprint.
**Current state:** Research collection (5 files).
**Steps to production:** None as an agent. Rule its role: is Perseus a security agent to build from the CAI framework, or research to file? If build, it needs a blueprint and a build of its own.

### 3.30 RAAL-CIVILIZATION-ECOSYSTEM-WORKSPACE
**What it is:** RAAL, the civilization ecosystem (Reeaz Agentic Autonomy Life). It holds RAAL-ULTIMATE (the Aurora Command Center), RAAL-AUTONOMOUS-CIVILIZATION, RAAL-CIVILIZATION-ECOSYSTEM, and more. Aurora is the face of the whole project: it governs agents that stay independently deployable (registry, approvals, scoped memory, lineage, queue/lease/freeze/kill-switch).
**Current state:** Ecosystem — Aurora Phase 5 complete (sealed control plane, 23 tests pass, exit 0), nothing live. Phase 6 (a configured-transport pilot) is proposed and needs separate Admin approval.
**Steps to production:**
1. His reply on Phase 6: approve it only as the single-transport pilot described (fail-closed, no production side effects).
2. First re-verify the Phase 3/4 checkpoints by recall from the Memory Weaver (the store was rebuilt Nov 22; the gateway is down since Nov 24; the Nov 20 backup should hold them).
3. Run the Phase 6 pilot, then deployment.

### 3.31 SENTINEL-WORKSPACE
**What it is:** Sentinel, the human-like SRE browser agent. Research + map done Dec 1 (VM draft). No agent created, no code. Build is GATED: security framework Q-1/Q-2 must be ruled first, then his green signal.
**Current state:** Research / map only.
**Steps to production:**
1. Rule security-framework Q-1 (remote method) and Q-2 (tier table).
2. His green signal to build.
3. Build (browser-use + SRE brain), mock-test first, then prove it runs, document, version.

### 3.32 SOMA-WORKSPACE
**What it is:** SOMA, the Bengali agent. Phase 2, 75–80% complete, active development. Has `production_runtime/`, `soma_weaver/`, `tests/`, `run_tests.py`, `pyproject.toml`.
**Current state:** Partial code — Phase 2.
**Steps to production:**
1. Finish Phase 2 (the remaining 20–25%).
2. Prove the tests pass (`run_tests.py`) and the agent runs end to end.
3. Rule the Apollo hardcoding (remove SOMA as Apollo's Bengali referral, or keep it deliberately).
4. Wire Weaver memory, add a model backend, document, version.

### 3.33 TERMINATOR-WORKSPACE
**What it is:** Terminator, the desktop-automation AI ecosystem. The Oct 17 review of Terminator Ultimate v3.0: it does not run — design sketch, idea material only, do NOT merge.
**Current state:** Docs / design — no runnable agent.
**Steps to production:**
1. His confirmation whether the Universal Hub Ecosystem build plan is the "living hub" he means.
2. If yes: build the hub from the plan. If no: keep it as design material.

### 3.34 THEA-WORKSPACE
**What it is:** Thea, the agent renamed from Ava (10-31-2026). Blueprint + project map (Oct 31, revised v1.0.1 Nov 7, verified Nov 13).
**Current state:** Blueprint only — 6 files, no code, no build.
**Steps to production:**
1. Rule its role/category.
2. Build from the blueprint, add tests, prove it runs, document, version.

### 3.35 THEMIS-URT-AGENT-WORKSPACE
**What it is:** Themis, the URT compliance agent — guardian of workspace integrity, enforcer of project standards. Blueprint (10-31-2026) + project map + final blueprint (11-19-2026) + phase documents (1A–5) + `Themis-Core` + `file_watcher_template.py`.
**Current state:** Blueprint + early scaffolding.
**Steps to production:**
1. Deeper dive first: separate Themis code from the rest of the tree (what in `Themis-Core` runs?).
2. Build the compliance enforcement (file watcher, rule checks, approval dossiers — Themis produces dossiers, never self-authorizes), add tests, document, version.

### 3.36 TITANS-WORKSPACE
**What it is:** TITANS, the autonomous local execution agent — the thing cloud agents cannot do (shell execution, file operations, macOS internals). Live daemon (`tools/titan_daemon.py`, FastAPI on 127.0.0.1:8766); `/health` verified HTTP 200 on 11-13-2026 (process 869, 15h50m up). Staged production package: 47 files, production suite 46/46 passing (staged, Scout's own run).
**Current state:** Working — live daemon, NOT production-ready. Blockers: Phase 0 not exited; no verified backup (D-11); no promotion go (Phase 7); live daemon unauthenticated and unsandboxed; no model backend (Phase 3); Library gateway dead since Nov 24.
**Steps to production (in order):**
1. Exit Phase 0: F2/F3, F6, L/W/P per run sheet v1.1.2.
2. Verified backup (D-11).
3. Promotion go (Phase 7).
4. Model-backend authorization (Phase 3).
5. Fix unauthenticated/unsandboxed daemon; restore Library gateway.

### 3.37 TYPHON-WORKSPACE
**What it is:** Not an agent. Downloaded copy of The Agency (`msitarzewski/agency-agents`, MIT): 283 AI agent definition files. Workflows HELD per security-first order.
**Current state:** Definitions library (421 files).
**Steps to production:** None as an agent. After security framework ruled: draft workflows for using the 283 definitions.

### 3.38 VERCEL-WORKSPACE
**What it is:** An "eve" agent scaffold (`my-agent`, bootstrapped with `eve init`). Note: workspace named VERCEL but content is an eve agent — names don't match.
**Current state:** Scaffold / starter — not a built agent.
**Steps to production:**
1. Rule its identity and role.
2. Build it out, prove it runs, document, version.

### 3.39 WATCHER-WORKSPACE
**What it is:** Watcher / DarkMoon, an autonomous AI pentest platform. Blueprint v2.0.0 (by LEO) + 6 more implementation blueprints + `agents/` folder.
**Current state:** Blueprint only — no runnable code.
**Steps to production:**
1. Rule its role (gated on security-framework Q-1/Q-2).
2. If build: implement from blueprints. If reference: file blueprints.

### 3.40 ZEUS-WORKSPACE
**What it is:** Zeus, the all-purpose personal AI agent (zeus-core, zeus-cli, zeus-desktop, zeus-ide, zeus-mobile, zeus-sdk-python, zeus-browser-app, zeus-installer). The ZEUS Browser Command Center is deployed (AppDeploy, verified Nov 13) with the Elysium brand/theme.
**Current state:** Working — one surface deployed, core partial. Phase 2 execution unauthorized; v3 conformance refactor declined; 3.0.0 alignment plan awaiting go.
**Steps to production:**
1. Finish the production completion per `docs/ZEUS-production-continuation-10-25-2026.md`.
2. Rule the 3.0.0 alignment plan; Phase 2 needs its own go.
3. Wire Weaver core + four pillars across all platforms; remove hardcoded paths/names; document; version.

## 4. Summary

### 4.1 State counts (40 workspaces)

| State | Count | Agents |
|---|---|---|
| Production-ready (verified) | **0** | — |
| Working — runs, not production-ready | **2** | TITANS, ZEUS |
| Partial code — real code, not finished | **14** | AETHERIS, APOLLO, ARES, ATHENA, CRONUS, GAIA, HERA, JARVIS, JINN, LIFE-OS, LOOM, ODIN, SOMA, THEMIS |
| Blueprint / spec only | **10** | HADES, HERMES, JOLT-AI-AGET, LEOPARD, MEDUSA, OWL-DEVOPS, SENTINEL, TERMINATOR, THEA, WATCHER |
| Not an agent | **7** | CHATGPT-CLOUD, CLAUDE-CLOUD, HYDRA, META-AI-CLOUD, OPENCODE-AI-AGENTS, PERSEUS, TYPHON |
| Upstream code — role unruled | **1** | ARYEH |
| Scaffold / starter | **1** | VERCEL |
| Empty or unidentified | **4** | AGY-CLOUD, CLINE-CLOUD, MUSE-CLOUD, ORCA |
| Ecosystem / command center | **1** | RAAL |

**No agent in 08-AGENTS is production-ready today.**

### 4.2 Closest to production
1. **TITANS** — live daemon verified, 46/46 tests passing. Gated on Phase 0 exit, backup, promotion go, model backend.
2. **ZEUS** — browser command center deployed. Gated on finishing production completion, signing packages, 3.0.0 alignment ruling.
3. **LOOM** — Phase 2 done, 149/149 tests. Gated on two small fixes + Mac Xcode build.
4. **ARES** — real scaffold, CLI works. Gated on R-1–R-9 rulings.
5. **SOMA** — Phase 2, 75–80%. Gated on finishing Phase 2.

### 4.3 Cross-cutting blockers (gate many agents at once)
1. **Security framework Q-1/Q-2** — gates SENTINEL, TYPHON workflows, WATCHER, JARVIS authority.
2. **Category/role rulings** — ATHENA, GAIA, HADES, HERA, MEDUSA, THEA, ARYEH, VERCEL, CRONUS, LEOPARD, WATCHER, PERSEUS, JOLT, 4 unidentified folders.
3. **Apollo A-1–A-9 / Hermes H-1–H-9** — gates Apollo and Hermes builds.
4. **TITANS Phase 0 exit + Library gateway** (down since Nov 24) — blocks every agent needing shared memory.
5. **JINN's 11 finish decisions / Life OS's 12 repair decisions**.
6. **AETHERIS v11 location** — README says v11 active, folders not found.
7. **Non-agent folders** (7) + `agents` symlink — need home decisions before 08-AGENTS is clean.
8. **Unverified README claims** — JINN "PRODUCTION READY", JARVIS "ACTIVE" — both unverified.

## 5. Method and limits

Survey date: 12-04-2026. Read-only. No code run, no test executed. File counts include vendored deps and backups. Large count ≠ large agent. Needs-deeper-dive entries are stated, not guessed.

**This document is not a build plan, not a set of assignments, and not an authorization to build anything.**
