"""Satisfying Example 1: Valid unbounded while loop satisfying monotonicity."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        out += 2
        i += 1
    return out
