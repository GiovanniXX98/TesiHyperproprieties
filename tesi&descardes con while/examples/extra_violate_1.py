"""Extra Violating 1: Monotonicity violation in while loop beyond N=3."""


def run(x: int) -> int:
    out = 0
    i = 0
    while i < x:
        if i >= 4:
            out -= 5
        else:
            out += 2
        i += 1
    return out
