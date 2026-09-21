package it.univr.tesi.domain3.antisimmetria;
public class ContainerBuggy {
    public int departureTime;
    public int departureMaxDuration;
    public int compare(ContainerBuggy o1, ContainerBuggy o2) {
        if (o1.departureTime < o2.departureTime) return -1;
        else {
            if (o1.departureTime == o2.departureTime) {
                if (o1.departureMaxDuration == o2.departureMaxDuration) return 0;
                else return 1;
            } else return 1;
        }
    }
}
