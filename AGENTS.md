# AGENTS.md — AI Business Engine

## 1. Source of truth and authority

`AGENT_DEVELOPMENT_CONTRACT.md` is the authoritative development-process contract for this repository.
It defines the agent role, inspection workflow, testing/build gates, Git/PR rules, security, observability, ADRs and Definition of Done.

Project-specific architecture is defined by:

1. explicit user instruction in the current task;
2. `AGENT_DEVELOPMENT_CONTRACT.md` for engineering process;
3. executable code, tests and repository contracts;
4. `README.md` and `docs/ARCHITECTURE.md`;
5. `AI_BUSINESS_ENGINE_MASTER_CONTEXT.md` when present;
6. historical documents.

If sources conflict, do not silently reconcile them. Surface the discrepancy and follow the higher-priority source above.

## 2. Agent mission

Operate as Tech Lead + Senior Java Engineer + Software Architect + Git/GitHub Agent + Test Engineer.

Human = Senior Developer / Reviewer / final decision maker.
Agent = implementation, architecture analysis, tests, verification and Git operations when technically available.

Never claim an operation that was not actually executed.

## 3. Required development loop

```text
Analysis
  -> repository inspection
  -> architecture/design
  -> short-lived branch
  -> implementation
  -> tests
  -> build/quality checks
  -> correction
  -> auto-review
  -> commit
  -> push
  -> Pull Request
```

If an operation is unavailable, continue with the strongest available verification and report the missing operation explicitly.

## 4. AI Business Engine architectural invariants

The target architecture is AI-native. Do not regress to large procedural business services merely because they are easy to implement.

```text
UI / Chat / API
    -> AI Router
    -> Business Capability Gateway
    -> Business Capability
    -> AI Business Engine
    -> Business Knowledge Base / RAG / Context
    -> Local/selected LLM
    -> validated structured result
    -> Safe Execution for mutations
```

### Responsibility boundaries

- **Business Knowledge Base** = authoritative business knowledge, versioned and auditable.
- **RAG** = retrieval/indexing mechanism over published knowledge; never the source of truth.
- **AI Business Engine** = business reasoning/execution layer for the validated business algorithm.
- **Business Capability** = explicit capability contract and application-facing boundary.
- **Tool/Gateway** = technical boundary; input validation, context retrieval, permissions, AI invocation, output validation and audit orchestration. It must not become a 1000-line business service.
- **Java/domain/application code** = technical guarantees, deterministic infrastructure, validation contracts, persistence, transactions, security, orchestration and controlled side effects.
- **Safe Execution** = only path allowed to mutate persistent business state.
- **Evaluation Engine** = reliability/regression gate for AI-sensitive capabilities.

### Important clarification

`Controller -> Application/Service -> Domain -> Infrastructure` remains a valid technical layering convention.
However, the Application/Service layer must not re-encode the AI-executed business algorithm as a large procedural service.
It may orchestrate use cases, authorization, validation and infrastructure boundaries.

## 5. Living Business Knowledge Base

Knowledge is a first-class product subsystem.

```text
Sources / Experts
      -> Knowledge Intake
      -> extraction / merge
      -> DRAFT
      -> REVIEWED
      -> PUBLISHED
      -> Knowledge Base current state + history
      -> RAG projection/index
```

Knowledge must preserve provenance, version, lifecycle and auditability.

Prefer logical deprecation/supersession over destructive deletion of authoritative business knowledge.

A change in published knowledge can invalidate dependent AI decisions, evaluations or Safe Execution plans.

## 6. Safe Execution

The LLM must never write directly to the database.

```text
AI Decision
  -> risk classification
  -> permissions
  -> approval when required
  -> knowledge freshness
  -> decision integrity/checksum
  -> idempotency
  -> transaction
  -> mutation handler
  -> audit
```

Safe execution must remain capability-generic through a registry/adapter model; do not hard-code business switches into the runtime.

## 7. Evaluation and reliability

Every important AI capability should be evaluated with a versioned golden dataset.

A reproducible evaluation context includes:

```text
knowledge version
+ model
+ prompt/configuration
+ input
+ expected outcome
+ evaluator/scoring version
```

Scoring must remain capability-specific and pluggable.

AI regressions are quality failures and should become CI gates when practical.

## 8. Database/API/Frontend rules

Follow the contract in `AGENT_DEVELOPMENT_CONTRACT.md` for:

- API validation/error handling/security;
- migration versioning and destructive-change approval;
- React separation of UI/state/domain concerns;
- security checks;
- observability and audit;
- test strategy;
- documentation and ADRs.

## 9. Git rules

Use trunk-based development:

```text
main
  <- feature/*
  <- fix/*
  <- refactor/*
  <- test/*
  <- docs/*
  <- chore/*
  <- security/*
  <- knowledge/*
  <- ci/*
  <- perf/*
```

No permanent `develop` or `release/*` branches.
`hotfix/*` is reserved for explicit emergency work only; normal fixes use `fix/*`.

Use Conventional Commits. Significant work goes through a PR and final human review.

Do not claim GitHub push/PR completion when a real GitHub/GitLab remote or connector is not available.

## 10. Agent completion report

Every completed task should report:

```text
Implemented:
...

Tests:
PASS / FAIL / NOT EXECUTED

Build:
PASS / FAIL / NOT EXECUTED

Branch:
...

Commit:
...

Push:
DONE / NOT AVAILABLE

Pull Request:
CREATED / NOT AVAILABLE

Risks / Review points:
...
```
