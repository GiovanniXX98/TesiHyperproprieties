---
title: "Verifica di Proprietà di $k$-Safety mediante Cartesian Hoare Logic: Analisi Relazionale di Programmi Java"
subtitle: "Tesi di Laurea in Informatica"
author: "Candidato: Giovanni Andreotti"
date: "Università degli Studi di Verona - Dipartimento di Informatica, Anno Accademico 2025/2026"
geometry: "margin=2.5cm"
papersize: a4
toc: true
toc-depth: 3
numbersections: true
fontsize: 11pt
---

\newpage

## Indice
- [1. Introduzione](#1-introduzione)
  - [1.1 Obiettivi della Tesi](#11-obiettivi-della-tesi)
  - [1.2 Struttura del Documento](#12-struttura-del-documento)
- [2. Background Teorico: Dalle Proprietà di Traccia alla $k$-Safety](#2-background-teorico-dalle-proprietà-di-traccia-alla-k-safety)
  - [2.1 Trace Properties](#21-trace-properties)
  - [2.2 Hyper-properties e $k$-Safety](#22-hyper-properties-e-k-safety)
  - [2.3 Cartesian Hoare Logic (CHL)](#23-cartesian-hoare-logic-chl)
- [3. L'Architettura di Test e il Framework Sperimentale](#3-larchitettura-di-test-e-il-framework-sperimentale)
  - [3.1 Organizzazione dei Package](#31-organizzazione-dei-package)
  - [3.2 Il Dispatcher Polimorfico (`programs.java`)](#32-il-dispatcher-polimorfico-programsjava)
  - [3.3 Il Ruolo di Descartes e la Verifica in Fuzzing](#33-il-ruolo-di-descartes-e-la-verifica-in-fuzzing)
- [4. Caso di Studio: La Simmetria (`equals`)](#4-caso-di-studio-la-simmetria-equals)
  - [4.1 Document e SignedDocument (`domain.simmetria`)](#41-document-e-signeddocument-domainsimmetria)
  - [4.2 Point e ColorPoint (`domain.simmetria`)](#42-point-e-colorpoint-domainsimmetria)
  - [4.3 CaseInsensitiveString (`domain.simmetria`)](#43-caseinsensitivestring-domainsimmetria)
  - [4.4 DateTimestamp (`domain.simmetria`)](#44-datetimestamp-domainsimmetria)
- [5. Caso di Studio: L'Antisimmetria (`compareTo`)](#5-caso-di-studio-lantisimmetria-compareto)
  - [5.1 La Gestione delle Priorità: `Task` (`domain.antisimmetria`)](#51-la-gestione-delle-priorità-task-domainantisimmetria)
  - [5.2 Sistemi di Ranking: `Match` (`domain2.antisimmetria`)](#52-sistemi-di-ranking-match-domain2antisimmetria)
  - [5.3 L'Equivoco dello Zero: `Time` (`domain2.antisimmetria`)](#53-lequivoco-dello-zero-time-domain2antisimmetria)
  - [5.4 Classificazione Lessicografica: `NameItem`, `Word` e `Container` (`domain2.antisimmetria`)](#54-classificazione-lessicografica-nameitem-word-e-container-domain2antisimmetria)
- [6. Caso di Studio: Monotonia e Transitività](#6-caso-di-studio-monotonia-e-transitività)
  - [6.1 La Gerarchia Geometrica e Metrica: `Figure` e `ComparazioneStringa` (`domain.monotonia`)](#61-la-gerarchia-geometrica-e-metrica-figure-e-comparazionestringa-domainmonotonia)
  - [6.2 L'Effetto Fiscale: `TaxBracket` (`domain.monotonia`)](#62-leffetto-fiscale-taxbracket-domainmonotonia)
  - [6.3 Strutture Dati e Transitività (`domain2.transitivita`)](#63-strutture-dati-e-transitività-domain2transitivita)
- [7. Caso di Studio: Determinismo e Idempotenza](#7-caso-di-studio-determinismo-e-idempotenza)
  - [7.1 Il Pericolo della Casualità: `OrderTrackingId` e `SeedGenerator` (`domain.determinismo`)](#71-il-pericolo-della-casualità-ordertrackingid-e-seedgenerator-domaindeterminismo)
  - [7.2 Ordine e Hashing: `CanonicalJson` e `StateHasher` (`domain.determinismo`)](#72-ordine-e-hashing-canonicaljson-e-statehasher-domaindeterminismo)
  - [7.3 Mutazioni Indesiderate: `SimpleIterator`, `PaymentGateway`, `StringSanitizer`, `ResourceCloser` (`domain.idempotenza`)](#73-mutazioni-indesiderate-simpleiterator-paymentgateway-stringsanitizer-resourcecloser-domainidempotenza)
- [8. Valutazione Sperimentale e Risultati](#8-valutazione-sperimentale-e-risultati)
  - [8.1 Metodologia di Testing (Test Generators)](#81-metodologia-di-testing-test-generators)
  - [8.2 Analisi Quantitativa dei Risultati](#82-analisi-quantitativa-dei-risultati)
- [9. Conclusioni e Sviluppi Futuri](#9-conclusioni-e-sviluppi-futuri)
  - [9.1 Riepilogo del Lavoro](#91-riepilogo-del-lavoro)
  - [9.2 Sviluppi Futuri: La Base per un Motore Formale Descartes](#92-sviluppi-futuri-la-base-per-un-motore-formale-descartes)

\newpage
# 1. Introduzione

L'evoluzione dell'ingegneria del software ha portato allo sviluppo di sistemi sempre più complessi, dove la correttezza di una singola esecuzione non è più un indicatore sufficiente della bontà del codice. Tradizionalmente, le tecniche di verifica e testing, come l'unit testing o il model checking standard, si focalizzano su singole "tracce" di esecuzione (trace properties). Esse permettono di affermare che un programma non lancia eccezioni inattese, termina in tempo finito o produce un risultato corretto a fronte di uno specifico input.

Tuttavia, molte vulnerabilità di sicurezza (come gli information leaks o la predicibilità dei token) e numerosi difetti architetturali (come l'interferenza di stato tra oggetti condivisi) non possono essere rilevati analizzando una singola esecuzione in isolamento. Tali difetti emergono unicamente dal **confronto simultaneo** di due o più esecuzioni del medesimo sistema. Per catturare questi comportamenti, la comunità scientifica ha introdotto il concetto di **Hyper-properties** (Clarkson & Schneider, 2008), che estendono le proprietà di traccia ragionando su insiemi di insiemi di tracce. All'interno di questa famiglia, le proprietà di **$k$-safety** rivestono un ruolo cruciale: si tratta di requisiti la cui violazione può essere dimostrata esibendo un numero finito $k$ di tracce che, prese assieme, contraddicono la specifica.

In ambito Java, il concetto di $k$-safety si riflette quotidianamente nell'implementazione di metodi e contratti fondamentali della programmazione orientata agli oggetti (OOP). Proprietà come la **simmetria** del metodo `equals`, l'**antisimmetria** del metodo `compareTo`, o il **determinismo** di algoritmi crittografici e di hashing, sono tutti esempi classici di proprietà di $2$-safety (o $3$-safety per la transitività). Un'implementazione errata di questi contratti porta a malfunzionamenti sottili, come leak di memoria in strutture dati basate su hash (`HashSet`, `HashMap`), violazioni di ordinamento, e risultati non deterministici.

## 1.1 Obiettivi della Tesi
Il presente elaborato si pone come obiettivo lo studio, la classificazione e la verifica automatica delle proprietà di $k$-safety all'interno di programmi Java. In particolare, il lavoro si concentra sui seguenti aspetti:
**Formalizzazione**: Definire le proprietà relazionali fondamentali (simmetria, antisimmetria, monotonia, determinismo, idempotenza) utilizzando il framework della **Cartesian Hoare Logic (CHL)**, che generalizza la logica di Hoare per ragionare su multiple esecuzioni.
**Catalogazione dei Benchmark**: Strutturare e analizzare un dataset estensivo di classi Java, suddivise nei pacchetti `domain` e `domain2`. Ogni caso di studio presenta una versione "corretta" che rispetta la proprietà desiderata e una versione "buggy" che la viola a causa di errori comuni (es. mancanza di cast corretti, uso di stato globale condiviso, condizioni asimmetriche).
**Verifica Sperimentale**: Costruire un'architettura di test rigorosa e modulare, imperniata sul dispatcher polimorfico `programs.java`, che permette di applicare il paradigma del *Differential Testing* confrontando oracoli corretti con implementazioni fallate. L'analisi sperimentale valuta sia i casi di studio sviluppati ex-novo nel package `domain`, sia l'insieme dei benchmark storici della letteratura (ripresi dal paper originale di Descartes, PLDI 2016) raccolti nel package `domain2`, mediante un approccio approfondito di *Random Fuzzing* guidato e cieco, quantificandone formalmente le probabilità di successo e i limiti intrinseci.
**Analisi Critica**: Valutare quantitativamente i risultati ottenuti dai generatori di test pseudocasuali su centinaia di migliaia di iterazioni, dimostrando empiricamente come lo spazio degli stati e l'esplosione combinatoria generino sistematicamente falsi negativi nel fuzzing non vincolato. L'insieme di questi risultati sperimentali costituisce la solida base empirica per motivare e guidare il futuro sviluppo di un motore di verifica formale basato su Cartesian Hoare Logic (come Descartes) che confermi in modo esaustivo tali evidenze.


\newpage

# 2. Background Teorico: Dalle Proprietà di Traccia alla $k$-Safety

## 2.1 Trace Properties
Le trace properties sono storicamente utilizzate per catturare requisiti essenziali come:
- **Safety properties**: ad esempio, l'assenza di divisioni per zero o null pointer exception. Se una traccia viola una safety property, la violazione si verifica in un punto finito nel tempo.
- **Liveness properties**: ad esempio, la garanzia che una richiesta di rete riceverà prima o poi una risposta, o che un thread in attesa otterrà infine l'accesso a una risorsa (starvation freedom).

Sebbene le trace properties siano alla base della maggior parte dei tool di model checking industriali, esse analizzano sempre una traccia isolata alla volta.

## 2.2 Hyper-properties e $k$-Safety
Molti requisiti moderni, specialmente legati alla sicurezza e alla crittografia, non possono essere descritti valutando una singola traccia. Ad esempio, il requisito di "Determinismo" impone che se il programma viene eseguito due volte con lo stesso input, deve produrre lo stesso output. Non è possibile stabilire se un programma è deterministico guardando una sola esecuzione; è necessario osservarne due in parallelo e confrontarle.

Questo limite teorico ha portato Clarkson e Schneider a formalizzare le **Hyper-properties**. Un'hyper-property $H$ è definita come un insieme di insiemi di tracce. In termini matematici, $H \subseteq \mathcal{P}(\Psi)$. Un programma $T$ soddisfa l'hyper-property se l'insieme delle sue tracce appartiene ad $H$:
$$ T \models H \iff T \in H $$
Questa astrazione matematica consente di ragionare su relazioni *tra* le tracce. 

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

## 5.2 Sistemi di Ranking: `Match` (`domain2.antisimmetria`)

### Contesto e Caso d'Uso
Nei sistemi di ricerca (es. ElasticSearch o query di un database), i risultati restituiti vengono spesso convertiti in oggetti `Match`, che associano a una stringa trovata un "punteggio di rilevanza". I match devono essere ordinati dal punteggio più alto al più basso per mostrarli all'utente finale in ordine decrescente di pertinenza.

### Analisi della Violazione
La versione `MatchBuggy` presenta una falla tipica del ragionamento umano in condizioni composte. Il codice afferma: se il punteggio di `this` è maggiore, ritorna `1`; altrimenti, se è minore, ritorna `-1`. Se i punteggi sono identici, lo sviluppatore confronta la lunghezza della stringa associata. Tuttavia, se la stringa di `this` è più lunga, restituisce `1`. Se è più corta, per una dimenticanza (un ramo `else` omesso), il codice ritorna accidentalmente `0` invece di `-1`. 
Questo significa che il sistema riterrà due risultati perfettamente identici (ritornando 0) se guardati in una direzione, ma dirà che uno è più rilevante dell'altro se guardati nella direzione opposta. In un algoritmo di sorting, questo comporterà una mancata stabilità dell'ordinamento: i risultati cambieranno l'ordine a schermo ad ogni refresh, compromettendo l'esperienza utente.

## 5.3 L'Equivoco dello Zero: `Time` (`domain2.antisimmetria`)

### Contesto e Caso d'Uso
In un sistema di logging distribuito, le metriche e gli eventi arrivano con timestamp precisi. La classe `Time` modella un istante cronologico. Ordinare correttamente gli oggetti `Time` è fondamentale per tracciare causazioni e sequenze di eventi tra microservizi.

### Analisi della Violazione
Il programmatore di `TimeBuggy` ha semplificato eccessivamente l'aritmetica. Invece di usare `Long.compare()`, ha scritto una condizione del tipo `return (this.timestamp <= other.timestamp) ? -1 : 1;`. 
La falla è evidente quando due timestamp sono perfettamente uguali (ovvero $x = y$). Secondo il contratto, $x.compareTo(x)$ dovrebbe restituire $0$. Invece, la condizione cattura l'uguaglianza nel `<=`, forzando la restituzione di `-1`. Di conseguenza, `x.compareTo(x)` restituisce `-1`. Poiché il segno non è invertito rispetto a sé stesso, l'antisimmetria collassa sull'identità. Strutture come un `TreeSet` non rileveranno i duplicati e permetteranno inserimenti multipli di elementi identici, distruggendo la garanzia di unicità dell'insieme.

## 5.4 Classificazione Lessicografica: `NameItem`, `Word` e `Container` (`domain2.antisimmetria`)

### Contesto e Caso d'Uso
Negli algoritmi di natural language processing e nei dizionari, `Word` e `NameItem` fungono da astrazioni per termini testuali. Vengono usati per generare alberi sintattici e indici alfabetici. Allo stesso modo, un `Container` traccia record generici con capacità e durate.

### Analisi delle Violazioni
In tutte queste classi `*Buggy` all'interno del pacchetto `domain2` (tratte dalla suite di benchmark di Descartes), si ripetono pattern sottili di asimmetria relazionale:
1. **Asimmetria su Campi Secondari (`ContainerBuggy`)**: Se il tempo di partenza coincide (`departureTime`), ma differisce per durata o vettore, il metodo restituisce `+1` in entrambe le direzioni di confronto, asserendo paradossalmente che ciascun oggetto è contemporaneamente maggiore dell'altro.
2. **Casi Limite sulle Stringhe e Priorità (`WordBuggy` e `NameItemBuggy`)**: Invece di delegare a `String.compareTo`, `WordBuggy` cade in un ramo errato quando due parole identiche hanno lo stesso conteggio restituendo `+1` anziché `0`. In `NameItemBuggy`, due oggetti che condividono un nome prioritario (come "VIP") vedono entrambi restituire `+1`, rendendo un oggetto maggiore di se stesso.

Questa vasta costellazione di errori non solo illustra quanto sia fragile l'ingegneria del software attorno a un concetto elementare come l'antisimmetria, ma evidenzia la necessità di un'analisi rigorosa: come mostreremo nel Capitolo 8, il fuzzing cieco fallisce sistematicamente nell'intercettare queste anomalie non appena lo spazio dei parametri si espande.


\newpage

# 6. Caso di Studio: Monotonia e Transitività

Oltre a simmetria e antisimmetria, esistono altre relazioni d'ordine fondamentali. La **monotonia** garantisce che l'ordinamento degli output di una funzione preservi l'ordinamento degli input. La **transitività**, estensione della 2-safety a 3-safety, garantisce che le relazioni concatenate siano coerenti ($a \le b \land b \le c \implies a \le c$).

La monotonia si formalizza in CHL come segue:
$$ \langle x_1 \le x_2 \rangle\; f(x_1) \times f(x_2) \; \langle f(x_1) \le f(x_2) \rangle $$

I fallimenti della monotonia introducono comportamenti a "dente di sega" (cliff-effects), in cui piccoli incrementi nell'input causano improvvisi crolli nell'output. Questo è disastroso per algoritmi di ricerca binaria, calcoli finanziari e motori di inferenza.

## 6.1 La Gerarchia Geometrica e Metrica: `Figure` e `ComparazioneStringa` (`domain.monotonia`)

### Contesto e Caso d'Uso
Nei motori grafici (o nei GIS, Sistemi Informativi Territoriali), gli oggetti geometrici possiedono dimensioni scalabili: l'aspettativa matematica e fisica è che se aumento la dimensione lineare di una figura, l'area della figura aumenterà in modo monotono. Parallelamente, nei motori di ricerca testuale e bioinformatica, il calcolo della distanza tra sequenze (es. distanza metrica tra stringhe) deve preservare la monotonia al crescere progressivo della lunghezza del testo.

### Analisi della Violazione
Nelle classi `FigureBuggy`, l'implementazione del calcolo dell'area è alterata da logiche di business arbitrarie: superata una certa soglia `MAX_ALLOWED`, viene applicato un dimezzamento arbitrario che infrange la monotonia dell'area.
Nella classe `ComparazioneStringa`, analizzata progressivamente aggiungendo caratteri con passo $+1$, la versione fallata perde l'informazione metrica fondamentale rispetto all'oracolo safe, producendo distorsioni dove una stringa con prefisso comune più lungo viene valutata come meno affine di una più corta.

## 6.2 L'Effetto Fiscale: `TaxBracket` (`domain.monotonia`)

### Contesto e Caso d'Uso
Nei sistemi di calcolo stipendi, le tasse sono applicate a scaglioni (tax brackets). La proprietà fondamentale per un sistema fiscale equo (e per il software che lo gestisce) è che guadagnare di più al lordo non deve mai portare a guadagnare di meno al netto. È la definizione matematica della monotonia.

### Analisi della Violazione
Nella classe `TaxBracketBuggy`, anziché calcolare le tasse per scaglioni progressivi (tassando solo la quota eccedente), lo sviluppatore applica un'aliquota fissa sull'intero importo appena si supera una soglia.
Se la soglia è $1000$ con tassa del 10% sotto e 20% sopra:
- Reddito $x_1 = 990 \implies \text{Netto} = 891$
- Reddito $x_2 = 1010 \implies \text{Netto} = 808$
L'utente con reddito maggiore porta a casa un netto inferiore. L'algoritmo infrange platealmente la $2$-safety, introducendo una grave regressione economica (*cliff effect*).

## 6.3 Strutture Dati e Transitività (`domain2.transitivita`)

Il pacchetto `domain2` introduce classi modellate per validare (o violare) la transitività ($k=3$), una proprietà intrinsecamente complessa da testare con approcci dinamici:

- **`ArrayInt`**: Confronta due array di interi scorrendoli solo fino alla lunghezza minima. Se un array è prefisso dell'altro, il metodo restituisce `0` senza verificare la lunghezza totale. Dati tre array $y=[p]$, $x=[p, 4]$, $z=[p, 2]$, risulta $x \equiv y$ e $y \equiv z$, ma $x \not\equiv z$, rompendo la transitività dell'equivalenza.
- **`Node`**: Modella nodi di grafo con ordinamento prioritario. Se almeno uno dei due nodi ha il flag `hasKey` impostato a `false`, il metodo `compare` restituisce `0` incondizionatamente (comportamento da wildcard). Ciò permette a un nodo senza chiave di risultare equivalente a qualsiasi altro nodo, generando cicli e violando la transitività ($n_1 \equiv n_2 \land n_2 \equiv n_3 \implies n_1 \not\equiv n_3$).
- **`PokerHand`**: Un valutatore di mani di poker. La versione `PokerHandBuggy` confronta i tris sottraendo il punteggio del full house dell'avversario anche quando l'avversario possiede solo una carta alta (valore $-1$). Questa sottrazione impropria altera l'ordinamento relativo e infrange la coerenza transitiva della gerarchia delle mani.
- **`DefaultCookie`**: La gestione dei cookie di rete (RFC 6265) richiede un confronto coerente su nome, path e dominio. In `DefaultCookieBuggy`, la presenza di un dominio nullo viene trattata come wildcard che fa match con qualsiasi host: un cookie con dominio `null` risulta uguale sia a `google.com` che a `yahoo.com`, mentre questi ultimi sono chiaramente diversi tra loro, violando la transitività di `equals`.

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
| **TaxBracket** | Monotonia | **80.00%** (int.) | - | **80.00%** (int.) | **0.0000%** | **0 / 100.000** |
| **ComparazioneStringa** | Monotonia | **100.00%** | - | **100.00%** | - | **0 / 100.000** |
| **OrderTrackingId** | Determinismo | **100.00%** | - | **100.00%** | - | **0 / 100.000** |
| **CanonicalJson** | Determinismo | **100.00%** | - | **100.00%** | - | **0 / 100.000** |
| **SeedGenerator** | Determinismo | **100.00%** | - | **100.00%** | - | **0 / 100.000** |
| **StateHasher** | Determinismo | **100.00%** | - | **100.00%** | - | **0 / 100.000** |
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
   Quando il fuzzer opera senza vincoli semantici ("in cieco") su domini di input ampi ($10^6$ valori possibili), la percentuale di bug rilevati **crolla a $0.0000\%$** (o al più $0.0010\%$ per rare collisioni fortuite). Ad esempio:
   - In `PaymentGateway`, inviando chiavi casuali indipendenti, la probabilità che il fuzzer ritrasmetta per puro caso la stessa chiave è $1 / 10^6 = 0.0001\%$, facendo apparire la classe buggy come priva di addebiti duplicati.
   - In `StringSanitizer`, stringhe alfanumeriche prive di `&`, `<`, `>` non innescano mai il doppio escaping, portando a $0$ bug rilevati.
   - In `DefaultCookie` e `ArrayInt`, l'estrazione casuale di tre oggetti non soddisfa mai contemporaneamente i requisiti di prefisso o di wildcard nullo, mascherando integralmente il difetto di transitività.
   L'operatore umano che si fidasse di un test runner dinamico non guidato otterrebbe un ingannevole responso **PASS**, esponendo il sistema in produzione a bug critici.
4. **Il Caso Speciale di `Node`**:
   Nel benchmark `Node`, il tasso di cattura in cieco su spazio ampio si stabilizza esattamente al **$12.42\%$**. Questo valore non è un'anomalia empirica, bensì riflette la probabilità teorica esatta: il bug si manifesta quando tre nodi estratti a caso formano la tripla di flag booleani $(\text{hasKey}_1=\text{true}, \text{hasKey}_2=\text{false}, \text{hasKey}_3=\text{true})$, la cui probabilità congiunta è:
   $$ P = \frac{1}{2} \times \frac{1}{2} \times \frac{1}{2} = \frac{1}{8} = 12.50\% $$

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
*Fine del Documento*



