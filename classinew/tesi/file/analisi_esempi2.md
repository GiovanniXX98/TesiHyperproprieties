# Analisi Relazionale e Cartesian Hoare Logic (CHL) — Parte II
## Appendice: Caso di Studio di Rete e Sicurezza dei Protocolli
(aggiungere che e  un problema della riservatezza sono anche di piu sulla sicureza i pilastri controllo?)
Questo documento estende l'analisi relazionale della [Parte I](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) con un caso di studio proveniente dal dominio della **sicurezza di rete**, dimostrando come le proprietà di $k$-safety e la **Cartesian Hoare Logic (CHL)** si applichino non solo a programmi applicativi, ma anche a protocolli di comunicazione e stack di rete.

---

## Indice delle Analisi

1. [Symmetry (Simmetria): `Document` vs `SignedDocument`](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) — Parte I
2. [Determinism & Injective Bug (Determinismo ed Equivalenza): `OrderTrackingId`](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) — Parte I
3. [Sign Symmetry (Simmetria di Segno): `Task`](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) — Parte I
4. [Area Monotonicity & LSP (Monotonia dell'Area): `Rectangle` vs `Square`](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) — Parte I
5. [Structural Monotonicity (Monotonia Strutturale): La Gerarchia `Figure`](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) — Parte I
6. [Strict Distance Monotonicity & Information Loss (Monotonia Stretta della Distanza): `ComparazioneStringa`](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) — Parte I
7. [**Information Leakage nell'Initial Sequence Number (ISN) di TCP: `TcpStack` vs `TcpStackBuggy`**](#7-information-leakage-nellisn-di-tcp-tcpstack-vs-tcpstackbuggy) — **Questo documento**

---

### 7. Information Leakage nell'Initial Sequence Number (ISN) di TCP: `TcpStack` vs `TcpStackBuggy`

#### Contesto Storico e Motivazione

La vulnerabilità storica degli stack TCP/IP derivava dal fatto che l'**Initial Sequence Number (ISN)** — il numero di sequenza iniziale scambiato durante il 3-way handshake di una connessione TCP — veniva calcolato in base a un **timer incrementale fisso** o tramite passaggi completamente **deterministici**.

Questo difetto è stato sfruttato in uno degli attacchi informatici più celebri della storia: il **25 dicembre 1994**, Kevin Mitnick utilizzò un *TCP Sequence Number Prediction Attack* combinato con *IP Spoofing* per compromettere il sistema di Tsutomu Shimomura, dimostrando empiricamente la vulnerabilità dei sistemi con ISN predicibili.

La mitigazione è stata formalizzata da **Steve Bellovin** nell'**RFC 1948** (maggio 1996), *"Defending Against Sequence Number Attacks"*, che ha introdotto l'uso di funzioni crittografiche per la generazione degli ISN.

---

#### Specifica Formale in CHL ($k = 2$)

Se consideriamo due sessioni di connessione TCP distinte ($k = 2$) avviate a breve distanza di tempo o nelle stesse condizioni iniziali, la proprietà di **non-interferenza** (ovvero l'assenza di leakage di informazione sulla sicurezza) richiede che un attaccante esterno **non possa correlare** i due numeri di sequenza:

$$\langle \text{connessioni\_distinte}(x_1, x_2) \rangle \ \text{TCP\_Init}() \ \langle \text{ISN}_1 \neq \text{funzione\_prevedibile}(\text{ISN}_2) \rangle$$

Più formalmente, se indichiamo con $\text{generateISN}$ la funzione che produce l'ISN per una connessione, la proprietà di **indistinguibilità** (2-safety) richiede:

$$\langle \text{conn}_1 \neq \text{conn}_2 \rangle \ \text{generateISN}(\text{conn}) \ \langle \neg \exists f_{\text{predicibile}} : \text{ISN}_1 = f_{\text{predicibile}}(\text{ISN}_2) \rangle$$

Se l'algoritmo imposta sempre $\text{ISN} = 0$ all'avvio, o incrementa l'ISN in modo strettamente lineare col tempo, la proprietà di indistinguibilità/segretezza — che è una **proprietà di 2-safety**, poiché richiede il confronto tra due esecuzioni del protocollo — viene **violata**.

---

#### Analisi della Vulnerabilità e Attacco Relazionale

##### Il comportamento deterministico (Buggy/Vulnerabile): `TcpStackBuggy`

Nelle prime implementazioni della suite TCP/IP (es. **4.2BSD**), l'ISN partiva da `0` al boot del sistema e cresceva in modo **linearmente predicibile**: +128.000 al secondo e +64.000 per ogni nuova connessione.

La classe [TcpStackBuggy.java](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/domain/TcpStackBuggy.java) replica esattamente questo comportamento:

```java
public class TcpStackBuggy {

    private long globalCounter = 0;
    private static final long INCREMENT = 64000;

    /**
     * Genera l'ISN in modo DETERMINISTICO e PREDICIBILE.
     * I parametri di connessione (srcIP, srcPort, dstIP, dstPort) sono
     * completamente IGNORATI: l'ISN dipende solo dal contatore globale.
     */
    public long generateISN(String srcIP, int srcPort, String dstIP, int dstPort) {
        globalCounter += INCREMENT;
        return globalCounter;
    }

    /**
     * Espone la vulnerabilità: dato un ISN osservato,
     * predice esattamente il prossimo ISN.
     */
    public long predictNextISN(long observedISN) {
        return observedISN + INCREMENT;
    }
}
```

**Scenario di attacco relazionale ($k = 2$):**

Un attaccante (Eve) che vuole impersonare un host fidato (Alice) verso la vittima (Bob) procede così:

1.  **Sessione 1 (osservazione):** Eve apre una connessione legittima verso Bob e osserva l'ISN restituito da Bob: $\text{ISN}_{\text{osservato}} = 64000$.
2.  **Predizione:** Eve calcola $\text{ISN}_{\text{prossimo}} = \text{ISN}_{\text{osservato}} + 64000 = 128000$.
3.  **Sessione 2 (attacco):** Eve invia un pacchetto SYN a Bob con l'indirizzo IP spoofato di Alice, e subito dopo un pacchetto ACK con $\text{ISN}_{\text{predetto}} = 128000$.
4.  Bob accetta il pacchetto perché il Sequence Number corrisponde esattamente a quello atteso $\rightarrow$ **connessione dirottata**.

La correlazione relazionale tra le due esecuzioni è **triviale**:
$$\text{ISN}_2 = \text{ISN}_1 + \Delta \quad \text{dove} \quad \Delta = 64000 \ (\text{costante nota})$$

La proprietà di 2-safety è **violata** perché esiste una funzione predicibile $f(\text{ISN}_1) = \text{ISN}_1 + 64000$ che mappa perfettamente un ISN osservato nel successivo.

---

##### La mitigazione tramite Randomizzazione (Corretta): `TcpStack`

Per risolvere questa vulnerabilità, i sistemi operativi moderni hanno implementato algoritmi di generazione degli ISN basati su **funzioni crittografiche**, come specificato nell'**RFC 1948** da Steve Bellovin.

La classe [TcpStack.java](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/domain/TcpStack.java) implementa questo approccio:

```java
public class TcpStack {

    private final String secretKey;

    public TcpStack(String secretKey) {
        this.secretKey = secretKey;
    }

    /**
     * Genera l'ISN conforme all'RFC 1948:
     * ISN = MD5(srcIP + srcPort + dstIP + dstPort + secretKey) mod 2^32
     *
     * Deterministico per la stessa 4-tupla di connessione,
     * ma scorrelato per connessioni distinte.
     */
    public long generateISN(String srcIP, int srcPort, String dstIP, int dstPort) {
        MessageDigest md = MessageDigest.getInstance("MD5");
        String input = srcIP + srcPort + dstIP + dstPort + secretKey;
        byte[] hash = md.digest(input.getBytes());
        return ByteBuffer.wrap(hash, 0, 4).getInt() & 0xFFFFFFFFL;
    }
}
```

Ora, analizzando due tracce d'esecuzione distinte ($x_1$ e $x_2$):
*   L'ISN della sessione 1 dipende da $\text{MD5}(\text{srcIP}_1 + \text{srcPort}_1 + \text{dstIP}_1 + \text{dstPort}_1 + \text{chiave\_segreta})$.
*   L'ISN della sessione 2 dipende da $\text{MD5}(\text{srcIP}_2 + \text{srcPort}_2 + \text{dstIP}_2 + \text{dstPort}_2 + \text{chiave\_segreta})$.

Poiché MD5 è una funzione crittografica con proprietà di **diffusione** (piccole variazioni nell'input producono variazioni imprevedibili nell'output), i valori $\text{ISN}_1$ e $\text{ISN}_2$ appaiono **matematicamente indipendenti e scorrelati**, anche quando le connessioni differiscono solo per un singolo parametro (es. la porta sorgente).

La proprietà di 2-safety è **rispettata**: non esiste alcuna funzione computazionalmente efficiente $f$ tale che $\text{ISN}_2 = f(\text{ISN}_1)$.

---

#### Risultato del Test Relazionale (Simulato)

| Proprietà Testata | Classe | Risultato | Motivazione |
|---|---|---|---|
| Non-correlazione ISN ($k=2$) | `TcpStack` | **[PASS]** ISN scorrelati | La funzione crittografica garantisce indipendenza statistica tra ISN di sessioni distinte |
| Non-correlazione ISN ($k=2$) | `TcpStackBuggy` | **[FAIL]** ISN predicibile! | $\text{ISN}_2 = \text{ISN}_1 + 64000$ — correlazione lineare costante |
| Predizione ISN | `TcpStackBuggy` | **[FAIL]** Attacco riuscito | `predictNextISN(ISN_osservato)` restituisce esattamente l'ISN reale della sessione successiva |

---

#### Connessione Metodologica con la Tesi e i Casi di Studio Precedenti

Questo esempio rafforza la **tesi centrale** del lavoro: **l'analisi di una singola traccia di esecuzione non basta**.

Se un analista guardasse **un singolo pacchetto TCP isolato** con $\text{ISN} = 64000$, vedrebbe un pacchetto perfettamente valido secondo le specifiche formali del protocollo. La singola traccia è "sicura" e il 3-way handshake si completa correttamente. Non vi è alcuna violazione di proprietà di safety classica (trace property).

L'insicurezza emerge **solo** quando l'attaccante (o il tool di verifica formale) osserva $k$ esecuzioni (con $k \ge 2$), scoprendo l'**invarianza** o la **predicibilità** del dato attraverso le sessioni. Questo è esattamente il paradigma delle **hyperproperties**: proprietà che vincolano insiemi di tracce e non singole tracce.

La tabella seguente mostra l'analogia strutturale tra questo caso di studio e i precedenti:

| Caso di Studio | $k$ | Proprietà CHL | Singola Traccia | Multi-Traccia ($k \ge 2$) |
|---|---|---|---|---|
| `SignedDocumentbuggy` (§1) | 2 | Simmetria di `equals` | `equals` restituisce un booleano valido | La **direzione** del confronto altera il risultato |
| `OrderTrackingId` (§2) | 2 | Determinismo di `hashCode` | `hashCode` restituisce un intero valido | Due oggetti uguali producono **hash diversi** |
| `Taskbuggy` (§3) | 2 | Antisimmetria di `compareTo` | Il comparatore ordina correttamente | La **priorità di emergenza** viene ignorata |
| `Square` (§4) | 2 | Monotonia dell'area | L'area viene calcolata correttamente | L'area **decresce** nonostante input maggiori (LSP) |
| `Figurebuggy` (§5) | 2 | Monotonia strutturale | La classe funziona correttamente | La gerarchia **non estende** l'interfaccia (anti-pattern) |
| `ComparazioneStringa` (§6) | 3 | Monotonia della distanza | Il confronto restituisce un risultato valido | L'**informazione metrica** viene mascherata |
| **`TcpStackBuggy` (§7)** | **2** | **Non-correlazione / Indistinguibilità** | **Il pacchetto TCP è valido** | **L'ISN è predicibile** da una sessione all'altra |

L'analogia è strutturalmente precisa:

*   Come `SignedDocumentbuggy` viola la simmetria perché il confronto è asimmetrico tra sottoclasse e superclasse, `TcpStackBuggy` viola la non-correlazione perché l'ISN è una funzione lineare predicibile del contatore globale.
*   Come `ComparazioneStringa` maschera la perdita di informazione metrica, le prime implementazioni TCP mascheravano il leakage di informazione temporale nei Sequence Number.
*   Come il Principio di Sostituzione di Liskov (LSP) per `Square` richiede un'analisi multi-istanza per emergere, la vulnerabilità degli ISN richiede **almeno due sessioni TCP** per essere rilevata e sfruttata.

---

#### Nota sulla Classificazione come Hyperproperty

Nella tassonomia formale delle hyperproperties introdotta da **Clarkson e Schneider** (2008, *"Hyperproperties"*, CSF), la non-interferenza e la non-correlazione degli ISN sono classificate come **2-safety hyperproperties**.

Una proprietà è una *hyperproperty* se e solo se non può essere ridotta a un vincolo su singole tracce di esecuzione. La predicibilità dell'ISN soddisfa questa definizione perché:

1.  **Una singola traccia** (una singola sessione TCP con un singolo ISN osservato) non contiene informazione sufficiente per determinare se il sistema è sicuro o vulnerabile.
2.  **Due tracce** (due sessioni TCP con due ISN osservati) sono necessarie e sufficienti per rivelare la correlazione lineare $\text{ISN}_2 = \text{ISN}_1 + \Delta$.
3.  La proprietà non è **prefix-closed** rispetto alle singole tracce: anche troncando o estendendo una singola traccia, la vulnerabilità non emerge.

Questo caso di studio dimostra concretamente che le **proprietà di sicurezza di rete** — tradizionalmente analizzate con strumenti di network security e penetration testing — possono essere formalizzate, verificate e comprese attraverso il framework della Cartesian Hoare Logic e delle proprietà di $k$-safety, fornendo un ponte teorico tra la verifica formale del software e la sicurezza dei protocolli.

---

## Conclusioni Metodologiche (Aggiornamento)

Lo studio di questo settimo caso estende le conclusioni metodologiche della [Parte I](file:///home/giovanni/Desktop/univr/tesi/classinew/tesi/analisi_esempi.md) con le seguenti osservazioni aggiuntive:

1.  **Le Hyperproperties trascendono il dominio applicativo:** La proprietà di non-correlazione degli ISN dimostra che le proprietà di $k$-safety non sono limitate a vincoli algebrici su classi Java (simmetria, determinismo, monotonia), ma si estendono naturalmente alla **sicurezza dei protocolli di rete**, alla **crittografia** e alla **privacy dei dati**.

2.  **Il Ruolo della Crittografia come Garanzia di $k$-Safety:** L'introduzione di funzioni crittografiche (MD5/SHA nell'RFC 1948) per la generazione degli ISN è formalmente equivalente a **trasformare una proprietà di 2-safety violata in una soddisfatta**. La crittografia, in questo contesto, è uno strumento di enforcing delle hyperproperties.

3.  **L'Inadeguatezza dei Test su Singola Traccia:** Così come nessun unit test su un singolo pacchetto TCP può rivelare la predicibilità dell'ISN, nessun test su una singola esecuzione di `equals`, `hashCode` o `compareTo` può rivelare le violazioni di simmetria, determinismo o antisimmetria analizzate nei casi precedenti. La verifica richiede **necessariamente** l'osservazione simultanea di $k \ge 2$ esecuzioni.

4.  **Dalla Teoria alla Pratica — L'Attacco di Mitnick:** Il caso dell'ISN TCP non è un esercizio accademico: la violazione di questa proprietà di 2-safety ha permesso uno degli attacchi informatici più celebri della storia (Mitnick, 1994), dimostrando le conseguenze reali e tangibili della mancata verifica delle hyperproperties nei sistemi software.
