"""Outlier 1: Needle-in-a-haystack monotonicity bug at exact value x == 73."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        out += 1
        i += 1
    if x == 73:
        out = -100
    return out
