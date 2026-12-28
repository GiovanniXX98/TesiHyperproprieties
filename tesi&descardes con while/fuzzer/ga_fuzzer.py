#!/usr/bin/env python3
"""
Genetic Algorithm (GA) k-safety fuzzer for descartes-ga.

Invoked when the Haskell static verifier outputs BYPASS_TO_FUZZER.
Evolves pairs/tuples of inputs using fitness functions that measure
closeness to violating k-safety properties:
  - monotonicity: x <= y => f(x) <= f(y)
  - symmetry:     f(x1, x2, ...) == f(reverse(x1, x2, ...))
  - determinism:  f(x) == f(x) across repeated runs

Outputs COUNTEREXAMPLE_FOUND or NO_VIOLATION_IN_BUDGET.
"""

from __future__ import annotations

import argparse
import importlib.util
import json
import os
import random
import subprocess
import sys
from typing import Callable, List, Optional, Sequence, Tuple


class TargetRunner:
    """Executes a target program (Python module or CLI executable) on integer/float inputs."""

    def __init__(self, target: str, is_cmd: bool = False) -> None:
        self.target = target
        self.is_cmd = is_cmd
        self._py_func: Optional[Callable[..., float]] = None

        if not is_cmd and target.endswith(".py") and os.path.isfile(target):
            spec = importlib.util.spec_from_file_location("target_mod", target)
            if spec and spec.loader:
                mod = importlib.util.module_from_spec(spec)
                spec.loader.exec_module(mod)
                for fn_name in ("run", "f", "main", "target"):
                    fn = getattr(mod, fn_name, None)
                    if callable(fn):
                        self._py_func = fn
                        break

    def evaluate(self, inputs: Sequence[int]) -> float:
        if self._py_func is not None:
            return float(self._py_func(*inputs))

        if self.is_cmd:
            cmd = self.target.split() + [str(x) for x in inputs]
        else:
            cmd = [self.target] + [str(x) for x in inputs]

        proc = subprocess.run(
            cmd,
            capture_output=True,
            text=True,
            timeout=5,
            check=True,
        )
        out = proc.stdout.strip().splitlines()[-1].strip()
        return float(out)


def clamp(val: int, lo: int, hi: int) -> int:
    return max(lo, min(hi, val))


def evaluate_individual(
    runner: TargetRunner,
    prop: str,
    ind: Tuple[List[int], List[int]],
) -> Tuple[float, float, float]:
    """Return (fitness, out1, out2). Violation occurs when fitness > 0."""
    x, y = ind
    if prop == "monotonicity":
        out1 = runner.evaluate(x)
        out2 = runner.evaluate(y)
        return (out1 - out2, out1, out2)
    elif prop == "symmetry":
        out1 = runner.evaluate(x)
        out2 = runner.evaluate(y)
        return (abs(out1 - out2), out1, out2)
    elif prop == "determinism":
        out1 = runner.evaluate(x)
        out2 = runner.evaluate(x)
        return (abs(out1 - out2), out1, out2)
    else:
        raise ValueError(f"Unsupported property: {prop}")


def random_individual(
    prop: str, dim: int, lo: int, hi: int, rng: random.Random
) -> Tuple[List[int], List[int]]:
    x = [rng.randint(lo, hi) for _ in range(dim)]
    if prop == "monotonicity":
        # Enforce x <= y component-wise
        y = [rng.randint(xi, hi) for xi in x]
        return (x, y)
    elif prop == "symmetry":
        y = list(reversed(x))
        return (x, y)
    else:  # determinism
        return (x, list(x))


def repair_individual(
    prop: str,
    ind: Tuple[List[int], List[int]],
    lo: int,
    hi: int,
) -> Tuple[List[int], List[int]]:
    x, y = ind
    x = [clamp(v, lo, hi) for v in x]
    if prop == "monotonicity":
        y = [clamp(max(xi, yi), lo, hi) for xi, yi in zip(x, y)]
    elif prop == "symmetry":
        y = list(reversed(x))
    else:
        y = list(x)
    return (x, y)


def crossover(
    prop: str,
    p1: Tuple[List[int], List[int]],
    p2: Tuple[List[int], List[int]],
    lo: int,
    hi: int,
    rng: random.Random,
) -> Tuple[List[int], List[int]]:
    x1, y1 = p1
    x2, y2 = p2
    cx = [a if rng.random() < 0.5 else b for a, b in zip(x1, x2)]
    cy = [a if rng.random() < 0.5 else b for a, b in zip(y1, y2)]
    return repair_individual(prop, (cx, cy), lo, hi)


def mutate(
    prop: str,
    ind: Tuple[List[int], List[int]],
    lo: int,
    hi: int,
    rate: float,
    rng: random.Random,
) -> Tuple[List[int], List[int]]:
    x, y = list(ind[0]), list(ind[1])
    span = max(1, (hi - lo) // 5)
    for i in range(len(x)):
        if rng.random() < rate:
            x[i] += rng.randint(-span, span)
        if prop == "monotonicity" and rng.random() < rate:
            y[i] += rng.randint(-span, span)
    return repair_individual(prop, (x, y), lo, hi)


def run_ga(
    runner: TargetRunner,
    prop: str,
    dim: int = 1,
    lo: int = -50,
    hi: int = 50,
    pop_size: int = 60,
    generations: int = 100,
    mutation_rate: float = 0.25,
    seed: Optional[int] = None,
) -> dict:
    rng = random.Random(seed)
    population = [random_individual(prop, dim, lo, hi, rng) for _ in range(pop_size)]

    best_fitness = float("-inf")
    best_record = None

    for gen in range(1, generations + 1):
        scored = []
        for ind in population:
            fit, out1, out2 = evaluate_individual(runner, prop, ind)
            scored.append((fit, ind, out1, out2))
            if fit > best_fitness:
                best_fitness = fit
                best_record = (gen, ind, out1, out2)
            if fit > 0:
                return {
                    "status": "COUNTEREXAMPLE_FOUND",
                    "property": prop,
                    "generation": gen,
                    "fitness": fit,
                    "inputs_1": ind[0],
                    "inputs_2": ind[1],
                    "output_1": out1,
                    "output_2": out2,
                }

        scored.sort(key=lambda item: item[0], reverse=True)
        elite_count = max(2, pop_size // 10)
        next_pop = [item[1] for item in scored[:elite_count]]

        while len(next_pop) < pop_size:
            # Tournament selection (k=3)
            t1 = max(rng.sample(scored, k=min(3, len(scored))), key=lambda s: s[0])[1]
            t2 = max(rng.sample(scored, k=min(3, len(scored))), key=lambda s: s[0])[1]
            child = crossover(prop, t1, t2, lo, hi, rng)
            child = mutate(prop, child, lo, hi, mutation_rate, rng)
            next_pop.append(child)

        # Inject a few fresh random individuals to avoid local optima
        for i in range(max(1, pop_size // 10)):
            next_pop[-(i + 1)] = random_individual(prop, dim, lo, hi, rng)

        population = next_pop

    return {
        "status": "NO_VIOLATION_IN_BUDGET",
        "property": prop,
        "generations": generations,
        "best_fitness": best_fitness,
        "best_inputs_1": best_record[1][0] if best_record else None,
        "best_inputs_2": best_record[1][1] if best_record else None,
        "best_output_1": best_record[2] if best_record else None,
        "best_output_2": best_record[3] if best_record else None,
    }


def parse_args(argv: Optional[Sequence[str]] = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="GA k-safety fuzzer for descartes-ga")
    parser.add_argument("target", help="Path to target .py/executable, or command string with --cmd")
    parser.add_argument(
        "--property",
        "-p",
        required=True,
        choices=["monotonicity", "symmetry", "determinism"],
        help="k-safety property to fuzz",
    )
    parser.add_argument("--dim", type=int, default=1, help="Number of input arguments (default: 1)")
    parser.add_argument("--min-val", type=int, default=-50, help="Minimum input value (default: -50)")
    parser.add_argument("--max-val", type=int, default=50, help="Maximum input value (default: 50)")
    parser.add_argument("--pop-size", type=int, default=60, help="Population size (default: 60)")
    parser.add_argument("--generations", type=int, default=100, help="Max generations (default: 100)")
    parser.add_argument("--seed", type=int, default=None, help="Random seed")
    parser.add_argument("--cmd", action="store_true", help="Treat target as a shell command prefix")
    parser.add_argument("--json", action="store_true", help="Output result as JSON")
    return parser.parse_args(argv)


def main(argv: Optional[Sequence[str]] = None) -> int:
    args = parse_args(argv)
    runner = TargetRunner(args.target, is_cmd=args.cmd)
    result = run_ga(
        runner=runner,
        prop=args.property,
        dim=args.dim,
        lo=args.min_val,
        hi=args.max_val,
        pop_size=args.pop_size,
        generations=args.generations,
        seed=args.seed,
    )

    if args.json:
        print(json.dumps(result, indent=2))
    else:
        print(result["status"])
        for k, v in result.items():
            if k != "status":
                print(f"  {k}: {v}")

    return 1 if result["status"] == "COUNTEREXAMPLE_FOUND" else 0


if __name__ == "__main__":
    sys.exit(main())
