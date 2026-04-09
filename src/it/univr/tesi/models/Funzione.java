package it.univr.tesi.models;


import java.util.function.Function;



// Per le FUNZIONI (Monotonia, Iniettività, Consistenza)
// Accetta un oggetto (T), restituisce un risultato (R)
public interface Funzione extends Function<Object, Object> {
    String getName();
}
