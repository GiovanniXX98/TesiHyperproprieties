"""Extra Satisfying 1: Monotonicity with while loop."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        out += 3
        i += 1
    return out
