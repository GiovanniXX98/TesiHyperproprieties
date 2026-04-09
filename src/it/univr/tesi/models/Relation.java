package it.univr.tesi.models;

import java.util.function.BiPredicate;


// Per le RELAZIONI (Simmetria, Asimmetria)
// Accetta due oggetti, restituisce boolean
public interface Relation extends BiPredicate<Object, Object> {
    String getName();
}


