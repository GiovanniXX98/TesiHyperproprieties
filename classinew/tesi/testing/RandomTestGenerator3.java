package it.univr.tesi.testing;

import it.univr.tesi.domain.ComparazioneStringa;
import it.univr.tesi.domain.ComparazioneStringabuggy;
import it.univr.tesi.programs.programs;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

public class RandomTestGenerator3 {
    private static final String FILE_NAME = "test_results_3.txt";

    // monotonia sodifisfatta e non sodisfatta
    public static void runTests(int iterations) {
        Random random = new Random();

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== RANDOM TEST REPORT 3: STRICT MONOTONICITY OF DISTANCE ===");
            writer.println("Testing that if x1 < x2 < x3, then distance(x1, x3) > distance(x2, x3)");

            writer.println("\n>>> ROUND 1: CORRECT CLASS (ComparazioneStringa - exact difference)");
            for (int i = 0; i < iterations; i++) {
                int l1 = random.nextInt(10) + 1;
                int l2 = l1 + random.nextInt(10) + 1;
                int l3 = l2 + random.nextInt(10) + 1;
                testStrictMonotonicity(new ComparazioneStringa("A".repeat(l1)),
                        new ComparazioneStringa("A".repeat(l2)),
                        new ComparazioneStringa("A".repeat(l3)), writer, "Correct String");
            }

            writer.println("\n>>> ROUND 2: BUGGY CLASS (ComparazioneStringabuggy - sign only)");
            for (int i = 0; i < iterations; i++) {
                int l1 = random.nextInt(10) + 1;
                int l2 = l1 + random.nextInt(10) + 1;
                int l3 = l2 + random.nextInt(10) + 1;
                testStrictMonotonicityBuggy(new ComparazioneStringabuggy("A".repeat(l1)),
                        new ComparazioneStringabuggy("A".repeat(l2)),
                        new ComparazioneStringabuggy("A".repeat(l3)), writer, "Buggy String");
            }

            writer.println("\n=== END OF REPORT ===");
            System.out.println("Tests 3 finished. Results in " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void testStrictMonotonicity(ComparazioneStringa s1, ComparazioneStringa s2, ComparazioneStringa s3,
            PrintWriter writer, String label) {
        int distEstremi = programs.compare(s3, s2);
        int distAdiacenti = programs.compare(s2, s1);
        boolean preservaDistanza = (distEstremi >= distAdiacenti);

        writer.println("[" + label + "] s1=" + s1 + ", s2=" + s2 + ", s3=" + s3);
        writer.println("  dist(s3,s2): " + distEstremi + ", dist(s2,s1): " + distAdiacenti + " -> " +
                (preservaDistanza ? "[PASS] Strict monotonicity satisfied" : "[FAIL] Metric information lost!"));
    }

    private static void testStrictMonotonicityBuggy(ComparazioneStringabuggy s1, ComparazioneStringabuggy s2,
            ComparazioneStringabuggy s3, PrintWriter writer, String label) {
        int distEstremi = programs.compare(s3, s2);
        int distAdiacenti = programs.compare(s2, s1);
        boolean preservaDistanza = (distEstremi >= distAdiacenti);

        writer.println("[" + label + "] " + s1 + ", " + s2 + ", " + s3);
        writer.println("  dist(s3,s2): " + distEstremi + ", dist(s2,s1): " + distAdiacenti + " -> " +
                (preservaDistanza ? "[PASS] Strict monotonicity satisfied" : "[FAIL] Metric information lost!"));
    }
}
