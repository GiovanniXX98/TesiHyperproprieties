---
title: "Analisi dei Casi di Studio: Simmetria, Antisimmetria e Transitività"
author: "Valutazione Benchmark - Domain 3"
date: "2026"
geometry: margin=2cm
output: pdf_document
---

# Introduzione

Questo documento illustra i casi di studio (benchmark) considerati all'interno della suite di test per il dominio `domain3`. I benchmark sono suddivisi in tre macro-categorie basate sulle iper-proprietà relazionali che si intende verificare: **Simmetria** (2-Safety), **Antisimmetria** (2-Safety) e **Transitività** (3-Safety). 

Per ogni caso, viene fornita una versione corretta e una versione "Buggy" in cui la proprietà viene intenzionalmente violata. L'obiettivo della valutazione è testare se gli strumenti di verifica formale (come Descartes) sono in grado di dimostrare la validità della proprietà nel codice corretto e di individuare la violazione nel codice errato.

---

# 1. Simmetria (2-Safety)

La simmetria è una proprietà fondamentale del metodo `equals()`. Richiede che per ogni coppia di oggetti non nulli `x` e `y`, se `x.equals(y)` restituisce `true`, allora anche `y.equals(x)` deve restituire `true`. Essendo una proprietà 2-Safety, coinvolge l'esecuzione parallela di due tracce del programma.

### Casi Considerati:

*   **`ColorPoint` / `ColorPointBuggy`**
    *   **Descrizione:** Rappresenta il classico anti-pattern descritto in *Effective Java*. Un punto colorato (`ColorPoint`) eredita da un punto bidimensionale standard (`Point`). 
    *   **Cosa valutiamo:** La versione buggy fallisce la simmetria quando si confronta un `Point` con un `ColorPoint` (il punto standard ignora il colore e restituisce *true*, mentre il punto colorato controlla il tipo esatto della classe e restituisce *false*).
*   **`DateTimestamp` / `DateTimestampBuggy`**
    *   **Descrizione:** Emula il famoso problema architetturale riscontrato nella libreria standard di Java tra `java.util.Date` e `java.sql.Timestamp`.
    *   **Cosa valutiamo:** Il `Timestamp` aggiunge la granularità dei nanosecondi al `Date`. L'implementazione asimmetrica di `equals` fa sì che un `Date` possa essere considerato uguale a un `Timestamp` (ignorando i nanosecondi), ma non viceversa, violando la simmetria.
*   **`CaseInsensitiveString` / `CaseInsensitiveStringBuggy`**
    *   **Descrizione:** Una classe wrapper per stringhe che tenta di implementare un'uguaglianza *case-insensitive* (es. "Ciao" == "ciao").
    *   **Cosa valutiamo:** Nella versione buggy, la classe tenta incautamente di confrontarsi direttamente con stringhe standard (`java.lang.String`), rompendo la simmetria poiché il metodo `String.equals()` della libreria standard è *case-sensitive*.

---

# 2. Antisimmetria (2-Safety)

L'antisimmetria riguarda principalmente i metodi di ordinamento come `compareTo()` o `compare()`. Stabilisce che per ogni `x` e `y`, il segno del confronto deve essere invertito: $sgn(x.compareTo(y)) == -sgn(y.compareTo(x))$. Anche questa è una proprietà 2-Safety.

### Casi Considerati:

*   **`NameItem` / `NameItemBuggy`**
    *   **Descrizione:** Confronto tra stringhe (o ID numerici) con una lista di priorità predefinita per alcuni elementi privilegiati (es. ruoli "VIP", "ADMIN", "ROOT") che devono avere precedenza assoluta sugli altri.
    *   **Cosa valutiamo:** La versione buggy omette il controllo preventivo di identità o sbaglia i valori di ritorno (ad esempio, a causa di una logica *if/else* difettosa, potrebbe restituire `1` da ambo i lati del confronto).
*   **`Time` / `TimeBuggy`**
    *   **Descrizione:** Confronto sequenziale tra due attributi interi: `ora` (che ha priorità) e `volumeTotale`. Se due oggetti hanno la stessa ora, il pareggio viene deciso dal volume totale.
    *   **Cosa valutiamo:** Nella versione buggy, quando si entra nella condizione di parità dell'ora, il codice confronta il `volumeTotale` con un banale if-else ("se volume1 > volume2 ritorna 1, altrimenti ritorna -1"). In questo modo viene omesso clamorosamente il caso in cui anche i volumi siano perfettamente uguali. Quando gli oggetti sono identici, il codice cade nel ramo "altrimenti" restituendo `-1` da ambo le direzioni (cioè entrambi dichiarano di essere minori dell'altro), distruggendo così la proprietà di Antisimmetria.
*   **`Match` / `MatchBuggy`**
    *   **Descrizione:** Rappresenta il risultato di una competizione sportiva (punteggi, goal segnati, cartellini).
    *   **Cosa valutiamo:** Valuta il corretto bilanciamento di condizioni numeriche composte. Il bug è solitamente annidato nella catena di spareggi (tie-breaker) in caso di parità al primo livello.
*   **`Word` / `WordBuggy`**
    *   **Descrizione:** Analisi lessicografica di parole. A parità del parametro numerico `count`, l'algoritmo fa una vera e propria sottrazione matematica carattere per carattere scansionando le due stringhe in un ciclo `while`.
    *   **Cosa valutiamo:** Nella versione buggy, la logica su quale stringa sia più lunga è difettosa. Se le due stringhe sono lunghe uguali e contengono esattamente gli stessi caratteri, il ciclo termina senza un return esplicito per la parità, cadendo nell'istruzione finale della funzione che restituisce `1` incondizionatamente. Così, confrontando una parola con se stessa, il metodo afferma che "A è strettamente maggiore di A" (ritorna 1 invece di 0), permettendoci di valutare la capacità del verificatore di seguire lo srotolamento dei cicli per scovare la violazione.
*   **`Container` / `ContainerBuggy`**
    *   **Descrizione:** Confronto di oggetti fisici o logici in base a peso, volume o capacità multipla.
    *   **Cosa valutiamo:** Il corretto ordinamento gerarchico (ad esempio, "se il peso è uguale, ordina per volume").

---

# 3. Transitività (3-Safety)

La transitività si applica sia alle uguaglianze che alle disuguaglianze matematiche. Stabilisce che se $x \le y$ e $y \le z$, allora deve essere garantito che $x \le z$. Trattandosi di un'iper-proprietà 3-safety, coinvolge l'esecuzione simultanea di tre diverse tracce di programma, rendendola la proprietà più complessa da verificare.

### Casi Considerati:

*   **`DefaultCookie` / `DefaultCookieBuggy`**
    *   **Descrizione:** Simulazione dell'ordinamento logico per i Cookie di rete (nome, dominio, path, date di scadenza).
    *   **Cosa valutiamo:** La versione buggy contiene un errore sottile in cui il criterio di ordinamento parziale non mantiene una coerenza rigorosa, creando un "ciclo" non transitivo (A > B e B > C, ma C > A).
*   **`PokerHand` / `PokerHandBuggy`**
    *   **Descrizione:** L'algoritmo di ordinamento delle mani di poker.
    *   **Cosa valutiamo:** La gerarchia estremamente complessa e frastagliata delle regole. La versione buggy omette tipicamente una regola critica di spareggio (ad esempio la carta "kicker"), rendendo impossibile per il comparatore stabilire una gerarchia lineare stabile tra tre mani particolari.
*   **`Node` / `NodeBuggy`**
    *   **Descrizione:** Nodi interconnessi appartenenti a un grafo o a un albero, da ordinare secondo peso o distanza strutturale.
    *   **Cosa valutiamo:** Ordinamento in base a stati interni incapsulati ed eventuali riferimenti iterativi.
*   **`ArrayInt` / `ArrayIntBuggy`**
    *   **Descrizione:** Confronto formale tra vettori numerici o array.
    *   **Cosa valutiamo:** Come per *Word*, ma focalizzato su logica matematica pura iterativa. Mette sotto sforzo le astrazioni logiche del verificatore (loop invariants) applicate su tre rami paralleli.

---

# Metodo di Valutazione Generale

Il processo di valutazione eseguito sui file sopra menzionati si articola come segue:

1. **Compilazione & Setup:** Tutti i file (sia originali che convertiti in versioni *Descartes-friendly*) vengono predisposti abbassando eventuali tipi astratti (es. conversioni di List/String in iterazioni su tipi primitivi).
2. **Validazione (Soundness):** Sottoponiamo le versioni corrette allo strumento di analisi. L'obiettivo è ottenere la prova formale del rispetto dell'iper-proprietà senza generare *falsi allarmi*.
3. **Bug-finding (Completeness):** Sottoponiamo le versioni `Buggy`. L'obiettivo è verificare che lo strumento sia in grado di tracciare le divergenze e sollevare l'eccezione corretta individuando la falla, senza incappare in *falsi negativi*.
4. **Performance (Scalability):** Misuriamo il tempo e la memoria richiesti. Particolare interesse risiede nelle differenze prestazionali tra le proprietà 2-Safety (Simmetria, Antisimmetria) e l'analisi esponenzialmente più dispendiosa richiesta dalle 3-Safety (Transitività).

---

# 4. Adattamento dei Codici per Descartes (Preprocessing)

Affinché i casi di studio originali appena descritti potessero essere formalmente analizzati da **Descartes**, è stato necessario un processo di traduzione e "abbassamento" (*lowering*) del codice Java. I verificatori basati su SMT solver (come **Z3**, che funge da backend per Descartes) possiedono limitazioni intrinseche nella gestione di strutture dati complesse. 

Pertanto, le versioni dei file effettivamente fornite a Descartes (situate al di fuori della cartella `originali`) sono state modificate seguendo queste stringenti premesse:

1. **Rimozione della Java Standard Library (`java.util.*`):** Costrutti come `List`, `Arrays.asList`, `Date` o collezioni complesse sono stati eliminati. I metodi di libreria standard portano a una drastica "esplosione dello spazio degli stati" durante l'esecuzione simbolica o l'analisi statica.
2. **Abbassamento dei Tipi Complessi (Primitive Lowering):** 
   - Le classi complesse come `String` sono state soppiantate da semplici variabili primitive `int`. Ad esempio, invece di confrontare due stringhe testuali o usare `equalsIgnoreCase()`, il confronto viene simulato tramite valori interi numerici (es. `value` e `-value` per imitare le differenze tra maiuscole e minuscole).
   - Tutti i tipi o i *flag* booleani complessi sono stati tradotti in variabili `int` (0 e 1) per assecondare la tipizzazione del verificatore.
3. **Srotolamento e Rimozione degli Array (`ArrayType`):** Gli array (es. `int[]` per definire liste fisse di priorità) non sono supportati in modo nativo e provocano fallimenti immediati di analisi (`not supported RefType`). Le iterazioni su queste strutture sono state "srotolate" (*loop unrolling*) manualmente, convertendo un ciclo su array in una nuda sequenza di clausole `if`.
4. **Semplificazione degli Operatori Logici Compositi:** Le condizioni annidate contenenti operatori logici come l'OR booleano (`||`) possono occasionalmente confondere le regole di traduzione del solver Z3 (causando errori di *Sort mismatch* tra `Bool` e `Int`). Per prevenire ciò, le logiche booleane composte sono state scisse in blocchi condizionali sequenziali rigidi (solo interi gestiti tramite `if`).

Questo processo di *preprocessing* e *stripping* assicura che Descartes debba focalizzarsi ed analizzare esclusivamente la **pura struttura logico-matematica** dell'iper-proprietà relazionale, senza che l'analisi venga compromessa o "impallata" dalle complessità architetturali intrinseche del linguaggio Java.

---

# 5. Confronto tra Random Generator e Descartes

Una fase cruciale della valutazione consiste nel confrontare i risultati ottenuti tramite tecniche empiriche di **Random Testing** (generazione casuale di input, come *Property-Based Testing* o Fuzzing) con i risultati della **Verifica Formale** fornita da **Descartes** (basata su SMT solving).

### 5.1 Generazione Casuale (Random Generator)

*   **Punti di Forza (Scalabilità e Flessibilità):** Il vantaggio principale del random testing è la sua natura *out-of-the-box*. Può analizzare direttamente i file nella cartella `originali`, ingerendo nativamente tipi complessi come `String`, `java.util.List` o operatori logici avanzati, senza necessitare di alcun preprocessing. Può eseguire milioni di test in pochissimo tempo.
*   **Punti di Debolezza (Incompletezza):** L'analisi casuale è intrinsecamente imperfetta. Non può **mai** dimostrare matematicamente l'assenza di violazioni (manca di *Soundness* formale). Inoltre, per bug relazionali molto specifici (es. il tie-breaker fallato in `ContainerBuggy` o il caso `== 0` saltato in `TimeBuggy`), la probabilità che il generatore estragga casualmente le tre o quattro esatte variabili identiche per far scattare la violazione è infinitesimale (il classico problema dell'ago nel pagliaio). Questo genera **falsi negativi**: il tool riferisce che la proprietà è rispettata solo perché non ha avuto la fortuna di pescare l'input scatenante.

### 5.2 Descartes (Verifica Formale Simbolica)

*   **Punti di Forza (Completezza ed Esaustività):** Descartes analizza lo spazio degli stati in modo simbolico e totale. Se certifica che la 2-safety o la 3-safety è rispettata, si ha una garanzia matematica assoluta. Se esiste una falla, per quanto improbabile, l'SMT solver troverà deterministicamente il controesempio (Completeness), garantendo zero falsi negativi sui bug logici del comparatore.
*   **Punti di Debolezza (State Space Explosion e Usabilità):** Come visto nella Sezione 4, il costo dell'esaustività è l'intolleranza verso le normali pratiche di programmazione Java. I file vanno letteralmente "svuotati" e ridotti ai minimi termini per evitare il blocco del solver Z3. Inoltre, il consumo di risorse esplode vertiginosamente quando si passa dalla 2-Safety alla 3-Safety (Transitività), poiché il sistema deve tenere traccia e risolvere vincoli su ben tre esecuzioni parallele del programma, allungando a dismisura i tempi di verifica.

**Conclusioni:** Il confronto mette in luce il classico trade-off dell'ingegneria del software. Da una parte, il **Random Generator** brilla per velocità e compatibilità con il codice del mondo reale, ma fallisce miseramente nel trovare "corner cases" relazionali complessi. Dall'altra, **Descartes** offre una certezza formale e chirurgica, ma a patto di dover testare un "modello astratto e semplificato" (i tipi primitivi) piuttosto che il codice originale di produzione.
