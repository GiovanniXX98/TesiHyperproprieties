package it.univr.tesi.testing;

import it.univr.tesi.domain.monotonia.*;
import it.univr.tesi.programs.programs;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Random;

public class MonotonicityTestGenerator {
    private static final Random random = new Random(42);
    private static String getFilePath() {
        java.io.File f = new java.io.File("domain");
        if (f.exists() && f.isDirectory()) {
            return "domain/test_results_monotonicity.txt";
        }
        return "tesi/domain/test_results_monotonicity.txt";
    }

    public static void main(String[] args) {
        runTests(100000);
    }

    public static void runTests(int iterations) {
        String filePath = getFilePath();
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, false))) {
            writer.println("=== MONOTONICITY TEST REPORT === " + new java.util.Date());

            testTaxBracket(writer, iterations);
            testComparazioneStringa(writer, iterations);
            testFigureStructural(writer);

            System.out.println("Monotonicity tests finished. Results in " + filePath);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // =========================================================================
    // 1. BENCHMARK: TaxBracket (Oracolo) vs TaxBracketBuggy
    // Proprietà: inc1 <= inc2 ==> net1 <= net2 (Monotonia del Reddito Netto)
    // =========================================================================
    private static void testTaxBracket(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 1: TaxBracket (Safe Oracle) vs TaxBracketBuggy");
        writer.println("-------------------------------------------------------------");

        // --- FASE 1: TEST 100% IDEALE RISTRETTO (Guidato a cavallo della soglia dei 10.000€) ---
        writer.println(">>> FASE 1: TEST 100% IDEALE RISTRETTO (Guidato sul punto critico dei 10.000€)");
        int bugIdealeRistretto = 0;
        int fpIdealeRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            // inc1 appena sotto 10.000, inc2 subito sopra nella zona critica del cliff
            double inc1 = 9950.0 + random.nextDouble() * 50.0;
            double inc2 = 10001.0 + random.nextDouble() * 50.0; // inc1 <= inc2 con net1 > net2

            double sNet1 = programs.computeNetIncome(TaxBracket.class, inc1);
            double sNet2 = programs.computeNetIncome(TaxBracket.class, inc2);
            boolean safeMonotonic = (sNet1 <= sNet2);
            if (!safeMonotonic) fpIdealeRistretto++;

            double bNet1 = programs.computeNetIncome(TaxBracketBuggy.class, inc1);
            double bNet2 = programs.computeNetIncome(TaxBracketBuggy.class, inc2);
            boolean buggyMonotonic = (bNet1 <= bNet2);

            if (!buggyMonotonic) {
                bugIdealeRistretto++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n", bugIdealeRistretto,
                iterations, (double) bugIdealeRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpIdealeRistretto,
                iterations);

        // --- FASE 2: TEST 100% CIECO RISTRETTO (Intervallo casuale ristretto [9.000€ - 11.000€]) ---
        writer.println("\n>>> FASE 2: TEST 100% CIECO RISTRETTO (Campionamento non vincolato in [9.000€, 11.000€])");
        int bugCiecoRistretto = 0;
        int fpCiecoRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            double a = 9000.0 + random.nextDouble() * 2000.0;
            double b = 9000.0 + random.nextDouble() * 2000.0;
            double inc1 = Math.min(a, b);
            double inc2 = Math.max(a, b); // inc1 <= inc2

            double sNet1 = programs.computeNetIncome(TaxBracket.class, inc1);
            double sNet2 = programs.computeNetIncome(TaxBracket.class, inc2);
            boolean safeMonotonic = (sNet1 <= sNet2);
            if (!safeMonotonic) fpCiecoRistretto++;

            double bNet1 = programs.computeNetIncome(TaxBracketBuggy.class, inc1);
            double bNet2 = programs.computeNetIncome(TaxBracketBuggy.class, inc2);
            boolean buggyMonotonic = (bNet1 <= bNet2);

            if (!buggyMonotonic) {
                bugCiecoRistretto++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n", bugCiecoRistretto,
                iterations, (double) bugCiecoRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpCiecoRistretto,
                iterations);

        // --- FASE 3: TEST 100% IDEALE AMPIO (Guidato su soglie multiple in [0 - 1.000.000€]) ---
        writer.println("\n>>> FASE 3: TEST 100% IDEALE AMPIO (Guidato sulle soglie di scaglione in dominio esteso)");
        int bugIdealeAmpio = 0;
        int fpIdealeAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            double threshold = random.nextBoolean() ? 10000.0 : 30000.0;
            double inc1 = threshold - (1.0 + random.nextDouble() * 50.0);
            double inc2 = threshold + (1.0 + random.nextDouble() * 50.0); // a cavallo del cliff

            double sNet1 = programs.computeNetIncome(TaxBracket.class, inc1);
            double sNet2 = programs.computeNetIncome(TaxBracket.class, inc2);
            boolean safeMonotonic = (sNet1 <= sNet2);
            if (!safeMonotonic) fpIdealeAmpio++;

            double bNet1 = programs.computeNetIncome(TaxBracketBuggy.class, inc1);
            double bNet2 = programs.computeNetIncome(TaxBracketBuggy.class, inc2);
            boolean buggyMonotonic = (bNet1 <= bNet2);

            if (!buggyMonotonic) {
                bugIdealeAmpio++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n", bugIdealeAmpio,
                iterations, (double) bugIdealeAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpIdealeAmpio,
                iterations);

        // --- FASE 4: TEST 100% CIECO AMPIO (Spazio Ampio [0 - 1.000.000€] - Falso Negativo) ---
        writer.println("\n>>> FASE 4: TEST 100% CIECO AMPIO (Campionamento casuale non vincolato [0 - 1.000.000€] - Falso Negativo)");
        int bugCiecoAmpio = 0;
        int fpCiecoAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            double a = random.nextDouble() * 1000000.0;
            double b = random.nextDouble() * 1000000.0;
            double inc1 = Math.min(a, b);
            double inc2 = Math.max(a, b); // inc1 <= inc2

            double sNet1 = programs.computeNetIncome(TaxBracket.class, inc1);
            double sNet2 = programs.computeNetIncome(TaxBracket.class, inc2);
            boolean safeMonotonic = (sNet1 <= sNet2);
            if (!safeMonotonic) fpCiecoAmpio++;

            double bNet1 = programs.computeNetIncome(TaxBracketBuggy.class, inc1);
            double bNet2 = programs.computeNetIncome(TaxBracketBuggy.class, inc2);
            boolean buggyMonotonic = (bNet1 <= bNet2);

            if (!buggyMonotonic) {
                bugCiecoAmpio++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (Falso Negativo nel fuzzing cieco).\n", bugCiecoAmpio,
                iterations, (double) bugCiecoAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpCiecoAmpio,
                iterations);
    }


    // =========================================================================
    // 2. BENCHMARK: ComparazioneStringa (Oracolo Metrico) vs ComparazioneStringaBuggy
    // Proprietà: Input crescenti (+1) preservano la crescita della distanza metrica
    // =========================================================================
    private static void testComparazioneStringa(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 2: ComparazioneStringa (Oracolo) vs ComparazioneStringaBuggy");
        writer.println("-------------------------------------------------------------");

        // FASE 1: TEST 100% IDEALE RISTRETTO (Guidato: lunghezze crescenti minime len1 < len2 < len3)
        writer.println(">>> FASE 1: TEST 100% IDEALE RISTRETTO (Guidato: len1 < len2 < len3 in {1, 2, 3})");
        int bugIdealeRistretto = 0;
        int fpIdealeRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            int l1 = 1;
            int l2 = 2;
            int l3 = 3;

            String str1 = makeString(l1);
            String str2 = makeString(l2);
            String str3 = makeString(l3);

            ComparazioneStringa sSafe1 = new ComparazioneStringa(str1);
            ComparazioneStringa sSafe2 = new ComparazioneStringa(str2);
            ComparazioneStringa sSafe3 = new ComparazioneStringa(str3);
            int dSafe12 = Math.abs(programs.compare(sSafe1, sSafe2));
            int dSafe13 = Math.abs(programs.compare(sSafe1, sSafe3));
            if (dSafe13 <= dSafe12) fpIdealeRistretto++;

            ComparazioneStringaBuggy sBuggy1 = new ComparazioneStringaBuggy(str1);
            ComparazioneStringaBuggy sBuggy2 = new ComparazioneStringaBuggy(str2);
            ComparazioneStringaBuggy sBuggy3 = new ComparazioneStringaBuggy(str3);
            int dBuggy12 = Math.abs(programs.compare(sBuggy1, sBuggy2));
            int dBuggy13 = Math.abs(programs.compare(sBuggy1, sBuggy3));
            if (dBuggy13 <= dBuggy12) {
                bugIdealeRistretto++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n", bugIdealeRistretto,
                iterations, (double) bugIdealeRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpIdealeRistretto,
                iterations);

        // FASE 2: TEST 100% CIECO RISTRETTO (Campionamento non vincolato delle lunghezze in {1, 2, 3})
        writer.println("\n>>> FASE 2: TEST 100% CIECO RISTRETTO (Campionamento casuale non vincolato len in {1, 2, 3})");
        int bugCiecoRistretto = 0;
        int fpCiecoRistretto = 0;
        for (int i = 0; i < iterations; i++) {
            int l1 = 1 + random.nextInt(3);
            int l2 = 1 + random.nextInt(3);
            int l3 = 1 + random.nextInt(3);

            if (l1 < l2 && l2 < l3) { // Collisione casuale che soddisfa la precondizione relazionale
                String str1 = makeString(l1);
                String str2 = makeString(l2);
                String str3 = makeString(l3);

                ComparazioneStringa sSafe1 = new ComparazioneStringa(str1);
                ComparazioneStringa sSafe2 = new ComparazioneStringa(str2);
                ComparazioneStringa sSafe3 = new ComparazioneStringa(str3);
                int dSafe12 = Math.abs(programs.compare(sSafe1, sSafe2));
                int dSafe13 = Math.abs(programs.compare(sSafe1, sSafe3));
                if (dSafe13 <= dSafe12) fpCiecoRistretto++;

                ComparazioneStringaBuggy sBuggy1 = new ComparazioneStringaBuggy(str1);
                ComparazioneStringaBuggy sBuggy2 = new ComparazioneStringaBuggy(str2);
                ComparazioneStringaBuggy sBuggy3 = new ComparazioneStringaBuggy(str3);
                int dBuggy12 = Math.abs(programs.compare(sBuggy1, sBuggy2));
                int dBuggy13 = Math.abs(programs.compare(sBuggy1, sBuggy3));
                if (dBuggy13 <= dBuggy12) {
                    bugCiecoRistretto++;
                }
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n", bugCiecoRistretto,
                iterations, (double) bugCiecoRistretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpCiecoRistretto,
                iterations);

        // FASE 3: TEST 100% IDEALE AMPIO (Guidato con lunghezze crescenti su scala ampia)
        writer.println("\n>>> FASE 3: TEST 100% IDEALE AMPIO (Guidato con incremento metrico in dominio esteso)");
        int bugIdealeAmpio = 0;
        int fpIdealeAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            int l1 = 5 + random.nextInt(20);
            int l2 = l1 + 10 + random.nextInt(20);
            int l3 = l2 + 10 + random.nextInt(20);

            String str1 = makeString(l1);
            String str2 = makeString(l2);
            String str3 = makeString(l3);

            ComparazioneStringa sSafe1 = new ComparazioneStringa(str1);
            ComparazioneStringa sSafe2 = new ComparazioneStringa(str2);
            ComparazioneStringa sSafe3 = new ComparazioneStringa(str3);
            int dSafe12 = Math.abs(programs.compare(sSafe1, sSafe2));
            int dSafe13 = Math.abs(programs.compare(sSafe1, sSafe3));
            if (dSafe13 <= dSafe12) fpIdealeAmpio++;

            ComparazioneStringaBuggy sBuggy1 = new ComparazioneStringaBuggy(str1);
            ComparazioneStringaBuggy sBuggy2 = new ComparazioneStringaBuggy(str2);
            ComparazioneStringaBuggy sBuggy3 = new ComparazioneStringaBuggy(str3);
            int dBuggy12 = Math.abs(programs.compare(sBuggy1, sBuggy2));
            int dBuggy13 = Math.abs(programs.compare(sBuggy1, sBuggy3));
            if (dBuggy13 <= dBuggy12) {
                bugIdealeAmpio++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n", bugIdealeAmpio,
                iterations, (double) bugIdealeAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpIdealeAmpio,
                iterations);

        // FASE 4: TEST 100% CIECO AMPIO (Stringhe / token casuali a lunghezza uniforme - Falso Negativo)
        writer.println("\n>>> FASE 4: TEST 100% CIECO AMPIO (Campionamento cieco di token con formato omogeneo - Falso Negativo)");
        int bugCiecoAmpio = 0;
        int fpCiecoAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            String str1 = "TOKEN_" + String.format("%010d", random.nextInt(1000000));
            String str2 = "TOKEN_" + String.format("%010d", random.nextInt(1000000));
            String str3 = "TOKEN_" + String.format("%010d", random.nextInt(1000000));

            int l1 = str1.length();
            int l2 = str2.length();
            int l3 = str3.length();

            if (l1 < l2 && l2 < l3) {
                ComparazioneStringa sSafe1 = new ComparazioneStringa(str1);
                ComparazioneStringa sSafe2 = new ComparazioneStringa(str2);
                ComparazioneStringa sSafe3 = new ComparazioneStringa(str3);
                int dSafe12 = Math.abs(programs.compare(sSafe1, sSafe2));
                int dSafe13 = Math.abs(programs.compare(sSafe1, sSafe3));
                if (dSafe13 <= dSafe12) fpCiecoAmpio++;

                ComparazioneStringaBuggy sBuggy1 = new ComparazioneStringaBuggy(str1);
                ComparazioneStringaBuggy sBuggy2 = new ComparazioneStringaBuggy(str2);
                ComparazioneStringaBuggy sBuggy3 = new ComparazioneStringaBuggy(str3);
                int dBuggy12 = Math.abs(programs.compare(sBuggy1, sBuggy2));
                int dBuggy13 = Math.abs(programs.compare(sBuggy1, sBuggy3));
                if (dBuggy13 <= dBuggy12) {
                    bugCiecoAmpio++;
                }
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (Falso Negativo nel fuzzing cieco).\n", bugCiecoAmpio,
                iterations, (double) bugCiecoAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpCiecoAmpio,
                iterations);
    }

    // =========================================================================
    // 3. BENCHMARK: Strutturale (Figure1..Figure3 vs Figurebuggy1..Figurebuggy3)
    // Test a parte (ispezione gerarchica della conta dei metodi)
    // =========================================================================
    private static void testFigureStructural(PrintWriter writer) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 3: Monotonia Strutturale (Ispezione Metodi Gerarchici)");
        writer.println("-------------------------------------------------------------");

        // Gerarchia Corretta
        int m1 = countDeclaredPublicMethods(Figure1.class);
        int m2 = countDeclaredPublicMethods(Figure2.class);
        int m3 = countDeclaredPublicMethods(Figure3.class);
        boolean correctMonotonic = (m1 <= m2 && m2 <= m3);

        writer.println(">>> Gerarchia Corretta (Figure1 -> Figure2 -> Figure3):");
        writer.printf("    Figure1: %d metodi | Figure2: %d metodi | Figure3: %d metodi\n", m1, m2, m3);
        writer.printf("    Monotonia Strutturale: %s (La gerarchia estende l'interfaccia comportamentale)\n",
                correctMonotonic ? "RISPETTATA [PASS]" : "VIOLATA [FAIL]");

        // Gerarchia Buggy
        int mb1 = countDeclaredPublicMethods(Figurebuggy1.class);
        int mb2 = countDeclaredPublicMethods(Figurebuggy2.class);
        int mb3 = countDeclaredPublicMethods(Figurebuggy3.class);
        boolean buggyStrictlyExtends = (mb1 < mb2 && mb2 < mb3);

        writer.println(">>> Gerarchia Buggy (Figurebuggy1 -> Figurebuggy2 -> Figurebuggy3):");
        writer.printf("    Figurebuggy1: %d metodi | Figurebuggy2: %d metodi | Figurebuggy3: %d metodi\n",
                mb1, mb2, mb3);
        writer.printf("    Estensione Comportamentale Stretta: %s\n",
                buggyStrictlyExtends ? "RISPETTATA" : "NON RISPETTATA (Le sottoclassi fanno solo override senza estendere i metodi)");
    }

    private static int countDeclaredPublicMethods(Class<?> clazz) {
        int count = 0;
        for (Method m : clazz.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                count++;
            }
        }
        return count;
    }

    private static String makeString(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append('A');
        }
        return sb.toString();
    }
}
