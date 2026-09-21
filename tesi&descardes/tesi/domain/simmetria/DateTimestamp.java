package it.univr.tesi.domain.simmetria;

import java.util.Objects;

/**
 * Benchmark Simmetria (2-Safety): DateTimestamp (Versione Base / Corretta)
 * Rappresenta un'istanza temporale standard con risoluzione al millisecondo.
 */
public class DateTimestamp {
    public final long timeMillis;

    public DateTimestamp(long timeMillis) {
        this.timeMillis = timeMillis;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o instanceof DateTimestamp) {
            return this.timeMillis == ((DateTimestamp) o).timeMillis;
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(timeMillis);
    }

    @Override
    public String toString() {
        return "Date(" + timeMillis + "ms)";
    }
}
