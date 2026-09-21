---
title: "La Reflection in programs.java: Guida a getMethod e invoke"
subtitle: "Analisi Approfondita dell'Invocazione Dinamica nel Framework di Verifica delle Iperproprietà (CHL)"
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

# Introduzione: Il Ruolo della Reflection nel Progetto

Nel file `tesi/programs/programs.java`, la classe `programs` agisce da **mediatore architetturale** tra i generatori di test relazionali (`RandomTestGenerator`, `RandomTestGenerator2`, `3`, `4`, `5`) e le classi del dominio (`tesi/domain/` e `tesi/domain2/`).

Tutte le operazioni binarie, relazionali o di stato analizzate per verificare le iperproprietà (come la simmetria di `equals`, l'antisimmetria di `compare`, la monotonia di `getArea`, l'idempotenza di `charge` o `sanitize`, la non-interferenza di `generateISN` o il determinismo di `serializeJson`) non vengono chiamate direttamente dai test con accoppiamento statico rigido, ma passano attraverso i metodi della classe `programs`.

Per consentire a un unico metodo di operare indifferentemente sia sulle **versioni corrette** sia sulle **versioni buggy** senza costringerle a condividere interfacce artificiali e senza modificare il loro codice originale, è stata utilizzata la **Java Reflection API** (`java.lang.reflect`), in particolare i metodi:
1. **`getMethod(...)`** della classe `java.lang.Class`
2. **`invoke(...)`** della classe `java.lang.reflect.Method`

Questo documento illustra nel dettaglio il funzionamento teorico e pratico di questi due metodi, spiegando come sono implementati in `programs.java` e perché rappresentano la scelta architetturale ottimale per il test delle proprietà relazionali ($k$-safety).

\newpage

# Cos'è la Reflection in Java?

Normalmente, Java è un linguaggio a **tipizzazione statica con binding a tempo di compilazione** (*early binding*): quando scriviamo `rettangolo.getArea()`, il compilatore `javac` verifica che la variabile `rettangolo` appartenga a una classe che possiede il metodo `public int getArea()`. Se il metodo non esiste, il codice non compila.

La **Reflection** è una funzionalità avanzata della Java Virtual Machine (JVM) che consente di effettuare l'**ispezione e l'invocazione dinamica a tempo di esecuzione** (*late binding* o *runtime introspection*). Attraverso la reflection, un programma Java può:
- Analizzare la struttura di qualsiasi classe sconosciuta a tempo di compilazione;
- Cercare costruttori, campi e metodi mediante i loro nomi testuali;
- Eseguire metodi su oggetti generici (`Object`) passando argomenti dinamici;
- Leggere e modificare variabili private o protette.

I due cardini dell'invocazione dinamica dei metodi sono, appunto, `getMethod` e `invoke`.

---

# Analisi Dettagliata di `getMethod`

## Firma e Definizione Ufficiale

Nella classe `java.lang.Class<T>`, il metodo `getMethod` è così dichiarato:

```java
public Method getMethod(String name, Class<?>... parameterTypes)
    throws NoSuchMethodException, SecurityException
```

## Come Funziona

1. **Ricezione del nome del metodo (`name`)**: è una semplice stringa che contiene il nome esatto del metodo da ricercare (ad esempio `"creaHash"`, `"getArea"`, `"charge"`, `"sanitize"`).
2. **Ricezione dei tipi dei parametri (`parameterTypes`)**: poiché in Java esiste l'**overloading** (più metodi possono avere lo stesso nome ma parametri diversi), è necessario specificare la classe di ciascun parametro formale:
   - Se il metodo non ha argomenti: `clazz.getMethod("getArea")`;
   - Se il metodo accetta un `double`: `clazz.getMethod("computeNetIncome", double.class)`;
   - Se il metodo accetta una stringa e un `double`: `clazz.getMethod("charge", String.class, double.class)`;
   - Se il metodo accetta una mappa: `clazz.getMethod("serialize", Map.class)`.
3. **Ricerca del Metodo**: la JVM scandisce la classe dell'oggetto e **tutte le sue superclassi e interfacce antenate** alla ricerca di un metodo `public` che corrisponda esattamente alla firma (nome e tipi dei parametri).
4. **Valore Restituito**: restituisce un'istanza della classe `java.lang.reflect.Method`, che rappresenta un puntatore/descrittore dell'operazione eseguibile.
5. **Eccezioni Sollevate**:
   - `NoSuchMethodException`: sollevata se la classe non possiede alcun metodo pubblico con quel nome o con quei tipi di parametri.
   - `SecurityException`: sollevata se il Security Manager della JVM impedisce l'ispezione della classe.

---

# Analisi Dettagliata di `invoke`

## Firma e Definizione Ufficiale

Nella classe `java.lang.reflect.Method`, il metodo `invoke` è così dichiarato:

```java
public Object invoke(Object obj, Object... args)
    throws IllegalAccessException, IllegalArgumentException, InvocationTargetException
```

## Come Funziona

Il metodo `invoke` prende il descrittore `Method` ottenuto tramite `getMethod` e ne ordina l'esecuzione all'interno della JVM:

1. **Il parametro `obj` (L'oggetto bersaglio / Target)**:
   - **Metodi di Istanza**: se il metodo da invocare appartiene a una specifica istanza (non è `static`), `obj` deve essere il riferimento all'oggetto su cui eseguire il metodo (il `this` implicito). Ad esempio, in `m.invoke(shape)`, il metodo `getArea()` verrà eseguito sui dati dell'oggetto `shape`.
   - **Metodi Statici (`static`)**: se il metodo appartiene alla classe e non a un'istanza specifica (es. `static String sanitize(String input)`), il primo argomento `obj` viene **completamente ignorato** e si passa per convenzione `null`:
     ```java
     m.invoke(null, input);
     ```

2. **Il parametro `args` (Gli argomenti del metodo)**:
   - È un parametro varargs (`Object...`). Possiamo passare zero, uno o più argomenti da inoltrare al metodo.
   - Java esegue automaticamente l'**autoboxing**: se il metodo richiede un primitivo `double` e noi passiamo `50.0`, la JVM esegue il boxing a `Double` e viceversa.

3. **Il Valore Restituito (`Object`)**:
   - `invoke` restituisce sempre un riferimento generico di tipo `java.lang.Object`.
   - Se il metodo invocato restituiva un tipo primitivo (es. `int`, `boolean`, `double`), la JVM restituisce il corrispondente wrapper (`Integer`, `Boolean`, `Double`).
   - Per assegnare il risultato a una variabile del tipo desiderato, è necessario effettuare un **cast esplicito**:
     ```java
     int area = (int) m.invoke(shape);
     boolean ok = (boolean) m.invoke(gateway, key, amount);
     ```
   - Se il metodo invocato era di tipo `void`, `invoke` restituisce `null`.

4. **Gestione delle Eccezioni**:
   - `IllegalAccessException`: se il metodo non è accessibile (ad esempio se è `private`).
   - `IllegalArgumentException`: se il numero o il tipo degli argomenti passati non corrisponde alla firma.
   - `InvocationTargetException`: è un'eccezione wrapper fondamentale. Se il metodo eseguito genera un'eccezione a runtime (es. `NullPointerException`, `IllegalStateException`), Java la incapsula dentro `InvocationTargetException`. Per estrarre l'errore reale originario si usa `e.getCause()`.

\newpage

# Studio Riga per Riga dei Metodi in `programs.java`

Analizziamo ora esattamente come `getMethod` e `invoke` sono stati integrati all'interno della classe `programs.java`.

---

## 1. Il Metodo Originale: `hashcode` (Riga 25)

Questo metodo era già presente all'inizio del progetto ed è servito da modello per tutte le estensioni successive:

```java
public static int hashcode(Object o) {
    if (o == null) return 0;
    try {
        Method m = o.getClass().getMethod("creaHash");
        return (int) m.invoke(o);
    } catch (Exception ignored) {
        return o.hashCode();
    }
}
```

### Spiegazione Riga per Riga
- `if (o == null) return 0;`: se l'oggetto è nullo, restituisce convenzionalmente 0.
- `Method m = o.getClass().getMethod("creaHash");`:
  - `o.getClass()` ricava a runtime la classe effettiva dell'oggetto (es. `OrderTrackingId` o `OrderTrackingIdbuggy`);
  - `.getMethod("creaHash")` cerca se quella classe possiede un metodo pubblico chiamato `"creaHash"` senza parametri.
- `return (int) m.invoke(o);`:
  - Esegue `creaHash()` sull'istanza `o`;
  - Converte il valore restituito da `Object` a `int` tramite cast e unboxing.
- `catch (Exception ignored)`: se la classe non possiede un metodo `creaHash()` (viene sollevata `NoSuchMethodException`), il blocco `catch` intercetta l'eccezione e ripiega in modo trasparente sul metodo standard di default `o.hashCode()`.

---

## 2. Operazioni di Monotonia: `getArea` (Riga 50)

```java
public static int getArea(Object shape) {
    try {
        Method m = shape.getClass().getMethod("getArea");
        return (int) m.invoke(shape);
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
}
```

### Spiegazione
- Nel benchmark di monotonia geometrica esistono forme eterogenee: `Figure1`, `Figure2`, `Figure3`, `Figurebuggy1`, `Figurebuggy2`, `Figurebuggy3`, `Rectangle`, `Square`.
- Ciascuna di queste classi calcola l'area tramite `getArea()`.
- Grazie a `shape.getClass().getMethod("getArea")`, non è necessario scrivere un metodo separato per ogni figura: qualsiasi oggetto dotato di `getArea()` viene eseguito dinamicamente.

---

## 3. Metodi Statici con Parametri: `computeNetIncome` (Riga 59)

```java
public static double computeNetIncome(Object taxClass, double income) {
    try {
        Class<?> clazz = (taxClass instanceof Class) ? (Class<?>) taxClass : taxClass.getClass();
        Method m = clazz.getMethod("computeNetIncome", double.class);
        return (double) m.invoke(null, income);
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
}
```

### Spiegazione
- **Risoluzione della Classe**: `taxClass` può essere passato sia come istanza (`new TaxBracket()`) sia direttamente come classe statica (`TaxBracket.class`). La riga con l'operatore ternario estrae l'oggetto `Class<?>` in entrambi i casi.
- **Parametro Primitivo**: `getMethod("computeNetIncome", double.class)` specifica che il metodo attende un parametro primitivo di tipo `double`.
- **Invocazione Statica (`null`)**: poiché `computeNetIncome` è un metodo `public static`, il primo argomento di `invoke` è `null`:
  ```java
  m.invoke(null, income);
  ```
  La JVM comprende che non serve alcuna istanza di `TaxBracket` e calcola l'imposta direttamente sul valore `income`.

---

## 4. Idempotenza di Business Logic: `charge` e `getBalance` (Righe 72–89)

```java
public static boolean charge(Object gateway, String key, double amount) {
    try {
        Method m = gateway.getClass().getMethod("charge", String.class, double.class);
        return (boolean) m.invoke(gateway, key, amount);
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
}
```

### Spiegazione
- `charge` simula un'operazione di pagamento con chiave di idempotenza (`key`) e importo (`amount`).
- Viene invocato sia sulla classe corretta `PaymentGateway` (che ricorda la chiave ed evita il doppio addebito) sia sulla classe `PaymentGatewayBuggy` (che addebita due volte).
- `getMethod("charge", String.class, double.class)` individua il metodo con due parametri.
- `invoke(gateway, key, amount)` esegue la transazione sull'istanza `gateway`.

---

## 5. Idempotenza Funzionale: `sanitize` (Riga 90)

```java
public static String sanitize(Object sanitizerClass, String input) {
    try {
        Class<?> clazz = (sanitizerClass instanceof Class) ? (Class<?>) sanitizerClass : sanitizerClass.getClass();
        Method m = clazz.getMethod("sanitize", String.class);
        return (String) m.invoke(null, input);
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
}
```

### Spiegazione
- Verifica l'idempotenza matematica $f(f(x)) = f(x)$ su stringhe.
- Invoca staticamente `sanitize(String)` sia su `StringSanitizer` (che sostituisce in modo canonico) sia su `StringSanitizerBuggy` (che crea `&amp;amp;` al secondo passaggio).

---

## 6. Sicurezza e Canali: `generateISN` con Overloading (Riga 107)

```java
public static long generateISN(Object tcpStack, String srcIP, int srcPort, String dstIP, int dstPort) {
    try {
        Method m = tcpStack.getClass().getMethod("generateISN", String.class, int.class, String.class, int.class);
        return (long) m.invoke(tcpStack, srcIP, srcPort, dstIP, dstPort);
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
}

public static long generateISN(Object tcpStack) {
    return generateISN(tcpStack, "192.168.1.10", 8080, "10.0.0.1", 80);
}
```

### Spiegazione
- Questo metodo implementa la generazione dell'Initial Sequence Number (ISN) di una connessione TCP (RFC 1948).
- Tramite `getMethod` risolve la firma a quattro argomenti `(String, int, String, int)`.
- La versione a zero argomenti fornisce parametri standard di default per le prove di non-interferenza tra due tracce.

\newpage

# Vantaggi Architetturali per la Cartesian Hoare Logic (CHL)

L'adozione di `getMethod` e `invoke` all'interno del mediatore `programs.java` offre tre vantaggi decisivi:

```
                  ┌───────────────────────────────┐
                  │      RandomTestGenerator      │
                  │   (Verifica 2/3-Safety CHL)   │
                  └──────────────┬────────────────┘
                                 │
                 Invocazione Neutra e Omogenea
                                 │
                                 ▼
                  ┌───────────────────────────────┐
                  │    tesi/programs/programs     │
                  │  (Disaccoppiamento Reflection)│
                  └───────┬───────────────┬───────┘
                          │               │
        getMethod/invoke  │               │ getMethod/invoke
                          ▼               ▼
                 ┌────────────────┐ ┌────────────────┐
                 │ Classe CORRETTA│ │  Classe BUGGY  │
                 │ (domain/...)   │ │ (domain/...)   │
                 └────────────────┘ └────────────────┘
```

### 1. Assoluta Omogeneità del Codice di Test
Nei generatori di test, la verifica di una proprietà di 2-safety richiede di eseguire la stessa operazione su due tracce parallele. Scrivere:
```java
programs.charge(gatewayCorretto, "KEY_1", 10.0);
programs.charge(gatewayBuggy, "KEY_1", 10.0);
```
rende il codice di test perfettamente simmetrico e chiaro, senza dover gestire tipi statici differenti o cast manuali.

### 2. Nessun Inquinamento delle Classi di Dominio
Senza reflection, per far sì che `PaymentGateway` e `PaymentGatewayBuggy` fossero trattati allo stesso modo da `programs.java`, avremmo dovuto creare un'interfaccia Java comune (es. `interface IPaymentGateway { boolean charge(...); }`) e farla implementare ad entrambe le classi. 
Questo avrebbe violato il vincolo fondamentale di **non modificare le classi del dominio preesistenti** e avrebbe alterato la fedeltà dei benchmark.

### 3. Flessibilità Dinamica
Se in futuro viene aggiunto un nuovo algoritmo di hashing o una nuova classe geometrica, basta che questa esponga un metodo pubblico con lo stesso nome: `programs.java` sarà immediatamente in grado di invocarlo senza dover ricompilare o riscrivere codice.

---

# Confronto: Reflection vs Overloading Statico

| Caratteristica | Approccio Reflection (`getMethod` / `invoke`) | Approccio Statico Tradizionale |
| :--- | :--- | :--- |
| **Accoppiamento** | **Zero accoppiamento**: riceve generici `Object`. | Alto accoppiamento: richiede import e tipi statici noti. |
| **Interfacce Comuni** | **Non necessarie**: basta la corrispondenza del nome. | Obbligatorie per evitare decine di metodi duplicati. |
| **Integrità del Dominio** | **Massima**: le classi di `domain` restano pure e intatte. | Rischio di dover alterare il dominio (`implements ...`). |
| **Controllo Compilatore** | Verificato a runtime (può sollevare eccezioni se il nome è errato). | Verificato a tempo di compilazione. |
| **Prestazioni** | Minimo overhead di riflessione ($\approx$ microsecondi, trascurabile nei test). | Massima velocità di esecuzione a livello di bytecode. |

---

# Compilazione del Documento in PDF

Per compilare questo documento tecnico con Pandoc e WeasyPrint:

```bash
pandoc tesi/programs/reflection_programs.md \
       -o tesi/programs/reflection_programs.pdf \
       --pdf-engine=weasyprint
```
