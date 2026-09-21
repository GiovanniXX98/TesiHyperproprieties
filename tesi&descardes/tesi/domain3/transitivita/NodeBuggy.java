package it.univr.tesi.domain3.transitivita;
public class NodeBuggy {
    public int frequency;
    public int compare(NodeBuggy o1, NodeBuggy o2) {
        if (o1.frequency - o2.frequency < 0) return -1;
        else {
            if (o1.frequency - o2.frequency > 0) return 1;
            else return 0;
        }
    }
}
