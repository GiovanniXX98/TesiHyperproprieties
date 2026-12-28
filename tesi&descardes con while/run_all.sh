#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

echo "============================================================"
echo "  descartes-ga: Hybrid Static + GA k-Safety Pipeline"
echo "============================================================"
echo ""

echo "[1/3] Building Haskell static verifier..."
cabal build
echo ""

run_hybrid() {
  local file="$1"
  local prop="$2"
  local dim="$3"
  local expected="$4" # "violate" or "satisfy"

  echo "=== $file (property=$prop, dim=$dim, expected=$expected) ==="
  local hs_out
  hs_out="$(cabal run -v0 descartes-ga -- --file "$file" --property "$prop" --bound 3)"
  echo "  [Haskell] $hs_out"

  if echo "$hs_out" | grep -q "BYPASS_TO_FUZZER"; then
    echo "  [Pipeline] Bypassed by static verifier -> invoking GA fuzzer..."
    set +e
    python3 fuzzer/ga_fuzzer.py "$file" \
      --property "$prop" --dim "$dim" --min-val -5 --max-val 20 \
      --pop-size 30 --generations 40 --seed 42
    local rc=$?
    set -e
    if [ "$expected" = "violate" ] && [ "$rc" -ne 1 ]; then
      echo "ERROR: Expected COUNTEREXAMPLE_FOUND (exit code 1) for $file, got $rc"
      exit 1
    fi
    if [ "$expected" = "satisfy" ] && [ "$rc" -ne 0 ]; then
      echo "ERROR: Expected NO_VIOLATION_IN_BUDGET (exit code 0) for $file, got $rc"
      exit 1
    fi
  else
    echo "  [Pipeline] Resolved statically by Haskell (GA fuzzer skipped)."
  fi
  echo ""
}

echo "[2/3] Running 5 VIOLATING k-safety examples..."
run_hybrid "examples/violate_1_monotonicity_while.py" "monotonicity" 1 "violate"
run_hybrid "examples/violate_2_monotonicity_threshold.py" "monotonicity" 1 "violate"
run_hybrid "examples/violate_3_symmetry_while.py" "symmetry" 2 "violate"
run_hybrid "examples/violate_4_symmetry_order.py" "symmetry" 2 "violate"
run_hybrid "examples/violate_5_determinism_while.py" "determinism" 1 "violate"

echo "[3/3] Running 5 SATISFYING k-safety examples..."
run_hybrid "examples/satisfy_1_monotonicity_while.py" "monotonicity" 1 "satisfy"
run_hybrid "examples/satisfy_2_monotonicity_square.py" "monotonicity" 1 "satisfy"
run_hybrid "examples/satisfy_3_symmetry_sum_while.py" "symmetry" 2 "satisfy"
run_hybrid "examples/satisfy_4_symmetry_max_while.py" "symmetry" 2 "satisfy"
run_hybrid "examples/satisfy_5_determinism_while.py" "determinism" 1 "satisfy"

echo "============================================================"
echo "  All 10 examples completed end-to-end!"
echo "============================================================"
