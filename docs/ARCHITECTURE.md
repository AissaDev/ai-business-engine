# Architecture — AI Business Engine V0.4

## Vision

The project is a testbed for AI-native business software. The goal is not to wrap a chatbot around a traditional application, but to move business execution from large procedural service layers toward an AI Business Engine that executes explicit, versioned business knowledge.

## V0.4 runtime

```text
React / API / Chat
        |
        v
    AI Router
        |
        | selects from registered capabilities
        v
execute_business_capability (generic gateway tool)
        |
        v
Business Capability Registry
        |
        +----------------------+----------------------+
        |                                             |
        v                                             v
build_bank_reconciliation                   search_business_knowledge
        |                                             |
        v                                             v
Business AI Engine                         Knowledge Retriever
        |
        +---- Business Knowledge / RAG
        |
        +---- Local LLM (Ollama)
        |
        v
Structured business result
        |
        v
Technical invariant validation
        |
        v
API / UI / audit
```

## Key principle

The chat model is now responsible for routing to a registered business capability. It does not receive a separate hard-coded reconciliation tool list in `ChatService`.

The application exposes one generic capability gateway tool:

```text
execute_business_capability(capability, parameters)
```

The gateway validates the capability name, resolves the handler from the registry, and executes the capability.

This keeps the transport/tool boundary generic while allowing individual capabilities to have their own input contract.

## Capability handler boundary

`BusinessCapabilityHandler` is an adapter boundary:

```text
BusinessCapabilityHandler
        |
        +--> read data / call external systems
        +--> prepare execution context
        +--> invoke AI Business Engine
        +--> validate / normalize result
```

The handler is deliberately not the location for a 1000-line business algorithm.

For bank reconciliation:

```text
BankReconciliationCapability
        |
        +--> loads bank transactions
        +--> loads accounting entries
        +--> filters technical input window
        +--> calls BusinessAiEngine
```

The reconciliation algorithm remains in Business Knowledge.

## AI routing

The router is currently implemented through Spring AI tool calling:

```text
User message
   |
   v
ChatClient
   |
   | model sees capability catalog + generic gateway tool
   v
LLM decides:
   capability = build_bank_reconciliation
   parameters = {from, to}
   |
   v
execute_business_capability
   |
   v
BusinessCapabilityGateway
```

Spring AI's `ChatClient` handles the tool calling loop; the application remains the owner of the actual tool execution. Dynamic/name-based tool resolution and MCP can later be introduced without changing the business capability contract.

## Why use one generic gateway now?

The project is deliberately small at V0.4. With only a handful of capabilities, sending every tool definition directly to the model is manageable. Spring AI documents that tool definition growth becomes a context problem at larger tool counts and provides progressive tool disclosure through `ToolSearchToolCallingAdvisor`; we will consider that once the registry grows.

## Business Knowledge

Knowledge is structured into:

- purpose
- algorithm
- priorities
- rules
- constraints
- examples
- expert guidance

V0.3 already supports classpath knowledge and pgvector retrieval. V0.4 keeps that boundary unchanged.

## Direct API vs Chat

Two paths intentionally converge on the same gateway:

```text
UI button
    -> POST /api/v1/reconciliation/execute
    -> BusinessCapabilityGateway

Chat
    -> LLM tool selection
    -> execute_business_capability
    -> BusinessCapabilityGateway
```

This is an important architectural invariant: the UI and the chatbot must not have different business implementations.

## Next

1. V0.5 — knowledge ingestion from specifications, documents and expert annotations.
2. V0.6 — execution safety: permissions, approval, idempotency and transaction boundaries.
3. V0.7 — generic input/output schemas per capability and model-independent execution.
4. V1 — multiple domains, tenant isolation, observability and benchmark against traditional business services.

## V0.6 — Business Knowledge Base vs RAG

The authoritative business knowledge is persisted independently from retrieval technology.

```text
Sources / Experts
      ↓
Knowledge Intake + AI extraction/merge
      ↓
Versioned Business Knowledge
      ↓
DRAFT → REVIEWED → PUBLISHED
      ↓
Business Knowledge Base (authoritative)
      ├── algorithms
      ├── rules
      ├── constraints
      ├── examples
      └── expert guidance
      ↓
RAG / pgvector index
      ↓
AI Business Engine
```

RAG is therefore a projection/index of the knowledge base, not the knowledge base itself. New knowledge creates a new version and the published current state is re-projected to the RAG index.

## Safe Execution boundary (V0.7)

The AI Business Engine can calculate and decide, but it must not directly mutate persistent business state.

```text
AI Business Engine
       |
       v
Decision / proposed mutation
       |
       v
Safe Execution Runtime
  - risk
  - permissions
  - approval
  - knowledge freshness
  - idempotency
  - transaction
  - audit
       |
       v
Business write adapter
       |
       v
Database
```

For `build_bank_reconciliation`, the LLM decides which transactions are MATCHED/REVIEW/UNMATCHED. The write adapter only persists that already-validated decision; it does not recompute the reconciliation algorithm.
