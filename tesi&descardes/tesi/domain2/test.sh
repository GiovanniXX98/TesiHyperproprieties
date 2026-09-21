#!/bin/bash
cd ../..
rm -f tesi/domain2/test_results_*.txt
javac -d bin tesi/domain/*/*.java tesi/domain2/*/*.java tesi/testing/*.java tesi/programs/*.java tesi/MainDomain2.java
cd tesi/domain2
java -cp ../../bin it.univr.tesi.MainDomain2
echo ""
echo "Test completati! Risultati generati in tesi/domain2:"
ls -l test_results_*.txt
