#!/bin/bash
rm -f test_results_*.txt test_results.txt test_results_monotonicity.txt
javac -d bin tesi/domain/*/*.java tesi/domain2/*/*.java tesi/testing/*.java tesi/programs/*.java tesi/Main.java
java -cp bin it.univr.tesi.Main

echo "--- SYMMETRY ---"
cat test_results_symmetry.txt
echo ""
echo "--- ANTISYMMETRY ---"
cat test_results_antisymmetry.txt
echo ""
echo "--- MONOTONICITY ---"
cat test_results_monotonicity.txt
echo ""
echo "--- DETERMINISM/IDEMPOTENCE ---"
cat test_results_determinism_idempotence.txt
echo ""
echo "--- DOMAIN 2 (DESCARTES BENCHMARKS) ---"
cat test_results_domain2.txt

