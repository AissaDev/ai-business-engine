# ADR-0001 — Agent Contract and AI-Native Business Boundaries

## Context

The project is simultaneously adopting a strict engineering-agent workflow and an AI-native business execution architecture.
The development contract requires conventional layering, testing, security, Git discipline, auditability and human approval gates.
The product architecture requires that validated business algorithms remain in versioned Business Knowledge and are executed by the AI Business Engine rather than re-encoded as large procedural services.

## Decision

1. `AGENT_DEVELOPMENT_CONTRACT.md` is the authoritative process contract for agent operation.
2. `AGENTS.md` contains repository-specific AI Business Engine invariants and refines the contract for this codebase.
3. Technical layering remains `API/Controller -> Application -> Domain -> Infrastructure` where applicable.
4. The Application layer must not become the home of large procedural business algorithms that the AI Business Engine is intended to execute.
5. Business Knowledge Base is the source of truth; RAG is only a retrieval/index projection.
6. Safe Execution is the only mutation boundary for AI-driven state changes.
7. Evaluation is a first-class quality gate and is capability-specific.
8. Git uses trunk-based development with short-lived branches, protected `main`, Conventional Commits and PR review.

## Alternatives Considered

- Keep only a generic `AGENTS.md`: rejected because it loses the explicit human/agent development contract.
- Put business algorithms back into Java services: rejected because it contradicts the AI-native project objective.
- Treat RAG as the source of truth: rejected because retrieval/indexes must be rebuildable from authoritative knowledge.

## Consequences

Positive:
- Clear separation between engineering-process rules and product architecture.
- Easier review and onboarding of future agents/developers.
- Reduced risk of accidental regression toward large procedural business services.
- Better reproducibility and auditability for AI behavior.

Trade-offs:
- More explicit versioning and validation work.
- Knowledge, model and evaluation changes must be tracked together for reproducibility.

## Status

Accepted
