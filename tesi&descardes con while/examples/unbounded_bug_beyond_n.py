"""
Example 2: Unbounded While Loop with a Bug Beyond N (Monotonicity).

For small inputs (x <= 5), the loop behaves monotonically. However, when x > 5
(beyond the static unrolling bound N = 3), a bug triggers that causes the
output to decrease, violating monotonicity: x <= y => f(x) <= f(y).

The Haskell static verifier outputs BYPASS_TO_FUZZER, and the GA fuzzer
discovers a counterexample (COUNTEREXAMPLE_FOUND).
"""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        if i >= 5:
            # Bug beyond N=3: subtracts instead of adding
            out -= 3
        else:
            out += 2
        i += 1
    return out
