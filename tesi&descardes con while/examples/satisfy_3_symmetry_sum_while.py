"""Satisfying Example 3: Symmetric while loop satisfying symmetry f(x, y) == f(y, x)."""


def run(x: int, y: int) -> int:
    out = 0
    i = 0
    while i < abs(x) + abs(y):
        out += 1
        i += 1
    return out
