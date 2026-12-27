# AI Business Engine — AI-Native Business Runtime V0.9

**AI Business Engine** is an AI-native business execution platform that turns validated, versioned business knowledge into controlled and auditable operations. It combines a Spring Boot API, a React interface, retrieval-augmented generation (RAG), local language models, safe execution controls and automated reliability evaluation.

The project explores a practical alternative to embedding every business rule in large procedural service layers: business algorithms, rules, exceptions and examples are managed as versioned knowledge, reviewed by experts and consumed by a governed AI runtime.

**Core topics:** AI business automation, business knowledge management, local LLM, RAG, knowledge graph, safe AI execution, human approval, audit trail, evaluation and regression testing.

*Résumé en français :* AI Business Engine est une plateforme d’exécution métier pilotée par l’IA. Elle transforme des règles et procédures validées en connaissances versionnées, puis les exploite avec un moteur IA gouverné, du RAG, des modèles locaux, des contrôles d’approbation humaine et une traçabilité des opérations.

## Engineering Agent Contract

Development work follows [`AGENT_DEVELOPMENT_CONTRACT.md`](./AGENT_DEVELOPMENT_CONTRACT.md). The repository-specific `AGENTS.md` adds AI Business Engine architectural invariants.

The current Git strategy is trunk-based development with short-lived branches, Conventional Commits, CI quality gates and human review through Pull Requests.

## Vision

The long-term objective is not to put a chatbot around traditional software. It is to move business execution itself from large procedural service layers toward an AI Business Engine that executes explicit, versioned business knowledge.

Traditional:

```text
UI -> Controller -> Service -> Business Logic -> DAO -> DB
```

Target:

```text
UI / Chat / API
    -> AI Router
    -> generic Business Capability Gateway
    -> Business Capability Handler
    -> Business AI Engine
    -> Business Knowledge / RAG
    -> Local LLM
    -> structured business result
    -> UI / API / data actions
```

## V0.6 goal — Knowledge Engineering

V0.6 introduces the pipeline that turns real business material into runtime knowledge:

```text
Functional specification / documentation / expert notes
                |
                v
         Knowledge Intake
                |
                v
       AI Knowledge Extraction
                |
                v
       Structured Knowledge Draft
                |
                v
          DRAFT -> REVIEWED
                |
                v
             PUBLISHED
                |
        +-------+-------+
        |               |
        v               v
   AI Execution       pgvector RAG
```

The key principle is that **a business algorithm is stored as versioned knowledge, not hidden inside a large procedural service class**.

## Knowledge lifecycle

A knowledge source must pass through:

```text
DRAFT
  -> REVIEWED
  -> PUBLISHED
  -> SUPERSEDED (when a newer version is published)
```

Only `PUBLISHED` knowledge is eligible as authoritative runtime knowledge.

## Knowledge Studio

React now exposes a Knowledge Studio where an expert can upload `.md`, `.txt` or `.json` source material.

For Markdown/text sources, the local LLM extracts:

- purpose
- ordered business algorithm
- matching priorities
- business rules
- business exceptions
- constraints
- worked examples
- expert guidance

JSON sources can be validated directly against the structured business knowledge contract.

The normalized knowledge is stored with:

- capability
- domain
- version
- source name/type
- SHA-256 provenance hash
- author
- lifecycle status
- timestamps
- normalized JSON

## Important architectural boundary

```text
Tool / Gateway
    = technical boundary

Business Knowledge
    = business policy and algorithm

AI Business Engine
    = business execution

Database / API tools
    = controlled access to external state
```

The goal is explicitly **not** to make a faster calculator than deterministic code. The experiment is to determine how far validated business algorithms can be executed directly by an AI runtime without re-encoding the whole algorithm as a large procedural service layer.

## Main endpoints

- `GET /api/v1/reconciliation/workspace`
- `POST /api/v1/reconciliation/execute`
- `POST /api/v1/chat`
- `GET /api/v1/capabilities`
- `POST /api/v1/capabilities/execute`
- `GET /api/v1/knowledge/capabilities/{capability}/search?q=...`
- `GET /api/v1/knowledge/versions`
- `POST /api/v1/knowledge/versions/intake`
- `GET /api/v1/knowledge/versions/{id}`
- `GET /api/v1/knowledge/versions/{id}/document`
- `POST /api/v1/knowledge/versions/{id}/review`
- `POST /api/v1/knowledge/versions/{id}/publish`
- `GET /api/v1/ai/executions`

## Local run

Prerequisites:

- Java 21+
- Maven 3.9+
- Node.js 20+
- Ollama

```bash
ollama pull qwen3:8b
```

Backend:

```bash
cd backend
mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

For full RAG mode:

```bash
docker compose up -d postgres ollama
ollama pull qwen3:8b
ollama pull nomic-embed-text
cd backend
SPRING_PROFILES_ACTIVE=rag mvn spring-boot:run
```

## Current capabilities

```text
build_bank_reconciliation
search_business_knowledge
```

The next architectural step is to make the capability registry consume published knowledge contracts dynamically, then add safe execution controls before allowing the AI runtime to mutate business state.


## V0.6 — Base de connaissance vivante
La Base de connaissance est persistée et alimentée à chaque nouvelle connaissance. Une mise à jour incrémentale fusionne la nouvelle source avec la dernière version publiée, produit une nouvelle version DRAFT, puis suit REVIEWED → PUBLISHED. Le RAG indexe la Base de connaissance publiée ; il ne constitue pas la base elle-même.


## V0.7 — Safe Execution

Le runtime de safe execution protège toute mutation métier issue d'une décision AI : classification du risque, permissions, approbation humaine, séparation des responsabilités, vérification de fraîcheur de la Business Knowledge, idempotence, transaction et audit. Voir `docs/V0.7-SAFE-EXECUTION.md`.

Endpoints :

- `POST /api/v1/safe-executions/plan`
- `POST /api/v1/safe-executions/{id}/approve`
- `POST /api/v1/safe-executions/{id}/reject`
- `POST /api/v1/safe-executions/{id}/execute`
- `GET /api/v1/safe-executions`
- `GET /api/v1/safe-executions/{id}`
- `GET /api/v1/safe-executions/{id}/audit`


### V0.8 — Knowledge Graph

La Base de connaissance publiée est maintenant matérialisée dans un graphe relationnel versionné. Il permet de relier capabilities, versions, sources, algorithmes, règles, exceptions, contraintes et exemples, puis d'analyser l'impact d'une modification métier.


## V0.8 — Knowledge Graph & Impact Analysis

The published Business Knowledge Base is now materialized as a versioned relational graph connecting capabilities, knowledge versions, source documents, algorithms, rules, exceptions, constraints, examples and expert guidance.

Impact analysis can answer which capabilities and pending/approved Safe Execution plans may be affected when a knowledge element changes.

Endpoints:

- `GET /api/v1/knowledge/graph/{capability}`
- `GET /api/v1/knowledge/graph/impact?nodeKey=...&depth=4`
- `POST /api/v1/knowledge/graph/edges`

## V0.9 — Evaluation & Reliability Engine

V0.9 introduces a regression/evaluation layer for the AI Business Engine. The first golden dataset targets `build_bank_reconciliation` and compares the AI result to an explicit expected business outcome.

```text
Golden cases
    -> AI Business Engine
    -> structured result
    -> business scorer
    -> pass/fail + metrics
    -> persisted evaluation run
```

The evaluation run stores:

- dataset key
- capability
- business knowledge version
- model
- pass/fail status
- score
- status accuracy
- match accuracy
- mean confidence for successful cases
- per-case decision comparison

Endpoint examples:

```text
POST /api/v1/evaluations/run?dataset=bank-reconciliation-v1
GET  /api/v1/evaluations/runs
GET  /api/v1/evaluations/runs/{id}/report
```

The goal is to measure whether the AI can execute a validated business algorithm reliably, and to detect regressions after a knowledge, model or prompt change.

## Git workflow

The project uses **Trunk-Based Development**. `main` is the only long-lived branch.

Allowed short-lived branches:

```text
feature/*
fix/*
refactor/*
test/*
security/*
docs/*
chore/*
perf/*
ci/*
knowledge/*
```

There is intentionally no permanent `develop`, `release/*` or `hotfix/*` branch.

Every change goes through a pull request, CI, review and squash merge into `main`. Releases are immutable semantic-version tags such as `v0.10.0`.

See [CONTRIBUTING.md](CONTRIBUTING.md), [docs/GIT-WORKFLOW.md](docs/GIT-WORKFLOW.md) and [docs/RELEASE-PROCESS.md](docs/RELEASE-PROCESS.md).

## V0.10 — Generic Evaluation Runtime

The evaluation orchestration is now generic. Capability-specific semantics are implemented by pluggable evaluation adapters, while the runtime owns dataset discovery, routing and persistence.

Current adapter:

```text
build_bank_reconciliation
  -> bank-reconciliation-v1
  -> BankReconciliationEvaluationAdapter
```

Future capabilities can add their own adapter without changing the evaluation controller or runtime.
