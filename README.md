# Progetto Tesi: Analisi delle Proprietà Formali in Java

Questo progetto fornisce una suite di esempi (corretti e buggati) per dimostrare come le proprietà formali del software (monotonia, consistenza, iniettività, simmetria, asimmetria) possano essere violate in scenari reali di programmazione Java e come tali violazioni siano rilevabili tramite test automatizzati.

## Struttura del Progetto

```text
src/it/univr/tesi/
├── models/             # Interfacce (Contratti Formali)
│   ├── Function.java   # Proprietà Unarie (f(x) = y)
│   └── Relation.java   # Proprietà Binarie (R(x, y) = bool)
├── correct/            # Implementazioni che rispettano i contratti
├── buggy/              # Implementazioni con bug logici "seri"
└── Main.java           # Test Runner (Oracolo di Test)
```

## Come Compilare ed Eseguire

Assicurati di avere il JDK installato (versione 8 o superiore).

1. **Compilazione:**
// compilazioni classi 
javac -d bin src/it/univr/tesi/domain/*.java \
             src/it/univr/tesi/models/*.java \
             src/it/univr/tesi/correct/*.java \
             src/it/univr/tesi/buggy/*.java \
             src/it/univr/tesi/next/correct/*.java \
             src/it/univr/tesi/next/buggy/*.java \
             src/it/univr/tesi/testing/*.java \
             src/it/univr/tesi/Main.java

2. **Esecuzione:**
 
   // eseguo test statici 
   java -cp bin it.univr.tesi.Main

3. **Esecuzione randomica**
   // eseguo test randomici 
   
   java -cp bin it.univr.tesi.testing.RandomTestGenerator
## Obiettivo della Tesi
Dimostrare che definendo formalmente il comportamento atteso di un componente (es. "questa funzione deve essere monotona"), è possibile generare test che identificano bug logici complessi (come errori di arrotondamento o problemi di ereditarietà) che sfuggirebbero a test unitari basati su valori statici.
