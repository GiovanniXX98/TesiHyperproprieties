"""Violating Example 2: Unbounded while with threshold sign-flip violating monotonicity."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        out += 1
        i += 1
    if x > 10:
        out = -out
    return out
