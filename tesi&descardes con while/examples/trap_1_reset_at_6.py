"""Trap 1: Loop looks bounded (i < 10), but at i == 6 it resets/flips output."""


def run(x: int) -> int:
    out = 0
    i = 0
    reset_done = 0
    while i < 10:
        out += x
        if i == 6 and reset_done == 0:
            out = -out
            reset_done = 1
        i += 1
    return out
