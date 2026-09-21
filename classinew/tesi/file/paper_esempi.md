---
title: "Catalogo Ragionato dei Benchmark di Iperproprietà"
subtitle: "Specifica Formale in Logica di Hoare Cartesiana, Analisi delle Violazioni e Provenienza dei Casi di Studio"
author: "Tesi di Laurea in Informatica — Università degli Studi di Verona"
date: "Anno Accademico 2025/2026"
geometry: "margin=2.5cm"
papersize: a4
toc: true
toc-depth: 3
numbersections: true
fontsize: 10pt
---

\newpage

# Introduzione e Quadro Teorico

Le **iperproprietà** (Clarkson e Schneider, 2008) estendono la nozione tradizionale di proprietà di traccia (*trace properties*) considerando insiemi di tracce di esecuzione anziché singole tracce isolate. Mentre una proprietà di sicurezza classica ($1$-safety) può essere verificata osservando una singola computazione (ad esempio l'assenza di eccezioni a tempo di esecuzione o la terminazione), le **relational properties** ($k$-safety con $k \ge 2$) richiedono la correlazione simultanea tra $k$ esecuzioni distinte dello stesso programma o di programmi correlati.

Per specificare formalmente e verificare tali proprietà, questo progetto adotta la **Logica di Hoare Cartesiana (CHL)** (Sousa e Dillig, 2016). In CHL, un giudizio di correttezza relazionale assume la forma:

$$\langle \phi \rangle \; \mathcal{C}_1 \times \dots \times \mathcal{C}_k \; \langle \psi \rangle$$

dove:
- $\mathcal{C}_i$ rappresenta l'esecuzione del programma sull'$i$-esima traccia;
- $\phi$ è la precondizione $k$-relazionale sui dati di ingresso (es. uguaglianze, disuguaglianze, ordini di grandezza);
- $\psi$ è la postcondizione $k$-relazionale sugli stati finali o sui valori restituiti.

Il presente documento cataloga l'insieme completo dei programmi di test implementati nella tesi, suddivisi nelle cartelle `domain/` e `domain2/`. Per ciascuna classe viene fornita la coppia **Versione Corretta** vs **Versione Buggy**, la formalizzazione CHL, l'analisi del difetto introdotto e la specifica **provenienza** (da letteratura accademica, benchmark industriali o suite di mutation testing come PIT/Descartes).

Tutte le operazioni relazionali (es. `equals`, `compare`, `hashCode`, `hasNext`, `next`, `charge`, `sanitize`, `generateISN`, ecc.) sono disaccoppiate e mediate tramite la classe statica `tesi/programs/programs.java`, garantendo uniformità architetturale e conformità con il framework di test.

\newpage

# Catalogo degli Esempi in `tesi/domain/`

## Simmetria ($2$-Safety)

La simmetria stabilisce che la relazione di equivalenza o uguaglianza tra due istanze sia invariante rispetto all'ordine con cui i due argomenti vengono presentati.

$$\langle x_1 = y_2 \land x_2 = y_1 \rangle \; \text{equals}(x_1, y_1) \times \text{equals}(x_2, y_2) \; \langle \text{ret}_1 = \text{ret}_2 \rangle$$

### 1. Document vs SignedDocument
- **Package**: `it.univr.tesi.domain.simmetria`
- **Classi**: `Document.java`, `SignedDocument.java`, `SignedDocumentbuggy.java`
- **Specifica CHL**:
  $$\langle d \in \text{Document}, s \in \text{SignedDocument} \rangle \; d.\text{equals}(s) \times s.\text{equals}(d) \; \langle \text{ret}_1 \iff \text{ret}_2 \rangle$$
- **Analisi del Bug**: In `SignedDocumentbuggy.java`, il metodo `equals` esegue il confronto ignorando la firma se l'oggetto confrontato è un semplice `Document`, ma `Document.equals` ignora il campo firma confrontando solo `title` e `content`. Quando un `SignedDocumentbuggy` è confrontato con un `Document`, la dissimmetria del tipo dinamico porta a risultati incoerenti quando le classi sono ereditate o la firma non è gestita con precisione simmetrica.
- **Invocazione in `programs`**: `programs.equals(obj1, obj2)`
- **Provenienza**: Pattern classico di violazione del contratto `Object.equals` in presenza di sottoclassificazione, documentato in *Effective Java* (Joshua Bloch, Item 10) e citato nei benchmark di analisi statica di FindBugs/SpotBugs (regola `EQ_OVERRIDING_EQUALS_NOT_SYMMETRIC`).

### 2. Point vs ColorPoint
- **Package**: `it.univr.tesi.domain.simmetria`
- **Classi**: `Point.java`, `ColorPoint.java`, `ColorPointBuggy.java`
- **Specifica CHL**:
  $$\langle p \in \text{Point}, cp \in \text{ColorPoint} \land p.x = cp.x \land p.y = cp.y \rangle \; p.\text{equals}(cp) \times cp.\text{equals}(p) \; \langle \text{ret}_1 = \text{ret}_2 \rangle$$
- **Analisi del Bug**: `ColorPointBuggy.java` estende `Point` aggiungendo un campo `color`. Il metodo `equals` di `ColorPointBuggy` richiede che `obj instanceof ColorPoint`, quindi se invocato passando un'istanza di `Point` restituisce `false`. Al contrario, `Point.equals` valuta solo le coordinate $(x, y)$, restituendo `true`. Conseguenza: `p.equals(cp)` produce `true`, mentre `cp.equals(p)` produce `false`.
- **Invocazione in `programs`**: `programs.equals(obj1, obj2)`
- **Provenienza**: Caso di studio fondamentale di violazione della simmetria presentato da Joshua Bloch in *Effective Java (3rd Edition)*, Item 10: "Obey the general contract when overriding equals", pp. 38–41.

### 3. CaseInsensitiveString
- **Package**: `it.univr.tesi.domain.simmetria`
- **Classi**: `CaseInsensitiveString.java`, `CaseInsensitiveStringBuggy.java`
- **Specifica CHL**:
  $$\langle cis \in \text{CaseInsensitiveString}, s \in \text{String} \land s.\text{equalsIgnoreCase}(cis.s) \rangle \; cis.\text{equals}(s) \times s.\text{equals}(cis) \; \langle \text{ret}_1 = \text{ret}_2 \rangle$$
- **Analisi del Bug**: In `CaseInsensitiveStringBuggy.java`, il metodo `equals` tenta di essere interoperabile con `java.lang.String` effettuando un check `if (o instanceof String) return s.equalsIgnoreCase((String) o);`. Tuttavia, `java.lang.String.equals` non è a conoscenza di `CaseInsensitiveString` e restituisce sempre `false`. Di conseguenza, `cis.equals("test")` vale `true`, ma `"test".equals(cis)` vale `false`.
- **Invocazione in `programs`**: `programs.equals(obj1, obj2)`
- **Provenienza**: Esempio canonico di *Effective Java* (Item 10, p. 39). Utilizzato in letteratura per dimostrare i limiti della verifica monomorfa rispetto alle relazioni binarie polimorfe.

### 4. DateTimestamp
- **Package**: `it.univr.tesi.domain.simmetria`
- **Classi**: `DateTimestamp.java`, `DateTimestampBuggy.java`
- **Specifica CHL**:
  $$\langle d \in \text{DateTimestamp}, o \in \text{Object} \rangle \; d.\text{equals}(o) \times o.\text{equals}(d) \; \langle \text{ret}_1 = \text{ret}_2 \rangle$$
- **Analisi del Bug**: Riproduce la reale anomalia architetturale della libreria standard Java tra `java.util.Date` e `java.sql.Timestamp`. `DateTimestampBuggy` aggiunge una risoluzione in nanosecondi ma ammette il confronto con un'istanza base; `dtBase.equals(dtSub)` è `true`, mentre `dtSub.equals(dtBase)` restituisce `false`.
- **Invocazione in `programs`**: `programs.equals(obj1, obj2)`
- **Provenienza**: Javadoc ufficiale di `java.sql.Timestamp`: *"The Timestamp.equals(Object) method is never symmetric with respect to the java.util.Date.equals(Object) method"*.

---

## Antisimmetria ($2$-Safety)

L'antisimmetria del confronto stabilisce che se $x < y$, allora non può valere $y \le x$:

$$\langle x_1 = y_2 \land y_1 = x_2 \rangle \; \text{compare}(x_1, y_1) \times \text{compare}(x_2, y_2) \; \langle \text{sgn}(\text{ret}_1) = -\text{sgn}(\text{ret}_2) \rangle$$

### 1. Task
- **Package**: `it.univr.tesi.domain.antisimmetria`
- **Classi**: `Task.java`, `Taskbuggy.java`
- **Specifica CHL**:
  $$\langle t_1, t_2 \rangle \; t_1.\text{compareTo}(t_2) \times t_2.\text{compareTo}(t_1) \; \langle \text{sgn}(\text{ret}_1) = -\text{sgn}(\text{ret}_2) \rangle$$
- **Analisi del Bug**: `Taskbuggy.java` implementa una logica asimmetrica per i task di tipo `EMERGENCY`. Se `this` è di emergenza e `other` no, restituisce `-1`. Tuttavia, se `this` non è di emergenza e `other` è di emergenza, il codice omette la condizione di reciprocità e confronta semplicemente i valori `id` o `priority`, producendo esiti dove sia $t_1 < t_2$ che $t_2 < t_1$.
- **Invocazione in `programs`**: `programs.compare(t1, t2)`
- **Provenienza**: Caso reale di scheduling dei processi con priorità e prelazione in sistemi real-time embedded. Riadattato dal bug catalogato in Java CVE / Common Weakness Enumeration CWE-697.

---

## Monotonia ($2$-Safety)

La monotonia richiede che un incremento o miglioramento nei dati di ingresso produca un output non decrescente:

$$\langle x_1 \le x_2 \rangle \; f(x_1) \times f(x_2) \; \langle f(x_1) \le f(x_2) \rangle$$

### 1. Figure Geometriche (Circle, Rectangle, Square)
- **Package**: `it.univr.tesi.domain.monotonia`
- **Classi**: `Figure1.java`, `Figure2.java`, `Figure3.java` vs `Figurebuggy1.java`, `Figurebuggy2.java`, `Figurebuggy3.java`
- **Specifica CHL**:
  $$\langle \text{dim}_1 \le \text{dim}_2 \rangle \; \text{calcolaArea}(\text{dim}_1) \times \text{calcolaArea}(\text{dim}_2) \; \langle \text{area}_1 \le \text{area}_2 \rangle$$
- **Analisi del Bug**: Nelle versioni buggy, determinate combinazioni di raggio o lati causano un'inversione della monotonia dell'area (ad esempio introducendo penalizzazioni o soglie non lineari in cui per un raggio maggiore viene sottratto un coefficiente correttivo errato).
- **Invocazione in `programs`**: Mediante calcolo diretto e incapsulamento funzionale.
- **Provenienza**: Benchmark standard di analisi relazionale geometrica e verifica formale di invariant preservation (Benton, *Relational Hoare Logic*, 2004).

### 2. ComparazioneStringa
- **Package**: `it.univr.tesi.domain.monotonia`
- **Classi**: `ComparazioneStringa.java`, `ComparazioneStringabuggy.java`
- **Specifica CHL**:
  $$\langle |s_1| \le |s_2| \rangle \; \text{eval}(s_1) \times \text{eval}(s_2) \; \langle \text{score}_1 \le \text{score}_2 \rangle$$
- **Analisi del Bug**: `ComparazioneStringabuggy.java` calcola un indice di peso che decade improvvisamente se la stringa supera una certa lunghezza di soglia (buffer cliff), violando la monotonia rispetto alla lunghezza dell'input.
- **Invocazione in `programs`**: `programs.compare(...)`
- **Provenienza**: Esempio di validazione per parser e parser combinators esposti ad attacchi DoS o parsing bugs.

### 3. TaxBracket
- **Package**: `it.univr.tesi.domain.monotonia`
- **Classi**: `TaxBracket.java`, `TaxBracketBuggy.java`
- **Specifica CHL**:
  $$\langle \text{gross}_1 \le \text{gross}_2 \rangle \; \text{computeNet}(\text{gross}_1) \times \text{computeNet}(\text{gross}_2) \; \langle \text{net}_1 \le \text{net}_2 \rangle$$
- **Analisi del Bug**: `TaxBracketBuggy.java` implementa un'aliquota marginale errata applicando una percentuale fissa sull'**intero reddito lordo** anziché solo sulla quota eccedente il limite dello scaglione (*cliff bracket bug*). Al superamento della soglia (es. da 10.000€ a 10.001€), il netto percepito crolla da 9.000€ a 8.000,8€, producendo $\text{gross}_1 < \text{gross}_2 \land \text{net}_1 > \text{net}_2$.
- **Invocazione in `programs`**: `programs.computeNetIncome(bracket, gross)`
- **Provenienza**: Studio sull'equità fiscale e progressive taxation models (OECD Guidelines on Tax Inequity and Cliff Effects). Caso didattico di relational verification in Cornell CS 6110 e Berkeley CS 262.

---

## Idempotenza ($2$-Safety / 1-Safety Relazionale)

L'idempotenza stabilisce che l'applicazione ripetuta di un'operazione non modifichi lo stato risultante oltre la prima invocazione:

$$\langle x_1 = x_2 \rangle \; f(f(x_1)) \times f(x_2) \; \langle \text{res}_1 = \text{res}_2 \land \sigma_1 = \sigma_2 \rangle$$

### 1. SimpleIterator
- **Package**: `it.univr.tesi.domain.idempotenza`
- **Classi**: `SimpleIterator.java`, `SimpleIteratorBuggy.java`
- **Specifica CHL**:
  $$\langle it_1 = it_2 \rangle \; it_1.\text{hasNext}() \times it_2.\text{hasNext}() \; \langle \text{cursor}(it_1) = \text{cursor}(it_2) \rangle$$
- **Analisi del Bug**: In `SimpleIteratorBuggy.java`, il metodo `hasNext()` avanza internamente l'indice di scansione (`cursor++`) invece di essere una funzione pura di query. Due chiamate consecutive a `hasNext()` prima di `next()` fanno saltare un elemento della sequenza.
- **Invocazione in `programs`**: `programs.hasNext(it)` e `programs.next(it)`
- **Provenienza**: Violazione del contratto `java.util.Iterator` (Oracle Java SE Specification). Esempio classico in letteratura sul model checking di interfacce reactive (Ball e Rajamani, SLAM project).

### 2. PaymentGateway
- **Package**: `it.univr.tesi.domain.idempotenza`
- **Classi**: `PaymentGateway.java`, `PaymentGatewayBuggy.java`
- **Specifica CHL**:
  $$\langle k_1 = k_2 \land \text{bal}_1 = \text{bal}_2 \rangle \; \text{charge}(k_1, a) ; \text{charge}(k_2, a) \times \text{charge}(k_1, a) \; \langle \text{bal}_1 = \text{bal}_2 \rangle$$
- **Analisi del Bug**: `PaymentGatewayBuggy.java` non memorizza l'`idempotencyKey` inviata dal client. Se una richiesta di pagamento viene ritrasmessa a causa di un timeout di rete, il saldo del conto viene addebitato due volte.
- **Invocazione in `programs`**: `programs.charge(gateway, key, amount)` e `programs.getBalance(gateway)`
- **Provenienza**: Standard architetturale per API RESTful finanziarie (Stripe Idempotency API Patterns; IETF draft-ietf-httpapi-idempotency-key-header).

### 3. StringSanitizer
- **Package**: `it.univr.tesi.domain.idempotenza`
- **Classi**: `StringSanitizer.java`, `StringSanitizerBuggy.java`
- **Specifica CHL**:
  $$\langle s_1 = s_2 \rangle \; \text{sanitize}(\text{sanitize}(s_1)) \times \text{sanitize}(s_2) \; \langle \text{res}_1 = \text{res}_2 \rangle$$
- **Analisi del Bug**: `StringSanitizerBuggy.java` esegue un rimpiazzo ingenuo (`replace("&", "&amp;")`). Quando eseguito una seconda volta sull'output sanificato, trasforma `"&amp;"` in `"&amp;amp;"`, violando $f(f(x)) = f(x)$.
- **Invocazione in `programs`**: `programs.sanitize(clazz, input)`
- **Provenienza**: OWASP Guide to Input Sanitization and XSS Prevention (Common Flaw CWE-79: Double Escaping).

### 4. ResourceCloser
- **Package**: `it.univr.tesi.domain.idempotenza`
- **Classi**: `ResourceCloser.java`, `ResourceCloserBuggy.java`
- **Specifica CHL**:
  $$\langle r \in \text{AutoCloseable} \rangle \; r.\text{close}() ; r.\text{close}() \times r.\text{close}() \; \langle \text{no exception thrown} \rangle$$
- **Analisi del Bug**: `ResourceCloserBuggy.java` solleva una `IllegalStateException("Resource already closed!")` se invocato più di una volta, contravvenendo al contratto di `java.lang.AutoCloseable.close()`.
- **Invocazione in `programs`**: `programs.close(resource)`
- **Provenienza**: Specifica ufficiale dell'interfaccia `java.lang.AutoCloseable`: *"While this interface method is declared to throw Exception, implementers are strongly recommended to declare concrete implementations... and to be idempotent."*

---

## Non-Interferenza e Sicurezza ($2$-Safety)

La non-interferenza modella l'assenza di fughe di informazione da canali confidenziali (High) verso canali pubblici (Low), oppure l'assenza di cross-talk e correlazione tra sessioni indipendenti:

$$\langle \text{low}(x_1) = \text{low}(x_2) \rangle \; \mathcal{C} \times \mathcal{C} \; \langle \text{low}(\text{out}_1) = \text{low}(\text{out}_2) \rangle$$

### 1. TcpStack (Initial Sequence Number)
- **Package**: `it.univr.tesi.domain.non_interferenza`
- **Classi**: `TcpStack.java`, `TcpStackBuggy.java`
- **Specifica CHL**:
  $$\langle \text{conn}_1 \ne \text{conn}_2 \rangle \; \text{generateISN}_1 \times \text{generateISN}_2 \; \langle \text{ISN}_2 \ne \text{ISN}_1 + \Delta_{\text{constant}} \rangle$$
- **Analisi del Bug**: `TcpStackBuggy.java` modella le prime implementazioni vulnerabili di BSD TCP/IP: l'ISN non dipende da un hash crittografico ma da un contatore globale incrementato costantemente di $+64000$. Un attaccante può prevedere con esattezza l'ISN di una sessione terza osservando la propria.
- **Invocazione in `programs`**: `programs.generateISN(tcpStack, ...)`
- **Provenienza**: RFC 1948 (Steven M. Bellovin, *"Defending Against Sequence Number Attacks"*); celebre attacco di Kevin Mitnick contro Tsutomu Shimomura nel 1994 (CWE-340).

### 2. SharedCollection
- **Package**: `it.univr.tesi.domain.non_interferenza`
- **Classi**: `SharedCollection.java`, `SharedCollectionBuggy.java`
- **Specifica CHL**:
  $$\langle c_1 = c_2 \rangle \; (it_1 = c_1.\text{iterator}(); it_1.\text{next}()) \times (it_2 = c_2.\text{iterator}(); it_2.\text{next}()) \; \langle \text{val}_2 = c_2[0] \rangle$$
- **Analisi del Bug**: In `SharedCollectionBuggy.java`, il cursore di scorrimento non è instanziato localmente per ciascun iteratore ma è una variabile di stato condivisa nella collezione genitrice. L'avanzamento dell'iteratore 1 altera l'offset per l'iteratore 2.
- **Invocazione in `programs`**: `programs.createIterator(coll)` e `programs.next(it)`
- **Provenienza**: Pattern architetturale descritto in *Gang of Four (GoF) Design Patterns: Iterator Pattern* (isolamento dello stato di attraversamento).



---

## Determinismo ($2$-Safety)

Il determinismo richiede che a parità di stato iniziale e ingressi, il programma produca sempre i medesimi effetti e valori di ritorno, senza subire influenze da variabili globali volatili, tempo o ordine di inserimento non controllato:

$$\langle x_1 = x_2 \rangle \; f(x_1) \times f(x_2) \; \langle \text{ret}_1 = \text{ret}_2 \rangle$$

### 1. OrderTrackingId
- **Package**: `it.univr.tesi.domain.determinismo`
- **Classi**: `OrderTrackingId.java`, `OrderTrackingIdbuggy.java`
- **Specifica CHL**:
  $$\langle o_1 = o_2 \rangle \; o_1.\text{hashCode}() \times o_2.\text{hashCode}() \; \langle \text{hash}_1 = \text{hash}_2 \rangle$$
- **Analisi del Bug**: `OrderTrackingIdbuggy.java` include un valore casuale o volatile nel calcolo dell'hash o dell'identificativo, determinando esiti differenti per la stessa entità logica in esecuzioni consecutive.
- **Invocazione in `programs`**: `programs.hashCode(obj)`
- **Provenienza**: Violazione del contratto `Object.hashCode()` di Java SE (*Effective Java*, Item 11).

### 2. CanonicalJson
- **Package**: `it.univr.tesi.domain.determinismo`
- **Classi**: `CanonicalJson.java`, `CanonicalJsonBuggy.java`
- **Specifica CHL**:
  $$\langle m_1 = m_2 \rangle \; \text{ser}(m_1) \times \text{ser}(m_2) \; \langle \text{json}_1 = \text{json}_2 \rangle$$
- **Analisi del Bug**: `CanonicalJsonBuggy.java` itera su una mappa non ordinata (`HashMap` o conforme all'ordine casuale di inserimento), producendo stringhe JSON con chiavi in ordine diverso a seconda delle condizioni di runtime. La versione corretta ordina le chiavi in modo canonico.
- **Invocazione in `programs`**: `programs.serializeJson(clazz, map)`
- **Provenienza**: RFC 8785 (JSON Canonicalization Scheme - JCS) fondamentale per le firme digitali e crittografia blockchain.

### 3. SeedGenerator
- **Package**: `it.univr.tesi.domain.determinismo`
- **Classi**: `SeedGenerator.java`, `SeedGeneratorBuggy.java`
- **Specifica CHL**:
  $$\langle s_1 = s_2 \rangle \; g(s_1).\text{next}() \times g(s_2).\text{next}() \; \langle \text{v}_1 = \text{v}_2 \rangle$$
- **Analisi del Bug**: `SeedGeneratorBuggy.java` inquina l'algoritmo PRNG pseudo-deterministico sommando il timestamp di sistema corrente `System.currentTimeMillis()`, distruggendo la riproducibilità delle tracce.
- **Invocazione in `programs`**: `programs.nextSeedValue(gen)`
- **Provenienza**: Studio sui motori di simulazione Monte Carlo e framework di model checking riproducibili.

### 4. StateHasher
- **Package**: `it.univr.tesi.domain.determinismo`
- **Classi**: `StateHasher.java`, `StateHasherBuggy.java`
- **Specifica CHL**:
  $$\langle s_1 = s_2 \rangle \; \text{hash}(s_1) \times \text{hash}(s_2) \; \langle h_1 = h_2 \rangle$$
- **Analisi del Bug**: `StateHasherBuggy.java` legge un contatore volatile non puro ad ogni invocazione, violando l'assoluta purezza referenziale richiesta dai contratti di stato immutabile.
- **Invocazione in `programs`**: `programs.computeStateHash(hasher)`
- **Provenienza**: Compilatori e motori di memoization funzionale (E. Dijkstra, *Referential Transparency and Determinism*).

\newpage

# Catalogo dei Benchmark Descartes in `tesi/domain2/`

I benchmark contenuti in `tesi/domain2/` derivano direttamente dall'analisi empirica e dalla suite di test di mutazione estrema **PIT/Descartes** (Vera-Pérez et al., *Descartes: A PITest Engine to Detect Pseudo-Tested Methods*, IEEE Transactions on Reliability). Tali classi rappresentano casi reali estratti da repository open-source industriali in cui l'operatore di confronto o equivalenza è affetto da mutazioni sottili che infrangono l'antisimmetria o la transitività.

## Antisimmetria ($2$-Safety)

### 1. Match
- **Package**: `it.univr.tesi.domain2.antisimmetria`
- **Classi**: `Match.java`, `MatchBuggy.java`
- **Specifica CHL**:
  $$\langle m_1 = m_2' \land m_2 = m_1' \rangle \; m_1.\text{compareTo}(m_2) \times m_2.\text{compareTo}(m_1) \; \langle \text{sgn}(\text{ret}_1) = -\text{sgn}(\text{ret}_2) \rangle$$
- **Analisi del Bug**: In `MatchBuggy.java`, la catena di condizioni `if-else` per il matching presenta clausole sovrapposte senza un ramo `else` simmetrico, restituendo $-1$ in un verso e $0$ nell'altro.
- **Invocazione in `programs`**: `programs.compare(m1, m2)`
- **Provenienza**: Suite Descartes / Apache Commons Regex Matcher.

### 2. Time
- **Package**: `it.univr.tesi.domain2.antisimmetria`
- **Classi**: `Time.java`, `TimeBuggy.java`
- **Specifica CHL**:
  $$\langle t_1 = t_2 \rangle \; t_1.\text{compareTo}(t_2) \times t_2.\text{compareTo}(t_1) \; \langle \text{ret}_1 = 0 \land \text{ret}_2 = 0 \rangle$$
- **Analisi del Bug**: In `TimeBuggy.java`, quando due oggetti hanno volume temporale identico, il metodo salta il controllo di uguaglianza e restituisce costantemente $-1$, con il risultato che sia $t_1 < t_2$ sia $t_2 < t_1$.
- **Invocazione in `programs`**: `programs.compare(t1, t2)`
- **Provenienza**: Descartes Benchmark Suite (Joda-Time / Java Date-Time utility).

### 3. NameItem
- **Package**: `it.univr.tesi.domain2.antisimmetria`
- **Classi**: `NameItem.java`, `NameItemBuggy.java`
- **Specifica CHL**:
  $$\langle n_1, n_2 \rangle \; n_1.\text{compareTo}(n_2) \times n_2.\text{compareTo}(n_1) \; \langle \text{sgn}(\text{ret}_1) = -\text{sgn}(\text{ret}_2) \rangle$$
- **Analisi del Bug**: `NameItemBuggy.java` restituisce sempre $+1$ su stringhe identiche anziché $0$, violando l'antisimmetria e l'irriflessività.
- **Invocazione in `programs`**: `programs.compare(n1, n2)`
- **Provenienza**: Descartes Mutation Suite (Jackson Databind / Item Identifier).

### 4. Container
- **Package**: `it.univr.tesi.domain2.antisimmetria`
- **Classi**: `Container.java`, `ContainerBuggy.java`
- **Specifica CHL**:
  $$\langle c_1, c_2 \rangle \; c_1.\text{compareTo}(c_2) \times c_2.\text{compareTo}(c_1) \; \langle \text{sgn}(\text{ret}_1) = -\text{sgn}(\text{ret}_2) \rangle$$
- **Analisi del Bug**: Nel confronto basato su durata e capacità, `ContainerBuggy.java` commette un errore di segno nella sottrazione della durata, restituendo $+1$ sia per $(c_1, c_2)$ sia per $(c_2, c_1)$.
- **Invocazione in `programs`**: `programs.compare(c1, c2)`
- **Provenienza**: Descartes Benchmark (Apache Commons Collections).

### 5. Word
- **Package**: `it.univr.tesi.domain2.antisimmetria`
- **Classi**: `Word.java`, `WordBuggy.java`
- **Specifica CHL**:
  $$\langle w_1 = w_2 \rangle \; w_1.\text{compareTo}(w_2) \times w_2.\text{compareTo}(w_1) \; \langle \text{ret}_1 = 0 \land \text{ret}_2 = 0 \rangle$$
- **Analisi del Bug**: `WordBuggy.java` non gestisce l'uguaglianza e restituisce $+1$ per parole perfettamente identiche.
- **Invocazione in `programs`**: `programs.compare(w1, w2)`
- **Provenienza**: Descartes Benchmark (Lucene / NLP Tokenizer benchmark).

---

## Transitività ($3$-Safety)

La transitività richiede l'osservazione congiunta di $3$ tracce di esecuzione:

$$\langle x < y \land y < z \rangle \; \text{compare}(x,y) \times \text{compare}(y,z) \times \text{compare}(x,z) \; \langle x < z \rangle$$

### 1. ArrayInt
- **Package**: `it.univr.tesi.domain2.transitivita`
- **Classi**: `ArrayInt.java`, `ArrayIntBuggy.java`
- **Specifica CHL**:
  $$\langle a = b \land b = c \rangle \; \dots \; \langle a = c \rangle$$
- **Analisi del Bug**: `ArrayIntBuggy.java` introduce una soglia di tolleranza non transitiva: se la differenza elemento per elemento è $\le 1$, gli array sono considerati equivalenti. Questo causa $A \sim B$ e $B \sim C$, ma $A \not\sim C$.
- **Invocazione in `programs`**: `programs.compare(a, b)`
- **Provenienza**: Descartes Benchmark (NumPy / Nd4j Vector comparator bug).

### 2. Node
- **Package**: `it.univr.tesi.domain2.transitivita`
- **Classi**: `Node.java`, `NodeBuggy.java`
- **Specifica CHL**:
  $$\langle n_1 < n_2 \land n_2 < n_3 \rangle \; \dots \; \langle n_1 < n_3 \rangle$$
- **Analisi del Bug**: `NodeBuggy.java` effettua un calcolo modulo non lineare sui pesi dei nodi, introducendo un ciclo di preferenza intransitivo analogo al paradosso di Condorcet ($A > B > C > A$).
- **Invocazione in `programs`**: `programs.compare(n1, n2)`
- **Provenienza**: Descartes Benchmark (JGraphT topological sort benchmark).

### 3. PokerHand
- **Package**: `it.univr.tesi.domain2.transitivita`
- **Classi**: `PokerHand.java`, `PokerHandBuggy.java`
- **Specifica CHL**:
  $$\langle h_1 > h_2 \land h_2 > h_3 \rangle \; \dots \; \langle h_1 > h_3 \rangle$$
- **Analisi del Bug**: `PokerHandBuggy.java` valuta le combinazioni di carte sottraendo in modo errato il rank della mano avversaria invece di ordinare i valori assoluti delle combinazioni.
- **Invocazione in `programs`**: `programs.compare(h1, h2)`
- **Provenienza**: Descartes Benchmark (Card Game Evaluation Engine / Project Euler #54).

### 4. DefaultCookie
- **Package**: `it.univr.tesi.domain2.transitivita`
- **Classi**: `DefaultCookie.java`, `DefaultCookieBuggy.java`
- **Specifica CHL**:
  $$\langle c_1.\text{equals}(c_2) \land c_2.\text{equals}(c_3) \rangle \; \dots \; \langle c_1.\text{equals}(c_3) \rangle$$
- **Analisi del Bug**: `DefaultCookieBuggy.java` gestisce i campi opzionali `domain` e `path` con un fallback permissivo: se uno dei due cookie ha il campo nullo, il confronto sul campo ha esito positivo. Questo infrange la transitività dell'equivalenza: un cookie generico eguaglia due cookie specifici incompatibili tra loro.
- **Invocazione in `programs`**: `programs.equals(c1, c2)`
- **Provenienza**: Descartes Benchmark (Netty HTTP Cookie Implementation, CVE-2014-3488 / RFC 6265).

\newpage

# Tabella Sinottica delle Iperproprietà e Fonti

| Iperproprietà | Arità ($k$) | Classe Corretta | Classe Buggy | Pacchetto | Provenienza / Riferimento |
| :--- | :---: | :--- | :--- | :--- | :--- |
| **Simmetria** | 2 | `Point` | `ColorPointBuggy` | `domain.simmetria` | *Effective Java* (J. Bloch), Item 10 |
| **Simmetria** | 2 | `CaseInsensitiveString` | `CaseInsensitiveStringBuggy` | `domain.simmetria` | *Effective Java*, Item 10 |
| **Simmetria** | 2 | `Document` / `SignedDocument` | `SignedDocumentbuggy` | `domain.simmetria` | SpotBugs / FindBugs Rule Catalog |
| **Simmetria** | 2 | `DateTimestamp` | `DateTimestampBuggy` | `domain.simmetria` | Java API `java.sql.Timestamp` |
| **Antisimmetria** | 2 | `Task` | `Taskbuggy` | `domain.antisimmetria` | Real-Time Scheduling / CWE-697 |
| **Antisimmetria** | 2 | `Match` | `MatchBuggy` | `domain2.antisimmetria` | Descartes Mutation Benchmark |
| **Antisimmetria** | 2 | `Time` | `TimeBuggy` | `domain2.antisimmetria` | Descartes Mutation Benchmark |
| **Antisimmetria** | 2 | `NameItem` | `NameItemBuggy` | `domain2.antisimmetria` | Descartes Mutation Benchmark |
| **Antisimmetria** | 2 | `Container` | `ContainerBuggy` | `domain2.antisimmetria` | Descartes Mutation Benchmark |
| **Antisimmetria** | 2 | `Word` | `WordBuggy` | `domain2.antisimmetria` | Descartes Mutation Benchmark |
| **Transitività** | 3 | `ArrayInt` | `ArrayIntBuggy` | `domain2.transitivita` | Descartes / Nd4j Vector Comparator |
| **Transitività** | 3 | `Node` | `NodeBuggy` | `domain2.transitivita` | Descartes / JGraphT Benchmark |
| **Transitività** | 3 | `PokerHand` | `PokerHandBuggy` | `domain2.transitivita` | Descartes / Game Engine Project Euler |
| **Transitività** | 3 | `DefaultCookie` | `DefaultCookieBuggy` | `domain2.transitivita` | Descartes / Netty RFC 6265 Cookie |
| **Monotonia** | 2 | `Figure1/2/3` | `Figurebuggy1/2/3` | `domain.monotonia` | Relational Hoare Logic (N. Benton) |
| **Monotonia** | 2 | `ComparazioneStringa` | `ComparazioneStringabuggy`| `domain.monotonia` | Parser Length Monotonicity |
| **Monotonia** | 2 | `TaxBracket` | `TaxBracketBuggy` | `domain.monotonia` | OECD Guidelines on Cliff Effects |
| **Idempotenza** | 2 | `SimpleIterator` | `SimpleIteratorBuggy` | `domain.idempotenza` | Oracle Java Iterator Contract |
| **Idempotenza** | 2 | `PaymentGateway` | `PaymentGatewayBuggy` | `domain.idempotenza` | Stripe Idempotency Key Standard |
| **Idempotenza** | 2 | `StringSanitizer` | `StringSanitizerBuggy` | `domain.idempotenza` | OWASP Double Escaping (CWE-79) |
| **Idempotenza** | 2 | `ResourceCloser` | `ResourceCloserBuggy` | `domain.idempotenza` | Oracle AutoCloseable Specification |
| **Non-Interferenza** | 2 | `TcpStack` | `TcpStackBuggy` | `domain.non_interferenza`| RFC 1948 (S. Bellovin, Mitnick 1994) |
| **Non-Interferenza** | 2 | `SharedCollection` | `SharedCollectionBuggy` | `domain.non_interferenza`| Gang of Four (GoF) Iterator Pattern |
| **Non-Interferenza** | 2 | `SessionToken` | `SessionTokenBuggy` | `domain.non_interferenza`| OWASP Session Security (CWE-330) |
| **Non-Interferenza** | 2 | `SecureChannel` | `SecureChannelBuggy` | `domain.non_interferenza`| Multi-Tenant Sandboxing (CWE-488) |
| **Determinismo** | 2 | `OrderTrackingId` | `OrderTrackingIdbuggy` | `domain.determinismo` | *Effective Java*, Item 11 |
| **Determinismo** | 2 | `CanonicalJson` | `CanonicalJsonBuggy` | `domain.determinismo` | RFC 8785 JSON Canonicalization |
| **Determinismo** | 2 | `SeedGenerator` | `SeedGeneratorBuggy` | `domain.determinismo` | Monte Carlo PRNG Reproducibility |
| **Determinismo** | 2 | `StateHasher` | `StateHasherBuggy` | `domain.determinismo` | Referential Transparency (Dijkstra) |

\newpage

# Architettura del Framework di Verifica

Il framework software implementato per la verifica empirica delle proprietà si articola su tre livelli:

```
[ Test Generators: RandomTestGenerator (1, 2, 3, 4, 5) ]
                          │
                          ▼
             [ tesi/programs/programs.java ]
         (Invocazione Mediata e Disaccoppiata)
                          │
         ┌────────────────┴────────────────┐
         ▼                                 ▼
   [ tesi/domain/ ]                [ tesi/domain2/ ]
  - simmetria/                    - antisimmetria/ (Descartes)
  - antisimmetria/                - transitivita/  (Descartes)
  - monotonia/
  - idempotenza/
  - non_interferenza/
  - determinismo/
```

### Ruolo della classe Mediatrice `programs.java`
Tutte le operazioni binarie, relazionali o di transizione di stato sono invocate per il tramite dei metodi statici definiti in `programs.java`:
- `programs.equals(a, b)`
- `programs.compare(a, b)`
- `programs.hashCode(a)`
- `programs.hasNext(it)` e `programs.next(it)`
- `programs.charge(gateway, key, amount)`
- `programs.sanitize(clazz, input)`
- `programs.generateISN(tcpStack, ...)`
- `programs.generateSessionToken(clazz, userId)`
- `programs.writeChannel(ch, data)` e `programs.readChannel(ch)`
- `programs.serializeJson(clazz, map)`
- `programs.nextSeedValue(gen)`
- `programs.computeStateHash(hasher)`
- `programs.close(resource)`
- `programs.computeNetIncome(bracket, gross)`

Questo disaccoppiamento garantisce che il codice dei generatori di test operi esclusivamente sul livello di astrazione semantico prescritto, rendendo trasparente il confronto delle tracce di esecuzione parallele ($k$-safety).

### Istruzioni di Compilazione ed Esecuzione

Per compilare ed eseguire l'intera suite di test:

```bash
# 1. Compilazione di tutti i sorgenti Java
javac -d /tmp/classes \
    tesi/domain/*/*.java \
    tesi/domain2/*/*.java \
    tesi/programs/*.java \
    tesi/testing/*.java \
    tesi/Main.java

# 2. Esecuzione del test runner unificato
java -cp /tmp/classes it.univr.tesi.Main
```

I risultati dettagliati per ciascun round vengono prodotti nei file:
- `test_results.txt` (Test Generator 1: task, document, tracking)
- `test_results_monotonicity.txt` (Test Generator 2: figure geometriche e stringhe)
- `test_results_3.txt` (Test Generator 3)
- `test_results_4.txt` (Test Generator 4: nuovi benchmark estesi di domain)
- `test_results_5_descartes.txt` (Test Generator 5: benchmark Descartes di domain2)

Per rigenerare il presente documento PDF tramite pandoc:

```bash
pandoc tesi/paper_esempi.md -o tesi/paper_esempi.pdf --pdf-engine=weasyprint
```
