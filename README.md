# AI Business Engine

<p align="center">
  <img src="docs/images/ai-business-engine-banner.svg" alt="AI Business Engine — business knowledge, AI runtime, safe execution and evaluation" width="100%" />
</p>

<p align="center">
  <strong>An open-source, AI-native runtime for business execution.</strong><br/>
  Turn versioned business knowledge into structured, evaluated and controlled AI execution.
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: GPL-3.0-only" src="https://img.shields.io/badge/License-GPL--3.0--only-blue.svg"></a>
  <img alt="Status: experimental" src="https://img.shields.io/badge/status-experimental-orange.svg">
  <img alt="Java" src="https://img.shields.io/badge/Java-21%2B-orange">
  <img alt="React" src="https://img.shields.io/badge/React-TypeScript-61DAFB">
</p>

> **Project status:** experimental / active development. This repository explores an architecture; it is not yet a production-ready business execution platform. Validate every AI-generated decision against your own requirements before using it in a real business process.

## The idea

AI Business Engine explores a different way to build business software. Instead of encoding every complex business algorithm in large procedural service classes, the system makes explicit, versioned business knowledge available to an AI runtime.

The goal is not simply to add a chatbot to an existing application. It is to experiment with AI-assisted execution of business capabilities, with traceability, evaluation and controlled access to external state.

## Architecture at a glance

```mermaid
flowchart TB
    U["Frontend / Chatbot / API"] --> C["Controller & Orchestration"]
    C --> G["Business Capability Gateway"]
    G --> R["AI Business Runtime"]
    R <--> K["Versioned Business Knowledge"]
    K <--> V["RAG / pgvector"]
    R <--> L["Local LLM (Ollama)"]
    R --> E["Structured business result"]
    R --> S["Safe Execution"]
    S --> T["Tools / APIs / Database"]
    R --> Q["Evaluation & Reliability"]
    Q --> D["Golden datasets, scores & reports"]
```

### Core principles

- **Knowledge is explicit and versioned:** algorithms, rules, exceptions, constraints and examples are maintained as business knowledge.
- **RAG is an access mechanism, not the source of truth:** published knowledge remains the authoritative source.
- **Tools are technical boundaries:** they expose controlled capabilities and external state; they should not hide the business algorithm in another oversized procedural service.
- **Execution must be measurable:** golden datasets and evaluation reports help detect regressions.
- **Mutations must be controlled:** risk classification, permissions, approvals, idempotency, transactions and audit belong in the safe-execution path. Write operations are disabled by default because the current prototype does not yet derive roles from a trusted authenticated identity provider.
- **Local-first experimentation:** the current integration uses a local LLM through Ollama.

## Current implementation

The repository currently contains an initial bank-reconciliation use case and the foundations below:

| Area | Purpose |
|---|---|
| Business Knowledge Base | Persisted, versioned business algorithms and rules |
| Knowledge lifecycle | DRAFT → REVIEWED → PUBLISHED → SUPERSEDED |
| Knowledge ingestion | Import Markdown, text and structured JSON knowledge |
| RAG | Retrieve relevant published knowledge |
| Knowledge Graph | Relate capabilities, versions, sources and business concepts |
| Safe Execution | Gate and audit potentially mutating actions |
| Evaluation Engine | Run golden datasets and compare expected business outcomes |
| Generic Evaluation Runtime | Reuse evaluation orchestration through capability adapters |

The current evaluation adapter targets `build_bank_reconciliation` and the `bank-reconciliation-v1` dataset. Other capabilities require their own validated knowledge and evaluation coverage.

**Security boundary:** safe-execution write, approval and rejection operations are disabled by default (`SAFE_EXECUTION_WRITES_ENABLED=false`). Knowledge intake, review, publication and graph mutations are also disabled by default (`KNOWLEDGE_WRITES_ENABLED=false`). Do not enable either flag in a deployed environment until a trusted server-side identity provider, role mapping and authorization integration have been implemented and reviewed. Roles or actor names supplied by an HTTP client are not trusted credentials.

## Technology

- Backend: Java 21+, Spring Boot, Maven
- Frontend: React, TypeScript, Vite
- Local model runtime: Ollama
- Persistence and retrieval: PostgreSQL / pgvector (RAG profile)
- Testing and evaluation: Java tests, frontend build, golden business datasets

## Run locally

### Prerequisites

- Java 21+
- Maven 3.9+
- Node.js 20+
- Ollama

Pull the default model:

```bash
ollama pull qwen3:8b
```

Start the backend:

```bash
cd backend
mvn spring-boot:run
```

Start the frontend in another terminal:

```bash
cd frontend
npm install
npm run dev
```

For the PostgreSQL + pgvector RAG profile:

```bash
docker compose up -d postgres ollama
ollama pull qwen3:8b
ollama pull nomic-embed-text
cd backend
SPRING_PROFILES_ACTIVE=rag mvn spring-boot:run
```

Check the configuration files and project documentation for environment-specific settings before running.

## API surface

The current API includes, among others:

- `GET /api/v1/reconciliation/workspace`
- `POST /api/v1/reconciliation/execute`
- `POST /api/v1/chat`
- `GET /api/v1/capabilities`
- `POST /api/v1/capabilities/execute`
- `/api/v1/knowledge/**`
- `/api/v1/safe-executions/**`
- `/api/v1/evaluations/**`

See the backend controllers and documentation for the exact request and response contracts.

## Development and contribution

We welcome bug reports, architectural discussions, documentation improvements and code contributions.

1. Read [CONTRIBUTING.md](CONTRIBUTING.md).
2. Check existing issues and pull requests before starting substantial work.
3. Open an issue to discuss significant architectural changes.
4. Create a short-lived branch from `main`.
5. Submit a pull request with tests and a clear explanation.

The project follows trunk-based development, Conventional Commits and human-reviewed pull requests. See [AGENT_DEVELOPMENT_CONTRACT.md](AGENT_DEVELOPMENT_CONTRACT.md) for the repository's engineering workflow.

Please also read our [Code of Conduct](CODE_OF_CONDUCT.md) and [Security Policy](SECURITY.md).

## Roadmap direction

The next steps are to strengthen the generic capability lifecycle, expand golden datasets beyond bank reconciliation, improve evaluation and observability, and harden safe execution. These are development directions, not promises of production readiness.

## License

This project is licensed under the **GNU General Public License v3.0 only (GPL-3.0-only)**. See [LICENSE](LICENSE).

GPL-3.0 allows commercial use, modification and distribution subject to its copyleft conditions. In particular, distributions of the program or derivative works must provide corresponding source under GPL-3.0. Unlike AGPL-3.0, GPL-3.0 does not add a network-interaction source-offer requirement solely because users interact with a modified version over a network.

## Project discovery

AI Business Engine is an open-source AI-native business runtime for executing versioned business knowledge, business rules and workflows with local language models, retrieval-augmented generation (RAG), knowledge graphs, controlled execution and regression evaluation. It is designed for developers and software architects exploring AI-native enterprise software, governed business automation and reliable LLM-powered business applications.

<!-- search-discovery-summary -->
