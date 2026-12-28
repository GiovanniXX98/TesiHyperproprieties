# Tesi di Laurea: Verifica di Proprietà di k-Safety tra Analisi Formale (Descartes) e Fuzzing

Questo repository contiene il codice, i benchmark e la documentazione relativi al progetto di tesi sviluppato presso l'Università di Verona (UniVR). Il progetto esplora la verifica di **iperproprietà** (*k-safety properties*) su programmi Java — come simmetria, antisimmetria, monotonicità, determinismo e idempotenza — confrontando e integrando l'approccio di verifica formale basato su **Descartes** (*Cartesian Hoare Logic*) con un framework di **testing e fuzzing automatizzato**.

---

## Struttura del Progetto

- **`tesi&descardes/`**: Directory principale contenente il codice sorgente e gli elaborati.
  - **`tesi/`**: Framework Java per il testing e il fuzzing delle proprietà relazionali:
    - `domain/`: Test per le proprietà fondamentali (*Symmetry*, *Antisymmetry*, *Monotonicity*, *Determinism*, *Idempotence*).
    - `domain2/` & `domain3/`: Test e benchmark ripresi e adattati dai casi di studio originali di Descartes.
    - `programs/` & `testing/`: Programmi target e infrastruttura di generazione/esecuzione dei test.
    - `Main.java`: Entry point principale per l'esecuzione della suite di test.
    - Documentazione della tesi (`tesi_completa.md`, `presentazione_tesi.html`, `Paper_Casi_Originali.md`, ecc.).
  - **`scratch_descartes/`**: Ambiente con il tool **Descartes** (in Haskell), i relativi `benchmarks/`, le dipendenze e gli script di configurazione.
  - **`run.sh`**: Script automatizzato per la compilazione e l'esecuzione dell'intera suite di test Java.
- **`contorno/`**: Materiale bibliografico e di supporto (paper di riferimento tra cui *PLDI16 - Cartesian Hoare Logic for Verifying k-Safety Properties*, *ICSE24*, *Hyperproperties*, grafici ed esempi).
- **`tesi&descardes con while/`**: Tentativo di implementare in **Haskell** la deduzione statica per i cicli `while` attraverso **unrolling in `if` annidati** con un numero di iterazioni limitato e scelto a priori ($N$) e verifica per **induzione** (*k-induction* sullo stato congiunto delle $k$ esecuzioni), con fallback automatico verso un **fuzzer basato su Algoritmo Genetico (GA)** nei casi in cui il ciclo superi la soglia $N$ e l'induzione non converga.

---

## Come Eseguire i Test (Framework Java)

Per compilare ed eseguire tutti i test sui domini configurati, posizionarsi nella directory `tesi&descardes/` ed eseguire lo script `run.sh`:

```bash
cd "tesi&descardes"
./run.sh
```

Lo script si occupa di:
1. Pulire i file dei risultati precedenti (`test_results_*.txt`).
2. Compilare i sorgenti Java in `bin/`.
3. Eseguire `it.univr.tesi.Main`.
4. Stampare a schermo i report suddivisi per proprietà e dominio di benchmark.
