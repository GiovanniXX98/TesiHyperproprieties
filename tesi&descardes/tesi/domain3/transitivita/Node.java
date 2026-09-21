package it.univr.tesi.domain3.transitivita;
public class Node {
    public int frequency;
    public int compare(Node o1, Node o2) {
        if (o1.frequency < o2.frequency) return -1;
        else {
            if (o1.frequency > o2.frequency) return 1;
            else return 0;
        }
    }
}
