"""Scores the test-designer's latest output for every eval story and compares with the previous run.

For each ai/evals/<KEY>/ with story.json, golden.json and output.md (written by test-designer in EVAL MODE):
  - scores output.md with score_testcases.py
  - archives it as ai/evals/<KEY>/runs/<label>.md (so you can diff two prompt versions)
  - appends one row per story to ai/evals/history.csv
  - prints a table with the change (delta) against the previous label

Usage: python3 scripts/run_evals.py <label>      e.g. baseline, no-boundary-bullet, v2
"""
import csv
import shutil
import sys
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from score_testcases import score  # noqa: E402

EVALS = Path("ai/evals")
HISTORY = EVALS / "history.csv"
FIELDS = ["timestamp", "label", "key", "cases", "ac_coverage", "golden_recall", "negative", "boundary",
          "state", "duplicates", "vague", "format_ok", "composite", "missed"]


def previous_rows(label):
    if not HISTORY.exists():
        return {}
    rows = list(csv.DictReader(HISTORY.open()))
    labels = [r["label"] for r in rows if r["label"] != label]
    if not labels:
        return {}
    last = labels[-1]
    return {r["key"]: r for r in rows if r["label"] == last}


def main(label):
    stamp = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    before = previous_rows(label)
    results = []
    for d in sorted(p for p in EVALS.iterdir() if p.is_dir()):
        story, golden, output = d / "story.json", d / "golden.json", d / "output.md"
        if not (story.exists() and golden.exists()):
            continue
        if not output.exists():
            print(f"✗ {d.name}: no output.md. Run test-designer in EVAL MODE first.")
            continue
        r = score(story, golden, output)
        (d / "runs").mkdir(exist_ok=True)
        shutil.copy(output, d / "runs" / f"{label}.md")
        results.append(r)

    new_file = not HISTORY.exists()
    with HISTORY.open("a", newline="") as f:
        w = csv.DictWriter(f, fieldnames=FIELDS)
        if new_file:
            w.writeheader()
        for r in results:
            w.writerow({"timestamp": stamp, "label": label, "key": r["key"], "cases": r["cases"],
                        "ac_coverage": r["ac_coverage"], "golden_recall": r["golden_recall"],
                        "negative": r["negative"], "boundary": r["boundary"], "state": r["state"],
                        "duplicates": len(r["duplicates"]), "vague": len(r["vague_expected"]),
                        "format_ok": r["format_ok"], "composite": r["composite"], "missed": " ".join(r["missed"])})

    def delta(r, field, value):
        old = before.get(r["key"], {}).get(field)
        if old in (None, ""):
            return ""
        d = round(float(value) - float(old), 2)
        return "" if d == 0 else f" ({'+' if d > 0 else ''}{d:g})"

    prev = next(iter(before.values()))["label"] if before else None
    print(f"### Eval run '{label}'" + (f" vs '{prev}'" if prev else " (first run: this is the baseline)"))
    print("| Story | Cases | AC cov | Golden recall | Neg | Bnd | State | Dup | Vague | Format | Composite | Missed |")
    print("|---|---|---|---|---|---|---|---|---|---|---|---|")
    for r in results:
        print(f"| {r['key']} | {r['cases']}{delta(r, 'cases', r['cases'])} "
              f"| {r['ac_coverage']}{delta(r, 'ac_coverage', r['ac_coverage'])} "
              f"| {r['golden_recall']}{delta(r, 'golden_recall', r['golden_recall'])} "
              f"| {r['negative']} | {r['boundary']}{delta(r, 'boundary', r['boundary'])} | {r['state']} "
              f"| {len(r['duplicates'])} | {len(r['vague_expected'])} | {'ok' if r['format_ok'] else 'BAD'} "
              f"| {r['composite']}{delta(r, 'composite', r['composite'])} | {' '.join(r['missed']) or '-'} |")
    if results:
        avg = sum(r["composite"] for r in results) / len(results)
        print(f"\nAverage composite: {avg:.1f}   (history: {HISTORY})")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(sys.argv[1])
