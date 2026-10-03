#!/usr/bin/env bash
set -euo pipefail

: "${GH_REPO:?Set GH_REPO=owner/repository}"

if ! command -v gh >/dev/null 2>&1; then
  echo "GitHub CLI (gh) is required." >&2
  exit 1
fi

auth_status="$(gh auth status 2>&1 || true)"
if [[ "$auth_status" != *"Logged in"* ]]; then
  echo "Authenticate with: gh auth login" >&2
  exit 1
fi

ruleset='{
  "name": "main-protection",
  "target": "branch",
  "enforcement": "active",
  "conditions": {
    "ref_name": {
      "include": ["~DEFAULT_BRANCH"],
      "exclude": []
    }
  },
  "rules": [
    {"type": "deletion"},
    {"type": "non_fast_forward"},
    {"type": "required_signatures"},
    {
      "type": "pull_request",
      "parameters": {
        "required_approving_review_count": 1,
        "dismiss_stale_reviews_on_push": true,
        "require_code_owner_review": false,
        "require_last_push_approval": true,
        "required_review_thread_resolution": true
      }
    },
    {
      "type": "required_status_checks",
      "parameters": {
        "strict_required_status_checks_policy": true,
        "required_status_checks": [
          {"context": "backend-test"},
          {"context": "frontend-build"},
          {"context": "policy-check"}
        ]
      }
    }
  ]
}'

echo "$ruleset" | gh api "repos/$GH_REPO/rulesets" --method POST --input -
echo "Main branch protection ruleset created for $GH_REPO"
