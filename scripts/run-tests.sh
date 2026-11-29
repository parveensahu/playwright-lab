#!/bin/zsh
# Runs a TestNG suite headless and archives the results contract for the pipeline.
# Deterministic on purpose: the test-executor agent calls this instead of improvising mvn commands.
#
# Usage: zsh scripts/run-tests.sh [suite.xml]        (default: testng.xml)
# Output: ai/runs/<YYYY-MM-DD>/results.json  (copy of target/results/results.json, see ai/README.md)
#         a Markdown summary table on stdout
# Exit code: Maven's exit code (non-zero when any test failed)

cd "${0:A:h}/.." || exit 2
suite="${1:-testng.xml}"
[[ -f "$suite" ]] || { echo "✗ Suite file not found: $suite"; exit 2; }

echo "▶ mvn clean test -DsuiteXml=$suite -Dheadless=true"
mvn -B -q clean test -DsuiteXml="$suite" -Dheadless=true > target-run.log 2>&1
rc=$?

if [[ ! -f target/results/results.json ]]; then
  echo "✗ No target/results/results.json: the run broke before tests reported (compile/setup error)."
  tail -40 target-run.log
  exit 2
fi

day="ai/runs/$(date +%F)"
mkdir -p "$day"
cp target/results/results.json "$day/results.json"
echo "✓ Archived $day/results.json (Maven exit code $rc)"
echo
python3 .github/scripts/results_summary.py target/results/results.json
rm -f target-run.log
exit $rc
