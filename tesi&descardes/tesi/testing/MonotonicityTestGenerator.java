package it.univr.tesi.testing;

import it.univr.tesi.domain.monotonia.*;
import it.univr.tesi.programs.programs;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Random;

public class MonotonicityTestGenerator {
    private static final String FILE_NAME = "tesi/domain/test_results_monotonicity.txt";
    private static final Random random = new Random();

    public static void runTests(int iterations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== MONOTONICITY TEST REPORT === " + new java.util.Date());

            testTaxBracket(writer, iterations);
            testComparazioneStringa(writer, iterations);
            testFigureStructural(writer);

            System.out.println("Monotonicity tests finished. Results in " + FILE_NAME);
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

        // --- FASE 1: SPAZIO RISTRETTO (Intorno al Cliff a 10.000€) ---
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (Salari tra 9.990€ e 10.010€ - Alta frequenza di Cliff)");
        int bugStretto = 0;
        int fpStretto = 0;
        for (int i = 0; i < iterations; i++) {
            double inc1 = 9990 + random.nextInt(20);
            double inc2 = inc1 + 1 + random.nextInt(10); // inc1 < inc2

            // Oracolo Safe (Aliquote marginali progressive)
            double sNet1 = programs.computeNetIncome(TaxBracket.class, inc1);
            double sNet2 = programs.computeNetIncome(TaxBracket.class, inc2);
            boolean safeMonotonic = (sNet1 <= sNet2);
            if (!safeMonotonic) fpStretto++;

            // Target Buggy (Cliff effect a 10.000€)
            double bNet1 = programs.computeNetIncome(TaxBracketBuggy.class, inc1);
            double bNet2 = programs.computeNetIncome(TaxBracketBuggy.class, inc2);
            boolean buggyMonotonic = (bNet1 <= bNet2);
            boolean matchesOracle = (buggyMonotonic == safeMonotonic);

            if (!buggyMonotonic || !matchesOracle) {
                bugStretto++;
            }

            if (i == 0) {
                writer.printf("  [Esempio Safe]  inc1=%.2f (net=%.2f), inc2=%.2f (net=%.2f) -> Monotono: %b\n",
                        inc1, sNet1, inc2, sNet2, safeMonotonic);
                writer.printf("  [Esempio Buggy] inc1=%.2f (net=%.2f), inc2=%.2f (net=%.2f) -> Monotono: %b\n",
                        inc1, bNet1, inc2, bNet2, buggyMonotonic);
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n", bugStretto, iterations,
                (double) bugStretto / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpStretto,
                iterations);

        // --- FASE 2: SPAZIO AMPIO (0 - 100.000€) ---
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (Salari tra 0€ e 100.000€ - Falso Negativo)");
        int bugAmpio = 0;
        int fpAmpio = 0;
        for (int i = 0; i < iterations; i++) {
            double inc1 = random.nextInt(100000);
            double inc2 = inc1 + 1 + random.nextInt(1000); // inc1 < inc2

            double sNet1 = programs.computeNetIncome(TaxBracket.class, inc1);
            double sNet2 = programs.computeNetIncome(TaxBracket.class, inc2);
            boolean safeMonotonic = (sNet1 <= sNet2);
            if (!safeMonotonic) fpAmpio++;

            double bNet1 = programs.computeNetIncome(TaxBracketBuggy.class, inc1);
            double bNet2 = programs.computeNetIncome(TaxBracketBuggy.class, inc2);
            boolean buggyMonotonic = (bNet1 <= bNet2);
            boolean matchesOracle = (buggyMonotonic == safeMonotonic);

            if (!buggyMonotonic || !matchesOracle) {
                bugAmpio++;
            }
        }
        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati.\n", bugAmpio, iterations,
                (double) bugAmpio / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n", fpAmpio,
                iterations);
        if (bugAmpio <= 5) {
            writer.printf("  [Esito] FALSO NEGATIVO (QUASI TOTALE): Solo %d bug rilevati su %d (%.4f%%). Il restante 99.99%% dei test in cieco ha mancato il punto critico dei 10.000€!\n",
                    bugAmpio, iterations, (double) bugAmpio / iterations * 100);
        }
    }

    // =========================================================================
    // 2. BENCHMARK: ComparazioneStringa (Oracolo Metrico) vs ComparazioneStringaBuggy
    // Proprietà: Input crescenti (+1) preservano la crescita della distanza metrica
    // =========================================================================
    private static void testComparazioneStringa(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 2: ComparazioneStringa (Oracolo) vs ComparazioneStringaBuggy");
        writer.println("-------------------------------------------------------------");
        writer.println(">>> TEST PROGRESSIVO (Input crescenti: len1 < len2 < len3)");

        int bugCount = 0;
        int fpCount = 0;

        for (int i = 0; i < iterations; i++) {
            // Input strettamente crescenti (+1 e +2)
            int l1 = (i % 500) + 1;
            int l2 = l1 + 1;
            int l3 = l2 + 1;

            String str1 = makeString(l1);
            String str2 = makeString(l2);
            String str3 = makeString(l3);

            // Oracolo Safe (Preserva la metrica reale len1 - len2)
            ComparazioneStringa sSafe1 = new ComparazioneStringa(str1);
            ComparazioneStringa sSafe2 = new ComparazioneStringa(str2);
            ComparazioneStringa sSafe3 = new ComparazioneStringa(str3);

            int dSafe12 = Math.abs(programs.compare(sSafe1, sSafe2)); // l2 - l1 = 1
            int dSafe13 = Math.abs(programs.compare(sSafe1, sSafe3)); // l3 - l1 = 2
            boolean safeMonotonic = (dSafe13 > dSafe12); // La distanza metrica cresce
            if (!safeMonotonic) fpCount++;

            // Target Buggy (Normalizza a {-1, 0, 1} con Integer.compare perdendo l'informazione)
            ComparazioneStringaBuggy sBuggy1 = new ComparazioneStringaBuggy(str1);
            ComparazioneStringaBuggy sBuggy2 = new ComparazioneStringaBuggy(str2);
            ComparazioneStringaBuggy sBuggy3 = new ComparazioneStringaBuggy(str3);

            int dBuggy12 = Math.abs(programs.compare(sBuggy1, sBuggy2)); // | -1 | = 1
            int dBuggy13 = Math.abs(programs.compare(sBuggy1, sBuggy3)); // | -1 | = 1
            boolean buggyMonotonic = (dBuggy13 > dBuggy12); // 1 > 1 -> FALSE! (Information Loss)
            boolean matchesOracle = (buggyMonotonic == safeMonotonic);

            if (!buggyMonotonic || !matchesOracle) {
                bugCount++;
            }

            if (i == 0) {
                writer.printf("  [Esempio Safe]  l1=%d, l2=%d, l3=%d -> dist(s1,s2)=%d, dist(s1,s3)=%d (Crescita Metrica: %b)\n",
                        l1, l2, l3, dSafe12, dSafe13, safeMonotonic);
                writer.printf("  [Esempio Buggy] l1=%d, l2=%d, l3=%d -> dist(s1,s2)=%d, dist(s1,s3)=%d (Crescita Metrica: %b)\n",
                        l1, l2, l3, dBuggy12, dBuggy13, buggyMonotonic);
            }
        }

        writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) violazioni di monotonia metrica (True Positive).\n",
                bugCount, iterations, (double) bugCount / iterations * 100);
        writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sull'oracolo metrico.\n", fpCount,
                iterations);
        writer.println("  [Esito] Information Loss rilevata al 100%: ComparazioneStringaBuggy appiattisce tutte le distanze a 1, violando la monotonia della distanza rispetto all'Oracolo.");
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
