"""Violating Example 3: Asymmetric while loops violating symmetry f(x, y) == f(y, x)."""


def run(x: int, y: int) -> int:
    out = 0
    i = 0
    while i < abs(x):
        out += 2
        i += 1
    j = 0
    while j < abs(y):
        out += 1
        j += 1
    return out
