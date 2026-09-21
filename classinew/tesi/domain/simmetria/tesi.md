# Simmetria (2-Safety)

## Indice
1. [Introduzione](#introduzione)
2. [CaseInsensitiveString e CaseInsensitiveStringBuggy](#1-caseinsensitivestring-e-caseinsensitivestringbuggy)
3. [Point, ColorPoint e ColorPointBuggy](#2-point-colorpoint-e-colorpointbuggy)
4. [DateTimestamp e DateTimestampBuggy](#3-datetimestamp-e-datetimestampbuggy)
5. [Document e SignedDocument](#4-document-e-signeddocument)

## Introduzione
La **Simmetria** è una proprietà fondamentale del metodo `equals` in Java (una proprietà di 2-Safety in logica relazionale). Essa stabilisce che:
`x.equals(y)` deve restituire `true` se e solo se `y.equals(x)` restituisce `true`.
Una violazione di questa proprietà porta a comportamenti inaspettati quando gli oggetti vengono inseriti in collezioni come List, Set o Map.

---

## 1. CaseInsensitiveString e CaseInsensitiveStringBuggy

Questo esempio illustra il problema che si verifica quando una classe personalizzata tenta di interoperare in modo "ingenuo" con una classe predefinita di Java (`String`).

### CaseInsensitiveString (Versione Corretta)
```java
public class CaseInsensitiveString {
    public final String s;

    public CaseInsensitiveString(String s) {
        this.s = (s == null) ? "" : s;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CaseInsensitiveString)) return false;
        CaseInsensitiveString cis = (CaseInsensitiveString) o;
        return s.equalsIgnoreCase(cis.s);
    }
}
```
* **`if (!(o instanceof CaseInsensitiveString)) return false;`**: Qui la classe si rifiuta di confrontarsi con oggetti che non siano esattamente del suo stesso tipo (come le normali `String`). Questo assicura che il confronto avvenga solo tra oggetti consapevoli della logica "case-insensitive", preservando la simmetria.

### CaseInsensitiveStringBuggy (Versione Buggy)
```java
public class CaseInsensitiveStringBuggy {
    // ...
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o instanceof CaseInsensitiveStringBuggy) {
            return s.equalsIgnoreCase(((CaseInsensitiveStringBuggy) o).s);
        }
        if (o instanceof String) {
            return s.equalsIgnoreCase((String) o); // BUG!
        }
        return false;
    }
}
```
* **`if (o instanceof String)`**: In questa versione, la classe cerca di essere "accomodante" accettando di confrontarsi con una normale stringa Java.
* **Perché fallisce?**: Se abbiamo `cis = new CaseInsensitiveStringBuggy("Test")` e `s = "test"`. Il confronto `cis.equals(s)` restituisce `true`. Ma il confronto inverso `s.equals(cis)` esegue il metodo `equals` nativo della classe `String`, che rifiuta l'oggetto `cis` non essendo una Stringa standard e restituisce `false`. Questo viola la simmetria.

---

## 2. Point, ColorPoint e ColorPointBuggy

Questo scenario, tratto dal libro *Effective Java* di Joshua Bloch, dimostra come l'uso dell'ereditarietà per aggiungere componenti di valore (come il colore a un punto) possa facilmente violare la simmetria.

### Point (Classe Base)
```java
public class Point {
    public final int x;
    public final int y;
    // ...
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Point)) return false;
        Point point = (Point) o;
        return x == point.x && y == point.y;
    }
}
```
Confronta unicamente le coordinate `x` e `y`. Accetta il confronto con qualsiasi sua sottoclasse.

### ColorPointBuggy (Versione Buggy - Ereditarietà)
```java
public class ColorPointBuggy extends Point {
    public final String color;
    // ...
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ColorPointBuggy)) {
            return false; // Rifiuta un Point standard!
        }
        ColorPointBuggy cp = (ColorPointBuggy) o;
        return super.x == cp.x && super.y == cp.y && this.color.equals(cp.color);
    }
}
```
* **`if (!(o instanceof ColorPointBuggy))`**: Questo blocco causa l'asimmetria. 
* Se confrontiamo `Point p` e `ColorPointBuggy cp` (aventi stesse coordinate): `p.equals(cp)` restituirà `true` perché `Point` ignora il colore. Ma `cp.equals(p)` restituirà `false` perché `cp` richiede che l'altro oggetto sia un `ColorPointBuggy` (cosa che `p` non è).

### ColorPoint (Versione Corretta - Composizione)
```java
public class ColorPoint {
    public final Point point;
    public final String color;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ColorPoint cp = (ColorPoint) o;
        return point.equals(cp.point) && color.equals(cp.color);
    }
}
```
Invece di usare l'ereditarietà (`extends Point`), la classe corretta utilizza la **composizione** (`public final Point point`). Per verificare l'uguaglianza usa `getClass() != o.getClass()`, assicurandosi che si stiano confrontando solo istanze identiche di `ColorPoint`, mantenendo la simmetria.

---

## 3. DateTimestamp e DateTimestampBuggy

Ispirato al noto difetto nella libreria standard Java tra `java.util.Date` e `java.sql.Timestamp`.

### DateTimestampBuggy (Versione Buggy)
```java
public class DateTimestampBuggy extends DateTimestamp {
    public final int nanos;
    // ...
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof DateTimestampBuggy)) return false;
        DateTimestampBuggy other = (DateTimestampBuggy) o;
        return super.timeMillis == other.timeMillis && this.nanos == other.nanos;
    }
}
```
Così come in `ColorPointBuggy`, l'estensione di una classe base con un nuovo campo di valore (qui `nanos`) crea asimmetria se si confronta un `DateTimestamp` (classe padre) con un `DateTimestampBuggy` (classe figlia). Il padre accetterà il figlio ignorando i nanosecondi, ma il figlio rifiuterà il padre, rompendo la simmetria.

---

## 4. Document e SignedDocument

Mostra un problema simile di estensione con aggiunta di stato.

### SignedDocument (Versione "Buggy" mascherata da accomodante)
```java
public class SignedDocument extends Document {
    public final String signature;
    // ...
    @Override
    public boolean equals(Object o) {
        if (o instanceof SignedDocument) {
            SignedDocument sd = (SignedDocument) o;
            return this.signature.equals(sd.signature) && this.content.equals(sd.content);
        } else if (o instanceof Document) {
            Document d = (Document) o;
            return this.content.equals(d.content);
        } else {
            return false;
        }
    }
}
```
* Qui `SignedDocument` cerca di rimediare accettando di confrontarsi con un normale `Document` privo di firma (tornando true se il contenuto è identico). 
* Tuttavia questo compromette la **Transitività** (un'altra proprietà di 2-Safety) se confrontato con due documenti firmati diversamente, pur aggirando temporaneamente il problema della simmetria con il documento base. La soluzione corretta rimarrebbe sempre l'uso della composizione al posto dell'ereditarietà, come visto in `ColorPoint`.

### SignedDocumentbuggy (Versione stretta)
Rappresenta il classico difetto in cui la classe figlia rifiuta il confronto con la base, generando violazione di simmetria per via del controllo `!(o instanceof SignedDocumentbuggy)`.
