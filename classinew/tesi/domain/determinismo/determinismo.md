---
title: "Studio Dettagliato dei Benchmark di Determinismo (2-Safety)"
subtitle: "Analisi Riga per Riga del Codice, Formalizzazione Relazionale e Confronto tra Versioni Corrette e Buggy"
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

# Introduzione al Determinismo nelle Iperproprietà

In informatica teorica e nella verifica formale dei programmi, una proprietà è detta **relazionale** quando mette in relazione più esecuzioni dello stesso programma. 

Il **Determinismo** appartiene alla classe delle **iperproprietà di 2-safety** (Clarkson e Schneider, 2008). Mentre la correttezza classica ($1$-safety) controlla se una singola computazione termina senza errori, il determinismo assicura che **due computazioni parallele che partono da ingressi semanticamente equivalenti producano esattamente gli stessi risultati e gli stessi effetti collaterali**, senza subire alterazioni da fattori spuri come:
- l'ordine interno di memorizzazione delle tabelle hash;
- il clock o i nanosecondi del sistema operativo (`System.nanoTime()`);
- la mutazione di variabili di stato interne e contatori non puri;
- valori casuali o non inizializzati.

In **Logica di Hoare Cartesiana (CHL)** (Sousa e Dillig, 2016), il determinismo per una funzione o un programma $\mathcal{C}$ si esprime con il giudizio 2-relazionale:

$$\langle x_1 = x_2 \rangle \; \mathcal{C}_1 \times \mathcal{C}_2 \; \langle \text{out}_1 = \text{out}_2 \rangle$$

* **Precondizione 2-relazionale $\phi$**: $\langle x_1 = x_2 \rangle$ stabilisce che i due ingressi sulle due tracce $1$ e $2$ contengono gli stessi dati.
* **Corpo $\mathcal{C}_1 \times \mathcal{C}_2$**: il programma viene eseguito simultaneamente su entrambe le tracce.
* **Postcondizione 2-relazionale $\psi$**: $\langle \text{out}_1 = \text{out}_2 \rangle$ richiede che le due uscite siano identiche.

Se esiste anche un solo scenario in cui due ingressi equivalenti generano due uscite distinte ($\text{out}_1 \ne \text{out}_2$), la proprietà di determinismo è violata.

\newpage

# Indice degli Esempi in `determinismo/`

Nel repository della tesi, il pacchetto `it.univr.tesi.domain.determinismo` include 4 coppie di programmi di studio (per un totale di 8 classi):

1. **`CanonicalJson` vs `CanonicalJsonBuggy`**: serializzazione deterministica canonica di strutture a mappa per contesti crittografici e firme digitali (RFC 8785).
2. **`SeedGenerator` vs `SeedGeneratorBuggy`**: generazione di sequenze numeriche pseudo-casuali riproducibili a partire da un seed, contro l'iniezione di rumore temporale.
3. **`StateHasher` vs `StateHasherBuggy`**: calcolo di un hash puro dello stato immutabile di un'entità, contro l'uso di contatori interni mutabili.
4. **`OrderTrackingId` vs `OrderTrackingIdbuggy`**: calcolo deterministico dell'hash e rispetto del contratto di uguaglianza per codici di tracciamento ordine.

---

# Esempio 1: `CanonicalJson` vs `CanonicalJsonBuggy`

## Contesto e Rilevanza Pratica
Nel formato JSON standard, l'ordine delle chiavi all'interno di un oggetto non è formalmente vincolante: per le specifiche JSON, `{"a":1, "b":2}` e `{"b":2, "a":1}` rappresentano lo stesso oggetto logico. Tuttavia, se questo testo deve essere firmato digitalmente o memorizzato in una blockchain (es. standard RFC 8785 *JSON Canonicalization Scheme*), una variazione nell'ordine dei caratteri cambia completamente l'hash crittografico (SHA-256), facendo fallire la verifica di autenticità. Il determinismo della serializzazione è dunque fondamentale.

---

## Classe Corretta: `CanonicalJson.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.determinismo;

import java.util.Map;
import java.util.TreeMap;

public class CanonicalJson {

    public static String serialize(Map<String, String> data) {
        if (data == null)
            return "{}";
        // Ordina le chiavi alfabeticamente in modo canonico e deterministico
        TreeMap<String, String> sorted = new TreeMap<>(data);
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            if (!first)
                sb.append(",");
            sb.append("\"").append(e.getKey()).append("\":\"").append(e.getValue()).append("\"");
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}
```

### Spiegazione Riga per Riga

- **Riga 1**: `package it.univr.tesi.domain.determinismo;`  
  Definisce il package di appartenenza all'interno del modulo `domain`.
- **Righe 3–4**: `import java.util.Map; import java.util.TreeMap;`  
  Importa l'interfaccia `Map` e la classe `TreeMap`, una struttura dati ad albero rosso-nero che memorizza le chiavi ordinate.
- **Riga 6**: `public class CanonicalJson {`  
  Dichiara la classe pubblica del serializzatore canonico.
- **Riga 8**: `public static String serialize(Map<String, String> data) {`  
  Dichiara il metodo statico principale, che riceve una mappa di chiavi e valori stringa e restituisce il JSON serializzato.
- **Righe 9–10**: `if (data == null) return "{}";`  
  Controllo di guardia (defensivo): se la mappa in ingresso è `null`, restituisce immediatamente un JSON vuoto per evitare `NullPointerException`.
- **Riga 12**: `TreeMap<String, String> sorted = new TreeMap<>(data);`  
  **Riga cruciale per il Determinismo**: copia tutti gli elementi della mappa in un nuovo `TreeMap`. `TreeMap` ordina automaticamente tutte le chiavi secondo il loro ordine naturale alfabetico crescente (ad esempio `"a"` prima di `"b"`, `"b"` prima di `"z"`), azzerando qualsiasi differenza nell'ordine di inserimento originale.
- **Riga 13**: `StringBuilder sb = new StringBuilder("{");`  
  Inizializza un costruttore di stringhe con la parentesi graffa iniziale `{`, che apre l'oggetto JSON.
- **Riga 14**: `boolean first = true;`  
  Inizializza una variabile sentinella booleana `first` a `true`, che serve a determinare quando aggiungere la virgola `,` di separazione tra i campi.
- **Riga 15**: `for (Map.Entry<String, String> e : sorted.entrySet()) {`  
  Ciclo `for-each` che scorre l'insieme di tutte le coppie chiave-valore (`Entry`) presenti nel `TreeMap` precedentemente ordinato.
- **Righe 16–17**: `if (!first) sb.append(",");`  
  Se non stiamo elaborando il primo elemento della mappa (`!first`), inserisce la virgola prima del campo successivo.
- **Riga 18**: `sb.append("\"").append(e.getKey()).append("\":\"").append(e.getValue()).append("\"");`  
  Costruisce la sintassi JSON `"chiave":"valore"`. L'uso di `\"` effettua l'escape delle virgolette doppie per includerle nel testo.
- **Riga 19**: `first = false;`  
  Imposta `first` a `false`, segnalando che il primo elemento è stato scritto.
- **Riga 21**: `sb.append("}");`  
  Aggiunge la parentesi graffa finale `}` che chiude l'oggetto JSON.
- **Riga 22**: `return sb.toString();`  
  Converte lo `StringBuilder` in una `String` immutabile e la restituisce al chiamante.

---

## Classe Buggy: `CanonicalJsonBuggy.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.determinismo;

import java.util.Map;

public class CanonicalJsonBuggy {

    public static String serialize(Map<String, String> data) {
        if (data == null) return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        // BUG: Itera direttamente sulla mappa senza garantire ordine canonico
        for (Map.Entry<String, String> e : data.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(e.getKey()).append("\":\"").append(e.getValue()).append("\"");
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}
```

### Spiegazione Riga per Riga e Punto di Rottura

- **Righe 1–8**: simili alla versione corretta, dichiarano la classe e il controllo per mappa nulla.
- **Riga 12**: `for (Map.Entry<String, String> e : data.entrySet()) {`  
  **IL BUG**: il metodo itera direttamente sulla mappa `data` ricevuta come parametro, **senza effettuare alcun riordino**. 
  In Java, se il chiamante passa una `LinkedHashMap` o una `HashMap`, l'iterazione avviene nell'ordine di inserimento o nell'ordine interno dei bucket hash.
- **Righe 13–18**: serializzano i campi nell'ordine casuale/accidentale con cui vengono restituiti dalla mappa.

### Dimostrazione della Violazione di 2-Safety

Consideriamo due tracce di esecuzione parallele con due mappe `map1` e `map2`:
- In `map1` inseriamo prima la chiave `"utente"` poi `"ruolo"`.
- In `map2` inseriamo prima la chiave `"ruolo"` poi `"utente"`.

Poiché entrambe le mappe contengono le stesse chiavi e gli stessi valori, in Java vale:
$$\text{map}_1.\text{equals}(\text{map}_2) = \text{true}$$

Tuttavia, `CanonicalJsonBuggy` produce:
- Traccia 1: `{"utente":"Alice","ruolo":"Admin"}`
- Traccia 2: `{"ruolo":"Admin","utente":"Alice"}`

$$\text{out}_1 \ne \text{out}_2 \implies \text{Violazione del Determinismo}$$

\newpage

# Esempio 2: `SeedGenerator` vs `SeedGeneratorBuggy`

## Contesto e Rilevanza Pratica
I generatori di numeri pseudo-casuali (PRNG come `java.util.Random` basato su Linear Congruential Generator) sono algoritmi puramente matematici e deterministici: inizializzati con il medesimo valore di `seed` a 64 bit, producono la **stessa identica sequenza infinita di numeri**. Questa proprietà è indispensabile per la riproducibilità di simulazioni Monte Carlo, test di regressione e motori di giochi.

---

## Classe Corretta: `SeedGenerator.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.determinismo;

import java.util.Random;

public class SeedGenerator {

    private final Random random;

    public SeedGenerator(long seed) {
        this.random = new Random(seed);
    }

    public int nextValue() {
        return random.nextInt(1000);
    }
}
```

### Spiegazione Riga per Riga

- **Riga 1**: `package it.univr.tesi.domain.determinismo;`  
  Package di appartenenza.
- **Riga 3**: `import java.util.Random;`  
  Importa la classe Java per la generazione di numeri pseudo-casuali deterministici.
- **Riga 5**: `public class SeedGenerator {`  
  Dichiara la classe `SeedGenerator`.
- **Riga 7**: `private final Random random;`  
  Campo privato e immutabile (`final`) che conserva l'istanza del generatore PRNG.
- **Riga 9**: `public SeedGenerator(long seed) {`  
  Costruttore che riceve il parametro intero `seed` (il seme iniziale).
- **Riga 10**: `this.random = new Random(seed);`  
  Inizializza `Random` impostando esclusivamente il `seed` specificato. In questo modo lo stato interno iniziale è una funzione matematica deterministica dipendente unicamente dal valore del parametro.
- **Riga 13**: `public int nextValue() {`  
  Metodo che genera il prossimo numero intero della sequenza.
- **Riga 14**: `return random.nextInt(1000);`  
  Avanza lo stato interno del PRNG e restituisce un numero compreso tra $0$ e $999$. Due istanze create con lo stesso seed restituiranno esattamente lo stesso valore alla prima, seconda, ennesima chiamata.

---

## Classe Buggy: `SeedGeneratorBuggy.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.determinismo;

import java.util.Random;

public class SeedGeneratorBuggy {

    private final Random random;

    public SeedGeneratorBuggy(long seed) {
        // BUG: Inietta rumore temporale rompendo il determinismo del seed
        this.random = new Random(seed ^ System.nanoTime());
    }

    public int nextValue() {
        return random.nextInt(1000);
    }
}
```

### Spiegazione Riga per Riga e Punto di Rottura

- **Righe 1–8**: identiche alla versione corretta.
- **Riga 9**: `public SeedGeneratorBuggy(long seed) {`  
  Costruttore.
- **Riga 11**: `this.random = new Random(seed ^ System.nanoTime());`  
  **IL BUG**: anziché usare solo il `seed`, il codice applica l'operatore XOR (`^`) con `System.nanoTime()`, che restituisce i nanosecondi correnti della CPU del computer. 
  Poiché due istanze vengono necessariamente create in istanti di tempo fisicamente distinti (anche se separati da pochi nanosecondi), il valore di `System.nanoTime()` differirà, generando due semi effettivi totalmente diversi.
- **Riga 14**: `return random.nextInt(1000);`  
  Restituisce numeri non riproducibili e slegati dal seed di partenza.

### Dimostrazione della Violazione di 2-Safety

Siano due esecuzioni avviate con lo stesso identico seed iniziale $\text{seed}_1 = \text{seed}_2 = 12345L$:
- Traccia 1 crea `gen1 = new SeedGeneratorBuggy(12345L)` al nanosecondo $t_1$.
- Traccia 2 crea `gen2 = new SeedGeneratorBuggy(12345L)` al nanosecondo $t_2 \ne t_1$.

Quando viene invocato `nextValue()`:
$$\text{gen1.nextValue()} \ne \text{gen2.nextValue()} \implies \text{Violazione del Determinismo}$$

\newpage

# Esempio 3: `StateHasher` vs `StateHasherBuggy`

## Contesto e Rilevanza Pratica
In architetture software basate su microservizi, caching o motori di memoization funzionale, il calcolo dell'hash di uno stato o di un messaggio deve essere una **funzione pura**: dati i valori dei campi di stato, il valore restituito deve essere costante nel tempo e referenzialmente trasparente. Se il metodo di hash modifica o consulta variabili di istanza mutabili (come contatori di chiamate), la proprietà di determinismo collassa.

---

## Classe Corretta: `StateHasher.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.determinismo;

import java.util.Objects;

public class StateHasher {

    public final String entityId;
    public final long version;

    public StateHasher(String entityId, long version) {
        this.entityId = entityId;
        this.version = version;
    }

    public int computeHash() {
        return Objects.hash(entityId, version);
    }
}
```

### Spiegazione Riga per Riga

- **Riga 1**: `package it.univr.tesi.domain.determinismo;`  
  Dichiarazione del package.
- **Riga 3**: `import java.util.Objects;`  
  Importa la classe di utilità `Objects` per il calcolo sicuro e canonico degli hashcode su tuple di parametri.
- **Riga 5**: `public class StateHasher {`  
  Dichiarazione della classe `StateHasher`.
- **Righe 7–8**: `public final String entityId; public final long version;`  
  Campi pubblici e immutabili (`final`) che rappresentano lo stato invariante dell'entità (un identificativo alfanumerico e un numero di versione progressivo).
- **Righe 10–13**: `public StateHasher(String entityId, long version) { ... }`  
  Costruttore che assegna i valori dei campi immutabili.
- **Riga 15**: `public int computeHash() {`  
  Metodo che calcola l'hashcode dello stato.
- **Riga 16**: `return Objects.hash(entityId, version);`  
  Calcola e restituisce l'hash deterministico combinando unicamente i campi immutabili `entityId` e `version`. Poiché non vi sono variabili mutabili né effetti collaterali, questo metodo è una **funzione matematica pura**:
  $$\forall s. \; \text{computeHash}(s) = \text{computeHash}(s)$$

---

## Classe Buggy: `StateHasherBuggy.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.determinismo;

import java.util.Objects;

public class StateHasherBuggy {

    public final String entityId;
    public final long version;
    private int callCounter = 0;

    public StateHasherBuggy(String entityId, long version) {
        this.entityId = entityId;
        this.version = version;
    }

    public int computeHash() {
        // BUG: Inietta uno stato interno mutabile nel calcolo dell'hash
        callCounter++;
        return Objects.hash(entityId, version, callCounter);
    }
}
```

### Spiegazione Riga per Riga e Punto di Rottura

- **Riga 7**: `private int callCounter = 0;`  
  Variabile di stato interna e **mutabile** (un contatore di invocazioni inizializzato a zero).
- **Righe 14–17**: `public int computeHash() {`  
  **IL BUG**:
  - `callCounter++;` incrementa la variabile mutabile ad ogni chiamata;
  - `return Objects.hash(entityId, version, callCounter);` include il valore del contatore nel digest finale dell'hash.

### Dimostrazione della Violazione di 2-Safety

Se eseguiamo due volte consecutive il metodo sulla stessa istanza o su due istanze con gli stessi parametri (`entityId = "ORDER_1", version = 1L`):
- Prima chiamata: `callCounter` diventa `1`, restituendo `Objects.hash("ORDER_1", 1L, 1) = 2046060429`.
- Seconda chiamata: `callCounter` diventa `2`, restituendo `Objects.hash("ORDER_1", 1L, 2) = -996636140`.

Lo stesso oggetto con gli stessi identici dati ha prodotto due hash diversi:
$$\text{hash}_1 \ne \text{hash}_2 \implies \text{Violazione del Determinismo}$$

\newpage

# Esempio 4: `OrderTrackingId` vs `OrderTrackingIdbuggy`

## Contesto e Rilevanza Pratica
Nel contratto di `java.lang.Object`, il metodo `hashCode()` deve soddisfare la regola di consistenza e determinismo (Item 11 di Joshua Bloch, *Effective Java*): finché le informazioni usate nei confronti di `equals` non vengono modificate, invocazioni multiple di `hashCode` sullo stesso oggetto devono restituire costantemente lo stesso intero. Inoltre, la classe deve essere coerente con i campi che definiscono l'identità dell'oggetto (`id` e `storeid`).

---

## Classe Corretta: `OrderTrackingId.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.determinismo;

import java.util.*;

public class OrderTrackingId {
    public final String id;
    public final String storeid;

    public OrderTrackingId(String id, String storeid) {
        this.id = id;
        this.storeid = storeid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof OrderTrackingId))
            return false;
        OrderTrackingId other = (OrderTrackingId) o;
        return other.id.equals(this.id) && other.storeid.equals(this.storeid);
    }

    public int creaHash() {
        return (storeid + id).hashCode();
    }

    @Override
    public String toString() {
        return "TrackingId(" + storeid + "," + id + ")";
    }
}
```

### Spiegazione Riga per Riga

- **Righe 1–3**: package e importazioni di utilità.
- **Riga 5**: `public class OrderTrackingId {`  
  Classe che modella l'identificativo di tracciamento di un ordine.
- **Righe 6–7**: `public final String id; public final String storeid;`  
  I campi immutabili che identificano univocamente l'ordine: il codice ordine `id` e il negozio `storeid`.
- **Righe 9–12**: costruttore standard per l'assegnazione dei campi.
- **Righe 14–22**: `public boolean equals(Object o)`  
  Implementazione corretta e simmetrica dell'uguaglianza: verifica se l'oggetto è identico (`this == o`), se è della stessa classe (`instanceof OrderTrackingId`), e infine confronta congiuntamente sia `id` sia `storeid`.
- **Righe 24–27**: `public int creaHash() { return (storeid + id).hashCode(); }`  
  Calcola un hash deterministico basato sulla concatenazione dei due campi invarianti `storeid` e `id`. A parità di stato, il valore restituito è garantito essere identico per ogni invocazione.
- **Righe 29–32**: metodo `toString()` per la stampa descrittiva.

---

## Classe Buggy: `OrderTrackingIdbuggy.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.determinismo;

import java.util.*;

public class OrderTrackingIdbuggy {
    public final String id;
    public final String storeid;
    public String valore;

    public OrderTrackingIdbuggy(String id, String storeid) {
        this.id = id;
        this.storeid = storeid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof OrderTrackingIdbuggy))
            return false;
        OrderTrackingIdbuggy other = (OrderTrackingIdbuggy) o;
        return other.id.equals(this.id); // Ignora storeid
    }

    @Override
    public int hashCode() {
        return valore != null ? valore.hashCode() : 0;
    }

    public int creaHash() {
        valore = storeid + id;
        return valore.hashCode();
    }

    @Override
    public String toString() {
        return "TrackingIdBuggy(" + storeid + "," + id + ")";
    }
}
```

### Spiegazione Riga per Riga e Punto di Rottura

- **Riga 8**: `public String valore;`  
  Introduce una variabile di stato mutabile non inizializzata.
- **Righe 23–27**: `equals` ignora erroneamente il campo `storeid`, confrontando solo `this.id`. Due ordini appartenenti a negozi totalmente diversi ma con stesso codice numerico vengono considerati uguali (`o1.equals(o2) == true`), rompendo la consistenza logica dell'identificatore.
- **Righe 30–32**: `hashCode()` legge `valore`: se chiamato prima di `creaHash()`, `valore` è `null` e l'hash vale `0`; se chiamato dopo `creaHash()`, vale l'hash della stringa. Lo stesso oggetto restituisce hash differenti a seconda della sequenza di chiamate esterne!

### Dimostrazione della Violazione

Due istanze che per `equals` dovrebbero essere identiche o distinte possono produrre hash incoerenti prima e dopo la mutazione del campo `valore`, violando il contratto fondamentale di determinismo e preservazione della chiave nelle tabelle hash.

\newpage

# Tabella Sinottica Comparativa

| Classe Corretta | Classe Buggy | Proprietà | Causa del Bug | Conseguenza Relazionale |
| :--- | :--- | :---: | :--- | :--- |
| **`CanonicalJson`** | `CanonicalJsonBuggy` | 2-Safety | Scansione della mappa senza ordinamento alfabetico canonico. | Mappe identiche con diverso ordine di inserimento generano stringhe JSON non uguali. |
| **`SeedGenerator`** | `SeedGeneratorBuggy` | 2-Safety | Iniezione del clock di sistema (`System.nanoTime()`) nel seed PRNG. | Stesso seed iniziale produce sequenze numeriche diverse a ogni esecuzione. |
| **`StateHasher`** | `StateHasherBuggy` | 2-Safety | Incremento e inclusione di un contatore mutabile interno (`callCounter++`). | Due chiamate sullo stesso oggetto restituiscono due hash differenti. |
| **`OrderTrackingId`**| `OrderTrackingIdbuggy`| 2-Safety | Stato mutabile non inizializzato e disallineamento tra `equals` e `creaHash`. | Mancanza di determinismo temporale nel calcolo dell'hash dell'ordine. |

---

# Modalità di Compilazione del Documento

Questo documento è stato progettato per la compilazione automatica tramite **Pandoc** utilizzando il motore PDF **WeasyPrint**:

```bash
pandoc tesi/domain/determinismo/determinismo.md \
       -o tesi/domain/determinismo/tesi.pdf \
       --pdf-engine=weasyprint
```
