"""
Example 3: Valid Unbounded While Loop (Monotonicity).

An unbounded while loop that is genuinely monotonic for all integer inputs:
  - For x <= 0: loop does not execute, returns 0.
  - For x > 0:  loop executes x times, returning 2 * x.

The Haskell static verifier outputs BYPASS_TO_FUZZER (since the loop bound
cannot be statically bounded by N = 3), and the GA fuzzer finds no violation
within its budget (NO_VIOLATION_IN_BUDGET).
"""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        out += 2
        i += 1
    return out
