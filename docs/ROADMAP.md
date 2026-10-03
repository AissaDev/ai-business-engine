# Roadmap

## V0.1 — Executable POC
- React workspace
- Spring Boot API
- local Ollama
- first reconciliation capability

## V0.2 — Business execution contract
- structured business knowledge
- ordered algorithm
- technical invariant validation
- execution IDs and audit log
- challenging reconciliation demo dataset

## V0.3 — Business Knowledge + RAG
- capability registry
- retrieval interface
- classpath fallback
- pgvector persistence profile
- local Ollama embeddings
- retrieved knowledge sources shown in UI

## V0.4 — Generic AI Router
- generic capability gateway tool
- capability registry with versioned contracts
- LLM-driven capability selection
- read-only knowledge capability
- direct API and chat paths converge on the same gateway

## V0.5 — Knowledge Engineering ✅
- source document intake
- AI extraction to structured business knowledge
- provenance SHA-256
- knowledge lifecycle: DRAFT -> REVIEWED -> PUBLISHED -> SUPERSEDED
- expert review endpoint
- Knowledge Studio UI
- published knowledge becomes the authoritative runtime source
- pgvector indexing hook on publication

## V0.6 — Safe execution
- human approval for writes
- permissions and tenant context
- transaction boundaries
- idempotency
- rollback / compensation
- full execution tracing
- refusal and escalation policies

## V0.7 — Generic capability contracts
- typed input schemas per capability
- typed output schemas per capability
- schema/version compatibility
- model/provider abstraction
- MCP capability adapters
- dynamic capability catalog from published knowledge

## V0.8 — Knowledge Graph + Impact Analysis ✅
- versioned knowledge graph
- capability/version/source/item nodes
- algorithm → rules/exceptions/constraints/examples dependencies
- impact analysis API
- detection of pending/approved safe executions potentially affected
- React graph and impact workspace

## Next — Evaluation and reliability
- golden datasets per capability
- deterministic reference implementations for benchmarking only
- AI execution scoring
- regression tests against knowledge versions
- adversarial business cases
- confidence calibration

## V1 — AI-native business runtime
- multiple domains and capabilities
- production observability
- tenant isolation
- model routing and fallback
- progressive tool disclosure for large capability catalogs
- end-to-end auditability

## V0.6 — Living Business Knowledge Base

- [x] Persist authoritative knowledge items separately from version snapshots
- [x] Bootstrap initial knowledge into the base
- [x] Incremental knowledge merge into a new DRAFT version
- [x] Keep old versions and mark current items SUPERSEDED on publication
- [x] Rebuild pgvector from the published knowledge base
- [x] Knowledge Studio view of the current authoritative base


## V0.7 — Safe Execution Runtime

- [x] Risk classification
- [x] Role-based planning/approval/execution policy (demo boundary)
- [x] Separation of duties
- [x] Idempotency key
- [x] Knowledge-version freshness gate
- [x] Transactional reconciliation mutation
- [x] Safe execution audit trail
- [x] React Safe Execution workspace

Next: replace demo roles with Spring Security/OIDC, add persistent approval policies per capability/domain, and generalize write executors beyond reconciliation.

## V0.9 — Evaluation & Reliability

- Golden business datasets
- Automated AI-vs-expected scoring
- Persisted evaluation runs
- Knowledge/model traceability
- Regression history
- Next: generic capability evaluation adapters and benchmark suites
