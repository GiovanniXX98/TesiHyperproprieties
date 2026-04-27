package it.univr.tesi.testing;

import it.univr.tesi.domain.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.lang.reflect.Method;

public class RandomTestGenerator2 {
    private static final String FILE_NAME = "test_results_monotonicity.txt";

    public static void runTests(int iterations) {

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== MONOTONICITY TEST RESULTS: " + new java.util.Date() + " ===");

            writer.println("\n>>> ROUND 1: AREA MONOTONICITY (Rectangle vs Square)");
            testAreaMonotonicity(new Rectangle(10, 30), new Rectangle(11, 30), writer, "Correct Rectangle");
            testAreaMonotonicity(new Rectangle(10, 30), new Square(11), writer, "Buggy Square (LSP)");

            writer.println("\n>>> ROUND 2: STRUCTURAL MONOTONICITY (Total Public/Inherited Count)");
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
        // Contiamo TUTTI i metodi pubblici ed ereditati (escludendo Object)
        int c1 = countPublicMethods(o1.getClass());
        int c2 = countPublicMethods(o2.getClass());
        boolean monotonic = (c1 <= c2);

        writer.println("[" + label + "] " + o1.getClass().getSimpleName() + " total public methods: " + c1 + ", " +
                o2.getClass().getSimpleName() + " total public methods: " + c2);
        writer.println("  Monotonic? " + (monotonic ? "[PASS]" : "[FAIL] Total capabilities decreased in subclass!"));
    }

    private static int countPublicMethods(Class<?> clazz) {
        int count = 0;
        for (Method m : clazz.getMethods()) {
            // Escludiamo i metodi base di Object per avere un conteggio pulito (1, 2, 3...)
            if (m.getDeclaringClass() != Object.class) {
                count++;
            }
        }
        return count;
    }
}
