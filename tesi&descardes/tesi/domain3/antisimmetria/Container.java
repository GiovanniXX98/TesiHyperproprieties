package it.univr.tesi.domain3.antisimmetria;
public class Container {
    public int departureTime;
    public int departureMaxDuration;
    public int compare(Container o1, Container o2) {
        if (o1.departureTime < o2.departureTime) return -1;
        else if (o1.departureTime > o2.departureTime) return 1;
        else if (o1.departureMaxDuration < o2.departureMaxDuration) return -1;
        else if (o1.departureMaxDuration > o2.departureMaxDuration) return 1;
        else return 0;
    }
}
