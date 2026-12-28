"""Extra Satisfying 2: Monotonicity with bounded for loop."""


def run(x: int) -> int:
    out = 0
    for i in range(4):
        out += x
    return out
