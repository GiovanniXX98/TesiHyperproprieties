"""Violating Example 1: Unbounded while with monotonicity bug beyond N=3."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        if i >= 5:
            out -= 3
        else:
            out += 2
        i += 1
    return out
