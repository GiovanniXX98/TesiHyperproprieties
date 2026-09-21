# Analisi del Fuzzing per la Simmetria (2-Safety)
## State Space Explosion, Probabilità di Collisione e Falsi Negativi

---

## 1. Introduzione e Obiettivo

La **Simmetria** è una classica proprietà di **2-Safety** definita sulla relazione di equivalenza del metodo `equals`:
$$\forall x, y \quad (x.\text{equals}(y) \iff y.\text{equals}(x))$$

Nei benchmark classici del dominio della simmetria (ispirati a *Effective Java* di Joshua Bloch e alla letteratura su *Cartesian Hoare Logic* come *Descartes*), la violazione della simmetria si verifica tipicamente in scenari di **sottotipizzazione asimmetrica** o di **interoperabilità non riflessiva**:
- La superclasse (o tipo base) accetta il confronto ignorando i campi estesi della sottoclasse.
- La sottoclasse rifiuta il confronto se l'argomento non è un'istanza esatta del proprio tipo (`!(o instanceof SubClass)`).

Quando applichiamo il **Fuzzing (Random Testing)** per verificare questa proprietà, emergono due diverse interpretazioni metodologiche con comportamenti probabilistici radicalmente differenti.

---

## 2. Il Dualismo Metodologico: Intento A vs Intento B

### Intento A: Fuzzing Semantico / Guidato (Stato Condiviso)
* **Principio**: Si assume che l'analista voglia verificare se la relazione tra una classe base e una sottoclasse sia simmetrica a parità di stato comune.
* **Generazione degli input**: Le coordinate o i valori base sono estratti casualmente ma **condivisi** tra i due oggetti:
  $$p = \text{Point}(x, y), \quad cpb = \text{ColorPointBuggy}(x, y, \text{"RED"})$$
* **Esito**:
  - $p.\text{equals}(cpb) \rightarrow \text{true}$
  - $cpb.\text{equals}(p) \rightarrow \text{false}$
  - **Risultato**: $100\%$ di bug rilevati sia in spazio ristretto che in spazio ampio.

---

### Intento B: Fuzzing Cieco (Ingressi Totalmente Indipendenti)
* **Principio**: Il fuzzer non conosce la semantica interna delle classi ed estrae tuple di input indipendenti da un dominio casuale:
  $$(x_1, y_1) \sim \mathcal{U}(0, N), \quad (x_2, y_2) \sim \mathcal{U}(0, N)$$
  $$p = \text{Point}(x_1, y_1), \quad cpb = \text{ColorPointBuggy}(x_2, y_2, \text{"RED"})$$
* **Esito**:
  - $cpb.\text{equals}(p)$ è **sempre `false`**.
  - $p.\text{equals}(cpb)$ è `true` **se e solo se** $(x_1 = x_2) \land (y_1 = y_2)$.
  - Se le coordinate non collidono: $\text{false} == \text{false} \rightarrow \text{PASS}$ (Simmetria rispettata per caso!).
* **Risultato**:
  - In **Spazio Ristretto** ($N = 3$): le collisioni accidentali sono frequenti ($\approx 11\%$). Il fuzzer trova il bug.
  - In **Spazio Ampio** ($N = 10.000$): la probabilità di collisione crolla a $10^{-8}$. Su $100.000$ test la probabilità di rilevare il bug è prossima allo $0\% \rightarrow$ **FALSO NEGATIVO**.

---

## 3. Estensione del Concetto a Tutti i Benchmark di Simmetria

Il principio analizzato per `ColorPointBuggy` si applica **identicamente a tutte e quattro le classi benchmark** del dominio:

| Benchmark | Classe Base / Safe | Classe Buggy | Condizione di Violazione Simmetrica | Probabilità Collisione (Spazio Ristretto) | Probabilità Collisione (Spazio Ampio) |
|---|---|---|---|---|---|
| **1. Point / ColorPoint** | `ColorPoint` (Composizione) | `ColorPointBuggy` (Ereditarietà) | $x_1 = x_2 \land y_1 = y_2$ | $\frac{1}{3} \times \frac{1}{3} = \frac{1}{9} \approx 11.1\%$ | $\frac{1}{10^4} \times \frac{1}{10^4} = 10^{-8} \rightarrow \mathbf{0\%}$ |
| **2. CaseInsensitiveString** | `CaseInsensitiveString` | `CaseInsensitiveStringBuggy` | $s_1.\text{equalsIgnoreCase}(s_2)$ | Pool di 6 stringhe $\approx \mathbf{50\%}$ | Stringhe casuali univoche $\rightarrow \mathbf{0\%}$ |
| **3. DateTimestamp** | `DateTimestamp` | `DateTimestampBuggy` | $t_1 = t_2$ | $\frac{1}{3} \approx \mathbf{33.3\%}$ | $\frac{1}{10^6} \rightarrow \mathbf{0\%}$ |
| **4. Document** | `SignedDocument` | `SignedDocumentbuggy` | $\text{content}_1 = \text{content}_2$ | $\frac{1}{3} \approx \mathbf{33.3\%}$ | $\frac{1}{10^6} \rightarrow \mathbf{0\%}$ |

---

### Dettaglio Analitico per Benchmark

### 1. `Point` e `ColorPointBuggy`
- **Meccanica**: `Point.equals` valuta solo $(x, y)$ su qualsiasi istanza di `Point`. `ColorPointBuggy.equals` richiede `instanceof ColorPointBuggy`.
- **Fuzzing Cieco**:
  $$P(\text{Bug}) = P(x_1 = x_2 \land y_1 = y_2) = \frac{1}{N^2}$$
  Con $N = 10.000$, $P(\text{Bug}) = 10^{-8}$. Su $100.000$ esecuzioni, $E[\text{Bug}] = 0.001$.
  $\implies$ **Falso Negativo garantito al 99.9%**.

### 2. `CaseInsensitiveStringBuggy` vs `java.lang.String`
- **Meccanica**: La versione buggy tenta di interoperare con `String`:
  ```java
  if (o instanceof String) return s.equalsIgnoreCase((String) o);
  ```
  Tuttavia, `String.equals(cisb)` restituisce tassativamente `false`.
- **Fuzzing Cieco**:
  - Nello spazio ristretto con pool di collisione ridotto: la corrispondenza case-insensitive avviene frequentemente ($\approx 50\%$).
  - Nello spazio ampio con stringhe generate come `"FixedString"` vs `"RandomString_" + random.nextInt(100000)`: la probabilità di collisione è $0$, entrambi i metodi restituiscono `false`, mascherando completamente l'asimmetria.

### 3. `DateTimestamp` e `DateTimestampBuggy`
- **Meccanica**: `DateTimestampBuggy` aggiunge `nanos` ed estende `DateTimestamp`.
- **Fuzzing Cieco**:
  - $dt.\text{equals}(dtb) = (t_1 == t_2)$
  - $dtb.\text{equals}(dt) = \text{false}$ (poiché $dt$ non ha il campo `nanos` ed è rigettato da `instanceof DateTimestampBuggy`).
  - La violazione accade solo quando $t_1 = t_2$:
    - In spazio ristretto ($N = 3$): $P(t_1 = t_2) = \frac{1}{3} \approx 33.3\%$.
    - In spazio ampio ($N = 10^6$): $P(t_1 = t_2) = 10^{-6} \implies 0$ bug trovati su $10^5$ iterazioni.

### 4. `Document` e `SignedDocumentbuggy`
- **Meccanica**: `Document` confronta solo il testo `content`. `SignedDocumentbuggy` richiede che l'oggetto sia firmato.
- **Fuzzing Cieco**:
  - $d.\text{equals}(sdb) = (c_1.\text{equals}(c_2))$
  - $sdb.\text{equals}(d) = \text{false}$
  - La violazione richiede $c_1 = c_2$:
    - In spazio ristretto ($N = 3$): $\approx 33.3\%$ bug rilevati.
    - In spazio ampio ($N = 10^6$): $0$ bug rilevati.

---

## 4. Perché in Antisimmetria (`Task` vs `Taskbuggy`) lo Spazio Ampio non dava 0%?

Nel test di **Antisimmetria** ([AntisymmetryTestGenerator.java](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/testing/AntisymmetryTestGenerator.java)), lo spazio ampio con `id` fino a $10.000$ rilevava comunque circa **$25.250$ bug su $100.000$ ($25.25\%$)**.

### La ragione architetturale:
In `Taskbuggy.java`:
```java
public int compareTo(Task o) {
    if (this.emergency && o.emergency) {
        return 1; // <--- BUG!
    }
    // ...
}
```
L'attributo `emergency` è un valore **booleano discreto a 2 soli stati**:
$$P(\text{emergency}_1 = \text{true} \land \text{emergency}_2 = \text{true}) = \frac{1}{2} \times \frac{1}{2} = \frac{1}{4} = 25\%$$

Quando entrambi i task hanno `emergency = true`:
- $tb_1.\text{compareTo}(tb_2) = 1$
- $tb_2.\text{compareTo}(tb_1) = 1$
- Poiché $1 > 0$ e $1 > 0$, l'antisimmetria è violata immediatamente, **indipendentemente dal valore di `id`** (anche se `id` varia tra $0$ e $1.000.000$).

Nei benchmark di Simmetria, invece, la violazione è vincolata all'uguaglianza dei campi dimensionali continui o ad alta cardinalità (coordinate spaziali, timestamp, stringhe), ed è per questo che lo spazio ampio azzera le collisioni se gli input sono generati in modo indipendente.

---

## 5. Conclusioni e Valore per la Tesi

Questo confronto evidenzia uno dei contributi teorici centrali della tesi:
1. **Il Limite Fondamentale del Fuzzing per le Iperproprietà (k-Safety)**:
   Il testing casuale black-box soffre intrinsecamente del problema dello *State Space Explosion*. Senza un oracolo differenziale e senza vincoli semantici generativi, il fuzzing scambia un'assenza di collisioni accidentali per correttezza del programma (**Falso Negativo**).
2. **Superiorità dei Metodi Formali (Cartesian Hoare Logic & Descartes)**:
   Mentre il fuzzing necessita di uno spazio ristretto per provocare collisioni, la verifica formale relazionale (come la logica di Hoare cartesiana) analizza simbolicamente i percorsi di esecuzione paralleli delle $k$ copie del programma, dimostrando la violazione della 2-Safety indipendentemente dalla grandezza del dominio degli input.
