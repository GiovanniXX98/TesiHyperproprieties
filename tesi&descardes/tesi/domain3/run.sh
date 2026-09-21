#!/bin/bash
# Eseguire questo script stando dentro la cartella domain3

DESCARTES_DIR="../../scratch_descartes/descartes"
RESULTS_FILE="risultati.txt"

echo "Avvio analisi di Descartes su domain3..."
> $RESULTS_FILE

DOMAIN3_DIR=$(pwd)
cd $DESCARTES_DIR

echo "--- SIMMETRIA ---" | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
for file in ../../tesi/domain3/simmetria/*.java; do
    echo "TESTING $(basename "$file")" | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
    cabal run descartes -- -p=5 -m=0 "$file" | grep -E 'Sat|Unsat|error' | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
done

echo "" | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
echo "--- ANTISIMMETRIA ---" | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
for file in ../../tesi/domain3/antisimmetria/*.java; do
    echo "TESTING $(basename "$file")" | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
    cabal run descartes -- -p=1 -m=0 "$file" | grep -E 'Sat|Unsat|error' | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
done

echo "" | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
echo "--- TRANSITIVITA ---" | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
for file in ../../tesi/domain3/transitivita/*.java; do
    echo "TESTING $(basename "$file")" | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
    cabal run descartes -- -p=3 -m=0 "$file" | grep -E 'Sat|Unsat|error' | tee -a "$DOMAIN3_DIR/$RESULTS_FILE"
done

echo ""
echo "Analisi completata! Risultati salvati in domain3/risultati.txt"
