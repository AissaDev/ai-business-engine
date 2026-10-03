# Contributing

## Git workflow

This repository uses **trunk-based development**. `main` is the only long-lived branch.

Allowed short-lived branches:

- `feature/<name>`
- `fix/<name>`
- `refactor/<name>`
- `test/<name>`
- `security/<name>`
- `docs/<name>`
- `chore/<name>`
- `perf/<name>`
- `ci/<name>`
- `knowledge/<name>`

Do not create permanent `develop`, `release/*`, or `hotfix/*` branches.

## Standard flow

```text
main
  -> short-lived branch
  -> Pull Request
  -> CI + review
  -> squash merge
  -> main
```

Keep branches small and short-lived. Rebase on `main` before merging when needed.

## Commit convention

Use Conventional Commits because the squash merge title becomes the release history entry:

```text
feat(scope): add capability
fix(scope): correct matching edge case
knowledge(scope): update rule
security(scope): reject stale execution
refactor(scope): simplify gateway
test(scope): add golden case
ci(scope): update pipeline
docs(scope): update architecture
```

## Quality gates

A PR must pass:

- backend compilation/tests;
- frontend typecheck/build;
- branch naming policy;
- PR title Conventional Commit validation;
- knowledge/evaluation checks when their areas change;
- required review rules configured on the remote repository.

AI evaluation is an additional gate for changes affecting AI behavior, knowledge, prompts, golden datasets, or evaluation code.

## Release

Releases are created from `main` using annotated semantic-version tags:

```bash
git tag -a v0.10.0 -m "AI Business Engine 0.10.0"
git push origin v0.10.0
```

There is no `release/*` branch.

## Local verification

Backend:

```bash
cd backend
mvn -B -ntp test
```

Frontend:

```bash
cd frontend
npm install
npm run build
```

## AI reproducibility

Every meaningful AI execution must be traceable to at least:

- application version;
- capability version;
- knowledge version;
- prompt version when applicable;
- model identifier;
- evaluation dataset version when evaluation is involved.
