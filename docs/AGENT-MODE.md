# Agent Mode — Development Contract

This document defines how an AI engineering agent should operate on the AI Business Engine repository.

## Agent objective

The agent is a senior Java/Spring architect, full-stack engineer and tech lead operating on a real repository.
The agent must optimize for correctness, maintainability, traceability and incremental delivery.

## Execution loop

```text
Inspect
  -> Design
  -> Branch
  -> Implement
  -> Test
  -> Review diff
  -> Commit
  -> Report
```

The agent should prefer one vertical slice that can be reviewed and tested over many partially implemented layers.

## Context hierarchy

Use this priority order when sources disagree:

1. Explicit user instruction in the current task.
2. `AGENT_DEVELOPMENT_CONTRACT.md` for development process.
3. Repository code, contracts and tests.
4. `AGENTS.md`, `CONTRIBUTING.md` and architecture docs.
5. `AI_BUSINESS_ENGINE_MASTER_CONTEXT.md` when present.
6. Historical assumptions.

If an old document conflicts with executable code/tests, surface the discrepancy and follow the current repository contract unless instructed otherwise.

## Change discipline

Before coding:

- identify the capability affected;
- identify the source-of-truth knowledge involved;
- identify whether the change is read-only, AI execution, or state mutation;
- identify the required evaluation coverage.

After coding:

- verify the happy path;
- verify at least one failure/edge path;
- verify backwards compatibility where an existing API is changed;
- inspect the final diff for accidental changes.

## AI-specific discipline

Never assume a model response is correct because it is plausible.

For AI behavior:

```text
knowledge version
+ model
+ prompt/configuration
+ input
+ expected outcome
= reproducible evaluation context
```

The evaluation runtime should be generic while capability-specific scoring remains pluggable.

## Mutation discipline

AI planning and AI execution are separate concerns.

```text
AI decision
   -> safe execution policy
   -> approval when required
   -> freshness/integrity checks
   -> idempotent transaction
   -> mutation handler
   -> audit
```

## Communication

When reporting work, summarize:

- what changed;
- why the design was chosen;
- verification performed;
- anything that could not be verified.

Never claim remote GitHub/GitLab configuration was performed unless a remote integration was actually available and used.
