# Proprietà Formali Analizzate

Questo documento descrive formalmente le 5 proprietà utilizzate nel progetto e perché la loro violazione è critica nello sviluppo software.

## 1. Monotonia
**Definizione:** $x_1 \le x_2 \implies f(x_1) \le f(x_2)$.
**Criticità:** Fondamentale in sistemi di pricing, sconti o allocazione di risorse. Una violazione (es. comprare di più costa meno per unità in modo non lineare) può portare a perdite finanziarie.

## 2. Consistenza (Determinismo)
**Definizione:** $x_1 = x_2 \implies f(x_1) = f(x_2)$.
**Criticità:** La base della stabilità software. Funzioni non consistenti (che dipendono da variabili globali o tempo in modo non esplicito) sono impossibili da testare in modo affidabile e causano bug intermittenti ("Heisenbugs").

## 3. Iniettività
**Definizione:** $x_1 \neq x_2 \implies f(x_1) \neq f(x_2)$.
**Criticità:** Essenziale in generatori di ID, funzioni di hashing o encoder. Le collisioni (due input diversi che producono lo stesso output) possono causare sovrascrittura di dati o falle di sicurezza.

## 4. Simmetria
**Definizione:** $R(x, y) \iff R(y, x)$.
**Criticità:** È il contratto base della funzione `equals()` in Java. Una violazione della simmetria (es. A è uguale a B, ma B non è uguale ad A) corrompe il comportamento di collezioni standard come `HashSet` o `HashMap`.

## 5. Asimmetria
**Definizione:** $x \neq y \land R(x, y) \implies \neg R(y, x)$.
**Criticità:** Usata per definire ordini gerarchici stretti o precedenze in workflow. Se l'asimmetria fallisce (es. A ha priorità su B e B ha priorità su A), il sistema rischia deadlock o loop infiniti.
