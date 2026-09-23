---
title: "Verifica di Proprietà di $k$-Safety mediante Cartesian Hoare Logic: Analisi Relazionale di Programmi Java"
subtitle: "Tesi di Laurea in Informatica"
author: "Candidato: Giovanni Andreotti"
date: "Università degli Studi di Verona - Dipartimento di Informatica, Anno Accademico 2025/2026"
geometry: "margin=2.5cm"
papersize: a4
toc: true
toc-depth: 3
numbersections: false

fontsize: 11pt
---

\newpage

# 1. Introduzione

L'evoluzione dell'ingegneria del software ha portato allo sviluppo di sistemi sempre più complessi, dove la correttezza di una singola esecuzione non è più un indicatore sufficiente della bontà del codice. Tradizionalmente, le tecniche di verifica e testing, come l'unit testing o il model checking standard, si focalizzano su singole "tracce" di esecuzione (trace properties). Esse permettono di affermare che un programma non lancia eccezioni inattese, termina in tempo finito o produce un risultato corretto a fronte di uno specifico input.

Tuttavia, molte vulnerabilità di sicurezza (come gli information leaks o la predicibilità dei token) e numerosi difetti architetturali (come l'interferenza di stato tra oggetti condivisi) non possono essere rilevati analizzando una singola esecuzione in isolamento. Tali difetti emergono unicamente dal **confronto simultaneo** di due o più esecuzioni del medesimo sistema. Per catturare questi comportamenti, la comunità scientifica ha introdotto il concetto di **Hyper-properties** (Clarkson & Schneider, 2008), che estendono le proprietà di traccia ragionando su insiemi di insiemi di tracce. All'interno di questa famiglia, le proprietà di **$k$-safety** rivestono un ruolo cruciale: si tratta di requisiti la cui violazione può essere dimostrata esibendo un numero finito $k$ di tracce che, prese assieme, contraddicono la specifica.

In ambito Java, il concetto di $k$-safety si riflette quotidianamente nell'implementazione di metodi e contratti fondamentali della programmazione orientata agli oggetti (OOP). Proprietà come la **simmetria** del metodo `equals`, l'**antisimmetria** del metodo `compareTo`, o il **determinismo** di algoritmi crittografici e di hashing, sono tutti esempi classici di proprietà di $2$-safety. 

Un ruolo di primaria complessità teorica e pratica è ricoperto dalla **transitività** ($3$-safety), richiesta sia per le relazioni di equivalenza logica ($x \equiv y \land y \equiv z \implies x \equiv z$) sia per le relazioni d'ordine totale e parziale ($x \le y \land y \le z \implies x \le z$). La transitività richiede di mettere in correlazione simultanea ben tre distinte tracce di esecuzione parallele. Se la transitività viene infranta all'interno di un metodo `compareTo` o `equals`, le conseguenze sull'intero ecosistema applicativo sono devastanti: gli algoritmi di sorting nativi (come il Timsort della Java Virtual Machine) possono entrare in loop infiniti o sollevare eccezioni irreversibili (`IllegalArgumentException: Comparison method violates its general contract!`), mentre le collezioni basate su albero o su hash (`TreeSet`, `TreeMap`, `HashSet`) corrompono il loro stato interno, rendendo introvabili elementi presenti o duplicando record univoci. Inoltre, da una prospettiva di verifica automatica, la transitività rappresenta la frontiera più complessa: l'interazione combinatoria su tre esecuzioni rende il testing dinamico casuale del tutto cieco ($P < 10^{-18}$), richiedendo necessariamente approcci formali avanzati.

## 1.1 Obiettivi della Tesi
Il presente elaborato si pone come obiettivo lo studio, la classificazione e la verifica automatica delle proprietà di $k$-safety all'interno di programmi Java, con particolare riguardo ai contratti di 2-safety e 3-safety. In particolare, il lavoro si concentra sui seguenti aspetti:

- **Formalizzazione**: Definire le proprietà relazionali fondamentali (simmetria, antisimmetria, transitività, monotonia, determinismo, idempotenza) utilizzando il framework della **Cartesian Hoare Logic (CHL)**, che generalizza la logica di Hoare per ragionare sul prodotto cartesiano di $k$ esecuzioni parallele.
- **Catalogazione dei Benchmark e Struttura a Tre Domini (`domain`, `domain2`, `domain3`)**: Strutturare e analizzare un dataset estensivo e modulare di classi Java, suddiviso in tre macro-aree di riferimento:
  - **`domain`**: raccoglie i casi di studio sviluppati ex-novo, esplorando l'intero spettro delle iper-proprietà (simmetria, antisimmetria, monotonia, determinismo, idempotenza) con coppie di classi safe vs buggy;
  - **`domain2`**: integra fedelmente i benchmark storici proposti nella letteratura di riferimento di Descartes (PLDI 2016), focalizzandosi sui difetti sottili di antisimmetria e transitività;
  - **`domain3`**: raccoglie e formalizza i benchmark della letteratura Descartes riorganizzati attorno alle tre grandi proprietà relazionali: **Simmetria** (2-Safety), **Antisimmetria** (2-Safety) e **Transitività** (3-Safety). Questo dominio ospita sia i casi di studio con codice Java completo e idiomatico (cartella `originali`), sia le versioni tradotte mediante *preprocessing e primitive lowering* per alimentare i motori deduttivi SMT (come Z3), fungendo da ponte fondamentale tra testing empirico e verifica formale.
- **Verifica Sperimentale**: Costruire un'architettura di test rigorosa e modulare, imperniata sul dispatcher polimorfico `programs.java`, che permette di applicare il paradigma del *Differential Testing* confrontando oracoli corretti con implementazioni fallate. L'analisi sperimentale valuta l'intera suite di benchmark mediante un approccio approfondito di *Random Fuzzing* guidato e cieco, quantificandone formalmente le probabilità di successo e i limiti intrinseci.
- **Analisi Critica e Trade-off con la Verifica Formale**: Valutare quantitativamente i risultati ottenuti dai generatori di test pseudocasuali su centinaia di migliaia di iterazioni, dimostrando empiricamente come l'esplosione combinatoria generi sistematicamente falsi negativi nel fuzzing non vincolato. L'insieme di questi risultati sperimentali costituisce la solida base empirica per motivare e guidare il futuro sviluppo di un motore di verifica formale basato su Cartesian Hoare Logic (come Descartes) che confermi in modo esaustivo tali evidenze.



\newpage

# 2. Background Teorico: Dalle Proprietà di Traccia alla $k$-Safety

## 2.1 Trace Properties
Le trace properties sono storicamente utilizzate per catturare requisiti essenziali come:
- **Safety properties**: ad esempio, l'assenza di divisioni per zero o null pointer exception. Se una traccia viola una safety property, la violazione si verifica in un punto finito nel tempo.
- **Liveness properties**: ad esempio, la garanzia che una richiesta di rete riceverà prima o poi una risposta, o che un thread in attesa otterrà infine l'accesso a una risorsa (starvation freedom).

Sebbene le trace properties siano alla base della maggior parte dei tool di model checking industriali, esse analizzano sempre una traccia isolata alla volta.

## 2.2 Hyper-properties e $k$-Safety
Molti requisiti moderni, specialmente legati alla sicurezza e alla crittografia, non possono essere descritti valutando una singola traccia. Ad esempio, il requisito di "Determinismo" impone che se il programma viene eseguito due volte con lo stesso input, deve produrre lo stesso output. Non è possibile stabilire se un programma è deterministico guardando una sola esecuzione; è necessario osservarne due in parallelo e confrontarle.

Questo limite teorico ha portato Clarkson e Schneider (2008) a formalizzare le **Hyper-properties**.
Per comprendere la notazione matematica, definiamo i termini fondamentali:
- Sia $\Sigma$ l'insieme degli stati del sistema. Una **traccia** $\tau = s_0, s_1, s_2, \dots$ è una sequenza di stati ($s_i \in \Sigma$) che rappresenta una specifica esecuzione del programma.
- Indichiamo con $\Psi$ (**Psi maiuscolo**) l'**universo di tutte le tracce possibili** generabili dal sistema ($\Psi = \Sigma^\omega$ per esecuzioni infinite o $\Psi = \Sigma^*$ per esecuzioni finite).
- Una tradizionale proprietà di traccia (*Trace Property*) $P$ è semplicemente un insieme di tracce lecite: $P \subseteq \Psi$. Un programma $T$ (il cui comportamento è descritto dall'insieme delle sue tracce possibili) soddisfa $P$ se ogni sua singola esecuzione appartiene all'insieme: $T \subseteq P$.

Un'**Hyper-property** $H$, al contrario, non valuta una singola traccia isolata ma pone vincoli relazionali tra più esecuzioni, ed è definita formalmente come un **insieme di insiemi di tracce**. In simboli matematici:
$$ H \subseteq \mathcal{P}(\Psi) $$
dove il simbolo $\mathcal{P}(\Psi)$ denota l'**insieme delle parti** (*Power Set*) di $\Psi$, ossia l'insieme che contiene **tutti i possibili sottoinsiemi di tracce** generabili:
$$ \mathcal{P}(\Psi) = \{ S \mid S \subseteq \Psi \} $$

Dato che un programma $T$ è descritto dall'insieme delle sue tracce ammissibili ($T \subseteq \Psi$, e quindi $T \in \mathcal{P}(\Psi)$), diciamo che il programma $T$ soddisfa l'iper-proprietà $H$ se e solo se l'intero insieme delle sue tracce appartiene alla famiglia $H$:
$$ T \models H \iff T \in H $$
Questa astrazione matematica consente di esprimere vincoli relazionali *tra* tracce distinte (ad esempio: *"se due tracce partono da stati con lo stesso input, devono terminare in stati con lo stesso output"*).
 

Tra le hyper-properties, le **$k$-safety** rappresentano una categoria fondamentale per la verifica pratica. Una proprietà è detta $k$-safety se una sua violazione può essere sempre provata fornendo un sottoinsieme di esattamente $k$ tracce che contraddicono la specifica. La formulazione logica indica che, se un sistema viola una $k$-safety, esiste un "controesempio" composto al massimo da $k$ esecuzioni.

I contratti Object-Oriented studiati in questa tesi (simmetria, antisimmetria, ecc.) ricadono tutti nella categoria delle proprietà di $2$-safety o $3$-safety. Questo significa che, per dimostrare l'esistenza di un bug in un metodo `equals()`, è sufficiente trovare due oggetti `a` e `b` tali che `a.equals(b)` sia vero ma `b.equals(a)` sia falso (due tracce in contraddizione).

## 2.3 Cartesian Hoare Logic (CHL)
Per verificare le proprietà di $k$-safety in modo meccanico, è necessario un sistema formale di ragionamento logico. La **Logica di Hoare** classica utilizza "triple" del tipo $\{P\} C \{Q\}$ per asserire che, se un programma $C$ inizia la sua singola esecuzione in uno stato in cui vale la pre-condizione $P$, allora se termina lo farà in uno stato in cui vale la post-condizione $Q$.

Per gestire le hyper-properties, Sousa e Dillig hanno introdotto la **Cartesian Hoare Logic (CHL)**. La CHL generalizza le triple di Hoare per ragionare contemporaneamente sul prodotto cartesiano di più programmi (o più esecuzioni dello stesso programma). Una tripla CHL si presenta nella forma:
$$ \langle \Phi \rangle\; C_1 \times C_2 \times \dots \times C_k \; \langle \Psi \rangle $$
Qui, $\Phi$ e $\Psi$ sono formule relazionali (spesso espresse nella teoria del primo ordine o in logiche SMT) che pongono in correlazione le variabili dei diversi stati iniziali e finali delle $k$ esecuzioni.

Ad esempio, per formalizzare il determinismo di una funzione $f(x)$, la tripla CHL (con $k=2$) è:
$$ \langle x_1 = x_2 \rangle\; f(x_1) \times f(x_2) \; \langle \text{ret}_1 = \text{ret}_2 \rangle $$
Questo significa: "Assumendo che l'input della traccia 1 sia uguale all'input della traccia 2 ($\Phi$), se eseguiamo $f(x)$ su entrambe, l'output della traccia 1 sarà uguale all'output della traccia 2 ($\Psi$)". 
La traduzione di questi predicati CHL in vincoli logici risolvibili tramite solver **SMT** (Satisfiability Modulo Theories), come Z3, è alla base di motori formali come Descartes (Sousa & Dillig, 2016), che rappresenta il quadro teorico di riferimento per la formalizzazione delle hyper-properties affrontate in questa tesi.

\newpage

# 3. L'Architettura di Test e il Framework Sperimentale

Per verificare empiricamente le proprietà di $k$-safety, il progetto è stato strutturato con un'architettura rigorosa che separa le implementazioni, la logica di test e gli oracoli relazionali.

## 3.1 Organizzazione dei Package
La codebase si articola in diverse directory logiche:
- **`domain/`**: Contiene il nucleo iniziale dei casi di studio sviluppati ex-novo. È organizzato in sottopacchetti corrispondenti alle singole proprietà (simmetria, antisimmetria, monotonia, determinismo, idempotenza). All'interno troviamo sempre le coppie di classi: la versione standard (oracolo corretto che rispetta il contratto) e la versione `*Buggy` (che introduce intenzionalmente un difetto architetturale realistico).
- **`domain2/`**: Raccoglie i benchmark storici proposti nella letteratura di Descartes (PLDI 2016) per l'antisimmetria e la transitività (`Match`, `Time`, `NameItem`, `Container`, `Word`, `ArrayInt`, `Node`, `PokerHand`, `DefaultCookie`). In questo lavoro di tesi, tali classi vengono sottoposte a una sistematica verifica sperimentale in Random Fuzzing per calcolare le probabilità di rilevamento dei difetti e confrontarle con le classi del primo dominio.
- **`domain3/`**: Raccoglie la suite completa dei casi di studio originari Descartes articolati sulle tre macro-proprietà relazionali cardinali: Simmetria (2-Safety), Antisimmetria (2-Safety) e Transitività (3-Safety). Questo pacchetto ospita sia i sorgenti originali in Java idiomatico (cartella `originali` con tipi complessi quali `String`, `List` e collezioni), sia le versioni tradotte mediante *primitive lowering* (tipi `int`, array srotolati e scomposizione di operatori logici) necessarie per l'alimentazione del verificatore simbolico basato su SMT solver Z3.
- **`programs/`**: Svolge il ruolo cruciale di "Dispatcher". Per poter testare decine di classi eterogenee con una metodologia uniforme, è stata creata la classe `programs.java`, che espone metodi statici generici (come `compare(Comparable c1, Comparable c2)`, `equals(Object o1, Object o2)`, `charge(...)`, `hasNext(...)`).
- **`testing/`**: Contiene l'infrastruttura completa dei generatori di test probabilistici (`SymmetryTestGenerator`, `AntisymmetryTestGenerator`, `MonotonicityTestGenerator`, `DeterminismTestGenerator`, `IdempotenceTestGenerator`, `Domain2TestGenerator`), calibrati per eseguire confronti a 100.000 iterazioni tra test mirati (ideali) e test non vincolati (in cieco).


## 3.2 Il Dispatcher Polimorfico (`programs.java`)
L'utilizzo del dispatcher è fondamentale per garantire uniformità e neutralità nell'analisi relazionale. Sia nell'analisi dinamica sia nell'eventuale astrazione formale, è essenziale che le coppie di oggetti (oracolo corretto vs classe fallata) vengano valutate sotto il medesimo punto di ingresso. Invece di invocare direttamente i metodi specifici sulle singole istanze, i test convogliano le chiamate sui metodi statici di `programs.java`.

Il codice del dispatcher agisce da mediatore polimorfico. Quando il generatore di test verifica una proprietà di $2$-safety (ad esempio l'antisimmetria), invoca `programs.compare(a, b)` e `programs.compare(b, a)`. A runtime, la JVM instrada la chiamata alle implementazioni concrete delle classi `domain` o `domain2` passate come argomento. Ciò assicura che sia le classi corrette sia quelle buggy vengano testate esattamente sotto le medesime pre-condizioni e post-condizioni relazionali, garantendo il massimo rigore (*fairness*) nel confronto sperimentale.

## 3.3 Il Ruolo di Descartes e la Verifica in Fuzzing
Il punto di riferimento accademico per la verifica statica della $k$-safety è **Descartes**, un engine di analisi relazionale sviluppato in Haskell (Sousa & Dillig, PLDI 2016) che preleva il bytecode delle classi e traduce il flusso di controllo in predicati CHL e vincoli SMT.

In questo lavoro di tesi, abbiamo preso come riferimento i benchmark canonici proposti da Descartes, integrandoli fedelmente nel package `domain2`. Tuttavia, è fondamentale chiarire l'ambito operativo di questa ricerca: **anche per gli esempi tratti da Descartes (`domain2`), abbiamo effettuato una verifica sperimentale in Random Fuzzing, niente di più**. Non abbiamo applicato Descartes come tool di verifica universale a tappeto, bensì abbiamo condotto un'indagine statistica e probabilistica dettagliata per misurare come il testing dinamico casuale si comporta su tali problemi.
Questo studio permette di calcolare con precisione matematica le probabilità di cattura dei bug, evidenziando il fenomeno dei falsi negativi dovuti all'esplosione dello spazio degli stati. In questo modo, l'intero apparato empirico costruito in questa tesi funge da solida base propedeutica per poter, in futuro, sviluppare ed estendere uno strumento formale in grado di confermare tali risultati con rigore deduttivo.


\newpage

# 4. Caso di Studio: La Simmetria (`equals`)

La prima e forse più nota proprietà relazionale studiata nell'ambito della programmazione a oggetti in Java è la simmetria del metodo `equals`. La documentazione ufficiale di Java per la classe `Object` impone esplicitamente che la relazione di equivalenza implementata da `equals` debba essere riflessiva, simmetrica e transitiva.

Da un punto di vista formale, la simmetria è una classica hyper-property di $2$-safety. Siano $x_1$ e $y_1$ gli argomenti della prima esecuzione, e $x_2$ e $y_2$ gli argomenti della seconda esecuzione. La specifica della simmetria può essere modellata con la seguente tripla in Cartesian Hoare Logic:
$$ \langle x_1 = y_2 \land y_1 = x_2 \rangle\; \text{equals}(x_1, y_1) \times \text{equals}(x_2, y_2) \; \langle \text{ret}_1 = \text{ret}_2 \rangle $$
In altre parole: se invochiamo `x.equals(y)` in una traccia e `y.equals(x)` nell'altra, i due risultati booleani devono necessariamente coincidere. Una discrepanza (ad esempio, il primo ritorna `true` e il secondo `false`) rappresenta una violazione del contratto, esponendo il sistema a bug in produzione.

Le violazioni della simmetria hanno un impatto grave sull'intero ecosistema delle collezioni Java (Java Collections Framework). Strutture dati ampiamente utilizzate come `HashSet`, `HashMap` e `ArrayList` si affidano internamente al metodo `equals` per l'inserimento, la ricerca e la rimozione degli elementi. Se la simmetria viene meno, `list.contains(a)` potrebbe restituire `false` anche se l'elemento è presente, causando l'inserimento di duplicati indesiderati, leak di memoria o la perdita irreversibile dei dati all'interno delle mappe hash.

Per analizzare sistematicamente questi difetti, abbiamo sviluppato e testato diverse coppie di classi all'interno dei pacchetti `domain.simmetria` e `domain2.simmetria`. Di seguito esaminiamo dettagliatamente ogni classe, il suo caso d'uso e il motivo tecnico della violazione.

## 4.1 Document e SignedDocument (`domain.simmetria`)

### Contesto e Caso d'Uso
In un sistema di gestione documentale o di posta elettronica certificata, è frequente la necessità di estendere un normale documento di testo (`Document`) con funzionalità aggiuntive, come una firma crittografica (`SignedDocument`). Le due classi condividono una radice comune, ma la seconda aggiunge un vincolo di autenticità.
Il caso d'uso tipico richiede di confrontare documenti per capire se fanno riferimento agli stessi contenuti di base prima di archiviarli o di validarli.

### Analisi della Violazione
L'implementazione corretta in `Document` verifica in modo rigido l'identità del tipo a runtime (`this.getClass() == o.getClass()`), garantendo che un documento normale non possa mai essere considerato uguale a un documento firmato, preservando la simmetria.
Al contrario, in `SignedDocumentbuggy`, l'overriding del metodo `equals` introduce una vulnerabilità legata all'uso dell'operatore `instanceof`. 
Se abbiamo un oggetto `Document d` e un oggetto `SignedDocumentbuggy sd`, l'istruzione `d.equals(sd)` (assumendo che `d` usi un `instanceof` debole o accetti sottoclassi) potrebbe restituire `true` perché `sd` è comunque un documento. Tuttavia, l'istruzione inversa `sd.equals(d)` restituisce `false`, perché `d` non possiede una firma e non è un'istanza valida di `SignedDocument`. Questa asimmetria distrugge il contratto logico, impedendo di raggruppare i documenti in set e creando discrepanze nei log di sicurezza.

## 4.2 Point e ColorPoint (`domain.simmetria`)

### Contesto e Caso d'Uso
Questo è uno degli esempi più classici nella letteratura dell'Object-Oriented Design (reso celebre da Joshua Bloch nel suo testo *Effective Java*). Un `Point` rappresenta le coordinate cartesiane 2D $(x, y)$. La sua sottoclasse `ColorPoint` estende le coordinate aggiungendo una dimensione cromatica (es. rosso, blu). Un software di rendering grafico deve frequentemente confrontare punti per stabilire sovrapposizioni a schermo o per calcolare poligoni.

### Analisi della Violazione
Nel tentativo di permettere l'interoperabilità tra punti semplici e punti colorati, la classe `ColorPointBuggy` implementa una logica di uguaglianza condizionale: se il punto da confrontare è un `ColorPoint`, confronta anche i colori; se invece è un `Point` normale, ignora il colore e confronta solo $(x, y)$.
Il problema emerge quando incrociamo i due tipi. Sia `p` un punto standard e `cp` un punto colorato alle stesse coordinate. L'istruzione `p.equals(cp)` restituirà `true`, ignorando completamente l'attributo colore presente in `cp`. Invece, la chiamata `cp.equals(p)` valuterà la branch in cui, notando che `p` non è colorato, delega il confronto a `super.equals()`, producendo `true`, ma appena entra in gioco un terzo punto (causando anche violazioni di transitività) o appena il programmatore inverte inavvertitamente i controlli di cast come in altre varianti buggy, la simmetria cade irrimediabilmente. Nelle varianti più fallaci, `cp.equals(p)` restituisce `false` a causa del fallimento del check sul tipo esatto.

## 4.3 CaseInsensitiveString (`domain.simmetria`)

### Contesto e Caso d'Uso
Nelle applicazioni web o nei parser XML, le stringhe di input degli utenti sono spesso soggette a normalizzazione. Una `CaseInsensitiveString` è un wrapper attorno a una normale classe `String` di Java, progettato per confrontare le stringhe ignorando le differenze tra maiuscole e minuscole (es. "Admin" = "admin").

### Analisi della Violazione
L'errore architetturale di `CaseInsensitiveStringBuggy` risiede nel voler interoperare direttamente con le classi standard di Java. Il suo metodo `equals` è scritto in modo da accettare come parametro sia un'altra `CaseInsensitiveString`, sia una normale `java.lang.String`.
Quando eseguiamo `cis.equals(s)`, dove `cis` è il wrapper (es. "TEST") e `s` è la stringa normale (es. "test"), il wrapper forza il case e restituisce `true`. Ma se invertiamo l'ordine in `s.equals(cis)`, viene invocato il metodo `equals` della classe nativa `String` di Java. Poiché `String.equals` non ha alcuna conoscenza del wrapper `CaseInsensitiveString` e riconosce tipi diversi, restituisce immediatamente `false`. Questa classe buggy è il perfetto esempio del principio secondo cui non si può scrivere un metodo `equals` simmetrico che tenta di interoperare con classi che sfuggono al proprio controllo.

## 4.4 DateTimestamp (`domain.simmetria`)

### Contesto e Caso d'Uso
Nei database relazionali e nei log di sistema, la precisione temporale è critica. La classe nativa `java.util.Date` traccia i millisecondi. Una classe estesa `DateTimestamp` (simile a `java.sql.Timestamp`) estende la data aggiungendo la precisione al nanosecondo per gestire collisioni in eventi ad altissima frequenza.

### Analisi della Violazione
In modo analogo all'esempio delle stringhe, `DateTimestampBuggy` tenta di mantenere la compatibilità all'indietro con la vecchia e meno precisa `java.util.Date`.
Un oggetto `DateTimestamp` confrontato con una `Date` andrà a troncare internamente i nanosecondi per pareggiare il calcolo, potendo restituire `true`. Tuttavia, una `Date` confrontata con un `DateTimestamp` utilizzerà l'implementazione base di Java, che notando la differenza di classe o trovando riferimenti interni non conformi, restituirà `false`. Tale asimmetria causa enormi problemi nei layer di ORM (Object-Relational Mapping), portando il database a considerare due record temporali identici o distinti semplicemente in base all'ordine in cui sono stati caricati in memoria.




\newpage

# 5. Caso di Studio: L'Antisimmetria (`compareTo`)

Mentre `equals` definisce relazioni di equivalenza logica, l'interfaccia `Comparable` e il suo metodo `compareTo` sono i pilastri che definiscono relazioni di ordinamento totale (o parziale) in Java.
La documentazione ufficiale impone che la relazione creata da `compareTo` sia rigorosamente antisimmetrica. Formalmente, per ogni $x$ e $y$, il segno di $x.compareTo(y)$ deve essere l'opposto del segno di $y.compareTo(x)$.

Sfruttando la Cartesian Hoare Logic, possiamo modellare questo contratto come una $2$-safety hyper-property. Per due esecuzioni parallele, la formulazione è:
$$ \langle x_1 = y_2 \land y_1 = x_2 \rangle\; \text{compare}(x_1, y_1) \times \text{compare}(x_2, y_2) \; \langle \text{sgn}(\text{ret}_1) = -\text{sgn}(\text{ret}_2) \rangle $$
Le violazioni dell'antisimmetria provocano difetti critici nei sistemi di scheduling e nelle strutture dati ordinate come `TreeMap` e `TreeSet`. Un algoritmo di sorting come Timsort (il default di Java) può addirittura lanciare una `IllegalArgumentException: Comparison method violates its general contract!` a runtime se rileva un'incoerenza, facendo crashare l'intera applicazione. 

Questo capitolo illustra una vasta gamma di casi di studio provenienti sia dal `domain` principale che dal set espanso di `domain2`, evidenziando le molteplici trappole logiche in cui può cadere un programmatore.

## 5.1 La Gestione delle Priorità: `Task` (`domain.antisimmetria`)

### Contesto e Caso d'Uso
In un motore di esecuzione asincrono (come un thread pool o un sistema di elaborazione code), i `Task` rappresentano lavori in attesa di CPU. Ogni task ha un ID numerico per gestire l'ordine cronologico, ma anche un flag `emergency` che consente a task critici (come il reset di un server) di saltare la coda. Il metodo `compareTo` viene usato dal motore per estrarre l'elemento a priorità più alta.

### Analisi della Violazione
Nella classe `Taskbuggy`, lo sviluppatore tenta di abbreviare la logica di confronto. C'è un blocco iniziale che gestisce l'emergenza, ma è asimmetrico: se il primo task (`this`) è un'emergenza e il secondo non lo è, ritorna `-1`. Ma se il secondo è un'emergenza e il primo non lo è, anziché ritornare `+1`, il codice prosegue silenziosamente a valutare gli ID numerici.
Il risultato è devastante per la safety. Se $t_1$ è un task standard con id=10, e $t_2$ è un'emergenza con id=20, $t_1.\text{compareTo}(t_2)$ valuterà `10 - 20 = -10` (ovvero $t_1 < t_2$). Invertendo gli operandi, $t_2.\text{compareTo}(t_1)$ vedrà che $t_2$ è un'emergenza, restituendo `-1` (ovvero $t_2 < t_1$). Entrambi i task affermano di essere "più piccoli" (più prioritari) dell'altro. Il sistema di scheduling andrà in confusione totale, elaborando l'ordine in base a fattori non deterministici.

## 5.2 Sistemi di Ranking: `Match` (`domain2/domain3.antisimmetria`)

### Contesto e Caso d'Uso
Nei motori di ricerca e nei database documentali (come Lucene o ElasticSearch), i record restituiti a fronte di una query vengono modellati tramite oggetti `Match`. Ogni match incapsula un punteggio di rilevanza (`score`) e le coordinate di inizio della corrispondenza nelle sequenze (`seq1start`, `seq2start`). L'ordinamento deve posizionare al vertice i match con punteggio più alto e, a parità di score, risolvere i tie-breaker tramite le posizioni delle sequenze.

### Analisi della Violazione
La versione `MatchBuggy` (benchmark originario di Descartes) presenta una tipica sovrapposizione condizionale asimmetrica:
```java
if (o1.score > o2.score) return -1;
if ((o1.score == o2.score) && ((o1.seq1start < o2.seq1start) && (o1.seq2start < o2.seq2start)))
    return -1;
if ((o1.score == o2.score) && !((o1.seq1start < o2.seq1start) && (o1.seq2start < o2.seq2start)))
    return 0; // BUG: asimmetria tra -1 e 0
return 1;
```
Quando due oggetti hanno lo stesso punteggio e $o_1$ anticipa $o_2$ su entrambe le sequenze, `compare(o1, o2)` restituisce `-1`. Ma invertendo l'invocazione, la condizione viene negata e il metodo entra nel ramo successivo restituendo `0` anziché `+1`. 
L'antisimmetria risulta violata: $\text{sgn}(-1) \neq -\text{sgn}(0)$. Questo comportamento rende l'ordinamento instabile e causa permutazioni incontrollate dei risultati ad ogni refresh.

## 5.3 L'Equivoco dello Zero: `Time` (`domain2/domain3.antisimmetria`)

### Contesto e Caso d'Uso
Nei sistemi distribuiti e nei registri di transazioni finanziarie, gli eventi vengono tracciati con precisione temporale. La classe `Time` modella l'orario di un evento mediante l'attributo prioritario `ora` e un parametro di carico `volumeTotale`. Quando due transazioni avvengono nella stessa ora, il tie-breaker viene affidato al volume totale.

### Analisi della Violazione
In `TimeBuggy`, il programmatore tenta di risolvere il tie-breaker tramite una diramazione binaria:
```java
if (Integer.compare(time1, time2) == 0) {
    if (Integer.compare(voltot1, voltot2) > 0) {
        return 1;
    } else {
        return -1; // BUG: omette il caso voltot1 == voltot2!
    }
}
```
L'errore macroscopico risiede nell'omissione della condizione di uguaglianza per il volume totale (`voltot1 == voltot2`). Quando due istanze di `Time` possiedono la stessa ora e lo stesso identico volume (incluso il caso fondamentale del confronto di un oggetto con sé stesso, $x = y$), il controllo `> 0` fallisce e il flusso cade inesorabilmente nel ramo `else`, restituendo `-1`.
Di conseguenza, `compare(o1, o2) == -1` e `compare(o2, o1) == -1`: entrambi gli oggetti affermano di essere strettamente minori dell'altro. In un albero di ordinamento come `TreeSet`, questo bug impedisce il rilevamento dei duplicati e rompe l'invariante di consistenza.

## 5.4 Classificazione Prioritaria: `NameItem` (`domain2/domain3.antisimmetria`)

### Contesto e Caso d'Uso
Nei sistemi di controllo degli accessi e code di autenticazione, gli account sono identificati da un nome (`name`). Alcuni ruoli speciali (definiti in una lista fissa di privilegi: `"VIP"`, `"ADMIN"`, `"ROOT"`) devono precedere tutti gli altri utenti, mentre tra utenti standard si adotta l'ordine alfabetico ordinario.

### Analisi della Violazione
Nella classe `NameItemBuggy`, la logica itera sulla lista di priorità:
```java
for (String current : PRIORITY_LIST) {
    if (current.equals(x)) return 1;
    if (current.equals(y)) return -1;
}
return x.compareTo(y);
```
Il difetto architetturale consiste nell'aver omesso la guardia di uguaglianza iniziale (`if (x.equals(y)) return 0;`). Quando si confrontano due oggetti che condividono il medesimo ruolo prioritario (ad esempio entrambi `"VIP"`), il ciclo incontra subito `current.equals(x)` e restituisce `1` incondizionatamente.
Pertanto, `compare(o1, o2) == 1` e `compare(o2, o1) == 1`: entrambi gli oggetti dichiarano di essere superiori all'altro, e l'invocazione riflessiva `compare(o, o)` produce `1` anziché `0`, distruggendo l'antisimmetria e l'irriflessività dell'ordinamento stretto.

## 5.5 Analisi Lessicografica Iterativa: `Word` (`domain2/domain3.antisimmetria`)

### Contesto e Caso d'Uso
Nei dizionari elettronici, motori di indicizzazione e alberi sintattici (Trie), la classe `Word` incapsula un testo (`text`) e un contatore di frequenza (`count`). Le parole vengono ordinate primariamente per frequenza d'uso e, a parità di contatore, in base all'ordine lessicografico dei singoli caratteri.

### Analisi della Violazione
In `WordBuggy`, quando il contatore `count` coincide, il metodo esegue una scansione carattere per carattere all'interno di un ciclo `while`:
```java
if (len1 > len2) {
    // scansione o1 vs o2... return -1;
} else {
    int i2 = 0;
    while (i2 < len2) {
        if (i2 < len1 && Integer.compare(o1.text.charAt(i2), o2.text.charAt(i2)) < 0)
            return -1;
        i2++;
    }
    return 1; // BUG: eseguito anche se len1 == len2 e tutti i caratteri sono identici!
}
```
Se due parole presentano la stessa lunghezza e gli stessi identici caratteri, il ciclo `while` esamina tutte le posizioni senza mai trovare differenze. All'uscita dal ciclo, non essendo presente alcun controllo di parità, il codice esegue l'istruzione terminale `return 1;`.
Il metodo asserisce quindi che una parola è strettamente maggiore di sé stessa (`compare(w, w) == 1`). Questo caso di studio è particolarmente significativo perché mette sotto sforzo la capacità di srotolamento dei cicli (*loop unrolling*) nei verificatori formali.

## 5.6 Ordinamento Gerarchico Multi-Parametrico: `Container` (`domain2/domain3.antisimmetria`)

### Contesto e Caso d'Uso
Nella logistica portuale e nel monitoraggio delle spedizioni su container, gli articoli devono essere ordinati secondo una gerarchia rigida: orario di partenza (`departureTime`), durata massima ammissibile (`departureMaxDuration`), codice del vettore (`departureTransportCompany`) e tipologia di trasporto (`departureTransportType`).

### Analisi della Violazione
La versione `ContainerBuggy` tenta di semplificare la complessa catena di confronti:
```java
if (o1.departureTime < o2.departureTime)
    return -1;
else if ((o1.departureTime == o2.departureTime) &&
         (o1.departureMaxDuration == o2.departureMaxDuration) &&
         (o1.departureTransportCompany == o2.departureTransportCompany) &&
         (o1.departureTransportType == o2.departureTransportType))
    return 0;
else
    return 1; // BUG: asimmetria se l'orario coincide ma altri campi differiscono
```
Se due container hanno la stessa ora di partenza ma differiscono nella durata o nel tipo di trasporto, non soddisfano né il primo ramo (`<`), né la condizione di uguaglianza su tutti e quattro i campi. Di conseguenza, sia `compare(c1, c2)` che `compare(c2, c1)` ricadono nel ramo finale `else`, restituendo entrambi `+1`.
Entrambi i carichi pretendono di avere precedenza sull'altro. Poiché il bug si manifesta solo quando l'orario primario è esattamente coincidente ma i parametri secondari divergono, la probabilità che un generatore casuale cieco individui questo difetto è trascurabile, evidenziando il limite intrinseco del testing non guidato.


\newpage

# 6. Caso di Studio: Monotonia e Transitività

Oltre a simmetria e antisimmetria, esistono altre relazioni d'ordine fondamentali. La **monotonia** garantisce che l'ordinamento degli output di una funzione preservi l'ordinamento degli input. La **transitività**, estensione della 2-safety a 3-safety, garantisce che le relazioni concatenate siano coerenti ($a \le b \land b \le c \implies a \le c$).

La monotonia si formalizza in CHL come segue:
$$ \langle x_1 \le x_2 \rangle\; f(x_1) \times f(x_2) \; \langle f(x_1) \le f(x_2) \rangle $$

I fallimenti della monotonia introducono comportamenti a "dente di sega" (cliff-effects), in cui piccoli incrementi nell'input causano improvvisi crolli nell'output. Questo è disastroso per algoritmi di ricerca binaria, calcoli finanziari e motori di inferenza.

## 6.1 Monotonia Strutturale e Metrica: `Figure` e `ComparazioneStringa` (`domain.monotonia`)

### Contesto e Caso d'Uso
La monotonia trova applicazione non solo nelle funzioni matematiche, ma anche nelle proprietà strutturali e metriche dei programmi orientati agli oggetti:
1. **Monotonia Strutturale della Gerarchia (`Figure`)**: Nei sistemi a oggetti, un principio fondamentale del subtyping è che scendendo lungo una catena di ereditarietà ($C_1 \le C_2 \le C_3$), la sottoclasse debba estendere e arricchire l'interfaccia pubblica della superclasse. Il conteggio dei metodi esposti deve pertanto crescere in modo monotono ($|\text{Metodi}(C_1)| \le |\text{Metodi}(C_2)| \le |\text{Metodi}(C_3)|$).
2. **Monotonia Metrica (`ComparazioneStringa`)**: Nell'analisi testuale e bioinformatica, il calcolo della distanza relativa tra sequenze deve preservare la metrica esatta proporzionalmente alla variazione incrementale della lunghezza del testo.

### Analisi delle Violazioni
Il test generator `MonotonicityTestGenerator` valuta questi contratti mediante due benchmark mirati:

* **Ispezione Strutturale dei Metodi (`Figure1..3` vs `Figurebuggy1..3`)**:
  - **Gerarchia Corretta (`Figure1` $\to$ `Figure2` $\to$ `Figure3`)**: `Figure1` dichiara 1 metodo pubblico (`m1()`). `Figure2` estende `Figure1` aggiungendo `m2()` (portando i metodi ereditati a 2). `Figure3` estende `Figure2` aggiungendo `m3()` (portando i metodi a 3). Il conteggio cresce in modo strettamente monotono ($1 \le 2 \le 3$), rispettando l'estensione dell'interfaccia comportamentale (`[PASS]`).
  - **Gerarchia Buggy (`Figurebuggy1` $\to$ `Figurebuggy2` $\to$ `Figurebuggy3`)**: La superclasse `Figurebuggy1` definisce disordinatamente ben **8 metodi pubblici** (5 metodi statici ausiliari `s1()`..`s5()` e 3 metodi d'istanza `m1()`..`m3()`). Le classi derivate `Figurebuggy2` e `Figurebuggy3` si limitano unicamente a effettuare l'override di `m2()` e `m3()`, senza introdurre alcuna nuova firma. Se analizziamo il conteggio dei metodi dichiarati tramite reflection (`countDeclaredPublicMethods`), si osserva un crollo brusco da 8 a 1 ($8 \to 1 \to 1$), violando la monotonia ($8 \not\le 1$). Inoltre, le classi figlie falliscono l'estensione comportamentale stretta, configurandosi come un tipico anti-pattern architetturale.
* **Compressione Metrica (`ComparazioneStringa` vs `ComparazioneStringaBuggy`)**:
  - Nella versione corretta, `compareTo` restituisce la differenza esatta delle lunghezze (`this.valore.length() - other.valore.length()`), preservando la gradazione metrica lineare al crescere del testo.
  - Nella versione `ComparazioneStringaBuggy`, il metodo normalizza bruscamente l'uscita tramite `Integer.compare(...)`, restituendo solo l'insieme discreto $\{-1, 0, 1\}$. Questa compressione distrugge l'informazione metrica fondamentale rispetto all'oracolo, producendo un collasso della magnitudo della distanza.


## 6.2 L'Effetto Fiscale: `TaxBracket` (`domain.monotonia`)

### Contesto e Caso d'Uso
Nei sistemi di calcolo stipendi, le tasse sono applicate a scaglioni (tax brackets). La proprietà fondamentale per un sistema fiscale equo (e per il software che lo gestisce) è che guadagnare di più al lordo non deve mai portare a guadagnare di meno al netto. È la definizione matematica della monotonia.

### Analisi della Violazione
Nella classe `TaxBracketBuggy`, anziché calcolare le tasse per scaglioni progressivi (tassando solo la quota eccedente), lo sviluppatore applica un'aliquota fissa sull'intero importo appena si supera una soglia.
Se la soglia è $1000$ con tassa del 10% sotto e 20% sopra:
- Reddito $x_1 = 990 \implies \text{Netto} = 891$
- Reddito $x_2 = 1010 \implies \text{Netto} = 808$
L'utente con reddito maggiore porta a casa un netto inferiore. L'algoritmo infrange platealmente la $2$-safety, introducendo una grave regressione economica (*cliff effect*).

## 6.3 Strutture Dati e Transitività (3-Safety)
La transitività si applica sia alle relazioni di equivalenza che agli ordinamenti parziali e totali. Coinvolgendo tre diverse tracce di programma eseguite in parallelo, la formulazione in Cartesian Hoare Logic per l'ordinamento è:
$$ \langle \text{compare}(x, y) \le 0 \land \text{compare}(y, z) \le 0 \rangle\; \Pi_{i=1}^3 \text{compare} \; \langle \text{compare}(x, z) \le 0 \rangle $$
Un difetto di transitività induce la creazione di cicli infiniti o eccezioni non recuperabili nei metodi di ordinamento (es. `TimSort` lancia `IllegalArgumentException: Comparison method violates its general contract!`). Di seguito si analizzano i quattro benchmark canonici della letteratura (ripresi in `domain2` e `domain3`).

## 6.4 Vettori e Prefissi: `ArrayInt` (`domain2/domain3.transitivita`)

### Contesto e Caso d'Uso
L'astrazione `ArrayInt` implementa un vettore numerico immutabile confrontabile lessicograficamente. Viene adoperata in librerie matematiche, indici multidimensionali e motori di ordinamento per chiavi composte.

### Analisi della Violazione
La versione `ArrayIntBuggy` esamina gli elementi appaiati solo fino alla lunghezza dell'array più corto (`minLen`):
```java
int index = 0;
int minLen = Math.min(o1.length(), o2.length());
while (index < minLen) {
    if (o1.get(index) < o2.get(index)) return -1;
    if (o1.get(index) > o2.get(index)) return 1;
    index++;
}
return 0; // BUG: omette il controllo sulla lunghezza totale!
```
Se un array costituisce un prefisso esatto di un altro, il metodo restituisce `0` senza verificare se uno dei due vettori possiede elementi residui. Consideriamo tre vettori:
$$ x = [1, 2, 4], \quad y = [1, 2], \quad z = [1, 2, 3] $$
Poiché $y$ è prefisso sia di $x$ che di $z$, abbiamo $\text{compare}(x, y) == 0$ e $\text{compare}(y, z) == 0$. Tuttavia, confrontando direttamente $x$ e $z$, il terzo elemento differisce ($4 > 3$), determinando $\text{compare}(x, z) == 1$.
La transitività dell'equivalenza ($x \equiv y \land y \equiv z \implies x \equiv z$) risulta infranta, impedendo di stabilire classi di equivalenza ben definite.

## 6.5 Nodi di Grafo e Chiavi Prioritarie: `Node` (`domain2/domain3.transitivita`)

### Contesto e Caso d'Uso
Nelle strutture a grafo, alberi di instradamento e code a priorità, ogni elemento è rappresentato da un `Node`. Un nodo incapsula un identificatore univoco (`id`), un flag booleano di validità della chiave (`hasKey`) e un livello di ordinamento (`order`).

### Analisi della Violazione
In `NodeBuggy`, la logica del comparatore gestisce le assenze di chiave in modo permissivo:
```java
if (o1.hasKey && o2.hasKey) {
    return Integer.compare(o1.order, o2.order);
}
return 0; // BUG: agisce da wildcard universale
```
Se almeno uno dei due nodi ha `hasKey == false`, il metodo restituisce `0` incondizionatamente. Questo nodo senza chiave funge da "jolly" o wildcard universale che risulta equivalente a qualsiasi altro nodo del grafo. Dati tre nodi:
- $n_1$: `hasKey = true, order = 10`
- $n_2$: `hasKey = false, order = 999`
- $n_3$: `hasKey = true, order = 20`
Risulta $\text{compare}(n_1, n_2) == 0$ e $\text{compare}(n_2, n_3) == 0$. Tuttavia, $n_1$ e $n_3$ hanno entrambi la chiave valida e ordini nettamente distinti ($10 < 20$), per cui $\text{compare}(n_1, n_3) == -1$. La transitività collassa.

### La Soluzione Architetturale Corretta
Per sanare il difetto, l'implementazione corretta `Node` adotta un'invariante rigorosa: quando entrambi i nodi possiedono la chiave, si confronta l'attributo `order`; in ogni altro caso, per evitare collisioni ambigue o l'inganno introdotto da metriche statistiche volatili (come `frequency`), si ricorre a un **tie-breaker deterministico basato su `id`**:
```java
if (o1.hasKey && o2.hasKey) {
    if (o1.order < o2.order) return -1;
    else if (o1.order > o2.order) return 1;
    else return 0;
}
return Integer.compare(o1.id, o2.id); // Tie-breaker rigido su identificatore univoco
```
Questo garantisce un ordinamento totale privo di ambiguità e pienamente conforme alla 3-safety.

## 6.6 Mani di Carte e Spareggi Gerarchici: `PokerHand` (`domain2/domain3.transitivita`)

### Contesto e Caso d'Uso
Nei giochi di carte e motori di simulazione Monte Carlo, l'algoritmo di confronto valuta la gerarchia delle combinazioni: Poker (`fourOfAKindRank`), Full House (`fullHouseTriple`, `fullHousePair`) e Carta Alta (`highCard`). Le mani prive di una combinazione assegnano valore convenzionale $-1$ ai relativi campi.

### Analisi della Violazione
In `PokerHandBuggy`, la logica di spareggio per il Full House commette un errore fatale nell'istruzione condizionale:
```java
boolean o1HasTriple = o1.fullHouseTriple != -1;
boolean o2HasTriple = o2.fullHouseTriple != -1;

if (o1HasTriple || o2HasTriple) { // BUG: entra se ALMENO UNO ha il Full House!
    int higherTriple1 = o1.fullHouseTriple;
    int higherTriple2 = o2.fullHouseTriple;
    if (higherTriple1 == higherTriple2) {
        return o1.fullHousePair - o2.fullHousePair;
    }
    return higherTriple1 - higherTriple2; // Sottrazione con -1!
}
```
Se la mano $o_1$ possiede un Full House ma $o_2$ non lo possiede (quindi $o_2.\text{fullHouseTriple} = -1$), il codice entra ugualmente nel blocco e calcola la differenza aritmetica con $-1$. Questa distorsione numerica produce inversioni di punteggio repentine quando tre mani vengono confrontate a catena, generando cicli non transitivi del tipo $A > B \land B > C \land C > A$.

## 6.7 Normalizzazione e Wildcard nei Cookie di Rete: `DefaultCookie` (`domain2/domain3.transitivita`)

### Contesto e Caso d'Uso
Nei framework HTTP (come Netty o servlet engine), i cookie di sessione conformi a RFC 6265 richiedono il controllo di equivalenza su nome, path e dominio associato.

### Analisi della Violazione
In `DefaultCookieBuggy`, quando un cookie non specifica esplicitamente il dominio (`domain == null`), il metodo `equals` lo interpreta come una corrispondenza universale:
```java
if (this.domain == null || other.domain == null) {
    return true; // BUG: null considerato compatibile con qualsiasi host!
}
return this.domain.equalsIgnoreCase(other.domain);
```
Se abbiamo tre cookie:
- $c_1$: `name="sess", domain=null`
- $c_2$: `name="sess", domain="google.com"`
- $c_3$: `name="sess", domain="yahoo.com"`
Si verifica che $c_1.equals(c_2) \to \text{true}$ e $c_1.equals(c_3) \to \text{true}$. Tuttavia, $c_2.equals(c_3) \to \text{false}$ poiché i due host differiscono. La relazione di equivalenza cessa di essere transitiva, portando i layer di sicurezza e routing a condividere credenziali di sessione tra domini non correlati.


\newpage

# 7. Caso di Studio: Determinismo e Idempotenza

L'ultima macro-categoria analizzata riguarda il Determinismo e l'Idempotenza, proprietà cruciali per l'affidabilità dei sistemi distribuiti e l'idratazione delle cache.

Il **determinismo** ($k=2$) richiede che a parità di input, la funzione restituisca sempre lo stesso output (Referential Transparency).
$$ \langle x_1 = x_2 \rangle\; f(x_1) \times f(x_2) \; \langle \text{ret}_1 = \text{ret}_2 \rangle $$

L'**idempotenza** ($k=2$) impone che ripetute chiamate con lo stesso input non alterino lo stato del sistema oltre il primo impatto.
$$ \langle x_1 = x_2 \rangle\; f(f(x_1)) \times f(x_2) \; \langle \text{ret}_1 = \text{ret}_2 \land \sigma_1 = \sigma_2 \rangle $$

## 7.1 Il Pericolo della Casualità: `OrderTrackingId` e `SeedGenerator` (`domain.determinismo`)

### Contesto e Caso d'Uso
In un e-commerce, un `OrderTrackingId` viene generato per permettere al cliente di seguire la spedizione. In ambito crittografico, un `SeedGenerator` serve a inizializzare i generatori pseudocasuali in modo deterministico (se fornisco lo stesso seed, voglio la stessa sequenza).

### Analisi delle Violazioni
- In `OrderTrackingIdBuggy`, il metodo `hashCode()` non è deterministico rispetto all'invocazione di `creaHash()`, restituendo `0` prima del calcolo e un hash variabile dipendente dal clock dopo la chiamata, violando inoltre il contratto con `equals` ignorando il codice del negozio (`storeid`).
- In `SeedGeneratorBuggy`, il programmatore fa un "salting" del seed iniziale aggiungendovi `System.nanoTime()`. L'intento era aumentare l'entropia, ma l'effetto è che diventa impossibile replicare le sequenze per scopi di riproduzione dei log o test scientifici.

## 7.2 Ordine e Hashing: `CanonicalJson` e `StateHasher` (`domain.determinismo`)

- **`CanonicalJson`**: Quando si firma digitalmente un payload JSON (es. nei token JWT), è richiesto che il JSON sia canonico: chiavi in ordine lessicografico stabilito (RFC 8785). La versione `CanonicalJsonBuggy` itera semplicemente sulle chiavi nell'ordine di inserimento (`LinkedHashMap`), producendo serializzazioni differenti per mappe che contengono gli stessi identici dati ma inseriti in sequenze diverse. Il determinismo formale salta, vanificando la validazione delle firme.
- **`StateHasher`**: Per verificare se un oggetto è mutato, si calcola un hash del suo stato. La versione buggy legge variabili di stato globali volatili (es. un contatore di istanze globale) per calcolare l'hash. Due istanze con gli stessi dati locali produrranno hash diversi, vanificando meccanismi come la memoizzazione e il caching.

## 7.3 Mutazioni Indesiderate: `SimpleIterator`, `PaymentGateway`, `StringSanitizer`, `ResourceCloser` (`domain.idempotenza`)

Le violazioni di idempotenza causano effetti collaterali distruttivi:
- **`PaymentGatewayBuggy`**: Se un client effettua una transazione e la connessione cade, ripeterà la richiesta inviando la medesima chiave di idempotenza (`idempotencyKey`). L'oracolo corretto memorizza la chiave e non addebita due volte; la classe buggy non traccia le transazioni precedenti, duplicando indebitamente l'addebito.
- **`StringSanitizerBuggy`**: La funzione esegue l'escaping dei caratteri HTML (`&` $\to$ `&amp;`). Eseguendo il metodo due volte sulla stessa stringa, la `&` di `&amp;` viene nuovamente codificata, generando `&amp;amp;`. La stringa degrada a ogni passaggio, violando la proprietà $f(f(x)) = f(x)$.
- **`SimpleIteratorBuggy` / `ResourceCloserBuggy`**: In `SimpleIteratorBuggy`, il metodo `hasNext()` avanza clandestinamente il cursore come effetto collaterale: due invocazioni consecutive prima di `next()` fanno saltare un elemento della collezione. In `ResourceCloserBuggy`, invocare `close()` due volte sulla medesima risorsa solleva un'eccezione `IllegalStateException` anziché comportarsi come no-op, violando il contratto di idempotenza di `AutoCloseable`.

\newpage

# 8. Valutazione Sperimentale e Risultati

La componente empirica di questa tesi si è prefissata l'obiettivo di quantificare e dimostrare sperimentalmente il comportamento delle hyper-properties sia sui casi di studio originali (`domain`), sia sull'insieme dei benchmark storici della letteratura di Descartes (`domain2`). Come discusso nel Capitolo 3, per entrambi i domini la valutazione è stata condotta interamente attraverso un'infrastruttura sistematica di **Random Fuzzing Differenziale**, calcolando le probabilità di successo e misurando con precisione la magnitudo dei falsi negativi generati dall'esplosione dello spazio degli stati.

## 8.1 Metodologia di Testing (Test Generators)

Per analizzare ciascuna hyper-property nel modo più rigoroso e trasparente, l'infrastruttura di test in `tesi/testing/` è stata suddivisa in sei generatori dedicati, ciascuno focalizzato su una specifica classe di proprietà:

1. **`AntisymmetryTestGenerator`** (`domain.antisimmetria`): Valuta il contratto di antisimmetria sul benchmark `Task` vs `TaskBuggy`.
2. **`SymmetryTestGenerator`** (`domain.simmetria`): Esamina la simmetria di `equals` su quattro scenari eterogenei: coordinate bidimensionali (`Point`), stringhe case-insensitive (`CaseInsensitiveString`), date e timestamp (`DateTimestamp`), documenti firmati (`Document`).
3. **`MonotonicityTestGenerator`** (`domain.monotonia`): Verifica la monotonia sia numerica che metrica attraverso:
   - Lo scaglione fiscale progressivo (`TaxBracket` vs `TaxBracketBuggy`), testando il *cliff effect* attorno alla soglia critica.
   - La distanza metrica tra stringhe a lunghezza crescente con passo $+1$ (`ComparazioneStringa`), verificando che la versione fallata perde l'informazione metrica fondamentale rispetto all'oracolo corretto.
   - L'analisi strutturale e polimorfica sul conteggio dei metodi nella gerarchia geometrica (`Figure`).
4. **`DeterminismTestGenerator`** (`domain.determinismo`): Valuta il determinismo di $2$-safety su quattro sistemi critici: identificatori di spedizione (`OrderTrackingId`), serializzazione canonica (`CanonicalJson`), generatori di seed crittografici (`SeedGenerator`) e hasher di stato (`StateHasher`).
5. **`IdempotenceTestGenerator`** (`domain.idempotenza`): Quantifica l'idempotenza funzionale e di stato su quattro benchmark: gateway di pagamento con gestione retry (`PaymentGateway`), iteratori con cursore interno (`SimpleIterator`), sanificatori di testo con entità HTML (`StringSanitizer`), e gestori di risorse closeable (`ResourceCloser`).
6. **`Domain2TestGenerator`** (`domain2.antisimmetria` e `domain2.transitivita`): Raccoglie e testa in fuzzing i nove benchmark canonici di Descartes (PLDI 2016):
   - *Antisimmetria*: `Match`, `Time`, `NameItem`, `Container`, `Word`.
   - *Transitività*: `ArrayInt`, `Node`, `PokerHand`, `DefaultCookie`.

### La Matrice Sperimentale e il Paradigma Safe Oracle
Ogni benchmark è stato eseguito su **100.000 iterazioni** indipendenti, adottando il paradigma del *Differential Testing*:
- **Oracolo Safe (Corretto)**: Valuta la proprietà sulla classe conforme alle specifiche, misurando il tasso di **Falsi Positivi** (Safe FP). Un generatore corretto deve garantire tassativamente $0$ falsi positivi su $100.000$ test.
- **Target Buggy**: Misura il tasso di **True Positives** (bug effettivamente intercettati).

Per ciascun benchmark, la valutazione si articola in una matrice a due fasi:
- **Fase 1 (Spazio Ristretto)**:
  - *Test 100% Ideale*: Genera input mirati che soddisfano la pre-condizione relazionale (es. coordinate coincidenti, ritrasmissione della stessa chiave di idempotenza, prefissi comuni, presenza di caratteri speciali).
  - *Test 100% Non Ideale (In Cieco)*: Genera input casuali e non vincolati su un dominio ristretto (es. parametri in $0..2$). In questo caso il bug emerge unicamente grazie a collisioni accidentali favorevoli.
- **Fase 2 (Spazio Ampio)**:
  - *Test 100% Ideale*: Applica la pre-condizione relazionale all'interno di un dominio numerico o testuale realistico (es. coordinate o ID fino a $1.000.000$).
  - *Test 100% Non Ideale (In Cieco)*: Genera input puramente casuali su un dominio ampio ($0..1.000.000$). È lo scenario tipico del fuzzing ingenuo in produzione, dove si osserva il fenomeno del **Falso Negativo**.

---

## 8.2 Analisi Quantitativa dei Risultati

I dati sperimentali raccolti dai report generati (su un totale di oltre 2.500.000 esecuzioni complessive) confermano in modo inequivocabile la correttezza formale degli oracoli e i limiti strutturali del testing casuale.

### Tabella 1: Risultati Sperimentali sul Package `domain` (100.000 iterazioni)

| Benchmark | Proprietà | Ideale Ristretto | Cieco Ristretto | Ideale Ampio | Cieco Ampio (FN) | Safe FP |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Task** | Antisimmetria | **100.00%** | 33.32% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **Point & ColorPoint** | Simmetria | **100.00%** | 11.09% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **CaseInsensitiveString** | Simmetria | **100.00%** | 49.78% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **DateTimestamp** | Simmetria | **100.00%** | 33.27% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **Document & SignedDoc** | Simmetria | **100.00%** | 33.43% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **TaxBracket** | Monotonia | **100.00%** | 32.87% | **100.00%** | **0.0040%** | **0 / 100.000** |
| **ComparazioneStringa** | Monotonia | **100.00%** | 3.65% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **OrderTrackingId** | Determinismo | **100.00%** | 16.65% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **CanonicalJson** | Determinismo | **100.00%** | 16.85% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **SeedGenerator** | Determinismo | **99.88%** | 33.21% | **99.98%** | **0.0000%** | **0 / 100.000** |
| **StateHasher** | Determinismo | **100.00%** | 16.70% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **PaymentGateway** | Idempotenza | **100.00%** | 33.16% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **SimpleIterator** | Idempotenza | **100.00%** | 33.32% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **StringSanitizer** | Idempotenza | **100.00%** | 55.68% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **ResourceCloser** | Idempotenza | **100.00%** | 33.45% | **100.00%** | **0.0000%** | **0 / 100.000** |

---

### Tabella 2: Risultati Sperimentali sui Benchmark Descartes di `domain2` (100.000 iterazioni)

| Benchmark | Proprietà | Ideale Ristretto | Cieco Ristretto | Ideale Ampio | Cieco Ampio (FN) | Safe FP |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Match** | Antisimmetria | **100.00%** | 7.45% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **Time** | Antisimmetria | **100.00%** | 11.14% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **NameItem** | Antisimmetria | **100.00%** | 33.67% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **Container** | Antisimmetria | **100.00%** | 21.95% | **100.00%** | **0.0010%** | **0 / 100.000** |
| **Word** | Antisimmetria | **100.00%** | 11.26% | **100.00%** | **0.0010%** | **0 / 100.000** |
| **ArrayInt** | Transitività | **100.00%** | 7.36% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **Node** | Transitività | **100.00%** | 8.52% | **100.00%** | **12.42%** ($P=1/8$) | **0 / 100.000** |
| **PokerHand** | Transitività/Ord. | **100.00%** | 59.29% | **100.00%** | **0.0000%** | **0 / 100.000** |
| **DefaultCookie** | Transitività Eq. | **100.00%** | 7.41% | **100.00%** | **0.0000%** | **0 / 100.000** |

---

### Commento e Discussione Approfondita dei Risultati

Dall'analisi congiunta dei dati emergono evidenze metodologiche di grande rilievo per la sicurezza e la verifica del software:

1. **Efficacia del Test 100% Ideale (Relazionale Guidato)**:
   In tutti i benchmark di entrambi i domini, quando il test generator applica la precondizione relazionale (forzando la condivisione delle coordinate in `Point`, il retry della medesima chiave in `PaymentGateway`, la presenza di caratteri speciali in `StringSanitizer`, o la struttura a prefisso in `ArrayInt`), la percentuale di rilevamento del difetto è stabilmente pari al **$100.00\%$ ($100.000 / 100.000$)**. Questo dimostra che la violazione della $k$-safety è universale e non dipende dalla scala dei parametri.
2. **Assenza Totale di Falsi Positivi (`Safe FP = 0`)**:
   In tutte le classi conformi alla specifica (Safe Oracles), il numero di violazioni segnalate è risultato pari a **$0 / 100.000$ ($0.0000\%$)**. Questo attesta la solidità matematica delle formule relazionali impiegate, escludendo qualsiasi anomalia o rumore nei generatori.
3. **Crollo Sistematico nel Fuzzing Cieco su Spazio Ampio (Falsi Negativi)**:
   Quando il fuzzer opera senza vincoli semantici ("in cieco") su domini di input ampi ($10^6$ valori possibili), la percentuale di bug rilevati **crolla a $0.0000\%$** (o al più $0.0040\%$ per rare collisioni fortuite). Ad esempio:
   - In `PaymentGateway`, inviando chiavi casuali indipendenti, la probabilità che il fuzzer ritrasmetta per puro caso la stessa chiave è $1 / 10^6 = 0.0001\%$, facendo apparire la classe buggy come priva di addebiti duplicati.
   - In `StringSanitizer`, stringhe alfanumeriche prive di `&`, `<`, `>` non innescano mai il doppio escaping, portando a $0$ bug rilevati.
   - In `DefaultCookie` e `ArrayInt`, l'estrazione casuale di tre oggetti non soddisfa mai contemporaneamente i requisiti di prefisso o di wildcard nullo, mascherando integralmente il difetto di transitività.
   - In `TaxBracket`, se il campionamento casuale si estende su un dominio ampio ($0 - 1.000.000€$), la probabilità che due redditi casuali $x_1 \le x_2$ cadano a cavallo dello scatto d'aliquota producendo un'inversione di reddito netto ($net(x_1) > net(x_2)$) è appena dello **$0.0040\%$** (soli 4 casi su 100.000), simulando una falsa conformità. Al contrario, concentrando il fuzzing non guidato in un intorno ristretto della soglia critica ($[9.000€, 11.000€]$), il tasso di intercettazione in cieco sale al **$32.87\%$**, mentre la generazione ideale guidata garantisce il **$100.00\%$** sia nello spazio ristretto che in quello ampio.
   - In `ComparazioneStringa`, l'oracolo verifica la monotonia della metrica delle distanze relative su tre tracce ($3$-safety): $\langle len(s_1) < len(s_2) < len(s_3) \rangle \implies \langle |dist(s_1, s_3)| > |dist(s_1, s_2)| \rangle$. In cieco su spazio ampio (fuzzing ingenuo con token o stringhe casuali di lunghezza omogenea), la precondizione $len(s_1) < len(s_2) < len(s_3)$ non si attiva mai (**$0.0000\%$**, Falso Negativo). In cieco ristretto con lunghezze casuali in $\{1, 2, 3\}$, la combinazione d'ordine si verifica solo con probabilità combinatoria teorica $1/3^3 = 1/27 \approx 3.70\%$, intercettando il bug esattamente nel **$3.65\%$** dei casi. Nel test ideale guidato, invece, il difetto di compressione metrica a $\{-1, 0, 1\}$ viene rilevato stabilmente al **$100.00\%$**.
   - Nei benchmark di **Determinismo** (`SeedGenerator`, `StateHasher`, `OrderTrackingId`, `CanonicalJson`), l'assenza di guida relazionale porta al totale mascheramento del difetto su domini ampi: estraendo coppie indipendenti in $[0, 1.000.000]$, la probabilità di collisione spontanea dell'input è dell'ordine di $10^{-6}$ o $10^{-12}$, portando a uno **$0.0000\%$** di bug rilevati (**Falso Negativo**). Restringendo il dominio a $2$ o $3$ valori discreti (cieco ristretto), le collisioni accidentali emergono in accordo con la probabilità combinatoria teorica ($33.21\%$ in `SeedGenerator` per $P=1/3$, $16.70\%$ in `StateHasher` per $P=1/6$, $16.85\%$ in `CanonicalJson` e $16.65\%$ in `OrderTrackingId`), mentre l'oracolo ideale cattura le violazioni stabilmente con tassi compresi tra il **$99.88\%$ e il $100.00\%$**.
   L'operatore umano che si fidasse di un test runner dinamico non guidato otterrebbe un ingannevole responso **PASS**, esponendo il sistema in produzione a bug critici.
4. **Il Caso Speciale di `Node`**:
   Nel benchmark `Node`, il tasso di cattura in cieco su spazio ampio si stabilizza esattamente al **$12.42\%$**. Questo valore non è un'anomalia empirica, bensì riflette la probabilità teorica esatta: il bug si manifesta quando tre nodi estratti a caso formano la tripla di flag booleani $(\text{hasKey}_1=\text{true}, \text{hasKey}_2=\text{false}, \text{hasKey}_3=\text{true})$, la cui probabilità congiunta è:
   $$ P = \frac{1}{2} \times \frac{1}{2} \times \frac{1}{2} = \frac{1}{8} = 0.125 \quad (12.50\%) $$


\newpage

# 9. Conclusioni e Sviluppi Futuri

## 9.1 Riepilogo del Lavoro
In questo lavoro di tesi abbiamo affrontato in modo sistematico il problema della verifica di proprietà di $k$-safety (simmetria, antisimmetria, monotonia, determinismo, idempotenza e transitività) nel contesto della programmazione orientata agli oggetti in Java. 

Attraverso lo sviluppo e la categorizzazione di oltre 50 classi ripartite nei package `domain` e `domain2`, abbiamo costruito un'ampia tassonomia di vulnerabilità logiche e contrattuali realistiche. L'intera suite di benchmark è stata testata mediante un'architettura di *Differential Testing* su dispatcher polimorfico (`programs.java`), confrontando oracoli corretti e implementazioni fallate attraverso sei generatori di test probabilistici a 100.000 iterazioni.

L'analisi quantitativa ha dimostrato empiricamente che il testing dinamico non guidato (fuzzing cieco) soccombe inevitabilmente all'esplosione combinatoria dello spazio degli stati, producendo sistematicamente falsi negativi nei domini ampi e non potendo quindi certificare in modo affidabile l'assenza di violazioni relazionali.

## 9.2 Sviluppi Futuri: La Base per un Motore Formale Descartes
I risultati empirici e probabilistici ottenuti in questa tesi rappresentano **la base di partenza fondamentale e propedeutica per poter in futuro sviluppare ed estendere uno strumento di verifica formale basato su Cartesian Hoare Logic (nello stile di Descartes)**.

La rigorosa formalizzazione dei contratti di 2-safety e 3-safety, la disponibilità degli oracoli corretti e la precisa mappatura dei vincoli che innescano ciascun bug forniscono l'esatta specifica su cui innestare un verificatore statico basato su solver SMT (come Z3). 
Gli sviluppi futuri si concentreranno quindi su:
1. **Estensione del motore CHL per costrutti Java moderni**: Ampliare il supporto sintattico del tool Descartes per renderlo capace di analizzare bytecode con strutture a oggetti complesse, eccezioni e collezioni standard.
2. **Conferma Deduttiva dei Risultati Empirici**: Utilizzare il ragionamento simbolico e i vincoli SMT per dimostrare matematicamente l'esistenza dei controesempi evidenziati dai nostri Test Generator, superando una volta per tutte la dipendenza dal caso e garantendo che le proprietà di $k$-safety siano provate in modo esaustivo per ogni possibile input.

In conclusione, la combinazione tra la tassonomia empirica sviluppata in questa tesi e i futuri metodi deduttivi di Cartesian Hoare Logic traccia una via concreta verso l'ingegneria di software Java verificabile, robusto e formalmente sicuro.

\newpage

# 10. Considerazioni Tecniche sui Benchmark Formali

Per poter valutare in modo corretto ed equo gli oracoli e le implementazioni "buggy" descritti nei capitoli precedenti (in particolare quelli provenienti dal *domain3* e dai casi originali PLDI 2016), è stata condotta un'approfondita analisi comparativa tra gli approcci di test dinamico e la verifica formale deduttiva. 

## 10.1 Adattamento dei Codici per Descartes (Preprocessing e SMT Lowering)

Affinché i casi di studio potessero essere formalmente analizzati da uno strumento formale come **Descartes**, è stato necessario un processo di traduzione e "abbassamento" (*lowering*) del codice Java originale. I verificatori basati su SMT solver (come **Z3**, che funge da backend per Descartes) possiedono limitazioni intrinseche nella gestione di strutture dati complesse dell'heap e nell'interpretazione dei runtime ad oggetti. 

Pertanto, le versioni dei file fornite al motore di verifica statica (situate al di fuori della cartella `originali`) sono state trasformate seguendo quattro stringenti premesse metodologiche:

1. **Rimozione della Java Standard Library (`java.util.*`):** Costrutti come `List`, `Arrays.asList`, `Date` o collezioni complesse sono stati eliminati. I metodi di libreria standard portano a una drastica "esplosione dello spazio degli stati" durante l'esecuzione simbolica o l'analisi statica, inducendo timeout immediati o il fallimento dell'unrolling.
2. **Abbassamento dei Tipi Complessi a Interi Primitivi (Primitive Lowering):** 
   - Le classi complesse come `String` sono state soppiantate da semplici variabili primitive `int`. Ad esempio, invece di confrontare due stringhe testuali o invocare `equalsIgnoreCase()`, il confronto viene simulato tramite valori interi numerici (es. `value` e `-value` per imitare le differenze tra maiuscole e minuscole).
   - Tutti i tipi o i *flag* booleani complessi sono stati tradotti in variabili `int` (convenzionalmente `0` per false e `1` per true) per assecondare la tipizzazione rigida del verificatore.
3. **Srotolamento e Rimozione degli Array (`ArrayType`):** Gli array (es. `int[]` per definire liste fisse di priorità) non sono supportati in modo nativo e provocano fallimenti immediati di analisi (`not supported RefType`). Le iterazioni su queste strutture sono state "srotolate" (*loop unrolling*) manualmente, convertendo cicli classici in una nuda sequenza di clausole `if`.
4. **Semplificazione degli Operatori Logici Compositi (Risoluzione del Sort Mismatch):** Le condizioni annidate contenenti operatori logici come l'OR booleano (`||`) o l'AND composito possono confondere le regole di traduzione del solver Z3, generando errori fatali di tipizzazione interna:
   ```
   descartes: Z3 error: Sort mismatch at argument #2 for function 
   (declare-fun or (Bool Bool) Bool) supplied sort is Int
   ```
   Per prevenire tale conflitto tra il tipo logico `Bool` e il tipo numerico `Int`, le logiche booleane composte sono state scisse in blocchi condizionali sequenziali rigidi (solo interi gestiti tramite cascate di `if` elementari).

Questo processo di *preprocessing* e *stripping* assicura che il motore di analisi formale debba focalizzarsi esclusivamente sulla **pura struttura logico-matematica** dell'iper-proprietà relazionale, senza che la prova deduttiva venga compromessa dalle complessità architetturali del linguaggio Java.

---

## 10.2 Il Caso Studio Architetturale di `Node`: Progettazione dell'Invariante Relazionale

All'interno della suite di benchmark, la classe `Node` (derivata dai problemi discussi su StackOverflow e ripresa nel paper di Descartes) ha richiesto una specifica riflessione architetturale per chiarire l'invariante di ordinamento e separare i requisiti funzionali da metriche statistiche fuorvianti:

### Il Rischio di Ambiguità (`frequency` vs `order`)
In molte implementazioni ingenue reperibili nei forum di sviluppatori, i nodi contengono attributi eterogenei come `frequency`, `weight` o statistiche di accesso. Se il comparatore tenta di ordinare basandosi sulla frequenza, si cade facilmente in trappole semantiche: la frequenza può mutare dinamicamente a runtime (violando l'immutabilità della chiave) oppure presentare un gran numero di collisioni paritarie non risolte, inducendo in inganno sia il programmatore che l'analizzatore formale.

### La Formalizzazione con Tie-Breaker Deterministico
Per eliminare ogni ambiguità, nel nostro benchmark corretto abbiamo isolato rigorosamente la semantica del nodo:
1. **Validità della Chiave (`hasKey`)**: Determina se il nodo partecipa a una gerarchia esplicita.
2. **Priorità Nominale (`order`)**: Confrontata solo se entrambi i nodi possiedono una chiave valida (`o1.hasKey && o2.hasKey`).
3. **Tie-Breaker Univoco (`id`)**: Qualora uno dei due nodi sia privo di chiave, o a parità di `order`, il metodo non restituisce `0` (il difetto wildcard che in `NodeBuggy` infrange la transitività), bensì ricorre al confronto numerico sull'identificatore univoco:
   ```java
   public int compare(Node o1, Node o2) {
       if (o1 == null && o2 == null) return 0;
       if (o1 == null) return -1;
       if (o2 == null) return 1;

       if (o1.hasKey && o2.hasKey) {
           if (o1.order < o2.order) return -1;
           else if (o1.order > o2.order) return 1;
           else return 0;
       }
       return Integer.compare(o1.id, o2.id); // Tie-breaker deterministico
   }
   ```
Questa impostazione assicura che l'ordinamento sia una relazione d'ordine totale e previene in radice qualsiasi violazione di 2-safety o 3-safety.

---

## 10.3 Confronto Sistematico: Random Generator vs Descartes

La valutazione condotta in questo lavoro consente di tracciare un quadro comparativo organico e rigoroso tra le due metodologie antagoniste nell'ingegneria della qualità del software: il **Random Testing Empirico** (impiegato nei nostri Test Generators) e la **Verifica Formale Simbolica** (rappresentata da Descartes).

### Tabella Comparativa Sinottica

| Dimensione di Analisi | Generazione Casuale (Random Generator) | Verifica Formale (Descartes / SMT Z3) |
| :--- | :--- | :--- |
| **Approccio Metodologico** | Empirico, guidato da campionamento pseudocasuale | Deduttivo, basato su Cartesian Hoare Logic |
| **Soundness (Zero FP)** | Garantita se l'oracolo di specifica è corretto ($0$ falsi allarmi) | Matematicamente assoluta (Sound) |
| **Completeness (Zero FN)** | **Assente**: non può dimostrare l'assenza di bug | **Totale**: trova sempre il controesempio se esiste |
| **Tolleranza Codice Java** | **Nativa**: supporta String, List, Object, librerie standard | **Bassa**: richiede preprocessing e primitive lowering |
| **Scalabilità 2-Safety** | Elevata ($100.000$ iterazioni in $< 1$ secondo) | Elevata (pochi secondi per risolvere vincoli SMT) |
| **Scalabilità 3-Safety** | Elevata in tempo di CPU, ma **inefficace nel coverage** | **Critica**: esplosione esponenziale delle clausole SMT |
| **Rischio Falsi Negativi** | **Critico nel fuzzing cieco** ($0.0000\%$ su spazi ampi) | **Zero falsi negativi** sui modelli analizzati |
| **Facilità di Integrazione** | Immediata nei flussi CI/CD (Property-Based Testing) | Richiede modellazione manuale e compilatore ad-hoc |

### L'Analisi Probabilistica dell'Ago nel Pagliaio
I dati sperimentali esposti nel Capitolo 8 mostrano che per tutti i casi di studio del *domain2* (`Time`, `Match`, `Word`, `Container`, `DefaultCookie`, `ArrayInt`), il tasso di successo del fuzzing cieco su dominio ampio è pari a **$0.0000\%$**.
Questo risultato trova spiegazione nella formulazione matematica della probabilità congiunta:
- Per innescare il bug in `TimeBuggy`, due oggetti estratti a caso devono avere contemporaneamente $\text{ora}_1 = \text{ora}_2$ e $\text{volume}_1 = \text{volume}_2$. Con un dominio $D = 10^6$, la probabilità di collisione casuale è:
  $$ P_{\text{collisione}} = \frac{1}{10^6} \times \frac{1}{10^6} = 10^{-12} $$

- Per innescare la rottura di transitività in `ArrayInt` o `DefaultCookie` ($k=3$ tracce simultanee), devono verificarsi simultaneamente tre condizioni di prefisso o di wildcard nullo. La probabilità che tre estrazioni indipendenti si allineino casualmente è inferiore a $10^{-18}$.

Un generatore casuale che esegua anche un miliardo di test non incontrerà mai tale combinazione, restituendo un falso senso di sicurezza (**Falso Negativo**). Al contrario, il solver SMT di Descartes ragiona sui vincoli simbolici: invece di "tirare a indovinare" gli input, inverte la post-condizione di violazione e risolve il sistema di equazioni logiche in una frazione di secondo, sintetizzando direttamente la tupla di input che scatena il difetto.

---

## 10.4 Conclusioni Metodologiche e Linee Guida

Il confronto tra Random Generator e Descartes evidenzia che nessuna delle due tecniche può essere considerata autosufficiente nell'ingegneria del software moderno:
1. **Il Fuzzing Relazionale Guidato (Ideale)** si conferma straordinariamente rapido ed efficace durante la fase di sviluppo attivo, a condizione che il tester formalizzi la pre-condizione relazionale (costringendo il generatore a testare coordinate coincidenti o chiavi duplicate).
2. **La Verifica Formale CHL (Descartes)** rimane l'unico presidio insostituibile per i sistemi critici (aerospazio, crittografia, protocolli finanziari), dove la tolleranza verso i falsi negativi è pari a zero, giustificando il costo ingegneristico della semplificazione del codice e del model checking simbolico.

L'apparato di test, i benchmark catalogati e i risultati quantitativi documentati in questa tesi forniscono la guida concettuale e operativa per coniugare entrambi gli approcci nel ciclo di vita del software sicuro.

\newpage
*Fine del Documento*



