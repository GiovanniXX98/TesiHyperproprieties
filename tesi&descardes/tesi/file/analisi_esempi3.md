# Analisi Relazionale e Cartesian Hoare Logic (CHL) — Parte III
## Hyperproperties negli Iteratori: Idempotenza e Non-Interferenza

Questo documento estende l'analisi relazionale della [Parte I](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) e della [Parte II](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi2.md) con due casi di studio focalizzati sul pattern **Iterator** di Java, dimostrando come le proprietà di $k$-safety emergano in operazioni fondamentali della programmazione quotidiana.

---

## Indice delle Analisi

1–6. [Casi di studio §1–§6](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) — Parte I
7. [Information Leakage nell'ISN di TCP](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi2.md) — Parte II
8. [**Idempotenza di `hasNext()`: `SimpleIterator` vs `SimpleIteratorBuggy`**](#8-idempotenza-di-hasnext-simpleiterator-vs-simpleiteratorbuggy) — Questo documento
9. [**Non-Interferenza tra Iteratori: `SharedCollection` vs `SharedCollectionBuggy`**](#9-non-interferenza-tra-iteratori-sharedcollection-vs-sharedcollectionbuggy) — Questo documento

---

### 8. Idempotenza di `hasNext()`: `SimpleIterator` vs `SimpleIteratorBuggy`

#### Specifica Formale in CHL ($k = 2$)

L'idempotenza di `hasNext()` richiede che due invocazioni consecutive sullo stesso stato dell'iteratore producano lo stesso risultato **senza alterare lo stato interno**:

$$\langle \text{stato}_1 = \text{stato}_2 \rangle \ \text{hasNext}() \ \langle ret_1 = ret_2 \wedge \text{stato}_1' = \text{stato}_2' \rangle$$

Questa è una proprietà di **2-safety** perché non può essere verificata osservando una singola chiamata a `hasNext()`: una singola invocazione restituisce un booleano perfettamente valido. Il difetto emerge **solo** confrontando il comportamento di due invocazioni successive.

#### Analisi delle Classi

*   **`SimpleIterator` (Corretta):**
    Il metodo `hasNext()` è una **funzione pura** che non modifica lo stato dell'iteratore:
    ```java
    @Override
    public boolean hasNext() {
        return cursor < data.length; // Nessun side-effect
    }
    ```
    Chiamare `hasNext()` 1 volta o 100 volte senza invocare `next()` non altera il cursore. Il successivo `next()` restituirà sempre l'elemento corretto ($\text{data}[0]$ se è la prima iterazione).

    **Esempio di esecuzione:**
    *   `hasNext()` → `true` (cursor = 0, invariato)
    *   `hasNext()` → `true` (cursor = 0, invariato)
    *   `next()` → `data[0]` ✓ (cursor avanza a 1)

    La proprietà di idempotenza è **rispettata** (il test riporta `[PASS] Idempotent` e `[PASS] Correct element`).

*   **`SimpleIteratorBuggy` (Buggy):**
    Il metodo `hasNext()` ha un **side-effect** che avanza il cursore:
    ```java
    @Override
    public boolean hasNext() {
        if (cursor < data.length) {
            cursor++; // BUG: side-effect!
            return true;
        }
        return false;
    }
    ```
    Due chiamate consecutive a `hasNext()` senza `next()` avanzano il cursore di 2 posizioni, causando la **perdita (skip) di un elemento**:

    **Esempio di esecuzione (data = [10, 20, 30]):**
    *   `hasNext()` → `true` (cursor: 0 → 1)
    *   `hasNext()` → `true` (cursor: 1 → 2) — ⚠️ l'elemento `data[0]` è stato saltato!
    *   `next()` → `data[1]` = 20 ✗ (ci si aspettava `data[0]` = 10)

    La proprietà di idempotenza è **violata**: sebbene entrambe le chiamate a `hasNext()` restituiscano `true` (il valore di ritorno appare corretto), lo **stato interno** è cambiato, causando la perdita di elementi nella successiva chiamata a `next()` (il test riporta `[PASS] Idempotent` per il valore di ritorno ma `[FAIL] Element skipped!` per l'elemento restituito).

#### Connessione con la Tesi

Questo caso è particolarmente significativo perché dimostra un aspetto cruciale delle hyperproperties: **il valore di ritorno di `hasNext()` è identico in entrambe le chiamate** (`true` == `true`). Se il test verificasse solo il valore di ritorno, il bug passerebbe inosservato — esattamente come `Taskbuggy` (§3) passa il test di antisimmetria pur violando la specifica funzionale.

Il difetto è nello **stato nascosto**: è la relazione tra lo stato prima e dopo la chiamata (una proprietà della *coppia* di invocazioni) a rivelare il bug. Questo è un caso puro di **hyperproperty**: la proprietà non è esprimibile come vincolo su una singola invocazione.

---

### 9. Non-Interferenza tra Iteratori: `SharedCollection` vs `SharedCollectionBuggy`

#### Specifica Formale in CHL ($k = 2$)

Due iteratori creati sulla stessa collezione devono essere **indipendenti**: avanzare l'iteratore 1 non deve influenzare lo stato dell'iteratore 2. Formalmente:

$$\langle \text{coll}_1 = \text{coll}_2 \rangle \ \text{createIterator}().\text{next}() \ \langle ret_1 = ret_2 \rangle$$

Questa proprietà è strutturalmente **identica** al caso dell'ISN TCP (§7): due "sessioni" (iteratori) sulla stessa "risorsa" (collezione) devono operare in modo scorrelato. Il leakage di stato tra iteratori è l'analogo esatto del leakage di ISN tra connessioni TCP.

#### Analisi delle Classi

*   **`SharedCollection` (Corretta):**
    Ogni invocazione di `iterator()` crea un iteratore con il proprio **cursore locale**:
    ```java
    @Override
    public Iterator<Integer> iterator() {
        return new Iterator<Integer>() {
            private int cursor = 0; // Cursore locale, indipendente
            // ...
        };
    }
    ```
    Due iteratori sulla stessa collezione operano in modo completamente indipendente:

    **Esempio di esecuzione (data = [10, 20, 30]):**
    *   `iter1 = collection.iterator()` → cursore_1 = 0
    *   `iter2 = collection.iterator()` → cursore_2 = 0
    *   `iter1.next()` → 10 (cursore_1 = 1)
    *   `iter2.next()` → 10 (cursore_2 = 1) ✓ — non influenzato da iter1

    La proprietà di non-interferenza è **rispettata** (il test riporta `[PASS] Iterators independent`).

*   **`SharedCollectionBuggy` (Buggy):**
    Tutti gli iteratori condividono un **cursore globale**, campo dell'istanza della collezione:
    ```java
    public class SharedCollectionBuggy implements Iterable<Integer> {
        private int globalCursor = 0; // BUG: condiviso tra tutti gli iteratori

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<Integer>() {
                @Override
                public Integer next() {
                    return data[globalCursor++]; // Legge e modifica il cursore globale
                }
            };
        }
    }
    ```
    Avanzare un iteratore modifica il `globalCursor`, influenzando tutti gli altri:

    **Esempio di esecuzione (data = [10, 20, 30]):**
    *   `iter1 = collection.iterator()` → globalCursor = 0
    *   `iter2 = collection.iterator()` → globalCursor = 0 (stesso riferimento!)
    *   `iter1.next()` → 10 (globalCursor: 0 → 1)
    *   `iter2.next()` → 20 ✗ (globalCursor: 1 → 2, ci si aspettava 10!)

    La proprietà di non-interferenza è **violata** (il test riporta `[FAIL] State leaked between iterators!`).

#### Analogia Strutturale con il Caso ISN TCP (§7)

L'analogia tra `SharedCollectionBuggy` e `TcpStackBuggy` è strutturalmente precisa:

| Componente | `TcpStackBuggy` (§7) | `SharedCollectionBuggy` (§9) |
|---|---|---|
| Stato condiviso | `globalCounter` | `globalCursor` |
| Entità indipendenti | Connessioni TCP | Iteratori |
| Operazione | `generateISN()` | `next()` |
| Effetto del bug | ISN predicibile tra sessioni | Elementi saltati tra iteratori |
| Correlazione | $\text{ISN}_2 = \text{ISN}_1 + \Delta$ | $\text{elem}_2 = \text{data}[\text{pos}_1 + 1]$ |
| Attacco/Conseguenza | TCP Sequence Prediction Attack | Dati persi o duplicati nell'iterazione |
| Proprietà violata | Non-correlazione (2-safety) | Non-interferenza (2-safety) |

In entrambi i casi:
1.  Una **singola sessione/iteratore** funziona perfettamente.
2.  Il bug emerge **solo** osservando $k \ge 2$ sessioni/iteratori simultanei.
3.  La causa radice è uno **stato mutabile globale** che introduce correlazione tra entità che dovrebbero essere indipendenti.

---

## Tabella Riepilogativa Completa (§1–§9)

| # | Caso di Studio | $k$ | Proprietà CHL | Singola Traccia | Multi-Traccia ($k \ge 2$) |
|---|---|---|---|---|---|
| 1 | `SignedDocumentbuggy` | 2 | Simmetria di `equals` | `equals` restituisce un booleano valido | La direzione del confronto altera il risultato |
| 2 | `OrderTrackingId` | 2 | Determinismo di `hashCode` | `hashCode` restituisce un intero valido | Due oggetti uguali producono hash diversi |
| 3 | `Taskbuggy` | 2 | Antisimmetria di `compareTo` | Il comparatore ordina correttamente | La priorità di emergenza viene ignorata |
| 4 | `Square` | 2 | Monotonia dell'area | L'area viene calcolata correttamente | L'area decresce nonostante input maggiori |
| 5 | `Figurebuggy` | 2 | Monotonia strutturale | La classe funziona correttamente | La gerarchia non estende l'interfaccia |
| 6 | `ComparazioneStringa` | 3 | Monotonia della distanza | Il confronto restituisce un valore valido | L'informazione metrica viene mascherata |
| 7 | `TcpStackBuggy` | 2 | Non-correlazione ISN | Il pacchetto TCP è valido | L'ISN è predicibile tra sessioni |
| **8** | **`SimpleIteratorBuggy`** | **2** | **Idempotenza di `hasNext()`** | **`hasNext()` restituisce un booleano valido** | **Lo stato interno cambia, elementi saltati** |
| **9** | **`SharedCollectionBuggy`** | **2** | **Non-interferenza tra iteratori** | **Un singolo iteratore funziona** | **Leakage di stato tra iteratori** |

---

## Conclusioni Metodologiche (Aggiornamento)

I casi §8 e §9 completano il quadro delle hyperproperties con due osservazioni fondamentali:

1.  **L'Idempotenza come Hyperproperty Nascosta:** Il caso `SimpleIteratorBuggy` dimostra che anche operazioni apparentemente "di sola lettura" come `hasNext()` possono violare proprietà di $k$-safety se contengono side-effect nascosti. In un framework di testing tradizionale (singola traccia), il bug è completamente invisibile: il valore di ritorno è corretto. Solo il confronto relazionale tra $k=2$ invocazioni rivela l'alterazione dello stato.

2.  **Lo Stato Globale come Anti-Pattern per le Hyperproperties:** I casi §7 (ISN TCP) e §9 (iteratori condivisi) convergono sulla stessa causa radice: lo stato mutabile globale. Che si tratti di un `globalCounter` in un protocollo di rete o di un `globalCursor` in una struttura dati, l'effetto è identico — una correlazione tra entità che dovrebbero essere indipendenti, rilevabile solo attraverso l'osservazione simultanea di $k \ge 2$ tracce di esecuzione.

3.  **Dalla Rete alla Struttura Dati — Universalità delle Hyperproperties:** La progressione dei casi di studio (§1–§6: proprietà algebriche OOP → §7: sicurezza di rete → §8–§9: strutture dati) dimostra che le proprietà di $k$-safety non sono confinate a un dominio specifico, ma rappresentano una classe universale di requisiti software che attraversa tutti i livelli di astrazione.
