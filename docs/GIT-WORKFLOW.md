# Git Workflow Policy

## Decision

AI Business Engine uses **Trunk-Based Development** rather than the classic GitFlow model.

### Long-lived branches

Only:

```text
main
```

### Short-lived branches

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

The repository deliberately does not use long-lived:

```text
develop
release/*
hotfix/*
```

A hotfix is simply a high-priority `fix/*` branch merged into `main`, followed by a patch tag.

## Protected main

On the remote repository, configure `main` with:

- pull requests required;
- at least one approval;
- stale approvals dismissed after new changes;
- conversation resolution required;
- required status checks;
- linear/squash merge only;
- force-push disabled;
- branch deletion disabled;
- bypass limited to repository administrators/bot automation;
- signed commits required when the hosting platform/team policy enables them.

The repository contains `scripts/github/apply-main-ruleset.sh` as a starting point for applying these rules through the GitHub CLI.

## CI contract

`main` must remain buildable and testable.

Required checks:

```text
backend-test
frontend-build
policy-check
```

AI-sensitive changes additionally require the AI evaluation workflow to succeed.

## Release contract

Semantic Versioning is used:

```text
MAJOR.MINOR.PATCH
```

Tags are immutable release references:

```text
v0.9.0
v0.10.0
v1.0.0
```

The release process builds artifacts from the tag; release branches are not used.

## Dependency automation

Dependabot is enabled for Maven, npm, Docker and GitHub Actions. Dependency PRs must pass the same repository quality gates as feature work.
