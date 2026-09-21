---
title: "Verifica di Proprietà di $k$-Safety mediante Cartesian Hoare Logic: Analisi Relazionale di Programmi Java"
subtitle: "Tesi di Laurea"
author: "Candidato: Giovanni Andreotti"
date: "Università degli Studi di Verona - Dipartimento di Informatica"
---

## 1. Introduzione

La verifica formale del software si è tradizionalmente concentrata sull'analisi di **singole tracce di esecuzione**: dato un programma e un input, si verifica che l'output soddisfi una specifica. Tuttavia, esiste una classe fondamentale di proprietà — le **hyperproperties** — che non possono essere caratterizzate osservando una singola esecuzione alla volta.

Le proprietà di **$k$-safety**, introdotte formalmente da Clarkson e Schneider (2008) e successivamente formalizzate attraverso la **Cartesian Hoare Logic (CHL)** da Sousa e Dillig (PLDI 2016), richiedono l'osservazione e la correlazione di $k$ tracce di esecuzione simultanee. Esempi fondamentali includono la simmetria, l'antisimmetria, il determinismo, la monotonia e la non-interferenza (l'indipendenza tra esecuzioni distinte: l'osservazione dell'output di un'esecuzione non deve permettere di dedurre o influenzare l'output di un'altra esecuzione sullo stesso sistema).

Questa tesi presenta un'analisi sistematica di **nove casi di studio** implementati in Java, dimostrando come le proprietà di $k$-safety emergano in tre domini distinti:

1. **Proprietà algebriche OOP** (§4): simmetria di `equals`, determinismo di `hashCode`, antisimmetria di `compareTo`, monotonia dell'area e della struttura gerarchica.
2. **Sicurezza di rete** (§5): non-correlazione degli Initial Sequence Number (ISN) nel protocollo TCP, con riferimento storico all'attacco di Kevin Mitnick (1994) e alla mitigazione RFC 1948.
3. **Strutture dati e iteratori** (§6): idempotenza di `hasNext()` e non-interferenza tra iteratori concorrenti.

La tesi centrale del lavoro è che **l'analisi di una singola traccia di esecuzione non basta**: in ciascuno dei nove casi, una singola esecuzione appare perfettamente corretta, e il difetto emerge esclusivamente dall'osservazione simultanea di $k \ge 2$ tracce.

---

## 2. Fondamenti Teorici

### 2.1 Trace Properties (Clarkson e Schneider, §2.1)

Una **trace property** è un insieme di tracce di esecuzione infinite ammissibili per un sistema. L'insieme di tutte le trace properties è:

$$\text{Prop} \triangleq \mathcal{P}(\Psi^{\text{inf}})$$

dove $\mathcal{P}$ denota il powerset e $\Psi^{\text{inf}}$ è l'insieme di tutte le tracce infinite. Un insieme di tracce $T$ **soddisfa** una trace property $P$, scritto $T \models P$, se e solo se tutte le tracce di $T$ sono contenute in $P$:

$$T \models P \iff T \subseteq P$$

Le trace properties sono sufficienti per esprimere molte politiche di sicurezza classiche — ad esempio, il controllo degli accessi o la garanzia di servizio — ma **non** sono sufficienti per esprimere proprietà che richiedono il confronto tra esecuzioni multiple.

### 2.2 Hyperproperties (Clarkson e Schneider, §2.2)

Una **hyperproperty** è un insieme di insiemi di tracce infinite, ovvero un insieme di trace properties. L'insieme di tutte le hyperproperties è:

$$\textbf{HP} \triangleq \mathcal{P}(\mathcal{P}(\Psi^{\text{inf}})) = \mathcal{P}(\text{Prop})$$

L'interpretazione di una hyperproperty come politica di sicurezza è che essa rappresenta l'insieme dei sistemi ammessi da quella politica. Un insieme di tracce $T$ **soddisfa** una hyperproperty $\textbf{H}$, scritto $T \models \textbf{H}$, se e solo se $T$ appartiene a $\textbf{H}$:

$$T \models \textbf{H} \iff T \in \textbf{H}$$

Si noti la differenza fondamentale rispetto alle trace properties: per le trace properties si verifica $T \subseteq P$ (tutte le tracce devono appartenere a $P$), mentre per le hyperproperties si verifica $T \in \textbf{H}$ (l'intero insieme di tracce deve essere un elemento di $\textbf{H}$). Questa distinzione è ciò che permette alle hyperproperties di esprimere vincoli *tra* tracce e non solo *su* singole tracce.

Data una trace property $P$, esiste un'unica hyperproperty $[P]$ che esprime la stessa politica, detta **lift** di $P$:

$$[P] \triangleq \mathcal{P}(P)$$

### 2.3 Proprietà di $k$-Safety

Una proprietà di **$k$-safety** è una safety hyperproperty la cui violazione può essere testimoniata osservando al più $k$ tracce di esecuzione. Formalmente (Clarkson e Schneider, §3), una hyperproperty $\textbf{S}$ è $k$-safety se:

$$\forall T \in \text{Prop} : T \notin \textbf{S} \implies \left( \exists M \in \text{Obs} : M \le T \wedge |M| \le k \wedge \left( \forall T_0 \in \text{Prop} : M \le T_0 \implies T_0 \notin \textbf{S} \right) \right)$$

dove $M$ è un'**osservazione** (un insieme finito di prefissi finiti di tracce) e $|M| \le k$ esprime il vincolo che bastano al più $k$ tracce per testimoniare la violazione.

**Intuitivamente:** se un sistema $T$ viola la hyperproperty $\textbf{S}$, allora esiste un "cattivo esempio" $M$ composto da al più $k$ tracce tale che *qualsiasi* sistema che contiene quelle stesse $k$ tracce viola anch'esso $\textbf{S}$.

Esempi classici di proprietà di $k$-safety includono:

| Proprietà | $k$ | Specifica CHL |
|---|---|---|
| Determinismo | 2 | $\langle x_1 = x_2 \rangle \ S \ \langle ret_1 = ret_2 \rangle$ |
| Simmetria | 2 | $\langle x_1 = y_2 \wedge y_1 = x_2 \rangle \ S \ \langle ret_1 = ret_2 \rangle$ |
| Antisimmetria | 2 | $\langle \text{true} \rangle \ S \ \langle \text{sgn}(ret_1) = -\text{sgn}(ret_2) \rangle$ |
| Transitività | 3 | $\langle x_1 = x_2 \wedge y_2 = x_3 \rangle \ S \ \langle ret_1 \wedge ret_2 \implies ret_3 \rangle$ |
| Non-interferenza | 2 | $\langle \text{low}_1 = \text{low}_2 \rangle \ S \ \langle ret_1 = ret_2 \rangle$ |

### 2.2 Cartesian Hoare Logic (CHL)

La Cartesian Hoare Logic, introdotta da Sousa e Dillig nell'articolo *"Cartesian Hoare Logic for Verifying k-Safety Properties"* (PLDI 2016), estende la Hoare Logic classica alle proprietà relazionali.

Le triple CHL hanno la forma:

$$\langle \Phi \rangle \ S \ \langle \Psi \rangle$$

dove la precondizione $\Phi$ e la postcondizione $\Psi$ mettono in relazione variabili provenienti da $k$ esecuzioni differenti del programma $S$, indicate con indici da $1$ a $k$.

A differenza della Hoare Logic classica, dove precondizione e postcondizione vincolano lo stato di una singola esecuzione, in CHL esse esprimono **relazioni tra stati di esecuzioni distinte**, permettendo di formalizzare e verificare proprietà che trascendono la singola traccia.

---

## 3. Architettura del Progetto

### 3.1 Struttura del Codice

Il progetto è organizzato in tre package Java:

```
tesi/
├── Main.java                          # Entry point
├── domain/                            # Classi di dominio (corrette e buggy)
│   ├── Document.java, SignedDocument.java, SignedDocumentbuggy.java
│   ├── OrderTrackingId.java, OrderTrackingIdbuggy.java
│   ├── Task.java, Taskbuggy.java
│   ├── Rectangle.java, Square.java
│   ├── Figure1.java ... Figurebuggy3.java
│   ├── ComparazioneStringa.java, ComparazioneStringabuggy.java
│   ├── TcpStack.java, TcpStackBuggy.java
│   ├── SimpleIterator.java, SimpleIteratorBuggy.java
│   └── SharedCollection.java, SharedCollectionBuggy.java
├── programs/
│   └── programs.java                  # Dispatcher polimorfico
└── testing/
    ├── RandomTestGenerator.java       # Test §1–§3
    ├── RandomTestGenerator2.java      # Test §4–§5
    ├── RandomTestGenerator3.java      # Test §6
    └── RandomTestGenerator4.java      # Test §8–§9
```

Per ogni proprietà analizzata, il progetto fornisce una **coppia di classi**: una implementazione **corretta** che soddisfa la proprietà di $k$-safety e una implementazione **buggy** che la viola.

### 3.2 Il Dispatcher Polimorfico: `programs.java`

La classe `programs` funge da **dispatcher polimorfico**, invocando i metodi delle classi di dominio tramite il meccanismo di late binding di Java:

```java
public class programs {
    public static boolean equals(Object o1, Object o2) { return o1.equals(o2); }
    public static int compare(Comparable c1, Comparable c2) { return c1.compareTo(c2); }
    public static int hashcode(Object o) { return o.creaHash(); }
    public static boolean hasNext(Iterator iter) { return iter.hasNext(); }
    public static Object next(Iterator iter) { return iter.next(); }
    public static Iterator createIterator(Iterable collection) { return collection.iterator(); }
}
```

Questo design permette di testare classi corrette e buggy con lo **stesso codice di test**, variando solo il tipo concreto dell'oggetto passato.

### 3.3 Framework di Testing Relazionale

I test relazionali sono implementati nei `RandomTestGenerator`, che per ogni iterazione: (1) generano input casuali, (2) eseguono $k$ invocazioni del programma sotto test, (3) verificano la proprietà relazionale confrontando i risultati delle $k$ esecuzioni, e (4) riportano `[PASS]` o `[FAIL]` con i dettagli della violazione.

---

## 4. Casi di Studio: Proprietà Algebriche OOP

### 4.1 Simmetria di `equals`: `Document` vs `SignedDocument`

**Specifica CHL ($k = 2$):**

$$\langle x_1 = y_2 \wedge y_1 = x_2 \rangle \ \text{equals}(x, y) \ \langle ret_1 = ret_2 \rangle$$

**`SignedDocument` (Corretta):** Gestisce esplicitamente il confronto bidirezionale sia con istanze della propria classe sia con istanze della superclasse `Document`:

```java
if (o instanceof SignedDocument) { ... }
else if (o instanceof Document) {
    return this.content.equals(((Document) o).content);
}
```

Confrontando un `Document d` e un `SignedDocument sd` con lo stesso contenuto: `d.equals(sd)` → `true` e `sd.equals(d)` → `true`. La proprietà è **rispettata** (`[PASS] Symmetric`).

**`SignedDocumentbuggy` (Buggy):** Esegue una guardia restrittiva `if (!(o instanceof SignedDocumentbuggy)) return false`. Risultato: `d.equals(sdb)` → `true` (poiché `sdb instanceof Document` è vero), ma `sdb.equals(d)` → `false` (poiché `d instanceof SignedDocumentbuggy` è falso). La simmetria è **violata** (`[FAIL] non simmetria`).

---

### 4.2 Determinismo di `hashCode`: `OrderTrackingId`

**Specifica CHL ($k = 2$):**

$$\langle x_1 = x_2 \rangle \ \text{hashCode}(x) \ \langle ret_1 = ret_2 \rangle$$

**`OrderTrackingId` (Fallisce il Test):** Definisce `creaHash()` ma **non fa l'override di `hashCode()`** pur avendo ridefinito `equals()`. Due oggetti logicamente equivalenti ereditano l'`hashCode()` di `Object` basato sull'identità allocativa, producendo hash diversi. Il determinismo è **violato** (`[FAIL] non deterministic!`).

**`OrderTrackingIdbuggy` (Passa il Test):** Fa l'override di `hashCode()` restituendo costantemente `0` (campo `valore` sempre `null`). Il test passa (`[PASS] deterministic`), ma la classe nasconde due bug gravi: (1) `equals` ignora lo `storeid`, e (2) l'`hashCode` dipende da stato mutabile.

**Nota sul bytecode:** L'analisi tramite `javap` rivela che `programs.hashcode()` è stato compilato invocando `Object.hashCode()` anziché `creaHash()`, evidenziando una discrepanza tra codice sorgente e bytecode.

---

### 4.3 Antisimmetria di `compareTo`: `Task`

**Specifica CHL ($k = 2$):**

$$\langle \text{true} \rangle \ \text{compare}(x, y) \ \langle \text{sgn}(ret_1) = -\text{sgn}(ret_2) \rangle$$

**`Task` (Corretta):** Ordina prima le emergenze, poi per ID numerico. Conforme alla simmetria dei segni (`[PASS]`).

**`Taskbuggy` (Passa il Test, ma è errata):** La logica si riduce sempre a `Integer.compare(this.id, t.id)`, ignorando completamente `isEmergency`. Poiché `Integer.compare` induce un ordine totale perfetto, l'antisimmetria è **formalmente rispettata** (`[PASS]`), ma la classe **viola la specifica funzionale**: lo stato di emergenza viene completamente ignorato nella prioritizzazione.

Questo caso dimostra che un programma può soddisfare tutti i vincoli relazionali formali pur essendo completamente errato sul piano dei requisiti di business.

---

### 4.4 Monotonia dell'Area e LSP: `Rectangle` vs `Square`

**Specifica CHL ($k = 2$):**

$$\langle \text{width}_1 \le \text{width}_2 \wedge \text{height}_1 \le \text{height}_2 \rangle \ S \ \langle \text{area}_1 \le \text{area}_2 \rangle$$

**`Rectangle` (Corretto):** Dimensioni indipendenti, monotonia **rispettata** (`[PASS]`).

**`Square` (Buggy per LSP):** Impone `width == height`. Con $R_1 = \text{Rectangle}(10, 30)$ (area 300) e $R_2 = \text{Square}(11)$ (area 121): nonostante la larghezza maggiore ($11 > 10$), l'area decresce ($121 < 300$) per il vincolo implicito sull'altezza. Violazione classica del **Principio di Sostituzione di Liskov** (`[FAIL] Area decreased despite larger input!`).

---

### 4.5 Monotonia Strutturale: La Gerarchia `Figure`

**Specifica CHL ($k = 2$):**

$$\langle A \le_{\text{subclass}} B \rangle \ \text{countPublicMethods}() \ \langle \text{count}(A) \le \text{count}(B) \rangle$$

**Gerarchia Corretta (`Figure1` → `Figure2` → `Figure3`):** Ogni livello aggiunge un metodo ($1 \le 2 \le 3$). Monotonia **rispettata** (`[PASS]`).

**Gerarchia Buggy (`Figurebuggy1` → `Figurebuggy2` → `Figurebuggy3`):** `Figurebuggy1` introduce 5 metodi statici e 3 d'istanza (totale 8). Le sottoclassi fanno solo override senza aggiungere metodi ($8 \le 8 \le 8$). La monotonia è **formalmente rispettata** (`[PASS]`), ma evidenzia un limite dei test quantitativi: la classe derivata non estende realmente l'interfaccia comportamentale.

---

### 4.6 Monotonia della Distanza e Information Loss: `ComparazioneStringa`

**Specifica CHL ($k = 3$):**

$$\langle \text{len}(s_1) < \text{len}(s_2) < \text{len}(s_3) \rangle \ \text{compare} \ \langle \text{dist}(s_3, s_2) \ge \text{dist}(s_2, s_1) \rangle$$

Questo test rivela un paradosso di **Assertion Masking**. L'ipotesi $\text{dist}(s_3, s_2) \ge \text{dist}(s_2, s_1)$ non è matematicamente garantita per valori casuali (es. lunghezze $10 < 20 < 24$: $\text{dist}(24,20) = 4 < 10 = \text{dist}(20,10)$).

**`ComparazioneStringabuggy` (Calcolo esatto, ma Fallisce):** Calcola `this.valore.length() - other.valore.length()`. Preserva la metrica esatta, ma incappa nell'ipotesi fallace → `[FAIL]` ingiusto.

**`ComparazioneStringa` (Normalizzazione, ma Passa):** Restituisce solo il segno tramite `Integer.compare()`. Tutte le distanze diventano 1, e $1 \ge 1$ è sempre vero → `[PASS]` spurio. Classico **Assertion Masking**: la perdita di precisione metrica nasconde la variabilità reale.

## 5. Caso di Studio: Sicurezza di Rete

La sicurezza di un sistema complesso è una sfida continua e in evoluzione, basata sul tentativo di proteggere le risorse dalle minacce in un panorama intrinsecamente asimmetrico: mentre a un attaccante basta sfruttare una singola vulnerabilità, gli amministratori devono prevederle ed eliminarle tutte. La sicurezza informatica si fonda sulla definizione di **politiche** (che stabiliscono cosa è permesso e cosa no) e sull'implementazione di **meccanismi** (strumenti e procedure per prevenire, scoprire o recuperare da un attacco), seguendo principi di progettazione fondamentali come la semplicità dei meccanismi, il fail-safe default, la progettazione aperta e la separazione dei privilegi.

Questo capitolo estende l'analisi dal dominio applicativo a quello della **sicurezza di rete**, dimostrando come le proprietà di $k$-safety si applichino ai protocolli di comunicazione. Il caso dell'ISN TCP tocca direttamente i pilastri fondamentali della sicurezza informatica (la triade CIA). In particolare, la predicibilità dell'ISN rompe proprio la **Riservatezza** (o Confidenzialità) del dato, causando un leakage di informazioni intime sullo stato del protocollo che permette a terzi di inferire e dirottare la comunicazione, e mina l'**Integrità** (Integrity), poiché l'attaccante può iniettare pacchetti falsificati nella connessione in corso.

### 5.1 Information Leakage nell'ISN di TCP

#### Contesto Storico

La vulnerabilità storica degli stack TCP/IP derivava dal fatto che l'**Initial Sequence Number (ISN)** — il numero di sequenza iniziale scambiato durante il 3-way handshake — veniva calcolato in base a un **timer incrementale fisso** o tramite passaggi completamente **deterministici**.

Questo difetto fu sfruttato il **25 dicembre 1994**, quando Kevin Mitnick utilizzò un *TCP Sequence Number Prediction Attack* combinato con *IP Spoofing* per compromettere il sistema di Tsutomu Shimomura. La mitigazione fu formalizzata da **Steve Bellovin** nell'**RFC 1948** (1996), *"Defending Against Sequence Number Attacks"*.

#### Specifica Formale in CHL ($k = 2$)

$$\langle \text{connessioni\_distinte}(x_1, x_2) \rangle \ \text{TCP\_Init}() \ \langle \text{ISN}_1 \neq \text{funzione\_prevedibile}(\text{ISN}_2) \rangle$$

Più formalmente:

$$\langle \text{conn}_1 \neq \text{conn}_2 \rangle \ \text{generateISN}(\text{conn}) \ \langle \neg \exists f_{\text{predicibile}} : \text{ISN}_1 = f_{\text{predicibile}}(\text{ISN}_2) \rangle$$

#### Analisi: `TcpStackBuggy` (Vulnerabile)

Nelle prime implementazioni (es. 4.2BSD), l'ISN cresceva linearmente: +128.000/secondo e +64.000/connessione.

```java
public class TcpStackBuggy {
    private long globalCounter = 0;
    private static final long INCREMENT = 64000;

    public long generateISN(String srcIP, int srcPort, String dstIP, int dstPort) {
        globalCounter += INCREMENT;
        return globalCounter;  // Parametri di connessione IGNORATI
    }

    public long predictNextISN(long observedISN) {
        return observedISN + INCREMENT;
    }
}
```

**Scenario di attacco ($k = 2$):** Eve osserva $\text{ISN}_1 = 64000$ in una sessione legittima, calcola $\text{ISN}_2 = 128000$, e inietta un pacchetto con IP spoofato di Alice. La correlazione $\text{ISN}_2 = \text{ISN}_1 + 64000$ è triviale: proprietà di 2-safety **violata**.

#### Analisi: `TcpStack` (Corretta, conforme RFC 1948)

```java
public class TcpStack {
    private final String secretKey;

    public long generateISN(String srcIP, int srcPort, String dstIP, int dstPort) {
        MessageDigest md = MessageDigest.getInstance("MD5");
        String input = srcIP + srcPort + dstIP + dstPort + secretKey;
        byte[] hash = md.digest(input.getBytes());
        return ByteBuffer.wrap(hash, 0, 4).getInt() & 0xFFFFFFFFL;
    }
}
```

La funzione crittografica MD5 con chiave segreta garantisce che $\text{ISN}_1$ e $\text{ISN}_2$ appaiano **matematicamente indipendenti e scorrelati**. Proprietà di 2-safety **rispettata**.

#### Classificazione come Hyperproperty

Nella tassonomia di Clarkson e Schneider (2008), la non-correlazione degli ISN è una **2-safety hyperproperty**: (1) una singola sessione TCP non contiene informazione sufficiente per determinare la vulnerabilità, (2) due sessioni sono necessarie e sufficienti per rivelare la correlazione lineare, (3) la proprietà non è prefix-closed rispetto alle singole tracce.

---

## 6. Casi di Studio: Hyperproperties negli Iteratori

### 6.1 Idempotenza di `hasNext()`

#### Specifica Formale in CHL ($k = 2$)

$$\langle \text{stato}_1 = \text{stato}_2 \rangle \ \text{hasNext}() \ \langle ret_1 = ret_2 \wedge \text{stato}_1' = \text{stato}_2' \rangle$$

#### `SimpleIterator` (Corretta)

```java
public boolean hasNext() {
    return cursor < data.length;  // Nessun side-effect: funzione pura
}
```

Esempio: `hasNext()` → `true` (cursor=0), `hasNext()` → `true` (cursor=0), `next()` → `data[0]` ✓. Idempotenza **rispettata** (`[PASS]`).

#### `SimpleIteratorBuggy` (Buggy)

```java
public boolean hasNext() {
    if (cursor < data.length) {
        cursor++;  // BUG: side-effect!
        return true;
    }
    return false;
}
```

Esempio (data=[10,20,30]): `hasNext()` → `true` (cursor: 0→1), `hasNext()` → `true` (cursor: 1→2), `next()` → `data[1]`=20 ✗ (atteso `data[0]`=10). L'elemento `data[0]` è stato **saltato**. Idempotenza **violata** (`[FAIL] Element skipped!`).

**Significato:** Il valore di ritorno di `hasNext()` è identico in entrambe le chiamate (`true` == `true`). Se il test verificasse solo il valore di ritorno, il bug passerebbe inosservato. Il difetto è nello **stato nascosto**: è la relazione tra lo stato prima e dopo la chiamata a rivelare il bug — un caso puro di hyperproperty.

---

### 6.2 Non-Interferenza tra Iteratori

#### Specifica Formale in CHL ($k = 2$)

$$\langle \text{coll}_1 = \text{coll}_2 \rangle \ \text{createIterator}().\text{next}() \ \langle ret_1 = ret_2 \rangle$$

Questa proprietà è strutturalmente **identica** al caso ISN TCP (§5.1): due "sessioni" (iteratori) sulla stessa "risorsa" (collezione) devono operare in modo scorrelato.

#### `SharedCollection` (Corretta)

Ogni `iterator()` crea un iteratore con cursore locale indipendente. Due iteratori non si influenzano: `iter1.next()` → 10, `iter2.next()` → 10 ✓. Non-interferenza **rispettata** (`[PASS]`).

#### `SharedCollectionBuggy` (Buggy)

```java
public class SharedCollectionBuggy implements Iterable<Integer> {
    private int globalCursor = 0;  // Condiviso tra TUTTI gli iteratori

    public Iterator<Integer> iterator() {
        return new Iterator<Integer>() {
            public Integer next() { return data[globalCursor++]; }
        };
    }
}
```

`iter1.next()` → 10 (globalCursor: 0→1), `iter2.next()` → 20 ✗ (globalCursor: 1→2). Non-interferenza **violata** (`[FAIL] State leaked between iterators!`).

#### Analogia con ISN TCP

| Componente | `TcpStackBuggy` (§5.1) | `SharedCollectionBuggy` (§6.2) |
|---|---|---|
| Stato condiviso | `globalCounter` | `globalCursor` |
| Entità indipendenti | Connessioni TCP | Iteratori |
| Effetto del bug | ISN predicibile | Elementi saltati |
| Correlazione | $\text{ISN}_2 = \text{ISN}_1 + \Delta$ | $\text{elem}_2 = \text{data}[\text{pos}_1 + 1]$ |
| Proprietà violata | Non-correlazione (2-safety) | Non-interferenza (2-safety) |

---

## 7. Analisi Comparativa

### Tabella Riepilogativa Completa

| § | Caso di Studio | $k$ | Proprietà CHL | Singola Traccia | Multi-Traccia ($k \ge 2$) |
|---|---|---|---|---|---|
| 4.1 | `SignedDocumentbuggy` | 2 | Simmetria di `equals` | `equals` restituisce un booleano valido | La direzione del confronto altera il risultato |
| 4.2 | `OrderTrackingId` | 2 | Determinismo di `hashCode` | `hashCode` restituisce un intero valido | Due oggetti uguali producono hash diversi |
| 4.3 | `Taskbuggy` | 2 | Antisimmetria di `compareTo` | Il comparatore ordina correttamente | La priorità di emergenza viene ignorata |
| 4.4 | `Square` | 2 | Monotonia dell'area | L'area è calcolata correttamente | L'area decresce nonostante input maggiori |
| 4.5 | `Figurebuggy` | 2 | Monotonia strutturale | La classe funziona correttamente | La gerarchia non estende l'interfaccia |
| 4.6 | `ComparazioneStringa` | 3 | Monotonia della distanza | Il confronto restituisce un valore valido | L'informazione metrica viene mascherata |
| 5.1 | `TcpStackBuggy` | 2 | Non-correlazione ISN | Il pacchetto TCP è valido | L'ISN è predicibile tra sessioni |
| 6.1 | `SimpleIteratorBuggy` | 2 | Idempotenza di `hasNext()` | `hasNext()` restituisce un booleano valido | Lo stato interno cambia, elementi saltati |
| 6.2 | `SharedCollectionBuggy` | 2 | Non-interferenza tra iteratori | Un singolo iteratore funziona | Leakage di stato tra iteratori |

### Pattern Trasversali

L'analisi dei nove casi rivela tre pattern ricorrenti:

1. **Correttezza locale, scorrettezza relazionale:** In ogni caso, una singola esecuzione appare corretta. Il difetto emerge solo dal confronto tra $k$ esecuzioni.

2. **Lo stato mutabile globale come anti-pattern:** I casi §5.1 e §6.2 convergono sulla stessa causa radice: uno stato mutabile condiviso (`globalCounter`, `globalCursor`) che introduce correlazione tra entità che dovrebbero essere indipendenti.

3. **Test che mentono:** I casi §4.3 (`Taskbuggy` passa il test), §4.5 (la gerarchia buggy passa il test di monotonia) e §4.6 (l'Assertion Masking) dimostrano che il superamento di un test relazionale non garantisce la correttezza funzionale.

---

## 8. Conclusioni

Lo studio sistematico dei nove casi di studio presentati in questa tesi permette di trarre le seguenti conclusioni:

1. **Il Contratto di Equivalenza in Java:** Quando si ridefinisce `equals`, fare l'override coerente di `hashCode` non è solo una raccomandazione stilistica, ma un requisito fondamentale per la proprietà relazionale di **Determinismo** (§4.2).

2. **I Limiti dei Test Puramente Algebrici:** Un programma può soddisfare tutti i vincoli relazionali formali pur essendo completamente errato sul piano dei requisiti di business (§4.3).

3. **Il Pericolo della Perdita di Informazione nei Test:** Normalizzare l'output di funzioni ricche in valori discreti maschera la perdita di informazione e rende i test ciechi a violazioni reali (§4.6).

4. **Le Hyperproperties trascendono il dominio applicativo:** Le proprietà di $k$-safety non sono limitate a vincoli algebrici su classi Java, ma si estendono alla **sicurezza dei protocolli di rete** (§5.1), alla **crittografia** e alla **privacy dei dati**.

5. **Il Ruolo della Crittografia come Garanzia di $k$-Safety:** L'introduzione di funzioni crittografiche (RFC 1948) per la generazione degli ISN è formalmente equivalente a trasformare una proprietà di 2-safety violata in una soddisfatta (§5.1).

6. **L'Idempotenza come Hyperproperty Nascosta:** Anche operazioni apparentemente "di sola lettura" come `hasNext()` possono violare proprietà di $k$-safety se contengono side-effect nascosti (§6.1).

7. **Lo Stato Globale come Anti-Pattern per le Hyperproperties:** Lo stato mutabile globale introduce correlazione tra entità indipendenti, rilevabile solo attraverso l'osservazione simultanea di $k \ge 2$ tracce (§5.1, §6.2).

8. **Universalità delle Hyperproperties:** La progressione dei casi di studio — proprietà algebriche OOP (§4) → sicurezza di rete (§5) → strutture dati (§6) — dimostra che le proprietà di $k$-safety rappresentano una classe universale di requisiti software che attraversa tutti i livelli di astrazione.

9. **Dalla Teoria alla Pratica:** Il caso dell'ISN TCP non è un esercizio accademico: la violazione di questa proprietà di 2-safety ha permesso l'attacco di Mitnick (1994), dimostrando le conseguenze reali e tangibili della mancata verifica delle hyperproperties nei sistemi software.

---

## 9. Bibliografia

1. Sousa, M., Dillig, I. *"Cartesian Hoare Logic for Verifying k-Safety Properties."* PLDI 2016.
2. Clarkson, M. R., Schneider, F. B. *"Hyperproperties."* Journal of Computer Security, 18(6), 2010. (Versione preliminare: CSF 2008.)
3. Bellovin, S. *"Defending Against Sequence Number Attacks."* RFC 1948, maggio 1996.
4. Liskov, B. H., Wing, J. M. *"A Behavioral Notion of Subtyping."* ACM Transactions on Programming Languages and Systems, 16(6), 1994.
5. Bloch, J. *"Effective Java."* 3rd Edition, Addison-Wesley, 2018. (Item 11: Always override hashCode when you override equals.)
