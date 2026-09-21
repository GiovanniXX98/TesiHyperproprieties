# Analisi Relazionale e Cartesian Hoare Logic (CHL)
## Studio dei Casi di Test di $k$-Safety e Analisi delle Violazioni nei Programmi Java

Questo documento analizza in dettaglio la suite di test relazionali implementata nel progetto, correlando i risultati ottenuti con i concetti formali della **Cartesian Hoare Logic (CHL)** presentati nell'articolo *"Cartesian Hoare Logic for Verifying k-Safety Properties"* (PLDI16).

Le proprietà di **$k$-safety** sono proprietà che non possono essere caratterizzate analizzando una singola traccia di esecuzione alla volta (come nella Hoare Logic classica per la sicurezza semplice), ma richiedono l'osservazione e la correlazione di **$k$ tracce di esecuzione simultanee**. Esempi classici includono la simmetria, l'antisimmetria, la transitività, il determinismo e la monotonia.

Attraverso la Cartesian Hoare Logic, queste proprietà vengono specificate tramite triple del tipo:
$$\langle \Phi \rangle \ S \ \langle \Psi \rangle$$
dove la precondizione $\Phi$ e la postcondizione $\Psi$ mettono in relazione variabili provenienti da $k$ esecuzioni differenti del programma $S$ (indicate con indici da $1$ a $k$).

Di seguito viene riportata l'analisi dettagliata di ciascun caso di studio presente nel codice Java del progetto.

---

## Indice delle Analisi

1. [Symmetry (Simmetria): `Document` vs `SignedDocument`](#1-symmetry-simmetria-document-vs-signeddocument)
2. [Determinism & Injective Bug (Determinismo ed Equivalenza): `OrderTrackingId`](#2-determinism--injective-bug-determinismo-ed-equivalenza-ordertrackingid)
3. [Sign Symmetry (Simmetria di Segno): `Task`](#3-sign-symmetry-simmetria-di-segno-task)
4. [Area Monotonicity & LSP (Monotonia dell'Area): `Rectangle` vs `Square`](#4-area-monotonicity--lsp-monotonia-dellarea-rectangle-vs-square)
5. [Structural Monotonicity (Monotonia Strutturale): La Gerarchia `Figure`](#5-structural-monotonicity-monotonia-strutturale-la-gerarchia-figure)
6. [Strict Distance Monotonicity & Information Loss (Monotonia Stretta della Distanza): `ComparazioneStringa`](#6-strict-distance-monotonicity--information-loss-monotonia-stretta-della-distanza-comparazionestringa)

---

### 1. Symmetry (Simmetria): `Document` vs `SignedDocument`

#### Specifica Formale in CHL ($k = 2$)
La simmetria della relazione di equivalenza `equals` richiede che per ogni coppia di oggetti, se il primo è uguale al secondo, allora il secondo deve essere uguale al primo:
$$\langle x_1 = y_2 \wedge y_1 = x_2 \rangle \ \text{equals}(x, y) \ \langle ret_1 = ret_2 \rangle$$

#### Analisi delle Classi
*   **`SignedDocument` (Corretta):**
    Implementa correttamente la simmetria gestendo esplicitamente il confronto bidirezionale sia con istanze della propria classe sia con istanze della superclasse `Document`:
    ```java
    if (o instanceof SignedDocument) { ... }
    else if (o instanceof Document) {
        return this.content.equals(((Document) o).content);
    }
    ```
    Se confrontiamo un `Document d` e un `SignedDocument sd` con lo stesso contenuto:
    *   `d.equals(sd)` valuta `sd instanceof Document` (vero) e confronta il contenuto $\rightarrow$ `true`.
    *   `sd.equals(d)` entra nel ramo `else if (o instanceof Document)` (vero per `d`) e confronta il contenuto $\rightarrow$ `true`.
    La proprietà è **rispettata** (il test riporta `[PASS] Symmetric`).

*   **`SignedDocumentbuggy` (Buggy):**
    Il metodo `equals` esegue una guardia restrittiva sul tipo dell'argomento:
    ```java
    if (!(o instanceof SignedDocumentbuggy)) return false;
    ```
    Se confrontiamo un `Document d` e un `SignedDocumentbuggy sdb` con lo stesso contenuto:
    *   `d.equals(sdb)` chiama `Document.equals` che verifica `sdb instanceof Document` (vero, in quanto sottoclasse) e restituisce `true`.
    *   `sdb.equals(d)` chiama `SignedDocumentbuggy.equals` che verifica `d instanceof SignedDocumentbuggy` (falso, in quanto `d` è la superclasse) e restituisce `false`.
    La proprietà di simmetria è **violata** (il test riporta infatti `[FAIL] non simmetria`).

---

### 2. Determinism & Injective Bug (Determinismo ed Equivalenza): `OrderTrackingId`

#### Specifica Formale in CHL ($k = 2$)
*   **Determinismo del codice Hash (Coerenza):** Se due oggetti sono uguali secondo `equals`, allora devono produrre lo stesso hashcode (2-safety):
    $$\langle x_1 = x_2 \rangle \ \text{hashCode}(x) \ \langle ret_1 = ret_2 \rangle$$
*   **Iniettività:** Oggetti diversi dovrebbero idealmente mappare a hashcode/identità diverse (sebbene le collisioni siano ammesse, l'uguaglianza dei campi chiave deve garantire l'equivalenza).

#### Analisi delle Classi
Questo test rivela un comportamento estremamente interessante ed evidenzia una discrepanza tra il codice sorgente e il bytecode precompilato nel file `programs.class`.

*   **Il Bug del Compilato in `programs.class`:**
    L'analisi del bytecode tramite `javap` mostra che `programs.hashcode(Object o)` è stato compilato chiamando direttamente il metodo standard `Object.hashCode()` e non il metodo `creaHash()` definito nelle classi di dominio:
    ```bytecode
    public static int hashcode(java.lang.Object);
      Code:
         0: aload_0
         1: invokevirtual #17  // Method java/lang/Object.hashCode:()I
         4: ireturn
    ```
    Di conseguenza, il test valuta la determinicità basandosi sull' `hashCode()` standard di Java.

*   **`OrderTrackingId` (Ritenuta "Corretta", ma Fallisce il Test):**
    La classe definisce un metodo `creaHash()`, ma **non fa l'override del metodo `hashCode()` standard di Java**, pur avendo ridefinito `equals(Object o)`.
    In Java, questa è una grave violazione del contratto di `Object`: due oggetti logicamente equivalenti (stesso `id` e stesso `storeid`) ereditano l' `hashCode()` di `Object` che si basa sull'identità allocativa (l'indirizzo di memoria).
    *   `o1` e `o2` sono istanziati come due oggetti distinti con lo stesso contenuto (`new OrderTrackingId("ID_101", "STORE_A")`).
    *   `o1.equals(o2)` restituisce `true`.
    *   Tuttavia, `programs.hashcode(o1)` e `programs.hashcode(o2)` restituiscono valori diversi poiché chiamano il `hashCode()` ereditato da `Object`.
    La proprietà di determinismo rispetto all'uguaglianza è **violata** a livello di runtime Java standard (il test riporta `[FAIL] non deterministic!`).

*   **`OrderTrackingIdbuggy` (Buggy, ma Passa il Test):**
    La classe buggy fa l'override sia di `equals` che di `hashCode()`:
    ```java
    @Override
    public int hashCode() {
        return valore != null ? valore.hashCode() : 0;
    }
    ```
    Poiché il campo `valore` è inizializzato a `null` e viene popolato solo invocando `creaHash()` (che non viene chiamato nel test), l'invocazione di `hashCode()` restituisce costantemente `0` per entrambi gli oggetti.
    *   `o1.hashCode()` = 0, `o2.hashCode()` = 0.
    *   I due hashcode sono identici (0 == 0), quindi il test valuta `o1.equals(o2)` sui due interi e restituisce `true`.
    La proprietà di determinismo viene **apparentemente rispettata** (il test riporta `[PASS] deterministic`), ma la classe nasconde **due gravissimi bug**:
    1.  **Bug di Iniettività (Dominio):** Il metodo `equals` confronta unicamente l' `id` ignorando completamente lo `storeid`:
        ```java
        return other.id.equals(this.id); // Ignora storeid
        ```
        Questo significa che due ordini completamente diversi provenienti da negozi diversi ma con lo stesso ID di tracciamento collidono logicamente.
    2.  **Bug dello Stato Mutabile dell'Hash:** L' `hashCode` dipende dallo stato mutabile del campo `valore`, violando le linee guida di design di Java. Inoltre, restituire sempre 0 quando non calcolato vanifica l'efficienza di qualsiasi struttura dati basata su hash (es. `HashMap`).

---

### 3. Sign Symmetry (Simmetria di Segno): `Task`

#### Specifica Formale in CHL ($k = 2$)
L'operatore di confronto `compareTo` deve rispettare l'antisimmetria dei segni dei risultati (proprietà $P_1$ dei comparatori nel paper CHL):
$$\langle \text{true} \rangle \ \text{compare}(x, y) \ \langle \text{sgn}(ret_1) = -\text{sgn}(ret_2) \rangle$$
Dove $ret_1$ è il risultato di $x.\text{compareTo}(y)$ e $ret_2$ è il risultato di $y.\text{compareTo}(x)$.

#### Analisi delle Classi
*   **`Task` (Corretta):**
    L'ordinamento mette prima le emergenze (`isEmergency = true`). Se lo stato di emergenza è identico, ordina per ID numerico. Questa implementazione rispetta la consistenza ed è pienamente **conforme** alla simmetria dei segni. Il test relazionale è **superato** (`[PASS]`).

*   **`Taskbuggy` (Buggy, ma Passa il Test):**
    Il codice di `compareTo` in `Taskbuggy` presenta la seguente logica:
    ```java
    if (this.isEmergency || t.isEmergency)
        return Integer.compare(this.id, t.id);
    return Integer.compare(this.id, t.id);
    ```
    Notiamo che in ogni possibile percorso d'esecuzione, il metodo si riduce a restituire `Integer.compare(this.id, t.id)`.
    *   Sebbene il commento nel codice indichi una violazione di antisimmetria nominale ("Entrambi dicono di venire prima dell'altro se c'è un'emergenza"), all'atto pratico il compilatore esegue un ordinamento basato unicamente sull' `id`.
    *   Poiché la relazione d'ordine indotta da `Integer.compare` sugli ID interi è un ordine totale matematicamente perfetto, essa rispetta rigorosamente l'antisimmetria e la simmetria dei segni.
    La proprietà di $k$-safety algebrica è **rispettata** (il test riporta `[PASS]`), ma la classe **viola gravemente la specifica funzionale**, in quanto lo stato di emergenza (`isEmergency`) viene completamente ignorato nella prioritizzazione dei task.

---

### 4. Area Monotonicity & LSP (Monotonia dell'Area): `Rectangle` vs `Square`

#### Specifica Formale in CHL ($k = 2$)
Dato un operatore che modifica le dimensioni aumentandole, l'area risultante deve essere monotona crescente rispetto all'area iniziale:
$$\langle \text{width}_1 \le \text{width}_2 \wedge \text{height}_1 \le \text{height}_2 \rangle \ S \ \langle \text{area}_1 \le \text{area}_2 \rangle$$

#### Analisi delle Classi
Questo esempio incarna la classica violazione del **Principio di Sostituzione di Liskov (LSP)** sotto la lente della monotonia relazionale.

*   **`Rectangle` (Corretto):**
    Le dimensioni di larghezza e altezza sono indipendenti. Aumentando una delle due dimensioni o entrambe, l'area aumenta o rimane costante in modo perfettamente monotono. La proprietà è **rispettata** (il test tra due rettangoli riporta `[PASS]`).

*   **`Square` (Buggy per LSP):**
    La classe `Square` eredita da `Rectangle` ma impone l'invariante di classe per cui `width == height`. Per mantenere questo invariante, l'override dei setter costringe entrambe le dimensioni ad allinearsi al valore modificato.
    Nel test di monotonia:
    *   $R_1$ è un `Rectangle(10, 30)` $\rightarrow$ $\text{Area}_1 = 300$.
    *   $R_2$ (sostituito con un'istanza di `Square`) è un `Square(11)` $\rightarrow$ $\text{Area}_2 = 121$.
    Sebbene l'input del lato/larghezza di $R_2$ ($11$) sia maggiore della larghezza di $R_1$ ($10$), l'area finale è drasticamente diminuita ($121 < 300$) a causa del vincolo implicito sull'altezza che è scesa da $30$ a $11$.
    Questo comportamento rappresenta una **violazione della monotonia** dovuta a un design orientato agli oggetti scorretto (il test riporta `[FAIL] Area decreased despite larger input!`).

---

### 5. Structural Monotonicity (Monotonia Strutturale): La Gerarchia `Figure`

#### Specifica Formale in CHL ($k = 2$)
Se una classe $B$ eredita da una classe $A$, l'insieme delle sue capacità pubbliche (metodi pubblici totali, inclusi quelli ereditati) deve essere un soprainsieme (o uguale) di quello di $A$. Di conseguenza, la cardinalità deve essere monotona:
$$\langle A \le_{\text{subclass}} B \rangle \ \text{countPublicMethods}() \ \langle \text{count}(A) \le \text{count}(B) \rangle$$

#### Analisi delle Classi
*   **Gerarchia Corretta (`Figure1` $\rightarrow$ `Figure2` $\rightarrow$ `Figure3`):**
    Ogni livello della gerarchia aggiunge un nuovo metodo d'istanza pubblico (`m1()`, `m2()`, `m3()`).
    *   `Figure1` ha 1 metodo pubblico.
    *   `Figure2` ha 2 metodi pubblici (eredita `m1`, aggiunge `m2`).
    *   `Figure3` ha 3 metodi pubblici (eredita `m1` e `m2`, aggiunge `m3`).
    La monotonia strutturale è **rispettata** ($1 \le 2 \le 3$) e il test riporta `[PASS]`.

*   **Gerarchia Buggy (`Figurebuggy1` $\rightarrow$ `Figurebuggy2` $\rightarrow$ `Figurebuggy3`):**
    *   `Figurebuggy1` introduce 5 metodi statici (`s1`..`s5`) e 3 metodi d'istanza (`m1`..`m3`). Il totale dei metodi pubblici contati tramite reflection (che include i metodi statici del tipo) è pari a $8$.
    *   `Figurebuggy2` eredita da `Figurebuggy1` ma si limita a fare l'override del metodo `m2()`. Non aggiunge nuovi metodi. Il totale dei metodi pubblici è ancora $8$.
    *   `Figurebuggy3` eredita da `Figurebuggy2` e fa l'override del metodo `m3()`. Il totale rimane $8$.
    Poiché $8 \le 8 \le 8$, la monotonia strutturale in termini di conteggio grezzo è **matematicamente rispettata** e il test riporta `[PASS]`.
    Tuttavia, questo evidenzia un limite dei test puramente quantitativi: la classe derivata eredita metodi statici ed effettua override senza estendere realmente l'interfaccia comportamentale pubblica. Rappresenta quindi un "anti-pattern" strutturale pur non violando la monotonia formale delle dimensioni.

---

### 6. Strict Distance Monotonicity & Information Loss (Monotonia Stretta della Distanza): `ComparazioneStringa`

#### Specifica Formale in CHL ($k = 3$)
Se tre stringhe sono ordinate per lunghezza in modo strettamente crescente ($s_1 < s_2 < s_3$), allora la distanza metrica (la differenza di lunghezza) tra gli estremi remoti deve essere strettamente maggiore (o uguale) della distanza tra elementi adiacenti vicini:
$$\langle \text{len}(s_1) < \text{len}(s_2) < \text{len}(s_3) \rangle \ \text{compare} \ \langle \text{dist}(s_3, s_2) \ge \text{dist}(s_2, s_1) \rangle$$

#### Analisi delle Classi
Questo test rivela un affascinante paradosso matematico indotto dal fenomeno dell'**Assertion Masking** (o mascheramento delle asserzioni a causa di perdita di informazione metrica).

1.  **L'Ipotesi Fallace del Test:**
    La condizione impostata nel test `RandomTestGenerator3.java` verifica se la distanza tra gli elementi remoti `s3` e `s2` è maggiore o uguale della distanza tra gli elementi adiacenti `s2` e `s1`:
    $$\text{dist}(s_3, s_2) \ge \text{dist}(s_2, s_1)$$
    Matematicamente, per tre elementi distribuiti casualmente in modo crescente $l_1 < l_2 < l_3$, la differenza $l_3 - l_2$ **non è necessariamente** superiore a $l_2 - l_1$. Ad esempio, per lunghezze $10 < 20 < 24$, abbiamo:
    *   $\text{dist}(24, 20) = 4$
    *   $\text{dist}(20, 10) = 10$
    Poiché $4 \ge 10$ è falso, un calcolo *esatto* della distanza farà inevitabilmente fallire questa asserzione.

2.  **`ComparazioneStringabuggy` (In realtà Calcolo Metrico Corretto, ma Fallisce il Test):**
    Questa classe implementa la distanza esatta calcolando la differenza aritmetica delle lunghezze:
    ```java
    return this.valore.length() - other.valore.length();
    ```
    Poiché preserva fedelmente la metrica esatta, incappa nell'ipotesi fallace del test descritta sopra quando i valori casuali presentano un intervallo finale più piccolo di quello iniziale (es. `len=10`, `len=20`, `len=24`).
    Il test fallisce ingiustamente riportando `[FAIL] Metric information lost!` (il che è un paradosso, poiché è proprio questa classe a conservare l'informazione metrica esatta!).

3.  **`ComparazioneStringa` (In realtà Normalizzazione Buggy, ma Passa il Test):**
    Questa classe normalizza il confronto restituendo solo il segno (1, 0, -1) tramite `Integer.compare()`:
    ```java
    return Integer.compare(this.valore.length(), other.valore.length());
    ```
    In questo modo, per qualsiasi coppia di stringhe in cui la prima sia più lunga della seconda, il metodo restituisce sempre `1`.
    *   `dist(s3, s2)` restituisce `1` (poiché $l_3 > l_2$).
    *   `dist(s2, s1)` restituisce `1` (poiché $l_2 > l_1$).
    *   La condizione del test diventa $1 \ge 1$, che è banamente **sempre vera**.
    La proprietà viene **apparentemente rispettata** (il test riporta `[PASS] Strict monotonicity satisfied`).
    Si tratta di un classico esempio di **Assertion Masking**: la perdita intenzionale di precisione metrica (normalizzazione del segno) appiattisce le distanze e nasconde la variabilità dei dati reali, permettendo a un test mal progettato di passare indisturbato.

---

## Conclusioni Metodologiche

Lo studio di questi casi evidenzia lezioni fondamentali per la verifica formale del software e per il design orientato agli oggetti:

1.  **Il Contratto di Equivalenza in Java:** Quando si ridefinisce `equals`, fare l'override coerente di `hashCode` non è solo una raccomandazione stilistica, ma un requisito fondamentale per la proprietà relazionale di **Determinismo**. La classe `OrderTrackingId` mostra come un'omissione porti al fallimento del determinismo a runtime.
2.  **I Limiti dei Test Puramente Algebrici:** La classe `Taskbuggy` dimostra che un programma può soddisfare tutti i vincoli relazionali formali di un ordinamento totale (passando i relativi test di $k$-safety) pur essendo completamente errato sul piano dei requisiti di business (ignorando la priorità).
3.  **Il Pericolo della Perdita di Informazione nei Test:** Il paradosso di `ComparazioneStringa` ci ricorda che normalizzare l'output di funzioni ricche (come la distanza o la differenza metrica) in valori discreti binari/ternari (segno) maschera la perdita di informazione e rende i test ciechi a violazioni reali, o al contrario, fa apparire errate le implementazioni metriche corrette a causa di asserzioni mal formulate.
