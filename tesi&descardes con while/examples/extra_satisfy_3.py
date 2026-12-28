"""Extra Satisfying 3: Symmetry of |x - y| computed via while loop."""


def run(x: int, y: int) -> int:
    out = 0
    i = 0
    m = abs(x - y)
    while i < m:
        out += 1
        i += 1
    return out
