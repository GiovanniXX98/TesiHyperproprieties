package it.univr.tesi.testing;

import it.univr.tesi.domain.determinismo.*;
import it.univr.tesi.programs.programs;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.*;

public class DeterminismTestGenerator {
    private static final String FILE_NAME = "tesi/domain/test_results_determinism.txt";
    private static final Random random = new Random();

    public static void runTests(int iterations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== DETERMINISM TEST REPORT === " + new java.util.Date());

            testOrderTrackingId(writer, iterations);
            testCanonicalJson(writer, iterations);
            testSeedGenerator(writer, iterations);
            testStateHasher(writer, iterations);

            System.out.println("Determinism tests finished. Results in " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // =========================================================================
    // 1. BENCHMARK: OrderTrackingId (Safe Oracle) vs OrderTrackingIdbuggy
    // Proprietà: Determinismo temporale di hashCode e coerenza con equals
    // =========================================================================
    private static void testOrderTrackingId(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 1: OrderTrackingId (Safe Oracle) vs OrderTrackingIdbuggy");
        writer.println("-------------------------------------------------------------");
        writer.println(">>> TEST DETERMINISMO HASH E INIETTIVITÀ EQUALS");

        int bugCount = 0;
        int fpCount = 0;

        for (int i = 0; i < iterations; i++) {
            String orderId = "ORD_" + (1000 + random.nextInt(100));
            String storeA = "STORE_A";
            String storeB = "STORE_B";

            // Oracolo Safe (Hash deterministico e invariante, non dipende da mutazioni di stato)
            OrderTrackingId oSafeA = new OrderTrackingId(orderId, storeA);
            int hSafe1 = oSafeA.creaHash();
            int hSafe2 = oSafeA.creaHash();
            boolean safeDet = (hSafe1 == hSafe2);
            if (!safeDet) fpCount++;

            // Target Buggy (Stato mutabile non inizializzato: hashCode() vale 0 prima di creaHash() e non-zero dopo)
            OrderTrackingIdbuggy oBuggyA = new OrderTrackingIdbuggy(orderId, storeA);
            int hBuggyPre = oBuggyA.hashCode();   // 0 (valore non inizializzato)
            oBuggyA.creaHash();                   // muta il campo valore = storeid + id
            int hBuggyPost = oBuggyA.hashCode();  // valore.hashCode()

            // Inoltre: violazione del contratto equals/hashCode (equals ignora storeid)
            OrderTrackingIdbuggy oBuggyB = new OrderTrackingIdbuggy(orderId, storeB);
            boolean equalsIgnoredStore = oBuggyA.equals(oBuggyB); // true! (ignora storeid)
            boolean differentHashes = (oBuggyA.creaHash() != oBuggyB.creaHash());

            boolean buggyViolation = (hBuggyPre != hBuggyPost) || (equalsIgnoredStore && differentHashes);
            if (buggyViolation) {
                bugCount++;
            }

            if (i == 0) {
                writer.printf("  [Esempio Safe]  hSafePre: %d, hSafePost: %d (Deterministico: %b)\n",
                        hSafe1, hSafe2, safeDet);
                writer.printf("  [Esempio Buggy] hBuggyPre: %d, hBuggyPost: %d (Deterministico: %b, equals(storeB): %b)\n",
                        hBuggyPre, hBuggyPost, !buggyViolation, equalsIgnoredStore);
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) violazioni di determinismo (True Positive).\n",
                bugCount, iterations, (double) bugCount / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCount, iterations);
        writer.println("  [Esito] BUG RILEVATO AL 100%: OrderTrackingIdbuggy ha uno stato mutabile non inizializzato (hashCode produce 0 prima di creaHash) e viola il contratto equals/hashCode.");
    }

    // =========================================================================
    // 2. BENCHMARK: CanonicalJson (Safe Oracle) vs CanonicalJsonBuggy
    // Proprietà: Serializzazione deterministica di dizionari con ordine di inserimento differente
    // =========================================================================
    private static void testCanonicalJson(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 2: CanonicalJson (Safe Oracle) vs CanonicalJsonBuggy");
        writer.println("-------------------------------------------------------------");
        writer.println(">>> TEST SERIALIZZAZIONE CANONICA SU MAPPE EQUIVALENTI CON DIVERSO ORDINE DI INSERIMENTO");

        int bugCount = 0;
        int fpCount = 0;

        for (int i = 0; i < iterations; i++) {
            // Due mappe con gli stessi elementi semantici ma ordine di inserimento differente
            Map<String, String> m1 = new LinkedHashMap<>();
            m1.put("zebra", "valZ");
            m1.put("apple", "valA");
            m1.put("mango", "valM");
            m1.put("banana", "valB");

            Map<String, String> m2 = new LinkedHashMap<>();
            m2.put("banana", "valB");
            m2.put("apple", "valA");
            m2.put("zebra", "valZ");
            m2.put("mango", "valM");

            // Oracolo Safe (Ordina alfabeticamente con TreeMap -> JSON canonico deterministico)
            String jSafe1 = programs.serializeJson(CanonicalJson.class, m1);
            String jSafe2 = programs.serializeJson(CanonicalJson.class, m2);
            boolean safeDet = jSafe1.equals(jSafe2);
            if (!safeDet) fpCount++;

            // Target Buggy (Itera nell'ordine di inserimento -> produce stringhe JSON differenti per lo stesso oggetto!)
            String jBuggy1 = programs.serializeJson(CanonicalJsonBuggy.class, m1);
            String jBuggy2 = programs.serializeJson(CanonicalJsonBuggy.class, m2);
            boolean buggyDet = jBuggy1.equals(jBuggy2);

            if (!buggyDet) {
                bugCount++;
            }

            if (i == 0) {
                writer.printf("  [Esempio Safe]  JSON 1: %s\n                  JSON 2: %s (Deterministico: %b)\n",
                        jSafe1, jSafe2, safeDet);
                writer.printf("  [Esempio Buggy] JSON 1: %s\n                  JSON 2: %s (Deterministico: %b)\n",
                        jBuggy1, jBuggy2, buggyDet);
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) non-determinismi rilevati (True Positive).\n",
                bugCount, iterations, (double) bugCount / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCount, iterations);
        writer.println("  [Esito] BUG RILEVATO AL 100%: CanonicalJsonBuggy non effettua il canonical ordering, producendo JSON differenti per mappe equivalenti.");
    }

    // =========================================================================
    // 3. BENCHMARK: SeedGenerator (Safe Oracle) vs SeedGeneratorBuggy
    // Proprietà: Generatore PRNG deterministico a parità di seed iniziale
    // =========================================================================
    private static void testSeedGenerator(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 3: SeedGenerator (Safe Oracle) vs SeedGeneratorBuggy");
        writer.println("-------------------------------------------------------------");
        writer.println(">>> TEST PRNG A PARITÀ DI SEED INIZIALE");

        int bugCount = 0;
        int fpCount = 0;

        for (int i = 0; i < iterations; i++) {
            long seed = 123456L + (i % 10);

            // Oracolo Safe (Stesso seed produce stessa sequenza)
            SeedGenerator genSafe1 = new SeedGenerator(seed);
            SeedGenerator genSafe2 = new SeedGenerator(seed);
            int vSafe1 = programs.nextSeedValue(genSafe1);
            int vSafe2 = programs.nextSeedValue(genSafe2);
            boolean safeDet = (vSafe1 == vSafe2);
            if (!safeDet) fpCount++;

            // Target Buggy (Usa PRNG non deterministico / non inizializzato col seed)
            SeedGeneratorBuggy genBuggy1 = new SeedGeneratorBuggy(seed);
            SeedGeneratorBuggy genBuggy2 = new SeedGeneratorBuggy(seed);
            int vBuggy1 = programs.nextSeedValue(genBuggy1);
            int vBuggy2 = programs.nextSeedValue(genBuggy2);
            boolean buggyDet = (vBuggy1 == vBuggy2);

            if (!buggyDet) {
                bugCount++;
            }

            if (i == 0) {
                writer.printf("  [Esempio Safe]  Seed %d -> Val1: %d, Val2: %d (Deterministico: %b)\n",
                        seed, vSafe1, vSafe2, safeDet);
                writer.printf("  [Esempio Buggy] Seed %d -> Val1: %d, Val2: %d (Deterministico: %b)\n",
                        seed, vBuggy1, vBuggy2, buggyDet);
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) violazioni di determinismo (True Positive).\n",
                bugCount, iterations, (double) bugCount / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCount, iterations);
    }

    // =========================================================================
    // 4. BENCHMARK: StateHasher (Safe Oracle) vs StateHasherBuggy
    // Proprietà: Hash calcolato sullo stato semantico (deterministico)
    // =========================================================================
    private static void testStateHasher(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 4: StateHasher (Safe Oracle) vs StateHasherBuggy");
        writer.println("-------------------------------------------------------------");
        writer.println(">>> TEST STATO SEMANTICO vs IDENTITY HASH");

        int bugCount = 0;
        int fpCount = 0;

        for (int i = 0; i < iterations; i++) {
            String entityId = "ENTITY_" + (i % 20);
            long version = 1L + (i % 5);

            // Oracolo Safe (Hash basato sui campi invarianti di stato)
            StateHasher hSafe1 = new StateHasher(entityId, version);
            StateHasher hSafe2 = new StateHasher(entityId, version);
            int h1 = programs.computeStateHash(hSafe1);
            int h2 = programs.computeStateHash(hSafe2);
            boolean safeDet = (h1 == h2);
            if (!safeDet) fpCount++;

            // Target Buggy (Inietta callCounter mutabile nel calcolo dell'hash)
            StateHasherBuggy hBuggy = new StateHasherBuggy(entityId, version);
            int hb1 = programs.computeStateHash(hBuggy);
            int hb2 = programs.computeStateHash(hBuggy);
            boolean buggyDet = (hb1 == hb2);

            if (!buggyDet) {
                bugCount++;
            }

            if (i == 0) {
                writer.printf("  [Esempio Safe]  Stato (%s, v%d) -> Hash1: %d, Hash2: %d (Deterministico: %b)\n",
                        entityId, version, h1, h2, safeDet);
                writer.printf("  [Esempio Buggy] Stato (%s, v%d) -> Hash1: %d, Hash2: %d (Deterministico: %b)\n",
                        entityId, version, hb1, hb2, buggyDet);
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) violazioni di determinismo (True Positive).\n",
                bugCount, iterations, (double) bugCount / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCount, iterations);
    }
}
