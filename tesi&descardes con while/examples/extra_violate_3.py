"""Extra Violating 3: Symmetry violation with while loop and if branch."""


def run(x: int, y: int) -> int:
    out = 0
    i = 0
    while i < abs(x):
        out += 1
        i += 1
    if y > 0:
        out += 2
    return out
