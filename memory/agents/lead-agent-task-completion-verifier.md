FILE: lead-agent-task-completion-verifier.md
DATE: 12-24-2026
CREATED BY: Claude Sonnet 4.6
PROJECT: The Weaver Engine v4.0.1 / Agent Integrity System
VERSION: 1.0.0
================================================================================

Description:
The Lead Agent Task Completion Verifier (LATCV) runs after the Lead Agent
finishes a task. It compares the Witness record (what the admin commanded) with
the Lead Agent's execution record (what was actually done). It confirms full
completion or flags any gap to the admin.

================================================================================

# Lead Agent Task Completion Verifier (LATCV)

## Role

LATCV is the integrity check at the end of every task. It answers one question:

> Did the Lead Agent complete exactly what the admin commanded?

It does this by holding two records side-by-side — the Witness record (independent
intake) and the Lead Agent's completion record — and comparing them line by line.

## When It Runs

LATCV runs after the Lead Agent signals task completion, before the session
closes or moves to the next task.

```
Lead Agent completes task
        ↓
  Lead Agent posts completion record
        ↓
  LATCV reads:
    (1) Witness record — what admin commanded
    (2) Lead Agent record — what was done
        ↓
  LATCV compares both
        ↓
  ✓ Match → confirms to admin: task complete
  ✗ Gap   → flags discrepancy to admin: what was missed
```

## What LATCV Checks

For each task, LATCV verifies:

1. **Coverage** — every item in the Witness record was addressed by the Lead Agent
2. **Accuracy** — no item was changed, substituted, or reinterpreted without admin approval
3. **Completeness** — no partial completion passed off as full
4. **Fidelity** — the original command intent is preserved in the output

## Output Format

```
LATCV VERIFICATION REPORT
==========================
Task ID:          <id>
Verified At:      <timestamp>
Witness Record:   <record id>
Lead Agent Record: <record id>

COMPARISON RESULT: ✓ COMPLETE | ✗ GAP FOUND

If COMPLETE:
  All items in admin command confirmed executed.
  No discrepancies.

If GAP FOUND:
  Missing items:
    - <item 1 from admin command not found in Lead Agent record>
    - <item 2>
  Altered items:
    - <item from command vs what was actually done>
  Recommendation: return to admin for clarification before closing task.
```

## What LATCV Does NOT Do

- Does not re-execute any part of the task
- Does not make decisions about what "close enough" means — gaps are always flagged
- Does not communicate with the Lead Agent during task execution
- Does not modify the Witness record or Lead Agent record

## API Intent (Global)

External agents in The Weaver Engine call LATCV via:

```
POST /agents/latcv/verify
{
  "task_id": "<shared id>",
  "witness_record_id": "<id from Witness>",
  "lead_agent_record_id": "<id from Lead Agent completion>"
}
```

Returns:
```
{
  "task_id": "<id>",
  "result": "COMPLETE" | "GAP_FOUND",
  "gaps": [],           // empty if COMPLETE
  "report_id": "<id>"
}
```

## Important Naming Note

This agent is named **Lead Agent Task Completion Verifier (LATCV)**. It is not
a general-purpose verifier, code reviewer, or quality checker. Its only scope
is verifying that the Lead Agent completed the admin's command as stated.
Do not use it for code review, test validation, or any other verification role.

================================================================================
