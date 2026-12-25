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


## Open-source collaboration

Before opening a pull request:

- Open or link an issue for non-trivial changes so the design can be discussed.
- Keep the change focused and explain its motivation, design and trade-offs.
- Add or update tests, golden evaluation cases and documentation where relevant.
- Never include secrets, production data, private customer information or proprietary material.
- Confirm that code and assets you contribute may legally be distributed under this repository's AGPL-3.0-only license.
- Identify third-party code, datasets, models and assets, including their licenses and attribution requirements.

## Pull request checklist

- [ ] The change follows the existing architecture and coding conventions.
- [ ] Tests and relevant quality checks pass locally.
- [ ] Business knowledge changes include provenance and appropriate evaluation coverage.
- [ ] Security-sensitive changes include threat and permission considerations.
- [ ] Documentation is updated.
- [ ] The PR explains known limitations and migration impacts.

Please read [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) and [SECURITY.md](SECURITY.md) before contributing.
