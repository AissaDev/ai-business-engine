#!/usr/bin/env python3
import argparse
import json
import sys
import urllib.request


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--url", required=True)
    parser.add_argument("--min-score", type=float, required=True)
    args = parser.parse_args()

    request = urllib.request.Request(args.url, method="POST")
    with urllib.request.urlopen(request, timeout=600) as response:
        payload = json.load(response)

    score = float(payload.get("score", 0.0))
    passed = int(payload.get("passedCases", 0))
    total = int(payload.get("totalCases", 0))
    status = payload.get("status")

    print(json.dumps({"status": status, "score": score, "passed": passed, "total": total}, indent=2))

    if total == 0:
        print("AI evaluation returned zero cases", file=sys.stderr)
        return 1
    if score < args.min_score:
        print(f"AI evaluation regression: score={score:.4f} < threshold={args.min_score:.4f}", file=sys.stderr)
        return 1
    if status not in {"PASSED", None} and passed != total:
        print(f"AI evaluation status is {status}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
