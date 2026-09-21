# Possibili Domande e Risposte per la Difesa della Tesi

Questo documento raccoglie alcune delle possibili domande teoriche e tecniche che potrebbero esserti poste durante la discussione della tesi, con le relative risposte, focalizzandosi sulle scelte implementative e sui concetti di valutazione.

## 1. Cosa si intende esattamente per "Architettura di test polimorfica"?
**Domanda:** Nel Capitolo 1 parli di "architettura di test polimorfica" in riferimento al file `programs.java`. Cosa significa esattamente in questo contesto?

**Risposta:**
Significa che l'architettura sfrutta il **Polimorfismo** (nello specifico, il *Dynamic Method Dispatch* o *Late Binding* di Java) per generalizzare i test. Invece di scrivere un test hard-coded per ogni singola classe (es. un test per `Point`, un test per `Task`, ecc.), abbiamo creato un "dispatcher" centrale (`programs.java`). 
Questo dispatcher accetta parametri generici come `Object` o `Comparable`. Quando, ad esempio, all'interno del dispatcher viene invocato `o1.equals(o2)`, a runtime la Java Virtual Machine "risolve" dinamicamente la chiamata andando a eseguire l'implementazione specifica dell'oggetto reale passato (ad esempio l'implementazione buggata o quella corretta). 
Questo ci permette di testare decine di classi eterogenee facendole passare per un unico imbuto standardizzato, senza che il tool di test debba conoscere i tipi a priori.

## 2. In `programs.java` avete usato il Polimorfismo o la Reflection?
**Domanda:** Ho notato che in `programs.java` per metodi come `equals` o `compare` usate la chiamata diretta, mentre per metodi come `charge` o `getArea` usate `m.invoke()`. Perché questa differenza? Non potevate usare il polimorfismo ovunque?

**Risposta:**
La differenza dipende da come è strutturato il linguaggio Java:
- **Per `equals` e `compareTo` abbiamo usato il polimorfismo puro:** Il metodo `equals` appartiene alla classe base `Object` (che tutte le classi ereditano) e `compareTo` appartiene all'interfaccia standard `Comparable`. Quindi, sapendo che l'oggetto è di tipo `Object` o `Comparable`, il compilatore permette la chiamata diretta ed è la JVM a risolverla velocemente a runtime tramite la *vtable*.
- **Per `charge` o `getArea` abbiamo dovuto usare la Reflection (`java.lang.reflect`):** Questi metodi sono custom e non fanno parte di nessuna interfaccia comune standard in Java. Dato che il nostro dispatcher riceve un generico `Object`, il compilatore darebbe errore cercando di chiamare `gateway.charge()`. Non avendo creato un'interfaccia personalizzata (es. `PaymentProcessor`) da far implementare a tutte le nostre classi di test, l'unico modo per dire a Java di cercare e invocare a runtime un metodo chiamato "charge" è stato utilizzare la Reflection, che ispeziona la classe ed esegue il metodo dinamicamente.

## 3. Qual è la differenza tra True Positive (TP) e True Negative (TN) nel vostro contesto? Sono complementari?
**Domanda:** Nelle valutazioni statistiche dei test dinamici parli di True Positive e True Negative. Se i TN sono al 99%, i TP sono all'1%?

**Risposta:**
No, non sono direttamente complementari.
- **TP (True Positive - Vero Positivo):** È il caso in cui il tool di test segnala un bug e il bug esiste davvero (rileva correttamente il difetto). La percentuale di TP indica la Sensibilità del tool. I complementari dei TP sono gli **FN (Falsi Negativi)**, ovvero quando il bug c'è ma il tool dice che è tutto a posto (il tool "manca" il bug). La loro somma fa il 100% dei bug reali.
- **TN (True Negative - Vero Negativo):** È il caso in cui il tool dice che il codice è sicuro e in effetti il codice *è* sicuro. Avere un TN del 99% indica un'ottima Specificità: significa che su 100 codici sani, il tool ha lanciato un falso allarme (FP - Falso Positivo) solo 1 volta.
Avere un TN alto non garantisce che i TP siano alti. Il fuzzer dinamico potrebbe non lanciare mai falsi allarmi (TN = 100%), ma nei domini ampi potrebbe mancare quasi tutti i bug (TP prossimo allo 0%, FN altissimo). Questo è proprio il limite del test dinamico che abbiamo dimostrato: non individua i falsi positivi, ma ha enormi problemi con i falsi negativi.

## 4. Cos'è un solver SMT e come viene usato da Descartes?
**Domanda:** Nella tesi citi spesso i "solver SMT" utilizzati da Descartes per verificare matematicamente il codice. Cosa significa l'acronimo e cos'è esattamente un solver SMT?

**Risposta:**
SMT sta per **Satisfiability Modulo Theories** (Soddisfacibilità Modulo Teorie). È un programma matematico molto potente (uno dei più famosi è *Z3* sviluppato da Microsoft) che riceve in input delle formule logiche ed equazioni e cerca di dimostrare se esiste almeno un modo per renderle vere (soddisfarle), oppure dimostra che è impossibile.

A differenza della logica booleana semplice (dove le variabili sono solo VERO o FALSO), i solver SMT includono delle "Teorie": sanno fare calcoli su numeri interi, stringhe, array e bit-vector. 

**Come lo usa Descartes?**
Invece di "eseguire" il programma Java come fa il fuzzer, Descartes prende il codice, lo traduce in un'enorme equazione matematica e poi passa al solver SMT un'asserzione (es. "dimostrami che output1 può essere diverso da output2 con input uguali"). Se il solver SMT trova dei valori matematici (input) che rendono vera quell'equazione, significa che **ha trovato matematicamente un bug** (e ti fornisce anche l'esatto input per riprodurlo). Se il solver dice "UNSAT" (insoddisfacibile), significa che ha dimostrato matematicamente al 100% che il bug non può esistere in nessuna esecuzione possibile.

**La chiave logica ("Per ogni" vs "Esiste un"):**
In termini di logica formale, testare un codice vuol dire cercare di dimostrare che *Per Ogni* ($\forall$) possibile input la proprietà è vera. Questo è impossibile da fare con il testing classico perché gli input sono infiniti. L'approccio di un solver SMT ribalta il problema: va a cercare se *Esiste un* ($\exists$) input per cui la proprietà è falsa (un controesempio). Se il solver dimostra che questo input "non esiste" (`UNSAT`), allora automaticamente è garantito che la proprietà è vera per ogni input.
