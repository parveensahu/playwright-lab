"""Turn target/results/results.json (the Step 9 contract) into a Markdown table for the GitHub job summary.

Usage: python3 results_summary.py target/results/results.json >> "$GITHUB_STEP_SUMMARY"
"""
import json
import sys
from pathlib import Path

ICONS = {"PASSED": "✅", "FAILED": "❌", "SKIPPED": "⏭️"}


def main(path: str) -> None:
    file = Path(path)
    if not file.exists():
        print("### ⚠️ No results.json\nThe test run did not produce results (did compilation or setup fail?).")
        return

    data = json.loads(file.read_text(encoding="utf-8"))
    s = data["summary"]
    print(f"### UI tests: {data['suite']} on {data['browser']}")
    print(f"**{s['passed']} passed · {s['failed']} failed · {s['skipped']} skipped** "
          f"(total {s['total']}, untraced {s['untraced']})\n")
    print("| | Story | Test case | Test | Time | Error |")
    print("|---|---|---|---|---|---|")
    for r in data["results"]:
        name = r["method"] + (f" [{r['dataRow']}]" if r.get("dataRow") else "")
        error = (r.get("error") or "").replace("\n", " ").replace("|", "\\|")[:120]
        print(f"| {ICONS.get(r['status'], '?')} | {r['story'] or '—'} | {r['testCase'] or '—'} "
              f"| `{name}` | {r['durationMs'] / 1000:.1f}s | {error} |")
    if s["failed"]:
        print("\nScreenshots and traces are in the **test-evidence** artifact below. "
              "Open a trace at https://trace.playwright.dev")


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "target/results/results.json")
