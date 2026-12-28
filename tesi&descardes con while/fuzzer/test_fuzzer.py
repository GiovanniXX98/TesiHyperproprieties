#!/usr/bin/env python3
"""Unit tests for ga_fuzzer.py covering monotonicity, symmetry, and determinism."""

import os
import tempfile
import unittest

from ga_fuzzer import TargetRunner, run_ga


class TestGAFuzzer(unittest.TestCase):
    def _write_temp_py(self, code: str) -> str:
        fd, path = tempfile.mkstemp(suffix=".py")
        with os.fdopen(fd, "w") as f:
            f.write(code)
        self.addCleanup(lambda: os.path.exists(path) and os.remove(path))
        return path

    def test_monotonicity_violation_found(self):
        # Monotonic until x > 15, where a bug drops the output
        path = self._write_temp_py(
            "def run(x):\n"
            "    i = 0\n"
            "    acc = 0\n"
            "    while i < x:\n"
            "        acc += 1\n"
            "        i += 1\n"
            "    if x > 15:\n"
            "        acc -= 10\n"
            "    return acc\n"
        )
        res = run_ga(TargetRunner(path), "monotonicity", dim=1, lo=0, hi=30, seed=42)
        self.assertEqual(res["status"], "COUNTEREXAMPLE_FOUND")
        self.assertGreater(res["fitness"], 0)

    def test_monotonicity_valid(self):
        path = self._write_temp_py(
            "def run(x):\n"
            "    return 2 * x + 3\n"
        )
        res = run_ga(TargetRunner(path), "monotonicity", dim=1, lo=-20, hi=20, generations=25, seed=42)
        self.assertEqual(res["status"], "NO_VIOLATION_IN_BUDGET")

    def test_symmetry_violation_found(self):
        path = self._write_temp_py(
            "def run(x, y):\n"
            "    return x * 2 + y\n"
        )
        res = run_ga(TargetRunner(path), "symmetry", dim=2, lo=-10, hi=10, seed=42)
        self.assertEqual(res["status"], "COUNTEREXAMPLE_FOUND")

    def test_determinism_valid(self):
        path = self._write_temp_py(
            "def run(x):\n"
            "    return x * x + 1\n"
        )
        res = run_ga(TargetRunner(path), "determinism", dim=1, lo=-10, hi=10, generations=20, seed=42)
        self.assertEqual(res["status"], "NO_VIOLATION_IN_BUDGET")


if __name__ == "__main__":
    unittest.main()
