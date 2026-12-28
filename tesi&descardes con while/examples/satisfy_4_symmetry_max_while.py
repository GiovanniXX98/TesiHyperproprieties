"""Satisfying Example 4: Max-bounded while loop satisfying symmetry f(x, y) == f(y, x)."""


def run(x: int, y: int) -> int:
    m = x if x > y else y
    out = 0
    i = 0
    while i < m:
        out += 1
        i += 1
    return out
