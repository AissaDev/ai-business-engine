# Release Process

1. Merge the completed work into `main` through a pull request.
2. Confirm `main` is green.
3. Confirm the current AI evaluation/golden dataset gate is green for AI-sensitive releases.
4. Update the semantic version in release metadata when appropriate.
5. Create an annotated tag:

```bash
git tag -a v0.10.0 -m "AI Business Engine 0.10.0"
git push origin v0.10.0
```

6. The tag-based release workflow builds the backend/frontend artifacts and creates the release.

No release branch is created.
