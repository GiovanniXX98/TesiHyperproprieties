# Verifica di Proprietà di k-Safety: tra Analisi Formale (Descartes), Induzione e Fuzzing Genetico

Repository del progetto di Tesi di Laurea sviluppato presso l'**Università di Verona (UniVR)**.  
Il lavoro affronta il problema della verifica di **iperproprietà relazionali (*k-safety*)** — come *monotonicità*, *simmetria*, *antisimmetria*, *determinismo* e *idempotenza* — confrontando e integrando l'approccio formale basato su **Descartes** (*Cartesian Hoare Logic*) con tecniche di **Bounded Loop Unrolling**, **k-Induction** e **Fuzzing basato su Algoritmi Genetici (GA)**.

---

## Architettura e Struttura della Repository

### 1. `tesi&descardes con while/` — Verificatore Ibrido (Haskell + Z3 + GA Fuzzer)
Prototipo di verificatore automatico pensato per superare il limite classico dei cicli `while` non limitati nella *Cartesian Hoare Logic*:
- **Frontend & Parser (`src/Parser.hs`, `src/AST.hs`):** analizza file Python completi supportando funzioni `def` multiple, classi e `self.x`, liste/array (`[...]`, `a[i]`, `len(a)`, `.append`), dizionari (`{...}`, `d[k]`), `for`, `while`, `if`/`else`, `break`/`continue` e ignorando i blocchi `if __name__ == "__main__":`.
- **Bounded Loop Unrolling (`src/Unroll.hs`):** srotola i cicli `while` in una sequenza finita di $N$ `if` annidati (scelta a priori tramite `--bound N`), marcando il superamento della soglia.
- **Deduzione Statica & Induzione (`src/SmtLib.hs`, `src/Symbolic.hs`):**
  - Genera formule SMT-LIB2 per **Z3** (con fallback simbolico integrato se `z3` non è disponibile).
  - Quando un `while` supera il bound $N$, tenta la conferma per **induzione** (*caso base* $n=0$ + *passo induttivo* $n \to n+1$ sullo stato congiunto delle $k$ esecuzioni, restituendo `VERIFIED_BY_INDUCTION`).
- **Fallback Dinamico (`fuzzer/ga_fuzzer.py`):** se l'induzione non converge, il tool restituisce `BYPASS_TO_FUZZER` e attiva automaticamente un **Algoritmo Genetico** in Python per cercare controesempi oltre la soglia $N$.

#### Esecuzione rapida (`tesi&descardes con while/`)
```bash
cd "tesi&descardes con while"
cabal build
./run_all.sh
```
Oppure su un singolo file:
```bash
cabal run -v0 descartes-ga -- --file examples/trap_1_reset_at_6.py --property monotonicity --bound 5 --smt
```

---

### 2. `tesi&descardes/` — Framework Java, Benchmark Descartes e Tesi
- **`tesi/`**: Framework Java per il testing e il fuzzing delle proprietà relazionali su più domini (`domain/`, `domain2/`, `domain3/`, `programs/`, `testing/`, `Main.java`), insieme agli elaborati finali della tesi (`tesi_completa.md`, `presentazione_tesi.html`, `Paper_Casi_Originali.md`).
- **`scratch_descartes/`**: Ambiente con il tool **Descartes** (Haskell) e i benchmark originali.
- **`run.sh`**: Script per compilare ed eseguire l'intera suite di test Java.

#### Esecuzione rapida (`tesi&descardes/`)
```bash
cd "tesi&descardes"
./run.sh
```

---

### 3. `contorno/` — Materiale Bibliografico
Paper accademici di riferimento (*PLDI16 - Cartesian Hoare Logic for Verifying k-Safety Properties*, *ICSE24*, *Hyperproperties*), grafici ed esempi di supporto.

---

## Requisiti
- **GHC / Cabal** (testato con GHC 9.10.3, Cabal 3.12.1.0)
- **Z3** (`/usr/bin/z3`, opzionale ma consigliato per la verifica SMT simbolica completa)
- **Python 3** (per il fuzzer GA e gli esempi)
- **JDK** (per la suite Java in `tesi&descardes/`)
