# Security Policy

## Supported versions

This project is under active development. Security fixes are currently intended for the latest state of the default `main` branch. No release line is currently designated as supported.

## Reporting a vulnerability

**Please do not report security vulnerabilities in public issues or pull requests.**

Use GitHub's private vulnerability reporting for this repository when available:

https://github.com/AissaDev/ai-business-engine/security/advisories/new

If private vulnerability reporting is unavailable, contact the repository owner privately through GitHub before disclosing the issue publicly.

When reporting, include:

- A description of the vulnerability and its potential impact.
- The affected commit, branch, version or component.
- Reproduction steps or a proof of concept that does not expose real user data.
- Any suggested mitigation, if known.

## Response

The maintainers will acknowledge reports as soon as reasonably possible, investigate their impact, and coordinate a fix and disclosure with the reporter. Please allow time for a fix before public disclosure.

## Scope and safe testing

Do not access, modify or exfiltrate data that does not belong to you. Do not disrupt services or test against systems without authorization. Use isolated local environments and synthetic data wherever possible.


## Current safe-execution limitation

The current prototype does not yet bind approval or write permissions to a trusted authenticated identity provider. Safe-execution write, approval and rejection operations are therefore disabled by default. Knowledge intake, review, publication and graph mutations are also disabled by default. Do not enable `SAFE_EXECUTION_WRITES_ENABLED` or `KNOWLEDGE_WRITES_ENABLED` in any deployed environment until server-side authentication, role mapping, and authorization have been implemented and independently reviewed.
