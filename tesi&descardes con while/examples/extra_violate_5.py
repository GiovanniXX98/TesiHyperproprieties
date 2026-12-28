"""Extra Violating 5: Determinism violation with stateful counter in while loop."""

_CALLS = 0


def run(x: int) -> int:
    global _CALLS
    _CALLS += 1
    out = 0
    i = 0
    while i < abs(x):
        out += 2
        i += 1
    return out + (_CALLS % 3)
