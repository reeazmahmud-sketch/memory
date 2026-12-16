#!/usr/bin/env python3
"""
FILE: memory-bots.py
DATE: 12-16-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine — Universal Memory Weaver
VERSION: 1.0.0
================================================================================

Description:
55 memory bots for The Weaver Engine. 40 bots named after each memory type
(from memory-system-audit.md) plus 15 Library feature bots (§9/§10 of the
Unified Master Specification). All bots share one long-term memory store via
the Memory API server (memory-api-server.py, port configurable via env var).

Usage:
    from memory_bots import BotRegistry, SharedMemoryStore
    registry = BotRegistry()
    registry.get("ActivityLogBot").save("git push completed", {"tier": "T1"})

Configuration (environment variables):
    MEMORY_API_URL    Base URL of the Memory API server (default: http://127.0.0.1:8767)
    MEMORY_API_KEY    Agent API key for authenticated endpoints

================================================================================
"""

import json
import os
import sys
import time
import urllib.request
import urllib.error
from datetime import datetime, timezone


# ── Shared Memory Store ───────────────────────────────────────────────────────

class SharedMemoryStore:
    """
    Single shared long-term memory that all 55 bots write to.
    Calls the Memory API server on every save().
    """

    def __init__(self):
        base = os.environ.get("MEMORY_API_URL", "http://127.0.0.1:8767")
        self._base = base.rstrip("/")
        self._api_key = os.environ.get("MEMORY_API_KEY", "")

    def _headers(self):
        h = {"Content-Type": "application/json"}
        if self._api_key:
            h["X-API-Key"] = self._api_key
        return h

    def _post(self, path, payload):
        url = f"{self._base}{path}"
        data = json.dumps(payload).encode()
        req = urllib.request.Request(url, data=data, headers=self._headers(), method="POST")
        try:
            with urllib.request.urlopen(req, timeout=5) as resp:
                return json.loads(resp.read())
        except urllib.error.URLError as e:
            return {"error": str(e), "path": path}

    def write_longterm(self, bot_name, memory_type, content, metadata=None):
        return self._post("/memory/longterm", {
            "bot": bot_name,
            "type": memory_type,
            "content": content,
            "metadata": metadata or {},
            "timestamp": datetime.now(timezone.utc).isoformat(),
        })

    def write_semantic(self, bot_name, memory_type, content, metadata=None):
        return self._post("/memory/semantic/save", {
            "bot": bot_name,
            "type": memory_type,
            "content": content,
            "metadata": metadata or {},
        })

    def write_vault(self, bot_name, content, metadata=None):
        return self._post("/memory/vault/store", {
            "bot": bot_name,
            "content": content,
            "metadata": metadata or {},
        })

    def write_session(self, bot_name, memory_type, content, metadata=None):
        return self._post("/memory/session/log", {
            "bot": bot_name,
            "type": memory_type,
            "content": content,
            "metadata": metadata or {},
        })


# ── Base Bot ──────────────────────────────────────────────────────────────────

class MemoryBot:
    name = ""
    memory_type = ""
    tier = "T2"          # default: long-term
    is_vault = False     # T4 vault bots set this True

    def __init__(self, store: SharedMemoryStore):
        self._store = store

    def save(self, content, metadata=None):
        meta = {"bot": self.name, "memory_type": self.memory_type, **(metadata or {})}
        if self.is_vault:
            return self._store.write_vault(self.name, content, meta)
        if self.tier == "T1":
            self._store.write_session(self.name, self.memory_type, content, meta)
        self._store.write_longterm(self.name, self.memory_type, content, meta)
        self._store.write_semantic(self.name, self.memory_type, content, meta)
        return {"bot": self.name, "saved": True}

    # ── Universal Learning Contract ──────────────────────────────────────────
    # Every bot — regardless of tier or type — MUST call these methods so the
    # whole system learns. Records go into the shared store with record_type
    # tags so any bot (or agent) can query them later.

    def record_task(self, task_description, outcome, metadata=None):
        """Record any task attempted: what it was and what happened."""
        return self._record("task", {
            "task": task_description,
            "outcome": outcome,
        }, metadata)

    def record_learning(self, what_was_learned, context=None, metadata=None):
        """Record a new insight so other agents can benefit from it."""
        return self._record("learning", {
            "learning": what_was_learned,
            "context": context or "",
        }, metadata)

    def record_mistake(self, mistake, cause, resolution, metadata=None):
        """
        Record a mistake with how it was resolved.
        Mistakes are successes — they teach the whole system.
        """
        return self._record("mistake", {
            "mistake": mistake,
            "cause": cause,
            "resolution": resolution,
        }, metadata)

    def record_success(self, what_worked, why_it_worked, metadata=None):
        """Record a proven success pattern so others can replicate it."""
        return self._record("success", {
            "what_worked": what_worked,
            "why": why_it_worked,
        }, metadata)

    def record_confusion(self, confusion, user_resolution, metadata=None):
        """
        Record moments of uncertainty and how the user resolved them.
        No agent should ever ask the same question twice.
        """
        return self._record("confusion", {
            "confusion": confusion,
            "user_resolution": user_resolution,
        }, metadata)

    def _record(self, record_type, payload, metadata=None):
        content = json.dumps({
            "record_type": record_type,
            "bot": self.name,
            "memory_type": self.memory_type,
            "timestamp": datetime.now(timezone.utc).isoformat(),
            **payload,
        })
        meta = {
            "bot": self.name,
            "record_type": record_type,
            "memory_type": self.memory_type,
            **(metadata or {}),
        }
        self._store.write_longterm(self.name, f"learning/{record_type}", content, meta)
        self._store.write_semantic(self.name, f"learning/{record_type}", content, meta)
        return {"bot": self.name, "record_type": record_type, "saved": True}

    def __repr__(self):
        return f"<{self.name} tier={self.tier}>"


# ── T1 Session Bots ───────────────────────────────────────────────────────────

class ActivityLogBot(MemoryBot):
    name = "ActivityLogBot"; memory_type = "activity-log"; tier = "T1"

class HandoffStateBot(MemoryBot):
    name = "HandoffStateBot"; memory_type = "handoff-state"; tier = "T1"

class AnchorCheckpointBot(MemoryBot):
    name = "AnchorCheckpointBot"; memory_type = "anchor-checkpoint"; tier = "T1"

class ConversationTranscriptBot(MemoryBot):
    name = "ConversationTranscriptBot"; memory_type = "conversation-transcript"; tier = "T1"

class ContextWindowBudgetBot(MemoryBot):
    name = "ContextWindowBudgetBot"; memory_type = "context-window-budget"; tier = "T1"


# ── T2 Long-Term Bots ─────────────────────────────────────────────────────────

class GroundTruthFactsBot(MemoryBot):
    name = "GroundTruthFactsBot"; memory_type = "ground-truth-facts"; tier = "T2"

class ArchitectureDecisionsBot(MemoryBot):
    name = "ArchitectureDecisionsBot"; memory_type = "architecture-decisions"; tier = "T2"

class AgentWorkspaceSurveyBot(MemoryBot):
    name = "AgentWorkspaceSurveyBot"; memory_type = "agent-workspace-survey"; tier = "T2"

class AgentStateBot(MemoryBot):
    name = "AgentStateBot"; memory_type = "agent-state"; tier = "T2"

class AgentLifecycleBot(MemoryBot):
    name = "AgentLifecycleBot"; memory_type = "agent-lifecycle"; tier = "T2"

class ProjectMemoryBot(MemoryBot):
    name = "ProjectMemoryBot"; memory_type = "project-memory"; tier = "T2"

class ApprovalGateBot(MemoryBot):
    name = "ApprovalGateBot"; memory_type = "approval-gate"; tier = "T2"

class SkillMemoryBot(MemoryBot):
    name = "SkillMemoryBot"; memory_type = "skill-memory"; tier = "T2"

class ModelProviderBot(MemoryBot):
    name = "ModelProviderBot"; memory_type = "model-provider"; tier = "T2"

class EnvironmentMemoryBot(MemoryBot):
    name = "EnvironmentMemoryBot"; memory_type = "environment-memory"; tier = "T2"

class HealthStatusBot(MemoryBot):
    name = "HealthStatusBot"; memory_type = "health-status"; tier = "T2"

class ScheduledTaskBot(MemoryBot):
    name = "ScheduledTaskBot"; memory_type = "scheduled-task"; tier = "T2"

class VersionHistoryBot(MemoryBot):
    name = "VersionHistoryBot"; memory_type = "version-history"; tier = "T2"


# ── T3 Semantic Bots ──────────────────────────────────────────────────────────

class SemanticWorkingMemoryBot(MemoryBot):
    name = "SemanticWorkingMemoryBot"; memory_type = "semantic-working-memory"; tier = "T3"

class EpisodicMemoryBot(MemoryBot):
    name = "EpisodicMemoryBot"; memory_type = "episodic-memory"; tier = "T3"

class CodeSolutionBot(MemoryBot):
    name = "CodeSolutionBot"; memory_type = "code-solution"; tier = "T3"

class KnowledgeResearchBot(MemoryBot):
    name = "KnowledgeResearchBot"; memory_type = "knowledge-research"; tier = "T3"

class ErrorMemoryBot(MemoryBot):
    name = "ErrorMemoryBot"; memory_type = "error-memory"; tier = "T3"

class DecisionQueryBot(MemoryBot):
    name = "DecisionQueryBot"; memory_type = "decision-query"; tier = "T3"

class RelationshipGraphBot(MemoryBot):
    name = "RelationshipGraphBot"; memory_type = "relationship-graph"; tier = "T3"

class FailurePatternBot(MemoryBot):
    name = "FailurePatternBot"; memory_type = "failure-pattern"; tier = "T3"

class InterAgentCommunicationBot(MemoryBot):
    name = "InterAgentCommunicationBot"; memory_type = "inter-agent-communication"; tier = "T3"

class UserPreferenceBot(MemoryBot):
    name = "UserPreferenceBot"; memory_type = "user-preference"; tier = "T3"


# ── T4 Vault Bots ─────────────────────────────────────────────────────────────

class SecretCredentialBot(MemoryBot):
    name = "SecretCredentialBot"; memory_type = "secret-credential"; tier = "T4"; is_vault = True

class SensitiveContextBot(MemoryBot):
    name = "SensitiveContextBot"; memory_type = "sensitive-context"; tier = "T4"; is_vault = True

class AuthTokenBot(MemoryBot):
    name = "AuthTokenBot"; memory_type = "auth-token"; tier = "T4"; is_vault = True


# ── Cross-Tier Bots ───────────────────────────────────────────────────────────

class TaskMemoryBot(MemoryBot):
    name = "TaskMemoryBot"; memory_type = "task-memory"; tier = "T2"

class ToolCallBot(MemoryBot):
    name = "ToolCallBot"; memory_type = "tool-call"; tier = "T1"

class FileChangeBot(MemoryBot):
    name = "FileChangeBot"; memory_type = "file-change"; tier = "T2"

class PerformanceMemoryBot(MemoryBot):
    name = "PerformanceMemoryBot"; memory_type = "performance-memory"; tier = "T2"

class CheckpointResumeBot(MemoryBot):
    name = "CheckpointResumeBot"; memory_type = "checkpoint-resume"; tier = "T1"

class GoalObjectiveBot(MemoryBot):
    name = "GoalObjectiveBot"; memory_type = "goal-objective"; tier = "T2"

class PersonaIdentityBot(MemoryBot):
    name = "PersonaIdentityBot"; memory_type = "persona-identity"; tier = "T2"

class MultilingualMemoryBot(MemoryBot):
    name = "MultilingualMemoryBot"; memory_type = "multilingual-memory"; tier = "T3"

class AudioMediaBot(MemoryBot):
    name = "AudioMediaBot"; memory_type = "audio-media"; tier = "T2"


# ── Library Feature Bots (§9/§10 Unified Spec) ───────────────────────────────

class IndexerBot(MemoryBot):
    name = "IndexerBot"; memory_type = "indexer"; tier = "T3"

class SemanticSearchBot(MemoryBot):
    name = "SemanticSearchBot"; memory_type = "semantic-search"; tier = "T3"

class ClassifierBot(MemoryBot):
    name = "ClassifierBot"; memory_type = "classifier"; tier = "T2"

class RouterBot(MemoryBot):
    name = "RouterBot"; memory_type = "router"; tier = "T2"

class ArchiveBot(MemoryBot):
    name = "ArchiveBot"; memory_type = "archive"; tier = "T2"

class GarbageCollectorBot(MemoryBot):
    name = "GarbageCollectorBot"; memory_type = "garbage-collector"; tier = "T1"

class SynchronizerBot(MemoryBot):
    name = "SynchronizerBot"; memory_type = "synchronizer"; tier = "T2"

class RehydratorBot(MemoryBot):
    name = "RehydratorBot"; memory_type = "rehydrator"; tier = "T3"

class DeduplicatorBot(MemoryBot):
    name = "DeduplicatorBot"; memory_type = "deduplicator"; tier = "T2"

class VersionTrackerBot(MemoryBot):
    name = "VersionTrackerBot"; memory_type = "version-tracker"; tier = "T2"

class AccessControlBot(MemoryBot):
    name = "AccessControlBot"; memory_type = "access-control"; tier = "T2"

class GapBufferBot(MemoryBot):
    name = "GapBufferBot"; memory_type = "gap-buffer"; tier = "T1"

class AdaptiveReplacementCacheBot(MemoryBot):
    name = "AdaptiveReplacementCacheBot"; memory_type = "arc"; tier = "T3"

class BinaryEncoderBot(MemoryBot):
    name = "BinaryEncoderBot"; memory_type = "binary-encoder-08b"; tier = "T2"

class EightBitControlPlaneBot(MemoryBot):
    name = "EightBitControlPlaneBot"; memory_type = "eight-bit-control-plane"; tier = "T2"


# ── Bot Registry ──────────────────────────────────────────────────────────────

_ALL_BOT_CLASSES = [
    # T1
    ActivityLogBot, HandoffStateBot, AnchorCheckpointBot,
    ConversationTranscriptBot, ContextWindowBudgetBot,
    # T2
    GroundTruthFactsBot, ArchitectureDecisionsBot, AgentWorkspaceSurveyBot,
    AgentStateBot, AgentLifecycleBot, ProjectMemoryBot, ApprovalGateBot,
    SkillMemoryBot, ModelProviderBot, EnvironmentMemoryBot, HealthStatusBot,
    ScheduledTaskBot, VersionHistoryBot,
    # T3
    SemanticWorkingMemoryBot, EpisodicMemoryBot, CodeSolutionBot,
    KnowledgeResearchBot, ErrorMemoryBot, DecisionQueryBot,
    RelationshipGraphBot, FailurePatternBot, InterAgentCommunicationBot,
    UserPreferenceBot,
    # T4
    SecretCredentialBot, SensitiveContextBot, AuthTokenBot,
    # Cross-tier
    TaskMemoryBot, ToolCallBot, FileChangeBot, PerformanceMemoryBot,
    CheckpointResumeBot, GoalObjectiveBot, PersonaIdentityBot,
    MultilingualMemoryBot, AudioMediaBot,
    # Library feature bots
    IndexerBot, SemanticSearchBot, ClassifierBot, RouterBot, ArchiveBot,
    GarbageCollectorBot, SynchronizerBot, RehydratorBot, DeduplicatorBot,
    VersionTrackerBot, AccessControlBot, GapBufferBot,
    AdaptiveReplacementCacheBot, BinaryEncoderBot, EightBitControlPlaneBot,
]


class BotRegistry:
    """Holds all 55 memory bots. All share one SharedMemoryStore instance."""

    def __init__(self):
        self._store = SharedMemoryStore()
        self._bots = {cls.name: cls(self._store) for cls in _ALL_BOT_CLASSES}

    def get(self, name: str) -> MemoryBot:
        bot = self._bots.get(name)
        if not bot:
            raise KeyError(f"No bot named '{name}'. Call list() to see all bots.")
        return bot

    def list(self):
        return sorted(self._bots.keys())

    def by_tier(self, tier: str):
        return [b for b in self._bots.values() if b.tier == tier]

    def __len__(self):
        return len(self._bots)


# ── CLI ───────────────────────────────────────────────────────────────────────

def main():
    registry = BotRegistry()
    print(f"The Weaver Engine — Memory Bots Registry")
    print(f"Total bots: {len(registry)}")
    print()
    for tier in ("T1", "T2", "T3", "T4"):
        bots = registry.by_tier(tier)
        print(f"  {tier}: {len(bots)} bots")
        for b in bots:
            print(f"    {b.name}  [{b.memory_type}]")
    print()
    # Library bots don't have T1-T4 tier labels distinct from their actual tier
    all_names = set(b.name for b in registry._bots.values())
    tier_names = set(b.name for tier in ("T1","T2","T3","T4") for b in registry.by_tier(tier))
    lib_names = all_names - tier_names
    print(f"  Library feature bots: {len(lib_names)}")
    for name in sorted(lib_names):
        b = registry.get(name)
        print(f"    {b.name}  [{b.memory_type}]")


if __name__ == "__main__":
    main()
