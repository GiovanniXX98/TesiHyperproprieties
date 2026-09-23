package it.univr.tesi.domain.simmetria;

import java.util.Objects;

/**
 * Benchmark Simmetria (2-Safety): DateTimestampBuggy (Versione BUGGY)
 * Ispirato al celebre difetto architetturale della libreria standard Java tra
 * java.util.Date e java.sql.Timestamp.
 *
 * BUG: DateTimestampBuggy aggiunge 'nanoseconds' estendendo DateTimestamp:
 * Se d = new DateTimestamp(1000) e ts = new DateTimestampBuggy(1000, 500):
 * - d.equals(ts): DateTimestamp valuta 'ts instanceof DateTimestamp' (vero) e timeMillis (1000 == 1000) -> ritorna TRUE!
 * - ts.equals(d): DateTimestampBuggy richiede che l'oggetto sia un DateTimestampBuggy (falso per d) -> ritorna FALSE!
 *
 * Violazione di simmetria (2-Safety): d.equals(ts) != ts.equals(d).
 */
public class DateTimestampBuggy extends DateTimestamp {
    public final int nanos;

    public DateTimestampBuggy(long timeMillis, int nanos) {
        super(timeMillis);
        this.nanos = nanos;
    }

    @Override
    public boolean equals(Object o) {
        // BUG: asimmetria rispetto alla superclasse DateTimestamp
        if (!(o instanceof DateTimestampBuggy)) {
            return false;
        }
        DateTimestampBuggy other = (DateTimestampBuggy) o;
        return super.timeMillis == other.timeMillis && this.nanos == other.nanos;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.timeMillis, nanos);
    }

    @Override
    public String toString() {
        return "DateTimestampBuggy(" + timeMillis + "ms, " + nanos + "ns)";
    }
}
