package it.univr.tesi.models;

import java.util.function.BiFunction;

// Per le FUNZIONI BINARIE (Associatività, etc.)
public interface BiFunzione extends BiFunction<Object, Object, Object> {
    String getName();
}
