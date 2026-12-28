"""Satisfying Example 5: Pure while loop satisfying determinism."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < abs(x):
        out += 3
        i += 1
    return out
