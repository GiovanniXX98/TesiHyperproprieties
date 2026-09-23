package it.univr.tesi.testing;

import it.univr.tesi.domain.idempotenza.*;
import it.univr.tesi.programs.programs;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Random;

public class IdempotenceTestGenerator {
    private static final String FILE_NAME = "tesi/domain/test_results_idempotence.txt";
    private static final Random random = new Random();

    public static void runTests(int iterations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== IDEMPOTENCE TEST REPORT === " + new java.util.Date());

            testPaymentGateway(writer, iterations);
            testSimpleIterator(writer, iterations);
            testStringSanitizer(writer, iterations);
            testResourceCloser(writer, iterations);

            System.out.println("Idempotence tests finished. Results in " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // =========================================================================
    // 1. BENCHMARK: PaymentGateway (Safe Oracle) vs PaymentGatewayBuggy
    // Proprietà: charge(k, amount) ripetuta con stessa chiave non duplica l'addebito
    // =========================================================================
    private static void testPaymentGateway(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 1: PaymentGateway vs PaymentGatewayBuggy");
        writer.println("-------------------------------------------------------------");

        // --- FASE 1: SPAZIO RISTRETTO (nextInt(3)) ---
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");

        // 1.1 Test 100% Ideale (Chiave Condivisa - Simulazione Retry)
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            double initial = 1000.0;
            double amount = 50.0;
            String key = "TX_KEY_" + random.nextInt(3);

            PaymentGateway pgSafe = new PaymentGateway(initial);
            programs.charge(pgSafe, key, amount);
            programs.charge(pgSafe, key, amount); // Retry stesso key
            double balSafe = programs.getBalance(pgSafe);
            if (balSafe != (initial - amount)) fp11++;

            PaymentGatewayBuggy pgBuggy = new PaymentGatewayBuggy(initial);
            programs.charge(pgBuggy, key, amount);
            programs.charge(pgBuggy, key, amount); // Retry stesso key
            double balBuggy = programs.getBalance(pgBuggy);

            if (balBuggy != balSafe || balBuggy != (initial - amount)) {
                bug11++;
            }
        }
        writer.printf("  [1.1 Test 100%% Ideale - Chiave Condivisa]      Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        // 1.2 Test 100% Non Ideale (In Cieco - Due chiavi casuali)
        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            double initial = 1000.0;
            double amount = 50.0;
            String k1 = "TX_KEY_" + random.nextInt(3);
            String k2 = "TX_KEY_" + random.nextInt(3);

            PaymentGateway pgSafe = new PaymentGateway(initial);
            programs.charge(pgSafe, k1, amount);
            programs.charge(pgSafe, k2, amount);
            double balSafe = programs.getBalance(pgSafe);

            PaymentGatewayBuggy pgBuggy = new PaymentGatewayBuggy(initial);
            programs.charge(pgBuggy, k1, amount);
            programs.charge(pgBuggy, k2, amount);
            double balBuggy = programs.getBalance(pgBuggy);

            // Il difetto di idempotenza si innesca quando k1 == k2 (retry casuale)
            if (k1.equals(k2)) {
                if (balBuggy != balSafe) bug12++;
            }
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // --- FASE 2: SPAZIO AMPIO (nextInt(1000000)) ---
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");

        // 2.1 Test 100% Ideale (Chiave Condivisa nello Spazio Ampio)
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            double initial = 1000.0;
            double amount = 50.0;
            String key = "TX_KEY_" + random.nextInt(1000000);

            PaymentGateway pgSafe = new PaymentGateway(initial);
            programs.charge(pgSafe, key, amount);
            programs.charge(pgSafe, key, amount);
            double balSafe = programs.getBalance(pgSafe);
            if (balSafe != (initial - amount)) fp21++;

            PaymentGatewayBuggy pgBuggy = new PaymentGatewayBuggy(initial);
            programs.charge(pgBuggy, key, amount);
            programs.charge(pgBuggy, key, amount);
            double balBuggy = programs.getBalance(pgBuggy);

            if (balBuggy != balSafe || balBuggy != (initial - amount)) {
                bug21++;
            }
        }
        writer.printf("  [2.1 Test 100%% Ideale - Chiave Condivisa]      Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        // 2.2 Test 100% Non Ideale (In Cieco - Due chiavi casuali nello spazio ampio)
        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            double initial = 1000.0;
            double amount = 50.0;
            String k1 = "TX_KEY_" + random.nextInt(1000000);
            String k2 = "TX_KEY_" + random.nextInt(1000000);

            PaymentGateway pgSafe = new PaymentGateway(initial);
            programs.charge(pgSafe, k1, amount);
            programs.charge(pgSafe, k2, amount);
            double balSafe = programs.getBalance(pgSafe);

            PaymentGatewayBuggy pgBuggy = new PaymentGatewayBuggy(initial);
            programs.charge(pgBuggy, k1, amount);
            programs.charge(pgBuggy, k2, amount);
            double balBuggy = programs.getBalance(pgBuggy);

            if (k1.equals(k2)) {
                if (balBuggy != balSafe) bug22++;
            }
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio la stessa chiave non viene mai ritrasmessa casualmente, mascherando il bug!");
        }
    }

    // =========================================================================
    // 2. BENCHMARK: SimpleIterator vs SimpleIteratorBuggy
    // Proprietà: hasNext() è pura/idempotente; chiamarla più volte non avanza il cursore
    // =========================================================================
    private static void testSimpleIterator(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 2: SimpleIterator vs SimpleIteratorBuggy");
        writer.println("-------------------------------------------------------------");

        // --- FASE 1: SPAZIO RISTRETTO (Array di 3 elementi) ---
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (Array di 3 elementi)");

        // 1.1 Test 100% Ideale (Doppia invocazione consecutiva di hasNext())
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            int firstVal = random.nextInt(10);
            int[] data = new int[] { firstVal, firstVal + 1, firstVal + 2 };

            SimpleIterator sSafe = new SimpleIterator(data);
            programs.hasNext(sSafe);
            programs.hasNext(sSafe);
            int vSafe = (int) programs.next(sSafe);
            if (vSafe != firstVal) fp11++;

            SimpleIteratorBuggy sBuggy = new SimpleIteratorBuggy(data);
            programs.hasNext(sBuggy);
            programs.hasNext(sBuggy); // Avanza clandestinamente il cursore
            int vBuggy = (int) programs.next(sBuggy);

            if (vBuggy != vSafe || vBuggy != firstVal) {
                bug11++;
            }
        }
        writer.printf("  [1.1 Test 100%% Ideale - Doppia hasNext()]       Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        // 1.2 Test 100% Non Ideale (In Cieco - Invocazioni casuali singole o doppie)
        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            int firstVal = random.nextInt(10);
            int[] data = new int[] { firstVal, firstVal + 1, firstVal + 2 };
            boolean doubleCall = (random.nextInt(3) == 0); // ~33.3% probabilità di doppia hasNext()

            SimpleIterator sSafe = new SimpleIterator(data);
            programs.hasNext(sSafe);
            if (doubleCall) programs.hasNext(sSafe);
            int vSafe = (int) programs.next(sSafe);

            SimpleIteratorBuggy sBuggy = new SimpleIteratorBuggy(data);
            programs.hasNext(sBuggy);
            if (doubleCall) programs.hasNext(sBuggy);
            int vBuggy = (int) programs.next(sBuggy);

            if (vBuggy != vSafe) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Sequenze casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // --- FASE 2: SPAZIO AMPIO (Array di 10000 elementi) ---
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (Array di 10000 elementi)");

        // 2.1 Test 100% Ideale (Doppia invocazione consecutiva di hasNext())
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            int firstVal = random.nextInt(100000);
            int[] data = new int[] { firstVal, firstVal + 1, firstVal + 2 };

            SimpleIterator sSafe = new SimpleIterator(data);
            programs.hasNext(sSafe);
            programs.hasNext(sSafe);
            int vSafe = (int) programs.next(sSafe);
            if (vSafe != firstVal) fp21++;

            SimpleIteratorBuggy sBuggy = new SimpleIteratorBuggy(data);
            programs.hasNext(sBuggy);
            programs.hasNext(sBuggy);
            int vBuggy = (int) programs.next(sBuggy);

            if (vBuggy != vSafe || vBuggy != firstVal) {
                bug21++;
            }
        }
        writer.printf("  [2.1 Test 100%% Ideale - Doppia hasNext()]       Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        // 2.2 Test 100% Non Ideale (In Cieco - Pattern idiomatico standard: 1 sola hasNext() prima di next())
        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            int firstVal = random.nextInt(100000);
            int[] data = new int[] { firstVal, firstVal + 1, firstVal + 2 };

            // In cieco il fuzzer usa il pattern standard 'while(hasNext()) next()' (1 sola chiamata)
            SimpleIterator sSafe = new SimpleIterator(data);
            programs.hasNext(sSafe);
            int vSafe = (int) programs.next(sSafe);

            SimpleIteratorBuggy sBuggy = new SimpleIteratorBuggy(data);
            programs.hasNext(sBuggy);
            int vBuggy = (int) programs.next(sBuggy);

            if (vBuggy != vSafe) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: Se il fuzzer invoca hasNext() una sola volta per elemento (pattern standard in cieco), il side-effect non viene mai rilevato!");
        }
    }

    // =========================================================================
    // 3. BENCHMARK: StringSanitizer vs StringSanitizerBuggy
    // Proprietà: sanitize(sanitize(x)) == sanitize(x) (Idempotenza funzionale)
    // =========================================================================
    private static void testStringSanitizer(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 3: StringSanitizer vs StringSanitizerBuggy");
        writer.println("-------------------------------------------------------------");

        // --- FASE 1: SPAZIO RISTRETTO (Pool di 3 caratteri: '&', 'A', 'B') ---
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (Pool di 3 caratteri: {'&', 'A', 'B'})");

        // 1.1 Test 100% Ideale (Stringhe con Caratteri Speciali &)
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            String input = "Alpha & Beta " + random.nextInt(3);

            String s1 = programs.sanitize(StringSanitizer.class, input);
            String s2 = programs.sanitize(StringSanitizer.class, s1);
            if (!s1.equals(s2)) fp11++;

            String b1 = programs.sanitize(StringSanitizerBuggy.class, input);
            String b2 = programs.sanitize(StringSanitizerBuggy.class, b1);
            if (!b1.equals(b2)) {
                bug11++;
            }
        }
        writer.printf("  [1.1 Test 100%% Ideale - Carattere '&' Forzato] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        // 1.2 Test 100% Non Ideale (In Cieco - Stringhe casuali di 2 caratteri da {'&', 'A', 'B'})
        char[] poolRistretto = { '&', 'A', 'B' };
        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            String input = "" + poolRistretto[random.nextInt(poolRistretto.length)]
                    + poolRistretto[random.nextInt(poolRistretto.length)];

            String s1 = programs.sanitize(StringSanitizer.class, input);
            String s2 = programs.sanitize(StringSanitizer.class, s1);
            if (!s1.equals(s2)) fp12++;

            String b1 = programs.sanitize(StringSanitizerBuggy.class, input);
            String b2 = programs.sanitize(StringSanitizerBuggy.class, b1);
            if (!b1.equals(b2)) {
                bug12++;
            }
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // --- FASE 2: SPAZIO AMPIO (Stringhe casuali da 1.000.000 combinazioni) ---
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (Stringhe da 1000000 combinazioni)");

        // 2.1 Test 100% Ideale (Stringhe ampie con entità speciale garantita)
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            String input = "Payload_" + random.nextInt(1000000) + " & <tag>";

            String s1 = programs.sanitize(StringSanitizer.class, input);
            String s2 = programs.sanitize(StringSanitizer.class, s1);
            if (!s1.equals(s2)) fp21++;

            String b1 = programs.sanitize(StringSanitizerBuggy.class, input);
            String b2 = programs.sanitize(StringSanitizerBuggy.class, b1);
            if (!b1.equals(b2)) {
                bug21++;
            }
        }
        writer.printf("  [2.1 Test 100%% Ideale - Carattere '&' Forzato] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        // 2.2 Test 100% Non Ideale (In Cieco - Stringhe alfanumeriche generiche senza caratteri speciali)
        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            String input = "AlphaNumericToken" + random.nextInt(1000000);

            String s1 = programs.sanitize(StringSanitizer.class, input);
            String s2 = programs.sanitize(StringSanitizer.class, s1);
            if (!s1.equals(s2)) fp22++;

            String b1 = programs.sanitize(StringSanitizerBuggy.class, input);
            String b2 = programs.sanitize(StringSanitizerBuggy.class, b1);
            if (!b1.equals(b2)) {
                bug22++;
            }
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio alfanumerico i caratteri speciali sono assenti, mascherando il bug del doppio escaping!");
        }
    }

    // =========================================================================
    // 4. BENCHMARK: ResourceCloser vs ResourceCloserBuggy
    // Proprietà: close() deve essere idempotente su AutoCloseable
    // =========================================================================
    private static void testResourceCloser(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 4: ResourceCloser vs ResourceCloserBuggy");
        writer.println("-------------------------------------------------------------");

        // --- FASE 1: SPAZIO RISTRETTO ---
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");

        // 1.1 Test 100% Ideale (Doppia close() consecutiva)
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            ResourceCloser rcSafe = new ResourceCloser();
            boolean safeOk = true;
            try {
                programs.close(rcSafe);
                programs.close(rcSafe);
            } catch (Exception e) {
                safeOk = false;
            }
            if (!safeOk || !rcSafe.isClosed()) fp11++;

            ResourceCloserBuggy rcBuggy = new ResourceCloserBuggy();
            boolean buggyThrew = false;
            try {
                programs.close(rcBuggy);
                programs.close(rcBuggy);
            } catch (Exception e) {
                buggyThrew = true;
            }
            if (buggyThrew) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Doppia close()]         Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        // 1.2 Test 100% Non Ideale (In Cieco - Chiamate casuali singole o doppie)
        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            boolean doubleClose = (random.nextInt(3) == 0); // ~33.3% probabilità di doppia chiusura

            ResourceCloser rcSafe = new ResourceCloser();
            boolean safeOk = true;
            try {
                programs.close(rcSafe);
                if (doubleClose) programs.close(rcSafe);
            } catch (Exception e) {
                safeOk = false;
            }
            if (!safeOk) fp12++;

            ResourceCloserBuggy rcBuggy = new ResourceCloserBuggy();
            boolean buggyThrew = false;
            try {
                programs.close(rcBuggy);
                if (doubleClose) programs.close(rcBuggy);
            } catch (Exception e) {
                buggyThrew = true;
            }
            if (buggyThrew) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Chiusure casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // --- FASE 2: SPAZIO AMPIO (nextInt(1000000)) ---
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");

        // 2.1 Test 100% Ideale (Doppia close() consecutiva)
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            ResourceCloser rcSafe = new ResourceCloser();
            boolean safeOk = true;
            try {
                programs.close(rcSafe);
                programs.close(rcSafe);
            } catch (Exception e) {
                safeOk = false;
            }
            if (!safeOk || !rcSafe.isClosed()) fp21++;

            ResourceCloserBuggy rcBuggy = new ResourceCloserBuggy();
            boolean buggyThrew = false;
            try {
                programs.close(rcBuggy);
                programs.close(rcBuggy);
            } catch (Exception e) {
                buggyThrew = true;
            }
            if (buggyThrew) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Doppia close()]         Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        // 2.2 Test 100% Non Ideale (In Cieco - Invocazione singola idiomatica standard)
        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            // In cieco il fuzzer segue il pattern comune try-with-resources: 1 sola close()
            ResourceCloser rcSafe = new ResourceCloser();
            try {
                programs.close(rcSafe);
            } catch (Exception ignored) {}

            ResourceCloserBuggy rcBuggy = new ResourceCloserBuggy();
            boolean buggyThrew = false;
            try {
                programs.close(rcBuggy);
            } catch (Exception e) {
                buggyThrew = true;
            }
            if (buggyThrew) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: Se il fuzzer cieco chiude la risorsa una sola volta, il fallimento della seconda close non viene mai rilevato!");
        }
    }
}
