package it.univr.tesi.testing;

import it.univr.tesi.programs.programs;
import it.univr.tesi.domain.simmetria.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Random;

public class SymmetryTestGenerator {
    private static final String FILE_NAME = "tesi/domain/test_results_symmetry.txt";
    private static final Random random = new Random();

    public static void runTests(int iterations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== SYMMETRY TEST REPORT === " + new java.util.Date());

            testPointColorPoint(writer, iterations);
            testCaseInsensitiveString(writer, iterations);
            testDateTimestamp(writer, iterations);
            testDocumentSignedDocument(writer, iterations);

            System.out.println("Symmetry tests finished. Results in " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // =========================================================================
    // 1. BENCHMARK: Point & ColorPoint vs ColorPointBuggy
    // =========================================================================
    private static void testPointColorPoint(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 1: Point & ColorPoint vs ColorPointBuggy");
        writer.println("-------------------------------------------------------------");

        // --- FASE 1: SPAZIO RISTRETTO ---
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");

        // 1.1 Test 100% Ideale
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            int x = random.nextInt(3);
            int y = random.nextInt(3);
            Point pSafe = new Point(x, y);
            ColorPoint cpSafe = new ColorPoint(x, y, "RED");
            Point pBuggy = new Point(x, y);
            ColorPointBuggy cpBuggy = new ColorPointBuggy(x, y, "RED");

            boolean rSafe1 = programs.equals(pSafe, cpSafe);
            boolean rSafe2 = programs.equals(cpSafe, pSafe);
            boolean rBuggy1 = programs.equals(pBuggy, cpBuggy);
            boolean rBuggy2 = programs.equals(cpBuggy, pBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug11++;
            if (rSafe1 != rSafe2) fp11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Coordinate Condivise]  Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        // 1.2 Test 100% Non Ideale (In Cieco)
        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            int x1 = random.nextInt(3);
            int y1 = random.nextInt(3);
            int x2 = random.nextInt(3);
            int y2 = random.nextInt(3);
            Point pSafe = new Point(x1, y1);
            ColorPoint cpSafe = new ColorPoint(x2, y2, "RED");
            Point pBuggy = new Point(x1, y1);
            ColorPointBuggy cpBuggy = new ColorPointBuggy(x2, y2, "RED");

            boolean rSafe1 = programs.equals(pSafe, cpSafe);
            boolean rSafe2 = programs.equals(cpSafe, pSafe);
            boolean rBuggy1 = programs.equals(pBuggy, cpBuggy);
            boolean rBuggy2 = programs.equals(cpBuggy, pBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug12++;
            if (rSafe1 != rSafe2) fp12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // --- FASE 2: SPAZIO AMPIO ---
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(10000))");

        // 2.1 Test 100% Ideale
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            int x = random.nextInt(10000);
            int y = random.nextInt(10000);
            Point pSafe = new Point(x, y);
            ColorPoint cpSafe = new ColorPoint(x, y, "RED");
            Point pBuggy = new Point(x, y);
            ColorPointBuggy cpBuggy = new ColorPointBuggy(x, y, "RED");

            boolean rSafe1 = programs.equals(pSafe, cpSafe);
            boolean rSafe2 = programs.equals(cpSafe, pSafe);
            boolean rBuggy1 = programs.equals(pBuggy, cpBuggy);
            boolean rBuggy2 = programs.equals(cpBuggy, pBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug21++;
            if (rSafe1 != rSafe2) fp21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Coordinate Condivise]  Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        // 2.2 Test 100% Non Ideale (In Cieco)
        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            int x1 = random.nextInt(10000);
            int y1 = random.nextInt(10000);
            int x2 = random.nextInt(10000);
            int y2 = random.nextInt(10000);
            Point pSafe = new Point(x1, y1);
            ColorPoint cpSafe = new ColorPoint(x2, y2, "RED");
            Point pBuggy = new Point(x1, y1);
            ColorPointBuggy cpBuggy = new ColorPointBuggy(x2, y2, "RED");

            boolean rSafe1 = programs.equals(pSafe, cpSafe);
            boolean rSafe2 = programs.equals(cpSafe, pSafe);
            boolean rBuggy1 = programs.equals(pBuggy, cpBuggy);
            boolean rBuggy2 = programs.equals(cpBuggy, pBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug22++;
            if (rSafe1 != rSafe2) fp22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio il bug non viene mai rilevato!");
        } else if (bug22 <= 5) {
            writer.printf("  [Esito] FALSO NEGATIVO (QUASI TOTALE): Solo %d bug rilevati su %d (%.4f%%). Il restante 99.99%% dei bug è stato mancato!\n", bug22, iterations, (double) bug22 / iterations * 100);
        }
    }

    // =========================================================================
    // 2. BENCHMARK: CaseInsensitiveString vs CaseInsensitiveStringBuggy
    // =========================================================================
    private static void testCaseInsensitiveString(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 2: CaseInsensitiveString vs CaseInsensitiveStringBuggy");
        writer.println("-------------------------------------------------------------");

        String[] pool = { "Java", "JAVA", "java", "Test", "TEST", "test" };

        // --- FASE 1: SPAZIO RISTRETTO ---
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (Pool 6 stringhe)");

        // 1.1 Test 100% Ideale
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            String s = pool[random.nextInt(pool.length)];
            String sTarget = random.nextBoolean() ? s.toLowerCase() : s.toUpperCase();
            CaseInsensitiveString cisSafe = new CaseInsensitiveString(s);
            CaseInsensitiveStringBuggy cisBuggy = new CaseInsensitiveStringBuggy(s);

            boolean rSafe1 = programs.equals(cisSafe, sTarget);
            boolean rSafe2 = programs.equals(sTarget, cisSafe);
            boolean rBuggy1 = programs.equals(cisBuggy, sTarget);
            boolean rBuggy2 = programs.equals(sTarget, cisBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug11++;
            if (rSafe1 != rSafe2) fp11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Stessa Stringa]        Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        // 1.2 Test 100% Non Ideale (In Cieco)
        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            String s1 = pool[random.nextInt(pool.length)];
            String s2 = pool[random.nextInt(pool.length)];
            CaseInsensitiveString cisSafe = new CaseInsensitiveString(s1);
            CaseInsensitiveStringBuggy cisBuggy = new CaseInsensitiveStringBuggy(s1);

            boolean rSafe1 = programs.equals(cisSafe, s2);
            boolean rSafe2 = programs.equals(s2, cisSafe);
            boolean rBuggy1 = programs.equals(cisBuggy, s2);
            boolean rBuggy2 = programs.equals(s2, cisBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug12++;
            if (rSafe1 != rSafe2) fp12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // --- FASE 2: SPAZIO AMPIO ---
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (Stringhe casuali univoche)");

        // 2.1 Test 100% Ideale
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            String s = "Word_" + random.nextInt(100000);
            String sTarget = random.nextBoolean() ? s.toLowerCase() : s.toUpperCase();
            CaseInsensitiveString cisSafe = new CaseInsensitiveString(s);
            CaseInsensitiveStringBuggy cisBuggy = new CaseInsensitiveStringBuggy(s);

            boolean rSafe1 = programs.equals(cisSafe, sTarget);
            boolean rSafe2 = programs.equals(sTarget, cisSafe);
            boolean rBuggy1 = programs.equals(cisBuggy, sTarget);
            boolean rBuggy2 = programs.equals(sTarget, cisBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug21++;
            if (rSafe1 != rSafe2) fp21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Stessa Stringa]        Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        // 2.2 Test 100% Non Ideale (In Cieco)
        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            String s1 = "Word_" + random.nextInt(100000);
            String s2 = "DiffWord_" + random.nextInt(100000);
            CaseInsensitiveString cisSafe = new CaseInsensitiveString(s1);
            CaseInsensitiveStringBuggy cisBuggy = new CaseInsensitiveStringBuggy(s1);

            boolean rSafe1 = programs.equals(cisSafe, s2);
            boolean rSafe2 = programs.equals(s2, cisSafe);
            boolean rBuggy1 = programs.equals(cisBuggy, s2);
            boolean rBuggy2 = programs.equals(s2, cisBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug22++;
            if (rSafe1 != rSafe2) fp22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio il bug non viene mai rilevato!");
        } else if (bug22 <= 5) {
            writer.printf("  [Esito] FALSO NEGATIVO (QUASI TOTALE): Solo %d bug rilevati su %d (%.4f%%). Il restante 99.99%% dei bug è stato mancato!\n", bug22, iterations, (double) bug22 / iterations * 100);
        }
    }

    // =========================================================================
    // 3. BENCHMARK: DateTimestamp vs DateTimestampBuggy
    // =========================================================================
    private static void testDateTimestamp(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 3: DateTimestamp vs DateTimestampBuggy");
        writer.println("-------------------------------------------------------------");

        // --- FASE 1: SPAZIO RISTRETTO ---
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");

        // 1.1 Test 100% Ideale
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            long t = random.nextInt(3);
            int nanos = random.nextInt(3);
            DateTimestamp dtSafe1 = new DateTimestamp(t);
            DateTimestamp dtSafe2 = new DateTimestamp(t);
            DateTimestamp dtBuggy = new DateTimestamp(t);
            DateTimestampBuggy dtbBuggy = new DateTimestampBuggy(t, nanos);

            boolean rSafe1 = programs.equals(dtSafe1, dtSafe2);
            boolean rSafe2 = programs.equals(dtSafe2, dtSafe1);
            boolean rBuggy1 = programs.equals(dtBuggy, dtbBuggy);
            boolean rBuggy2 = programs.equals(dtbBuggy, dtBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug11++;
            if (rSafe1 != rSafe2) fp11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Timestamp Condiviso]   Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        // 1.2 Test 100% Non Ideale (In Cieco)
        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            long t1 = random.nextInt(3);
            long t2 = random.nextInt(3);
            int nanos = random.nextInt(3);
            DateTimestamp dtSafe1 = new DateTimestamp(t1);
            DateTimestamp dtSafe2 = new DateTimestamp(t2);
            DateTimestamp dtBuggy = new DateTimestamp(t1);
            DateTimestampBuggy dtbBuggy = new DateTimestampBuggy(t2, nanos);

            boolean rSafe1 = programs.equals(dtSafe1, dtSafe2);
            boolean rSafe2 = programs.equals(dtSafe2, dtSafe1);
            boolean rBuggy1 = programs.equals(dtBuggy, dtbBuggy);
            boolean rBuggy2 = programs.equals(dtbBuggy, dtBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug12++;
            if (rSafe1 != rSafe2) fp12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // --- FASE 2: SPAZIO AMPIO ---
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");

        // 2.1 Test 100% Ideale
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            long t = random.nextInt(1000000);
            int nanos = random.nextInt(1000000);
            DateTimestamp dtSafe1 = new DateTimestamp(t);
            DateTimestamp dtSafe2 = new DateTimestamp(t);
            DateTimestamp dtBuggy = new DateTimestamp(t);
            DateTimestampBuggy dtbBuggy = new DateTimestampBuggy(t, nanos);

            boolean rSafe1 = programs.equals(dtSafe1, dtSafe2);
            boolean rSafe2 = programs.equals(dtSafe2, dtSafe1);
            boolean rBuggy1 = programs.equals(dtBuggy, dtbBuggy);
            boolean rBuggy2 = programs.equals(dtbBuggy, dtBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug21++;
            if (rSafe1 != rSafe2) fp21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Timestamp Condiviso]   Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        // 2.2 Test 100% Non Ideale (In Cieco)
        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            long t1 = random.nextInt(1000000);
            long t2 = random.nextInt(1000000);
            int nanos = random.nextInt(1000000);
            DateTimestamp dtSafe1 = new DateTimestamp(t1);
            DateTimestamp dtSafe2 = new DateTimestamp(t2);
            DateTimestamp dtBuggy = new DateTimestamp(t1);
            DateTimestampBuggy dtbBuggy = new DateTimestampBuggy(t2, nanos);

            boolean rSafe1 = programs.equals(dtSafe1, dtSafe2);
            boolean rSafe2 = programs.equals(dtSafe2, dtSafe1);
            boolean rBuggy1 = programs.equals(dtBuggy, dtbBuggy);
            boolean rBuggy2 = programs.equals(dtbBuggy, dtBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug22++;
            if (rSafe1 != rSafe2) fp22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio il bug non viene mai rilevato!");
        } else if (bug22 <= 5) {
            writer.printf("  [Esito] FALSO NEGATIVO (QUASI TOTALE): Solo %d bug rilevati su %d (%.4f%%). Il restante 99.99%% dei bug è stato mancato!\n", bug22, iterations, (double) bug22 / iterations * 100);
        }
    }

    // =========================================================================
    // 4. BENCHMARK: Document & SignedDocument vs SignedDocumentbuggy
    // =========================================================================
    private static void testDocumentSignedDocument(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 4: Document & SignedDocument vs SignedDocumentbuggy");
        writer.println("-------------------------------------------------------------");

        // --- FASE 1: SPAZIO RISTRETTO ---
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");

        // 1.1 Test 100% Ideale
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            String doc = "Content_" + random.nextInt(3);
            String sig = "SIG_" + random.nextInt(3);
            Document dSafe = new Document(doc);
            SignedDocument sdSafe = new SignedDocument(doc, sig);
            Document dBuggy = new Document(doc);
            SignedDocumentbuggy sdbBuggy = new SignedDocumentbuggy(doc, sig);

            boolean rSafe1 = programs.equals(dSafe, sdSafe);
            boolean rSafe2 = programs.equals(sdSafe, dSafe);
            boolean rBuggy1 = programs.equals(dBuggy, sdbBuggy);
            boolean rBuggy2 = programs.equals(sdbBuggy, dBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug11++;
            if (rSafe1 != rSafe2) fp11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Contenuto Condiviso]   Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        // 1.2 Test 100% Non Ideale (In Cieco)
        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            String doc1 = "Content_" + random.nextInt(3);
            String doc2 = "Content_" + random.nextInt(3);
            String sig = "SIG_" + random.nextInt(3);
            Document dSafe = new Document(doc1);
            SignedDocument sdSafe = new SignedDocument(doc2, sig);
            Document dBuggy = new Document(doc1);
            SignedDocumentbuggy sdbBuggy = new SignedDocumentbuggy(doc2, sig);

            boolean rSafe1 = programs.equals(dSafe, sdSafe);
            boolean rSafe2 = programs.equals(sdSafe, dSafe);
            boolean rBuggy1 = programs.equals(dBuggy, sdbBuggy);
            boolean rBuggy2 = programs.equals(sdbBuggy, dBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug12++;
            if (rSafe1 != rSafe2) fp12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // --- FASE 2: SPAZIO AMPIO ---
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");

        // 2.1 Test 100% Ideale
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            String doc = "Content_" + random.nextInt(1000000);
            String sig = "SIG_" + random.nextInt(1000000);
            Document dSafe = new Document(doc);
            SignedDocument sdSafe = new SignedDocument(doc, sig);
            Document dBuggy = new Document(doc);
            SignedDocumentbuggy sdbBuggy = new SignedDocumentbuggy(doc, sig);

            boolean rSafe1 = programs.equals(dSafe, sdSafe);
            boolean rSafe2 = programs.equals(sdSafe, dSafe);
            boolean rBuggy1 = programs.equals(dBuggy, sdbBuggy);
            boolean rBuggy2 = programs.equals(sdbBuggy, dBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug21++;
            if (rSafe1 != rSafe2) fp21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Contenuto Condiviso]   Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        // 2.2 Test 100% Non Ideale (In Cieco)
        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            String doc1 = "Content_" + random.nextInt(1000000);
            String doc2 = "DiffContent_" + random.nextInt(1000000);
            String sig = "SIG_" + random.nextInt(1000000);
            Document dSafe = new Document(doc1);
            SignedDocument sdSafe = new SignedDocument(doc2, sig);
            Document dBuggy = new Document(doc1);
            SignedDocumentbuggy sdbBuggy = new SignedDocumentbuggy(doc2, sig);

            boolean rSafe1 = programs.equals(dSafe, sdSafe);
            boolean rSafe2 = programs.equals(sdSafe, dSafe);
            boolean rBuggy1 = programs.equals(dBuggy, sdbBuggy);
            boolean rBuggy2 = programs.equals(sdbBuggy, dBuggy);

            if ((rBuggy1 != rBuggy2) || (rBuggy1 != rSafe1 || rBuggy2 != rSafe2)) bug22++;
            if (rSafe1 != rSafe2) fp22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio il bug non viene mai rilevato!");
        } else if (bug22 <= 5) {
            writer.printf("  [Esito] FALSO NEGATIVO (QUASI TOTALE): Solo %d bug rilevati su %d (%.4f%%). Il restante 99.99%% dei bug è stato mancato!\n", bug22, iterations, (double) bug22 / iterations * 100);
        }
    }
}
