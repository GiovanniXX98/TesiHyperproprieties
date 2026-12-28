"""Violating Example 5: Stateful/non-deterministic while loop violating determinism."""

_COUNTER = 0


def run(x: int) -> int:
    global _COUNTER
    _COUNTER += 1
    out = 0
    i = 0
    while i < abs(x):
        out += 1
        i += 1
    return out + (_COUNTER % 2)
