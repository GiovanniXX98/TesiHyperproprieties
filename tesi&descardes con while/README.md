# descartes-ga

Hybrid **Static + Genetic Algorithm (GA)** $k$-safety verification pipeline.

## Architecture

`descartes-ga` combines bounded static relational verification in Haskell with a Python 3 Genetic Algorithm fuzzer to handle both bounded and unbounded loops:

1. **Haskell Static Verifier (`src/`, `descartes-ga.cabal`)**
   - Parses/represents imperative programs (`AST.hs`) with variables, `If`, `For`, and `While` statements, and $k$-safety properties (`monotonicity`, `symmetry`, `determinism`).
   - Performs bounded loop unrolling (`Unroll.hs`) of `While`/`For` loops into $N$ nested `If`s, inserting a `BoundExceeded` marker when a loop may exceed $N$ iterations.
   - Verifies $k$-safety relationally via SMT-LIB2 + Z3 (`SmtLib.hs`) when `z3` is available, or via a symbolic/bounded evaluator fallback (`Symbolic.hs`).
   - Outputs `VERIFIED`, `VIOLATED`, or `BYPASS_TO_FUZZER`.

2. **Python 3 GA Fuzzer (`fuzzer/ga_fuzzer.py`)**
   - Invoked when the static verifier outputs `BYPASS_TO_FUZZER` (e.g., for unbounded `while` loops).
   - Evolves tuples of inputs using fitness functions that measure closeness to violating $k$-safety (`monotonicity`, `symmetry`, `determinism`).
   - Reports `COUNTEREXAMPLE_FOUND` (exit code `1`) or `NO_VIOLATION_IN_BUDGET` (exit code `0`).

3. **Examples & End-to-End Runner (`examples/`, `run_all.sh`)**
   - [`examples/bounded_while.py`](examples/bounded_while.py): Finite/bounded `while` loop verified statically by Haskell (`VERIFIED`).
   - [`examples/unbounded_bug_beyond_n.py`](examples/unbounded_bug_beyond_n.py): Unbounded `while` loop with a monotonicity bug beyond $N=3$ (`BYPASS_TO_FUZZER` $\rightarrow$ `COUNTEREXAMPLE_FOUND`).
   - [`examples/unbounded_valid.py`](examples/unbounded_valid.py): Valid unbounded `while` loop (`BYPASS_TO_FUZZER` $\rightarrow$ `NO_VIOLATION_IN_BUDGET`).

## Running End-to-End

```bash
chmod +x run_all.sh
./run_all.sh
```
