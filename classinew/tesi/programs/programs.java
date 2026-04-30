package it.univr.tesi.programs;

import java.util.*;

// per polimorfismo vado a richiamare il metodo corretto in base al tipo dell'oggetto
// non ho bisogno del costruttore di default perche non vado a instanziare nulla
public class programs {
    public static boolean equals(Object o1, Object o2) {
        return o1.equals(o2);
    }

    public static int compare(Comparable c1, Comparable c2) {
        return c1.compareTo(c2);
    }

    public static int hashcode(Object o) {
        return o.creaHash();
    }
}
