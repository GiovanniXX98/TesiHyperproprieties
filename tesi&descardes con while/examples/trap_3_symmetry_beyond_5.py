"""Trap 3: Loop looks bounded (i < 10), but at i >= 6 it breaks symmetry."""


def run(x: int, y: int) -> int:
    out = 0
    i = 0
    while i < 10:
        if i >= 6:
            out += x * 2 + y
        else:
            out += x + y
        i += 1
    return out
