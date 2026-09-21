package it.univr.tesi.programs;

import java.util.*;
import java.lang.reflect.Method;

/**
 * Mediatore relazionale delle operazioni di programma per test Cartesian Hoare Logic (CHL).
 *
 * Tutte le funzioni analizzate sui programmi (equals, compare, hashcode, hasNext, next,
 * getArea, generateISN, charge, sanitize, close, serializeJson, etc.)
 * sono centralizzate qui e richiamate dai generatori di test per confrontare le tracce parallele.
 */
public class programs {

    public static boolean equals(Object o1, Object o2) {
        if (o1 == null) return o2 == null;
        return o1.equals(o2);
    }

    public static int compare(Comparable c1, Comparable c2) {
        if (c1 == null) return c2 == null ? 0 : -1;
        return c1.compareTo(c2);
    }

    public static int hashcode(Object o) {
        if (o == null) return 0;
        try {
            Method m = o.getClass().getMethod("creaHash");
            return (int) m.invoke(o);
        } catch (Exception ignored) {
            return o.hashCode();
        }
    }

    public static <T> Iterator<T> createIterator(Iterable<T> coll) {
        return coll.iterator();
    }

    public static boolean hasNext(Iterator iter) {
        return iter.hasNext();
    }

    public static Object next(Iterator iter) {
        return iter.next();
    }

    // ==========================================
    // OPERAZIONI MONOTONIA
    // ==========================================
    public static int getArea(Object shape) {
        try {
            Method m = shape.getClass().getMethod("getArea");
            return (int) m.invoke(shape);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static double computeNetIncome(Object taxClass, double income) {
        try {
            Class<?> clazz = (taxClass instanceof Class) ? (Class<?>) taxClass : taxClass.getClass();
            Method m = clazz.getMethod("computeNetIncome", double.class);
            return (double) m.invoke(null, income);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ==========================================
    // OPERAZIONI IDEMPOTENZA
    // ==========================================
    public static boolean charge(Object gateway, String key, double amount) {
        try {
            Method m = gateway.getClass().getMethod("charge", String.class, double.class);
            return (boolean) m.invoke(gateway, key, amount);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static double getBalance(Object gateway) {
        try {
            Method m = gateway.getClass().getMethod("getBalance");
            return (double) m.invoke(gateway);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String sanitize(Object sanitizerClass, String input) {
        try {
            Class<?> clazz = (sanitizerClass instanceof Class) ? (Class<?>) sanitizerClass : sanitizerClass.getClass();
            Method m = clazz.getMethod("sanitize", String.class);
            return (String) m.invoke(null, input);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void close(AutoCloseable resource) throws Exception {
        resource.close();
    }

    // ==========================================
    // OPERAZIONI NON-INTERFERENZA E SICUREZZA
    // ==========================================
    public static long generateISN(Object tcpStack, String srcIP, int srcPort, String dstIP, int dstPort) {
        try {
            Method m = tcpStack.getClass().getMethod("generateISN", String.class, int.class, String.class, int.class);
            return (long) m.invoke(tcpStack, srcIP, srcPort, dstIP, dstPort);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static long generateISN(Object tcpStack) {
        return generateISN(tcpStack, "192.168.1.10", 8080, "10.0.0.1", 80);
    }



    // ==========================================
    // OPERAZIONI DETERMINISMO
    // ==========================================
    public static String serializeJson(Object jsonClass, Map<String, String> data) {
        try {
            Class<?> clazz = (jsonClass instanceof Class) ? (Class<?>) jsonClass : jsonClass.getClass();
            Method m = clazz.getMethod("serialize", Map.class);
            return (String) m.invoke(null, data);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static int nextSeedValue(Object generator) {
        try {
            Method m = generator.getClass().getMethod("nextValue");
            return (int) m.invoke(generator);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static int computeStateHash(Object hasher) {
        try {
            Method m = hasher.getClass().getMethod("computeHash");
            return (int) m.invoke(hasher);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
