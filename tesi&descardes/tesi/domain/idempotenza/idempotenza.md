---
title: "Studio Dettagliato dei Benchmark di Idempotenza (2-Safety)"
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

# Introduzione all'Idempotenza nelle Iperproprietà

In matematica e in informatica, un'operazione $f$ si dice **idempotente** se applicarla più volte di seguito produce lo stesso identico risultato che applicarla una sola volta:

$$f(f(x)) = f(x)$$

Nell'ambito della verifica formale e dell'analisi dei programmi tramite **Iperproprietà** (Clarkson e Schneider, 2008), l'idempotenza assume una rilevanza cruciale perché modella la **resilienza ai guasti, alle ritrasmissioni di rete e alla concorrenza**. 

## Idempotenza come Iperproprietà Relazionale (2-Safety)

L'idempotenza non può essere verificata come una proprietà classica di singola traccia ($1$-safety). Se osserviamo una singola esecuzione di un'operazione (ad esempio una singola richiesta di addebito o una singola chiusura di un file), l'operazione appare perfettamente lecita e corretta.

Il difetto emerge **esclusivamente quando confrontiamo due scenari di esecuzione** (tracce parallele o composizione relazionale):
- **Traccia 1**: esegue l'operazione due volte in sequenza su uno stato iniziale $\sigma$;
- **Traccia 2**: esegue l'operazione una sola volta sullo stesso stato iniziale $\sigma$.

In **Logica di Hoare Cartesiana (CHL)** (Sousa e Dillig, 2016), distinguiamo due forme di giudizio relazionale per l'idempotenza:

### 1. Idempotenza Funzionale Pura (sui valori di ritorno)
Per funzioni senza stato mutabile (come filtri di testo, sanificatori e trasformatori canonici):

$$\langle x_1 = x_2 \rangle \; f(f(x_1)) \times f(x_2) \; \langle \text{ret}_1 = \text{ret}_2 \rangle$$

### 2. Idempotenza di Stato (Stateful / Side-effecting)
Per oggetti che modificano uno stato interno persistente (conti correnti, connessioni, file system, iteratori):

$$\langle \sigma_1 = \sigma_2 \rangle \; (\text{op}() ; \text{op}()) \times \text{op}() \; \langle \sigma_1' = \sigma_2' \land \text{ret}_1 = \text{ret}_2 \rangle$$

Se lo stato risultante dalla doppia invocazione differisce da quello della singola invocazione ($\sigma_1' \ne \sigma_2'$), la proprietà di $2$-safety è violata.

\newpage

# Indice degli Esempi in `idempotenza/`

Nel repository della tesi, il pacchetto `it.univr.tesi.domain.idempotenza` include 4 coppie di benchmark (per un totale di 8 classi Java):

1. **`PaymentGateway` vs `PaymentGatewayBuggy`**: idempotenza transazionale in sistemi distribuiti e API REST finanziarie con *idempotency key*. Gestisce ritrasmissioni e retry a seguito di timeout HTTP o Round Trip Time (RTT) elevati.
2. **`ResourceCloser` vs `ResourceCloserBuggy`**: idempotenza nel ciclo di vita delle risorse di sistema operativo (`AutoCloseable`). Previene crash, eccezioni e corruzioni di stato a fronte di chiamate multiple di chiusura (`close()`).
3. **`SimpleIterator` vs `SimpleIteratorBuggy`**: purezza e idempotenza delle operazioni di interrogazione di stato. La funzione `hasNext()` non deve alterare l'indice interno né causare salti di elementi nel flusso di dati.
4. **`StringSanitizer` vs `StringSanitizerBuggy`**: idempotenza funzionale nella sanificazione e normalizzazione del testo. Normalizzazione di spazi bianchi multipli (`\\s+`) contro l'effetto collaterale di *double escaping* nei parser HTML/XML (`&` $\to$ `&amp;` $\to$ `&amp;amp;`).

---

# Esempio 1: `PaymentGateway` vs `PaymentGatewayBuggy`

## Contesto e Rilevanza Pratica: Reti e Timeout HTTP
Nelle architetture a microservizi e nei gateway di pagamento (come Stripe, PayPal o sistemi bancari interbancari), le comunicazioni avvengono tramite chiamate HTTP/REST su reti geografiche non affidabili.

Se un client invia una richiesta di pagamento `charge(30€)`:
1. Il server riceve la richiesta e addebita i 30€;
2. Il server tenta di inviare la ricevuta HTTP 200 OK di conferma;
3. A causa di una congestione di rete o di un Round Trip Time (RTT) che eccede la soglia di timeout, la risposta di conferma va persa o giunge in ritardo.
4. Il client, non avendo ricevuto risposta entro il timeout, effettua automaticamente un **retry** (ritrasmissione) riinviando la stessa richiesta.

Se il gateway di pagamento non è **idempotente**, il secondo invio addebiterà nuovamente 30€, prelevando il doppio del dovuto al cliente! Per impedire questo disastro finanziario, si adotta una **Idempotency Key** (una chiave univoca generata dal client per identificare la specifica operazione).

---

## Classe Corretta: `PaymentGateway.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.idempotenza;

import java.util.HashMap;
import java.util.Map;

public class PaymentGateway {

    private double totalBalance;
    private final Map<String, Double> processedTransactions = new HashMap<>();

    public PaymentGateway(double initialBalance) {
        this.totalBalance = initialBalance;
    }

    public double getBalance() {
        return totalBalance;
    }

    public boolean charge(String idempotencyKey, double amount) {
        if (idempotencyKey == null || amount <= 0) return false;

        // Se la transazione è già stata registrata con questa chiave, è una no-op idempotente
        if (processedTransactions.containsKey(idempotencyKey)) {
            return true;
        }

        if (totalBalance >= amount) {
            totalBalance -= amount;
            processedTransactions.put(idempotencyKey, amount);
            return true;
        }
        return false;
    }
}
```

### Spiegazione Riga per Riga

- **Riga 1**: `package it.univr.tesi.domain.idempotenza;`  
  Dichiara l'appartenenza al package delle proprietà di idempotenza.
- **Righe 3–4**: `import java.util.HashMap; import java.util.Map;`  
  Importa le classi per gestire la tabella hash delle transazioni già processate.
- **Riga 6**: `public class PaymentGateway {`  
  Dichiara la classe del gateway di pagamento corretto.
- **Riga 8**: `private double totalBalance;`  
  Variabile di stato che memorizza il saldo totale disponibile sul conto.
- **Riga 9**: `private final Map<String, Double> processedTransactions = new HashMap<>();`  
  **Struttura dati per l'Idempotenza**: una mappa che associa a ciascuna `idempotencyKey` l'importo della transazione già eseguita. Questa memoria storica garantisce che ogni singola transazione venga eseguita una volta sola.
- **Righe 11–13**: `public PaymentGateway(double initialBalance) { ... }`  
  Costruttore che inizializza il conto con un saldo iniziale (`initialBalance`).
- **Righe 15–17**: `public double getBalance() { return totalBalance; }`  
  Metodo getter puro che restituisce il saldo corrente.
- **Riga 19**: `public boolean charge(String idempotencyKey, double amount) {`  
  Metodo di addebito che riceve la chiave di idempotenza e l'importo.
- **Riga 20**: `if (idempotencyKey == null || amount <= 0) return false;`  
  Controllo di validità: rifiuta chiavi nulle o importi negativi o nulli.
- **Righe 22–25**:  
  ```java
  if (processedTransactions.containsKey(idempotencyKey)) {
      return true;
  }
  ```  
  **Punto di Idempotenza**: controlla se la chiave è già presente nel registro delle transazioni completate. Se la chiave esiste già (es. a causa di una ritrasmissione di rete), il metodo **non tocca il saldo**, non ripete il prelievo e restituisce immediatamente `true` come se l'operazione fosse andata a buon fine. Si tratta di una *no-op* (operazione nulla) idempotente.
- **Righe 27–31**:  
  ```java
  if (totalBalance >= amount) {
      totalBalance -= amount;
      processedTransactions.put(idempotencyKey, amount);
      return true;
  }
  ```  
  Se la chiave è nuova e vi sono fondi sufficienti:
  1. Detrae l'importo dal saldo (`totalBalance -= amount`);
  2. Registra la chiave nella mappa (`processedTransactions.put(...)`);
  3. Restituisce `true`.
- **Riga 32**: `return false;`  
  Restituisce `false` se i fondi non sono sufficienti per coprire l'importo.

---

## Classe Buggy: `PaymentGatewayBuggy.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.idempotenza;

public class PaymentGatewayBuggy {

    private double totalBalance;

    public PaymentGatewayBuggy(double initialBalance) {
        this.totalBalance = initialBalance;
    }

    public double getBalance() {
        return totalBalance;
    }

    public boolean charge(String idempotencyKey, double amount) {
        if (idempotencyKey == null || amount <= 0)
            return false;

        // BUG: Manca il controllo sul registro delle transazioni già eseguite!
        if (totalBalance >= amount) {
            totalBalance -= amount; // Addebito ripetuto duplicato
            return true;
        }
        return false;
    }
}
```

### Spiegazione Riga per Riga e Punto di Rottura

- **Righe 5–17**: dichiarano la classe e conservano solo il saldo `totalBalance`. Si nota immediatamente che **non esiste alcuna struttura dati o mappa per ricordare le transazioni passate**.
- **Riga 19**: `public boolean charge(String idempotencyKey, double amount)`  
  Il parametro `idempotencyKey` viene formalmente accettato nella firma del metodo, ma **viene completamente ignorato** all'interno dell'algoritmo.
- **Righe 23–26**:  
  ```java
  if (totalBalance >= amount) {
      totalBalance -= amount; // Addebito duplicato!
      return true;
  }
  ```  
  **IL BUG**: ogni volta che viene chiamato `charge`, finché ci sono soldi sul conto, l'importo viene detratto di nuovo. Non viene eseguita alcuna verifica per accertare se l'`idempotencyKey` fosse già stata processata in precedenza.

### Dimostrazione della Violazione di 2-Safety

Sia il saldo iniziale `totalBalance = 100.0€`. Un client tenta di pagare `amount = 30.0€` con chiave `"TX_ORDER_42"`:
- **Traccia 1 (Singola chiamata)**:  
  `charge("TX_ORDER_42", 30.0)` $\implies$ Saldo finale = `70.0€`
- **Traccia 2 (Timeout di rete con ritrasmissione / retry con la stessa chiave)**:  
  `charge("TX_ORDER_42", 30.0); charge("TX_ORDER_42", 30.0)` $\implies$ Saldo finale = `40.0€`

Poiché il saldo finale della traccia a doppia esecuzione differisce da quello della singola esecuzione:
$$\text{balance}_1' = 70.0 \ne \text{balance}_2' = 40.0 \implies \text{Violazione dell'Idempotenza (2-Safety)}$$

\newpage

# Esempio 2: `ResourceCloser` vs `ResourceCloserBuggy`

## Contesto e Rilevanza Pratica: Sistemi Operativi e Descrittori
Nel nucleo di un sistema operativo e nei runtime di gestione delle risorse (file descriptor, socket TCP, connessioni a database JDBC, code di messaggi), le risorse devono essere rilasciate quando non servono più per evitare *resource leakage*.

In Java, il contratto dell'interfaccia standard `java.lang.AutoCloseable` specifica formalmente:
> *"While this interface method is declared to throw Exception, implementers are strongly recommended to declare concrete implementations of the close method to have no effect if the resource has already been closed. It is strongly recommended to make this method idempotent."*

Se un driver di dispositivo o una risorsa del sistema operativo solleva un'eccezione o altera contatori di riferimento quando `close()` viene invocato una seconda volta, un blocco `finally` o un blocco `try-with-resources` nidificato causerà un **crash non gestito** o un'anomalia di deallocazione a cascata.

---

## Classe Corretta: `ResourceCloser.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.idempotenza;

public class ResourceCloser implements AutoCloseable {

    private boolean closed = false;
    private int closeCount = 0;

    public boolean isClosed() {
        return closed;
    }

    public int getCloseCount() {
        return closeCount;
    }

    @Override
    public void close() {
        // Idempotente: se già chiuso, non riesegue l'azione
        if (closed) {
            return;
        }
        closed = true;
        closeCount++;
    }
}
```

### Spiegazione Riga per Riga

- **Riga 1**: `package it.univr.tesi.domain.idempotenza;`  
  Package di appartenenza.
- **Riga 3**: `public class ResourceCloser implements AutoCloseable {`  
  Implementa l'interfaccia standard `AutoCloseable`, rendendo la classe idonea all'utilizzo all'interno dei blocchi Java `try-with-resources`.
- **Riga 5**: `private boolean closed = false;`  
  Flag booleano che memorizza lo stato del ciclo di vita della risorsa (`false` = aperta, `true` = rilasciata).
- **Riga 6**: `private int closeCount = 0;`  
  Contatore diagnostico delle chiusure effettive eseguite.
- **Righe 8–14**: metodi getter `isClosed()` e `getCloseCount()`.
- **Riga 16**: `@Override public void close() {`  
  Implementazione del metodo di rilascio delle risorse.
- **Righe 17–20**:  
  ```java
  if (closed) {
      return;
  }
  ```  
  **Guardia di Idempotenza**: se la risorsa è già stata chiusa in precedenza (`closed == true`), il metodo termina immediatamente con un `return` senza fare nulla (*no-op*), senza sollevare eccezioni e senza incrementare il contatore.
- **Righe 21–22**:  
  ```java
  closed = true;
  closeCount++;
  ```  
  Se è la prima volta che viene chiamata, marca la risorsa come chiusa e rilascia le risorse allocate.

---

## Classe Buggy: `ResourceCloserBuggy.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.idempotenza;

public class ResourceCloserBuggy implements AutoCloseable {

    private boolean closed = false;

    public boolean isClosed() {
        return closed;
    }

    @Override
    public void close() {
        // BUG: Non è idempotente, solleva errore se già chiuso
        if (closed) {
            throw new IllegalStateException("Resource already closed!");
        }
        closed = true;
    }
}
```

### Spiegazione Riga per Riga e Punto di Rottura

- **Righe 3–11**: implementa `AutoCloseable` e conserva il flag `closed`.
- **Riga 13**: `@Override public void close() {`  
  Metodo di chiusura difettoso.
- **Righe 14–17**:  
  ```java
  if (closed) {
      throw new IllegalStateException("Resource already closed!");
  }
  ```  
  **IL BUG**: se la risorsa risulta già chiusa, anziché terminare silenziosamente in modo idempotente, il codice lancia un'eccezione fatale `IllegalStateException`.
  Se il sistema operativo, il garbage collector o un framework di rete (es. Netty/Spring) invoca `close()` per precauzione su una risorsa già chiusa da un altro modulo, l'applicazione subisce un'interruzione anomala e va in crash.

### Dimostrazione della Violazione di 2-Safety

- **Traccia 1 (Singola chiusura)**:
  `resource.close()` $\implies$ successo (`closed = true`), nessuna eccezione.
- **Traccia 2 (Doppia chiusura sequenziale)**:
  `resource.close(); resource.close()` $\implies$ la seconda chiamata fallisce sollevando `IllegalStateException`.

Poiché l'esito della doppia chiamata differisce drasticamente da quello della singola chiamata (terminazione corretta contro eccezione distruttiva):
$$\text{Violazione dell'Idempotenza (2-Safety)}$$

\newpage

# Esempio 3: `SimpleIterator` vs `SimpleIteratorBuggy`

## Contesto e Rilevanza Pratica: Funzioni di Ispezione Pure
Il pattern Iterator (Gang of Four) e l'interfaccia `java.util.Iterator` si basano sulla netta separazione tra due concetti:
1. **Interrogazione / Query (`hasNext()`)**: verifica puramente osservabile se vi sono ancora elementi da scorrere. Non deve avere **alcun effetto collaterale** (*side-effect free*);
2. **Avanzamento / Mutazione (`next()`)**: legge l'elemento corrente e sposta in avanti il cursore.

Se un programmatore inserisce un side-effect (come `cursor++`) dentro `hasNext()`, invocare `hasNext()` due volte consecutive prima di chiamare `next()` provoca la perdita irrimediabile di dati (*element skipping*).

---

## Classe Corretta: `SimpleIterator.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.idempotenza;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class SimpleIterator implements Iterator<Integer> {

    private final int[] data;
    private int cursor = 0;

    public SimpleIterator(int[] data) {
        this.data = data.clone();
    }

    @Override
    public boolean hasNext() {
        // Nessun side-effect: il cursore non viene modificato.
        // Questa chiamata è pura e idempotente.
        return cursor < data.length;
    }

    @Override
    public Integer next() {
        if (!hasNext()) throw new NoSuchElementException();
        return data[cursor++];
    }
}
```

### Spiegazione Riga per Riga

- **Riga 5**: `public class SimpleIterator implements Iterator<Integer>`  
  Implementa l'interfaccia `Iterator` su elementi interi.
- **Righe 7–8**: `private final int[] data; private int cursor = 0;`  
  `data` è l'array immutabile di elementi; `cursor` è l'indice che indica l'elemento corrente da estrarre.
- **Righe 10–12**: costruttore che clona difensivamente l'array passato.
- **Righe 14–19**:  
  ```java
  @Override
  public boolean hasNext() {
      return cursor < data.length;
  }
  ```  
  **Metodo Puro e Idempotente**: confronta semplicemente `cursor < data.length`. **Non modifica `cursor` né alcun altro campo dell'oggetto**. Possiamo invocare `hasNext()` una, dieci o cento volte: restituirà sempre lo stesso booleano lasciando lo stato interno dell'iteratore inalterato.
- **Righe 21–25**:  
  ```java
  @Override
  public Integer next() {
      if (!hasNext()) throw new NoSuchElementException();
      return data[cursor++];
  }
  ```  
  Metodo che restituisce `data[cursor]` e poi incrementa `cursor` (`cursor++`).

---

## Classe Buggy: `SimpleIteratorBuggy.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.idempotenza;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class SimpleIteratorBuggy implements Iterator<Integer> {

    private final int[] data;
    private int cursor = 0;

    public SimpleIteratorBuggy(int[] data) {
        this.data = data.clone();
    }

    @Override
    public boolean hasNext() {
        // BUG: avanza il cursore come effetto collaterale!
        if (cursor < data.length) {
            cursor++;
            return true;
        }
        return false;
    }

    @Override
    public Integer next() {
        if (cursor == 0) throw new NoSuchElementException();
        return data[cursor - 1];
    }
}
```

### Spiegazione Riga per Riga e Punto di Rottura

- **Righe 14–22**:  
  ```java
  @Override
  public boolean hasNext() {
      if (cursor < data.length) {
          cursor++; // IL BUG: effetto collaterale non consentito!
          return true;
      }
      return false;
  }
  ```  
  **IL BUG**: ogni volta che viene chiamato `hasNext()`, il metodo esegue `cursor++`.
  Se il codice client chiama `hasNext()` una volta e poi subito `next()`, l'anomalia è mascherata perché `next()` legge `data[cursor - 1]`. 
  Ma se il client invoca `hasNext()` due volte di seguito prima di `next()`:
  - Prima chiamata `hasNext()`: `cursor` passa da $0$ a $1$;
  - Seconda chiamata `hasNext()`: `cursor` passa da $1$ a $2$;
  - Chiamata a `next()`: legge `data[2 - 1] = data[1]`.
  L'elemento `data[0]` è stato **scartato e saltato via**, senza mai essere restituito!

### Dimostrazione della Violazione di 2-Safety

Sia l'array `data = [10, 20, 30]`:
- **Traccia 1 (Singola verifica di guardia standard)**:
  ```java
  it1.hasNext();
  int v1 = it1.next(); // v1 = 10
  ```
- **Traccia 2 (Doppia verifica difensiva o controlli multipli in cicli complessi)**:
  ```java
  it2.hasNext();
  it2.hasNext();       // seconda invocazione di query
  int v2 = it2.next(); // v2 = 20 (l'elemento 10 è andato perso!)
  ```

$$v_1 = 10 \ne v_2 = 20 \implies \text{Violazione dell'Idempotenza (2-Safety)}$$

\newpage

# Esempio 4: `StringSanitizer` vs `StringSanitizerBuggy`

## Contesto e Rilevanza Pratica: Normalizzazione e Double Escaping (OWASP CWE-79)
Nelle applicazioni web e nei motori di rendering, i dati provenienti dagli utenti devono essere sanificati per prevenire attacchi Cross-Site Scripting (XSS) e normalizzati per rimuovere spaziature anomale.

Una funzione di sanificazione canonica deve essere **idempotente sui valori**:
$$f(f(x)) = f(x)$$
Se una stringa è già stata sanificata, passarla una seconda volta al sanificatore non deve alterarla ulteriormente. Al contrario, implementazioni ingenue che eseguono sostituzioni ricorsive di stringhe (ad esempio `replace("&", "&amp;")`) cadono nel grave difetto noto come **Double Escaping**:
- Primo passaggio: `"A & B"` $\to$ `"A &amp; B"`
- Secondo passaggio: `"A &amp; B"` $\to$ `"A &amp;amp; B"`
- Terzo passaggio: `"A &amp;amp; B"` $\to$ `"A &amp;amp;amp; B"`

---

## Classe Corretta: `StringSanitizer.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.idempotenza;

public class StringSanitizer {

    public static String sanitize(String input) {
        if (input == null) return "";
        // Riduce spazi multipli a spazio singolo e trimma
        return input.trim().replaceAll("\\s+", " ");
    }
}
```

### Spiegazione Riga per Riga

- **Riga 1**: `package it.univr.tesi.domain.idempotenza;`  
  Dichiarazione del package.
- **Riga 3**: `public class StringSanitizer {`  
  Dichiara la classe di utilità per la sanificazione.
- **Riga 5**: `public static String sanitize(String input) {`  
  Metodo statico puro che riceve una stringa e restituisce la stringa normalizzata.
- **Riga 6**: `if (input == null) return "";`  
  Controllo per valori nulli: restituisce una stringa vuota sicura.
- **Riga 8**: `return input.trim().replaceAll("\\s+", " ");`  
  - `input.trim()`: rimuove tutti gli spazi bianchi all'inizio e alla fine del testo;
  - `.replaceAll("\\s+", " ")`: cerca tramite espressione regolare qualsiasi sequenza di uno o più spazi bianchi consecutivi (`\\s+`) e la contrae in un **singolo spazio canonico `" "`**.

### Perché questa implementazione è Idempotente?
Prendiamo ad esempio la stringa `x = "  Hello    World  "`:
1. **Primo passaggio**:  
   `s1 = sanitize(x)` rimuove gli spazi esterni e comprime i quattro spazi centrali in uno solo:  
   `s1 = "Hello World"`.
2. **Secondo passaggio**:  
   `s2 = sanitize(s1)` riceve `"Hello World"`. Non ci sono spazi iniziali o finali da eliminare, e l'unico spazio centrale è già singolo (`\\s+` trova solo uno spazio e lo sostituisce con uno spazio).  
   `s2 = "Hello World"`.

Poiché `s1.equals(s2) == true`, vale la proprietà:
$$\text{sanitize}(\text{sanitize}(x)) = \text{sanitize}(x)$$

---

## Classe Buggy: `StringSanitizerBuggy.java`

### Codice Sorgente
```java
package it.univr.tesi.domain.idempotenza;

public class StringSanitizerBuggy {

    public static String sanitize(String input) {
        if (input == null) return "";
        // BUG: Sostituisce ricorsivamente & anche nelle entità già generate!
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
```

### Spiegazione Riga per Riga e Punto di Rottura

- **Righe 1–6**: dichiarazione della classe e controllo di nullità.
- **Riga 8**: `return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");`  
  **IL BUG**: esegue un rimpiazzo cieco del carattere `&` con la stringa `&amp;`.
  Se la stringa viene processata una seconda volta (ad esempio perché attraversa due middleware o due layer di validazione separati nell'architettura software), la funzione trova la e-commerciale `&` già presente nell'entità `&amp;` e la sostituisce nuovamente, generando `&amp;amp;`.

### Dimostrazione della Violazione di 2-Safety

Sia l'input `x = "A & B"`:
- **Primo passaggio**:  
  `f(x) = "A &amp; B"`
- **Secondo passaggio**:  
  `f(f(x)) = f("A &amp; B") = "A &amp;amp; B"`

Poiché il testo risultante si corrompe a ogni ulteriore invocazione:
$$f(f(x)) \ne f(x) \implies \text{Violazione dell'Idempotenza (2-Safety)}$$

\newpage

# Tabella Sinottica Comparativa

| Classe Corretta | Classe Buggy | Categoria | Causa del Bug | Conseguenza Relazionale |
| :--- | :--- | :---: | :--- | :--- |
| **`PaymentGateway`** | `PaymentGatewayBuggy` | Stato | Mancanza di un registro storico per l'`idempotencyKey`. | Un retry di rete causato da timeout HTTP addebita due volte l'importo. |
| **`ResourceCloser`** | `ResourceCloserBuggy` | Stato | Solleva `IllegalStateException` se la risorsa è già marcata chiusa. | Una seconda invocazione difensiva di `close()` fa crashare l'applicazione. |
| **`SimpleIterator`** | `SimpleIteratorBuggy` | Stato | `hasNext()` incrementa il cursore interno (`cursor++`) come effetto collaterale. | Chiamare `hasNext()` due volte consecutive fa saltare un elemento della lista. |
| **`StringSanitizer`**| `StringSanitizerBuggy`| Valore | Escaping ricorsivo e non canonico delle entità speciali (`&` $\to$ `&amp;`). | La seconda applicazione trasforma `&amp;` in `&amp;amp;` (Double Escaping). |

---

# Compilazione del Documento in PDF

Questo documento è stato predisposto per essere compilato tramite **Pandoc** con il motore PDF **WeasyPrint**:

```bash
pandoc tesi/domain/idempotenza/idempotenza.md \
       -o tesi/domain/idempotenza/tesi.pdf \
       --pdf-engine=weasyprint
```
