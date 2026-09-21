#!/bin/bash
cd ../..
rm -f tesi/domain/test_results_*.txt
javac -d bin tesi/domain/*/*.java tesi/domain2/*/*.java tesi/testing/*.java tesi/programs/*.java tesi/MainDomain.java
cd tesi/domain
java -cp ../../bin it.univr.tesi.MainDomain
echo ""
echo "Test completati! Risultati generati in tesi/domain:"
ls -l test_results_*.txt
