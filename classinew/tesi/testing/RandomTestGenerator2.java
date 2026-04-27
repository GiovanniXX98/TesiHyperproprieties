package it.univr.tesi.testing;

import it.univr.tesi.domain.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class RandomTestGenerator2 {
    private static final String FILE_NAME = "test_results_monotonicity.txt";

    public static void runTests(int iterations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== MONOTONICITY TEST RESULTS: " + new java.util.Date() + " ===");

            writer.println("\n>>> ROUND 1: AREA MONOTONICITY (Rectangle vs Square)");
            testAreaMonotonicity(new Rectangle(10, 30), new Rectangle(11, 30), writer, "Correct Rectangle");
            testAreaMonotonicity(new Rectangle(10, 30), new Square(11), writer, "Buggy Square (LSP)");

            writer.println("\n>>> ROUND 2: STRUCTURAL MONOTONICITY (Mixed Count)");
            writer.println("    (Logic: Inherited Instance Methods + Declared Static Methods)");
            testMethodCount(new Figure1(), new Figure2(), writer, "Correct Hierarchy (Fig1 -> Fig2)");
            testMethodCount(new Figure2(), new Figure3(), writer, "Correct Hierarchy (Fig2 -> Fig3)");
            testMethodCount(new Figurebuggy1(), new Figurebuggy2(), writer, "Buggy Hierarchy (Static vs Inherited)");
            testMethodCount(new Figurebuggy2(), new Figurebuggy3(), writer, "Buggy Hierarchy (Static vs Inherited)");

            writer.println("\n=== END OF MONOTONICITY REPORT ===");
            System.out.println("Monotonicity tests finished. Results in " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void testAreaMonotonicity(Rectangle r1, Rectangle r2, PrintWriter writer, String label) {
        int a1 = r1.getArea();
        int a2 = r2.getArea();
        boolean monotonic = (a1 <= a2);
        writer.println("[" + label + "] R1 Area: " + a1 + ", R2 Area: " + a2);
        writer.println("  Monotonic? " + (monotonic ? "[PASS]" : "[FAIL] Area decreased despite larger input!"));
    }

    private static void testMethodCount(Object o1, Object o2, PrintWriter writer, String label) {
        int c1 = countMethodsMixed(o1.getClass());
        int c2 = countMethodsMixed(o2.getClass());
        boolean monotonic = (c1 <= c2);
        
        writer.println("[" + label + "] " + o1.getClass().getSimpleName() + " count: " + c1 + ", " + 
                       o2.getClass().getSimpleName() + " count: " + c2);
        writer.println("  Monotonic? " + (monotonic ? "[PASS]" : "[FAIL] Total count decreased in subclass!"));
    }

    private static int countMethodsMixed(Class<?> clazz) {
        int count = 0;
        // 1. Contiamo i metodi d'istanza pubblici (ereditati + propri)
        for (Method m : clazz.getMethods()) {
            if (!Modifier.isStatic(m.getModifiers()) && m.getDeclaringClass() != Object.class) {
                count++;
            }
        }
        // 2. Contiamo i metodi statici SOLO di questa classe (dichiarati)
        for (Method m : clazz.getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) {
                count++;
            }
        }
        return count;
    }
}
