"""Violating Example 4: Order-dependent while loop violating symmetry f(x, y) == f(y, x)."""


def run(x: int, y: int) -> int:
    out = x
    i = 0
    while i < abs(y):
        out += 1
        i += 1
    return out
