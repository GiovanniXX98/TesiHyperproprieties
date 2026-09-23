package it.univr.tesi.testing;

import it.univr.tesi.domain.determinismo.*;
import it.univr.tesi.programs.programs;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.*;

public class DeterminismTestGenerator {
    private static final Random random = new Random(42);

    private static String getFilePath() {
        java.io.File f = new java.io.File("domain");
        if (f.exists() && f.isDirectory()) {
            return "domain/test_results_determinism.txt";
        }
        return "tesi/domain/test_results_determinism.txt";
    }

    public static void main(String[] args) {
        runTests(100000);
    }

    public static void runTests(int iterations) {
        String filePath = getFilePath();
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, false))) {
            writer.println("=== DETERMINISM TEST REPORT === " + new java.util.Date());

            testOrderTrackingId(writer, iterations);
            testCanonicalJson(writer, iterations);
            testSeedGenerator(writer, iterations);
            testStateHasher(writer, iterations);

            System.out.println("Determinism tests finished. Results in " + filePath);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // =========================================================================
    // 1. BENCHMARK: OrderTrackingId (Safe Oracle) vs OrderTrackingIdbuggy
    // Proprietà: Se equals(a, b) è vero, allora creaHash(a) == creaHash(b),
    // ed invarianza temporale del calcolo dell'hash.
    // =========================================================================
    private static void testOrderTrackingId(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 1: OrderTrackingId (Safe Oracle) vs OrderTrackingIdbuggy");
        writer.println("-------------------------------------------------------------");

        // FASE 1: TEST 100% IDEALE RISTRETTO (Guidato: stesso orderId con store diversi)
        writer.println(">>> FASE 1: TEST 100% IDEALE RISTRETTO (Guidato con collisione mirata di ID e store diversi)");
        int bugIdealeRistretto = 0;
        int fpIdealeRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            String orderId = "ORD_" + (i % 3);
            String storeA = "STORE_A";
            String storeB = "STORE_B";

            // Oracolo Safe
            OrderTrackingId oSafeA = new OrderTrackingId(orderId, storeA);
            OrderTrackingId oSafeB = new OrderTrackingId(orderId, storeB);
            boolean safeEq = oSafeA.equals(oSafeB);
            boolean safeHashEq = (oSafeA.creaHash() == oSafeB.creaHash());
            if (safeEq && !safeHashEq) fpIdealeRistretto++;

            // Target Buggy: equals ignora storeid restituendo true, ma creaHash produce hash differenti!
            OrderTrackingIdbuggy oBuggyA = new OrderTrackingIdbuggy(orderId, storeA);
            OrderTrackingIdbuggy oBuggyB = new OrderTrackingIdbuggy(orderId, storeB);
            boolean buggyEq = oBuggyA.equals(oBuggyB); // true per via del bug in equals
            boolean buggyHashEq = (oBuggyA.creaHash() == oBuggyB.creaHash()); // false
            if (buggyEq && !buggyHashEq) {
                bugIdealeRistretto++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugIdealeRistretto, iterations, (double) bugIdealeRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpIdealeRistretto, iterations);

        // FASE 2: TEST 100% CIECO RISTRETTO (Campionamento non vincolato in ID 0..2 e STORE A/B)
        writer.println("\n>>> FASE 2: TEST 100% CIECO RISTRETTO (Campionamento casuale non vincolato in {0,1,2})");
        int bugCiecoRistretto = 0;
        int fpCiecoRistretto = 0;
        String[] stores = {"STORE_A", "STORE_B"};
        for (int i = 0; i < iterations; i++) {
            String idA = "ORD_" + random.nextInt(3);
            String idB = "ORD_" + random.nextInt(3);
            String stA = stores[random.nextInt(2)];
            String stB = stores[random.nextInt(2)];

            OrderTrackingId oSafeA = new OrderTrackingId(idA, stA);
            OrderTrackingId oSafeB = new OrderTrackingId(idB, stB);
            if (oSafeA.equals(oSafeB) && (oSafeA.creaHash() != oSafeB.creaHash())) {
                fpCiecoRistretto++;
            }

            OrderTrackingIdbuggy oBuggyA = new OrderTrackingIdbuggy(idA, stA);
            OrderTrackingIdbuggy oBuggyB = new OrderTrackingIdbuggy(idB, stB);
            if (oBuggyA.equals(oBuggyB) && (oBuggyA.creaHash() != oBuggyB.creaHash())) {
                bugCiecoRistretto++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugCiecoRistretto, iterations, (double) bugCiecoRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCiecoRistretto, iterations);

        // FASE 3: TEST 100% IDEALE AMPIO (Guidato su ID estesi fino a 1.000.000)
        writer.println("\n>>> FASE 3: TEST 100% IDEALE AMPIO (Guidato con ID casuale fino a 1.000.000 e store diversi)");
        int bugIdealeAmpio = 0;
        int fpIdealeAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            String orderId = "ORD_" + random.nextInt(1000000);
            String storeA = "STORE_A";
            String storeB = "STORE_B";

            OrderTrackingId oSafeA = new OrderTrackingId(orderId, storeA);
            OrderTrackingId oSafeB = new OrderTrackingId(orderId, storeB);
            if (oSafeA.equals(oSafeB) && (oSafeA.creaHash() != oSafeB.creaHash())) {
                fpIdealeAmpio++;
            }

            OrderTrackingIdbuggy oBuggyA = new OrderTrackingIdbuggy(orderId, storeA);
            OrderTrackingIdbuggy oBuggyB = new OrderTrackingIdbuggy(orderId, storeB);
            if (oBuggyA.equals(oBuggyB) && (oBuggyA.creaHash() != oBuggyB.creaHash())) {
                bugIdealeAmpio++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugIdealeAmpio, iterations, (double) bugIdealeAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpIdealeAmpio, iterations);

        // FASE 4: TEST 100% CIECO AMPIO (Spazio Ampio [0 - 1.000.000] - Falso Negativo)
        writer.println("\n>>> FASE 4: TEST 100% CIECO AMPIO (Campionamento casuale non vincolato [0 - 1.000.000] - Falso Negativo)");
        int bugCiecoAmpio = 0;
        int fpCiecoAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            String idA = "ORD_" + random.nextInt(1000000);
            String idB = "ORD_" + random.nextInt(1000000);
            String stA = stores[random.nextInt(2)];
            String stB = stores[random.nextInt(2)];

            OrderTrackingId oSafeA = new OrderTrackingId(idA, stA);
            OrderTrackingId oSafeB = new OrderTrackingId(idB, stB);
            if (oSafeA.equals(oSafeB) && (oSafeA.creaHash() != oSafeB.creaHash())) {
                fpCiecoAmpio++;
            }

            OrderTrackingIdbuggy oBuggyA = new OrderTrackingIdbuggy(idA, stA);
            OrderTrackingIdbuggy oBuggyB = new OrderTrackingIdbuggy(idB, stB);
            if (oBuggyA.equals(oBuggyB) && (oBuggyA.creaHash() != oBuggyB.creaHash())) {
                bugCiecoAmpio++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (Falso Negativo nel fuzzing cieco).\n",
                bugCiecoAmpio, iterations, (double) bugCiecoAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCiecoAmpio, iterations);
    }

    // =========================================================================
    // 2. BENCHMARK: CanonicalJson (Safe Oracle) vs CanonicalJsonBuggy
    // Proprietà: m1.equals(m2) ==> serialize(m1).equals(serialize(m2))
    // =========================================================================
    private static void testCanonicalJson(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 2: CanonicalJson (Safe Oracle) vs CanonicalJsonBuggy");
        writer.println("-------------------------------------------------------------");

        // FASE 1: TEST 100% IDEALE RISTRETTO (Guidato con chiavi identiche in ordine inverso)
        writer.println(">>> FASE 1: TEST 100% IDEALE RISTRETTO (Guidato: stesse 3 chiavi inserite in ordine opposto)");
        int bugIdealeRistretto = 0;
        int fpIdealeRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            Map<String, String> m1 = new LinkedHashMap<>();
            m1.put("k_A", "v1");
            m1.put("k_B", "v2");
            m1.put("k_C", "v3");

            Map<String, String> m2 = new LinkedHashMap<>();
            m2.put("k_C", "v3");
            m2.put("k_B", "v2");
            m2.put("k_A", "v1");

            String sSafe1 = programs.serializeJson(CanonicalJson.class, m1);
            String sSafe2 = programs.serializeJson(CanonicalJson.class, m2);
            if (!sSafe1.equals(sSafe2)) fpIdealeRistretto++;

            String sBuggy1 = programs.serializeJson(CanonicalJsonBuggy.class, m1);
            String sBuggy2 = programs.serializeJson(CanonicalJsonBuggy.class, m2);
            if (!sBuggy1.equals(sBuggy2)) {
                bugIdealeRistretto++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugIdealeRistretto, iterations, (double) bugIdealeRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpIdealeRistretto, iterations);

        // FASE 2: TEST 100% CIECO RISTRETTO (Mappe casuali con elementi da un pool di 3 chiavi)
        writer.println("\n>>> FASE 2: TEST 100% CIECO RISTRETTO (Campionamento casuale da pool {k_A, k_B, k_C})");
        int bugCiecoRistretto = 0;
        int fpCiecoRistretto = 0;
        String[] poolKeys = {"k_A", "k_B", "k_C"};
        for (int i = 0; i < iterations; i++) {
            // Mappa 1 con inserimento casuale di 2 elementi
            List<String> list1 = new ArrayList<>(Arrays.asList(poolKeys));
            Collections.shuffle(list1, random);
            Map<String, String> m1 = new LinkedHashMap<>();
            m1.put(list1.get(0), "val");
            m1.put(list1.get(1), "val");

            // Mappa 2 con inserimento casuale indipendente di 2 elementi
            List<String> list2 = new ArrayList<>(Arrays.asList(poolKeys));
            Collections.shuffle(list2, random);
            Map<String, String> m2 = new LinkedHashMap<>();
            m2.put(list2.get(0), "val");
            m2.put(list2.get(1), "val");

            if (m1.equals(m2)) { // Collisione semantica casuale
                String sSafe1 = programs.serializeJson(CanonicalJson.class, m1);
                String sSafe2 = programs.serializeJson(CanonicalJson.class, m2);
                if (!sSafe1.equals(sSafe2)) fpCiecoRistretto++;

                String sBuggy1 = programs.serializeJson(CanonicalJsonBuggy.class, m1);
                String sBuggy2 = programs.serializeJson(CanonicalJsonBuggy.class, m2);
                if (!sBuggy1.equals(sBuggy2)) {
                    bugCiecoRistretto++;
                }
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugCiecoRistretto, iterations, (double) bugCiecoRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCiecoRistretto, iterations);

        // FASE 3: TEST 100% IDEALE AMPIO (Mappe con molte chiavi permutate)
        writer.println("\n>>> FASE 3: TEST 100% IDEALE AMPIO (Guidato: 10 elementi inseriti in permutazione casuale)");
        int bugIdealeAmpio = 0;
        int fpIdealeAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            List<String> keys = new ArrayList<>();
            for (int k = 0; k < 10; k++) {
                keys.add("key_" + k);
            }
            Map<String, String> m1 = new LinkedHashMap<>();
            for (String k : keys) {
                m1.put(k, "val_" + k);
            }

            Collections.shuffle(keys, random);
            Map<String, String> m2 = new LinkedHashMap<>();
            for (String k : keys) {
                m2.put(k, "val_" + k);
            }

            String sSafe1 = programs.serializeJson(CanonicalJson.class, m1);
            String sSafe2 = programs.serializeJson(CanonicalJson.class, m2);
            if (!sSafe1.equals(sSafe2)) fpIdealeAmpio++;

            String sBuggy1 = programs.serializeJson(CanonicalJsonBuggy.class, m1);
            String sBuggy2 = programs.serializeJson(CanonicalJsonBuggy.class, m2);
            if (!sBuggy1.equals(sBuggy2)) {
                bugIdealeAmpio++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugIdealeAmpio, iterations, (double) bugIdealeAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpIdealeAmpio, iterations);

        // FASE 4: TEST 100% CIECO AMPIO (Spazio Ampio [0 - 1.000.000] - Falso Negativo)
        writer.println("\n>>> FASE 4: TEST 100% CIECO AMPIO (Campionamento non vincolato su 1.000.000 chiavi - Falso Negativo)");
        int bugCiecoAmpio = 0;
        int fpCiecoAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            Map<String, String> m1 = new LinkedHashMap<>();
            m1.put("k_" + random.nextInt(1000000), "val");
            m1.put("k_" + random.nextInt(1000000), "val");

            Map<String, String> m2 = new LinkedHashMap<>();
            m2.put("k_" + random.nextInt(1000000), "val");
            m2.put("k_" + random.nextInt(1000000), "val");

            if (m1.equals(m2)) {
                String sSafe1 = programs.serializeJson(CanonicalJson.class, m1);
                String sSafe2 = programs.serializeJson(CanonicalJson.class, m2);
                if (!sSafe1.equals(sSafe2)) fpCiecoAmpio++;

                String sBuggy1 = programs.serializeJson(CanonicalJsonBuggy.class, m1);
                String sBuggy2 = programs.serializeJson(CanonicalJsonBuggy.class, m2);
                if (!sBuggy1.equals(sBuggy2)) {
                    bugCiecoAmpio++;
                }
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (Falso Negativo nel fuzzing cieco).\n",
                bugCiecoAmpio, iterations, (double) bugCiecoAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCiecoAmpio, iterations);
    }

    // =========================================================================
    // 3. BENCHMARK: SeedGenerator (Safe Oracle) vs SeedGeneratorBuggy
    // Proprietà: seed1 == seed2 ==> nextValue1 == nextValue2
    // =========================================================================
    private static void testSeedGenerator(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 3: SeedGenerator (Safe Oracle) vs SeedGeneratorBuggy");
        writer.println("-------------------------------------------------------------");

        // FASE 1: TEST 100% IDEALE RISTRETTO (Guidato con seed1 == seed2 in 0..2)
        writer.println(">>> FASE 1: TEST 100% IDEALE RISTRETTO (Guidato: seed identici in {0, 1, 2})");
        int bugIdealeRistretto = 0;
        int fpIdealeRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            long seed = i % 3;

            SeedGenerator genSafe1 = new SeedGenerator(seed);
            SeedGenerator genSafe2 = new SeedGenerator(seed);
            if (programs.nextSeedValue(genSafe1) != programs.nextSeedValue(genSafe2)) {
                fpIdealeRistretto++;
            }

            SeedGeneratorBuggy genBuggy1 = new SeedGeneratorBuggy(seed);
            SeedGeneratorBuggy genBuggy2 = new SeedGeneratorBuggy(seed);
            if (programs.nextSeedValue(genBuggy1) != programs.nextSeedValue(genBuggy2)) {
                bugIdealeRistretto++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugIdealeRistretto, iterations, (double) bugIdealeRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpIdealeRistretto, iterations);

        // FASE 2: TEST 100% CIECO RISTRETTO (Seed casuali indipendenti in 0..2)
        writer.println("\n>>> FASE 2: TEST 100% CIECO RISTRETTO (Campionamento non vincolato seed1, seed2 in {0, 1, 2})");
        int bugCiecoRistretto = 0;
        int fpCiecoRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            long s1 = random.nextInt(3);
            long s2 = random.nextInt(3);

            if (s1 == s2) { // Collisione casuale di seed
                SeedGenerator genSafe1 = new SeedGenerator(s1);
                SeedGenerator genSafe2 = new SeedGenerator(s2);
                if (programs.nextSeedValue(genSafe1) != programs.nextSeedValue(genSafe2)) {
                    fpCiecoRistretto++;
                }

                SeedGeneratorBuggy genBuggy1 = new SeedGeneratorBuggy(s1);
                SeedGeneratorBuggy genBuggy2 = new SeedGeneratorBuggy(s2);
                if (programs.nextSeedValue(genBuggy1) != programs.nextSeedValue(genBuggy2)) {
                    bugCiecoRistretto++;
                }
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugCiecoRistretto, iterations, (double) bugCiecoRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCiecoRistretto, iterations);

        // FASE 3: TEST 100% IDEALE AMPIO (Seed identici in 0..1.000.000)
        writer.println("\n>>> FASE 3: TEST 100% IDEALE AMPIO (Guidato: seed identici fino a 1.000.000)");
        int bugIdealeAmpio = 0;
        int fpIdealeAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            long seed = random.nextInt(1000000);

            SeedGenerator genSafe1 = new SeedGenerator(seed);
            SeedGenerator genSafe2 = new SeedGenerator(seed);
            if (programs.nextSeedValue(genSafe1) != programs.nextSeedValue(genSafe2)) {
                fpIdealeAmpio++;
            }

            SeedGeneratorBuggy genBuggy1 = new SeedGeneratorBuggy(seed);
            SeedGeneratorBuggy genBuggy2 = new SeedGeneratorBuggy(seed);
            if (programs.nextSeedValue(genBuggy1) != programs.nextSeedValue(genBuggy2)) {
                bugIdealeAmpio++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugIdealeAmpio, iterations, (double) bugIdealeAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpIdealeAmpio, iterations);

        // FASE 4: TEST 100% CIECO AMPIO (Spazio Ampio [0 - 1.000.000] - Falso Negativo)
        writer.println("\n>>> FASE 4: TEST 100% CIECO AMPIO (Campionamento non vincolato seed1, seed2 in [0 - 1.000.000] - Falso Negativo)");
        int bugCiecoAmpio = 0;
        int fpCiecoAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            long s1 = random.nextInt(1000000);
            long s2 = random.nextInt(1000000);

            if (s1 == s2) {
                SeedGenerator genSafe1 = new SeedGenerator(s1);
                SeedGenerator genSafe2 = new SeedGenerator(s2);
                if (programs.nextSeedValue(genSafe1) != programs.nextSeedValue(genSafe2)) {
                    fpCiecoAmpio++;
                }

                SeedGeneratorBuggy genBuggy1 = new SeedGeneratorBuggy(s1);
                SeedGeneratorBuggy genBuggy2 = new SeedGeneratorBuggy(s2);
                if (programs.nextSeedValue(genBuggy1) != programs.nextSeedValue(genBuggy2)) {
                    bugCiecoAmpio++;
                }
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (Falso Negativo nel fuzzing cieco).\n",
                bugCiecoAmpio, iterations, (double) bugCiecoAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCiecoAmpio, iterations);
    }

    // =========================================================================
    // 4. BENCHMARK: StateHasher (Safe Oracle) vs StateHasherBuggy
    // Proprietà: (id1 == id2 && v1 == v2) ==> computeHash1 == computeHash2
    // =========================================================================
    private static void testStateHasher(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 4: StateHasher (Safe Oracle) vs StateHasherBuggy");
        writer.println("-------------------------------------------------------------");

        // FASE 1: TEST 100% IDEALE RISTRETTO (Guidato con stati identici)
        writer.println(">>> FASE 1: TEST 100% IDEALE RISTRETTO (Guidato: stesso entityId e versione)");
        int bugIdealeRistretto = 0;
        int fpIdealeRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            String entityId = "ENT_" + (i % 3);
            long version = 1L + (i % 2);

            StateHasher hSafe1 = new StateHasher(entityId, version);
            StateHasher hSafe2 = new StateHasher(entityId, version);
            if (programs.computeStateHash(hSafe1) != programs.computeStateHash(hSafe2)) {
                fpIdealeRistretto++;
            }

            StateHasherBuggy hBuggy = new StateHasherBuggy(entityId, version);
            if (programs.computeStateHash(hBuggy) != programs.computeStateHash(hBuggy)) {
                bugIdealeRistretto++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugIdealeRistretto, iterations, (double) bugIdealeRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpIdealeRistretto, iterations);

        // FASE 2: TEST 100% CIECO RISTRETTO (Stati casuali in 3 entità e 2 versioni)
        writer.println("\n>>> FASE 2: TEST 100% CIECO RISTRETTO (Campionamento non vincolato su 3 entità e 2 versioni)");
        int bugCiecoRistretto = 0;
        int fpCiecoRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            String id1 = "ENT_" + random.nextInt(3);
            String id2 = "ENT_" + random.nextInt(3);
            long v1 = 1L + random.nextInt(2);
            long v2 = 1L + random.nextInt(2);

            if (id1.equals(id2) && v1 == v2) { // Collisione di stato casuale
                StateHasher hSafe1 = new StateHasher(id1, v1);
                StateHasher hSafe2 = new StateHasher(id2, v2);
                if (programs.computeStateHash(hSafe1) != programs.computeStateHash(hSafe2)) {
                    fpCiecoRistretto++;
                }

                StateHasherBuggy hBuggy1 = new StateHasherBuggy(id1, v1);
                StateHasherBuggy hBuggy2 = new StateHasherBuggy(id2, v2);
                // Due chiamate successive oppure su due istanze con callCounter
                if (programs.computeStateHash(hBuggy1) != programs.computeStateHash(hBuggy1)) {
                    bugCiecoRistretto++;
                }
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugCiecoRistretto, iterations, (double) bugCiecoRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCiecoRistretto, iterations);

        // FASE 3: TEST 100% IDEALE AMPIO (Stati identici con ID fino a 1.000.000)
        writer.println("\n>>> FASE 3: TEST 100% IDEALE AMPIO (Guidato: stati identici fino a 1.000.000)");
        int bugIdealeAmpio = 0;
        int fpIdealeAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            String entityId = "ENT_" + random.nextInt(1000000);
            long version = 1L + random.nextInt(1000);

            StateHasher hSafe1 = new StateHasher(entityId, version);
            StateHasher hSafe2 = new StateHasher(entityId, version);
            if (programs.computeStateHash(hSafe1) != programs.computeStateHash(hSafe2)) {
                fpIdealeAmpio++;
            }

            StateHasherBuggy hBuggy = new StateHasherBuggy(entityId, version);
            if (programs.computeStateHash(hBuggy) != programs.computeStateHash(hBuggy)) {
                bugIdealeAmpio++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n",
                bugIdealeAmpio, iterations, (double) bugIdealeAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpIdealeAmpio, iterations);

        // FASE 4: TEST 100% CIECO AMPIO (Spazio Ampio [0 - 1.000.000] - Falso Negativo)
        writer.println("\n>>> FASE 4: TEST 100% CIECO AMPIO (Campionamento non vincolato [0 - 1.000.000] - Falso Negativo)");
        int bugCiecoAmpio = 0;
        int fpCiecoAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            String id1 = "ENT_" + random.nextInt(1000000);
            String id2 = "ENT_" + random.nextInt(1000000);
            long v1 = 1L + random.nextInt(1000);
            long v2 = 1L + random.nextInt(1000);

            if (id1.equals(id2) && v1 == v2) {
                StateHasher hSafe1 = new StateHasher(id1, v1);
                StateHasher hSafe2 = new StateHasher(id2, v2);
                if (programs.computeStateHash(hSafe1) != programs.computeStateHash(hSafe2)) {
                    fpCiecoAmpio++;
                }

                StateHasherBuggy hBuggy1 = new StateHasherBuggy(id1, v1);
                if (programs.computeStateHash(hBuggy1) != programs.computeStateHash(hBuggy1)) {
                    bugCiecoAmpio++;
                }
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (Falso Negativo nel fuzzing cieco).\n",
                bugCiecoAmpio, iterations, (double) bugCiecoAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                fpCiecoAmpio, iterations);
    }
}
