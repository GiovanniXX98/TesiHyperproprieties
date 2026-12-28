"""Trap 2: Loop looks bounded (i < 10), but at i >= 6 it flips sign when x > 6."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < 10:
        if i >= 6 and x > 6:
            out -= x
        else:
            out += x
        i += 1
    return out
