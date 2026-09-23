#!/bin/bash
rm -f tesi/domain/test_results_*.txt tesi/domain2/test_results_*.txt tesi/domain3/test_results_*.txt
javac -d bin tesi/domain/*/*.java tesi/domain2/*/*.java tesi/testing/*.java tesi/programs/*.java tesi/Main.java
java -cp bin it.univr.tesi.Main

echo "--- SYMMETRY ---"
cat tesi/domain/test_results_symmetry.txt
echo ""
echo "--- ANTISYMMETRY ---"
cat tesi/domain/test_results_antisymmetry.txt
echo ""
echo "--- MONOTONICITY ---"
cat tesi/domain/test_results_monotonicity.txt
echo ""
echo "--- DETERMINISM ---"
cat tesi/domain/test_results_determinism.txt
echo ""
echo "--- IDEMPOTENCE ---"
cat tesi/domain/test_results_idempotence.txt
echo ""
echo "--- DOMAIN 2 (DESCARTES BENCHMARKS) ---"
cat tesi/domain2/test_results_domain2.txt
echo ""
echo "--- DOMAIN 3 (DESCARTES ORIGINALI) ---"
cat tesi/domain3/test_results_domain3.txt
