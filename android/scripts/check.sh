#!/usr/bin/env bash
# Run every check even when an earlier stage fails, then return a combined failure.
#   scripts/check.sh            # everything
#   scripts/check.sh :feature:composer   # one module (+ what it depends on)
set -uo pipefail
cd "$(dirname "$0")/.."

failures=0
run_check() {
  local label="$1"
  shift
  echo "::group::${label}"
  if "$@"; then
    echo "PASS: ${label}"
  else
    local status=$?
    echo "FAIL: ${label} (exit ${status})"
    failures=$((failures + 1))
  fi
  echo "::endgroup::"
}

run_check "Translation checks" python3 scripts/translations.py all

# macOS defaults to Homebrew's JDK 17; elsewhere Gradle runs on the `java` on PATH and
# provisions the JDK 17 toolchain itself.
if [[ "$(uname -s)" == Darwin ]]; then
  export JAVA_HOME="${JAVA_HOME:-/opt/homebrew/opt/openjdk@17}"
fi

if [[ $# -gt 0 ]]; then
  assemble_tasks=()
  lint_tasks=()
  test_tasks=()
  for module in "$@"; do
    assemble_tasks+=("$module:assembleDebug")
    lint_tasks+=("$module:lintDebug")
    test_tasks+=("$module:testDebugUnitTest")
  done
else
  assemble_tasks=(assembleDebug)
  lint_tasks=(lintDebug)
  test_tasks=(testDebugUnitTest)
fi

# Keep these as separate Gradle invocations: a failed compile or lint task must not
# prevent lint reports or unit-test results from being produced.
run_check "Android assemble" ./gradlew "${assemble_tasks[@]}"
run_check "Android lint (all modules)" ./gradlew "${lint_tasks[@]}"
run_check "Android JVM unit tests" ./gradlew "${test_tasks[@]}"

if (( failures > 0 )); then
  echo "Check summary: ${failures} stage(s) failed. Review all generated reports above and in the CI artifact."
  exit 1
fi

echo "Check summary: all stages passed."
