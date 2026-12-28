"""Extra Satisfying 5: Determinism with while loop."""


def run(x: int) -> int:
    out = 1
    i = 0
    while i < abs(x):
        out += i
        i += 1
    return out
