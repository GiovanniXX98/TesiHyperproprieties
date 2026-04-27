#!/bin/bash
rm -f test_results.txt
javac -d bin tesi/domain/*.java tesi/testing/*.java tesi/Main.java
java -cp bin it.univr.tesi.Main
cat test_results.txt
