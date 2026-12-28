"""Satisfying Example 2: Triangular-sum while loop satisfying monotonicity."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        out += i + 1
        i += 1
    return out
