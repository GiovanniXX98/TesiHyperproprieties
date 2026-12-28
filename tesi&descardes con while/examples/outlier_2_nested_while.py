"""Outlier 2: Nested while loops."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        j = 0
        while j < i:
            out += 1
            j += 1
        i += 1
    return out
