"""Extra Violating 2: Monotonicity violation in bounded for loop."""


def run(x: int) -> int:
    out = 0
    for i in range(3):
        out -= x
    return out
