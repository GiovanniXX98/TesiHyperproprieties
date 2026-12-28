"""Outlier 3: Unsupported Python syntax (while True, break, list indexing)."""


def run(x: int) -> int:
    arr = [1, 2, 3, 4, 5]
    out = 0
    i = 0
    while True:
        if i >= x or i >= len(arr):
            break
        out += arr[i]
        i += 1
    return out
