package it.univr.tesi.domain3.simmetria;
public class DateTimestamp {
    public int time;
    public int isTimestamp;
    public int nanos;
    public int equals(DateTimestamp o1, DateTimestamp o2) {
        if (o1.isTimestamp == 0) {
            if (o2.isTimestamp == 0) {
                if (o1.time == o2.time) return 1; else return 0;
            }
        }
        if (o1.isTimestamp == 1) {
            if (o2.isTimestamp == 1) {
                if (o1.time == o2.time) {
                    if (o1.nanos == o2.nanos) return 1;
                }
            }
        }
        return 0;
    }
}
