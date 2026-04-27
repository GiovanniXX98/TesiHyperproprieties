#!/bin/bash
rm -f test_results.txt test_results_monotonicity.txt
javac -d bin tesi/domain/*.java tesi/testing/*.java tesi/Main.java
java -cp bin it.univr.tesi.Main

echo "--- STANDARD TESTS ---"
cat test_results.txt
echo ""
echo "--- MONOTONICITY TESTS ---"
cat test_results_monotonicity.txt
