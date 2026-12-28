"""
Example 1: Finite / Bounded While Loop (Monotonicity).

This program corresponds to a bounded loop (e.g. bound N = 3) that can be
unrolled into N nested conditionals and verified statically by the Haskell
verifier (VERIFIED).
"""


def run(x: int) -> int:
    out = 0
    i = 0
    # Bounded loop: at most 3 iterations
    while i < 3:
        out += x
        i += 1
    return out
