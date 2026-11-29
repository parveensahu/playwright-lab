"""Scores one designed test-case file (ai/testcases format) against a frozen story and a golden set.

Deterministic: no model involved, so the same input always gives the same score.

Usage: python3 scripts/score_testcases.py <story.json> <golden.json> <testcases.md> [--json]
"""
import json
import re
import sys
from itertools import combinations

VAGUE = re.compile(r"\b(appropriate|correct(ly)?|properly|works?|as expected|should be fine|valid(ly)?|successful(ly)?)\b", re.I)
REQUIRED_COLUMNS = ["id", "ac", "title", "steps", "expected", "type", "priority", "automatable"]


def md_table(text):
    """Returns (header, rows) of the first Markdown table whose header has an 'Expected' or 'MustMatch' column."""
    lines = text.splitlines()
    for i, line in enumerate(lines):
        if line.strip().startswith("|") and re.search(r"\|\s*(expected|mustmatch)\s*\|", line, re.I):
            header = cells(line)
            rows = []
            for row in lines[i + 2:]:                       # skip the |---| separator
                if not row.strip().startswith("|"):
                    break
                rows.append(dict(zip(header, cells(row))))
            return header, rows
    return [], []


def cells(line):
    # split on | but not on \| (escaped pipes are used inside regexes in golden files)
    parts = re.split(r"(?<!\\)\|", line.strip().strip("|"))
    return [p.strip().replace("\\|", "|") for p in parts]


def ac_ids(cell):
    return set(re.findall(r"AC\s*\d+", cell.upper().replace(" ", "")))


def words(s):
    return set(re.findall(r"[a-z0-9$.]+", s.lower()))


def score(story_path, golden_path, testcases_path):
    story = json.load(open(story_path, encoding="utf-8"))
    key = story["key"]
    story_acs = {a["id"].upper() for a in story["acceptanceCriteria"]}

    header, cases = md_table(open(testcases_path, encoding="utf-8").read())
    header_lc = [h.lower() for h in header]
    cases = [{k.lower(): v for k, v in c.items()} for c in cases if c]

    # golden.json (not Markdown): editors' Markdown formatters rewrite \ and | and would corrupt the regexes
    golden = [{k.lower(): v for k, v in g.items()} for g in json.load(open(golden_path, encoding="utf-8"))["checks"]]

    # 1. format
    missing_cols = [c for c in REQUIRED_COLUMNS if c not in header_lc]
    bad_ids = [c.get("id", "") for c in cases if not re.fullmatch(rf"TC-{re.escape(key)}-\d{{2}}", c.get("id", ""))]

    # 2. AC coverage
    covered = set().union(*(ac_ids(c.get("ac", "")) for c in cases)) if cases else set()
    coverage = len(story_acs & covered) / len(story_acs) if story_acs else 0.0

    # 3. golden recall: a golden row is recalled if a case for that AC has a matching Expected
    recalled, missed = [], []
    for g in golden:
        pattern = re.compile(g["mustmatch"], re.I)
        g_acs = ac_ids(g["ac"])
        hit = any(g_acs & ac_ids(c.get("ac", "")) and pattern.search(c.get("expected", "")) for c in cases)
        (recalled if hit else missed).append(g["id"])
    recall = len(recalled) / len(golden) if golden else 0.0

    # 4. risk mix, duplicates, vagueness
    types = [c.get("type", "").strip().lower() for c in cases]
    duplicates = []
    for a, b in combinations(cases, 2):
        same_ac = ac_ids(a.get("ac", "")) == ac_ids(b.get("ac", ""))
        wa, wb = words(a.get("expected", "")), words(b.get("expected", ""))
        similar = wa and wb and len(wa & wb) / len(wa | wb) >= 0.85
        if same_ac and a.get("type", "").lower() == b.get("type", "").lower() and similar:
            duplicates.append(f'{a.get("id")}~{b.get("id")}')
    vague = [c.get("id") for c in cases if VAGUE.search(c.get("expected", ""))]

    # composite: a convenience number for trends, never a substitute for reading the metrics
    composite = round(100 * (0.35 * coverage + 0.45 * recall
                             + 0.10 * (1 - len(vague) / max(1, len(cases)))
                             + 0.10 * (0 if missing_cols or bad_ids else 1))
                      - 5 * len(duplicates), 1)

    return {
        "key": key,
        "cases": len(cases),
        "ac_coverage": round(coverage, 2),
        "golden_recall": round(recall, 2),
        "recalled": recalled,
        "missed": missed,
        "negative": types.count("negative"),
        "boundary": types.count("boundary"),
        "state": types.count("state"),
        "duplicates": duplicates,
        "vague_expected": vague,
        "format_ok": not missing_cols and not bad_ids,
        "format_problems": missing_cols + bad_ids,
        "composite": composite,
    }


if __name__ == "__main__":
    if len(sys.argv) < 4:
        sys.exit(__doc__)
    result = score(sys.argv[1], sys.argv[2], sys.argv[3])
    if "--json" in sys.argv:
        print(json.dumps(result))
    else:
        for k, v in result.items():
            print(f"{k:15} {v}")
