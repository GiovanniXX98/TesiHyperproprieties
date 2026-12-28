"""Extra Satisfying 4: Symmetry with if/else branches."""


def run(x: int, y: int) -> int:
    out = 0
    if x > 0:
        out += x
    if y > 0:
        out += y
    return out
