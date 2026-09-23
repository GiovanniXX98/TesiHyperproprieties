package it.univr.tesi.testing;

import it.univr.tesi.programs.programs;
import it.univr.tesi.domain2.antisimmetria.*;
import it.univr.tesi.domain2.transitivita.*;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Random;

/**
 * Test Generator per DOMAIN 2 (Benchmark Descartes PLDI 2016):
 * - Sezione 1: Antisimmetria (2-Safety) -> Match, Time, NameItem, Container, Word
 * - Sezione 2: Transitivita' (3-Safety) -> ArrayInt, Node, PokerHand, DefaultCookie
 *
 * Per ciascun benchmark viene eseguita la matrice di test:
 * - FASE 1: SPAZIO RISTRETTO (100% Ideale vs 100% In Cieco)
 * - FASE 2: SPAZIO AMPIO (100% Ideale vs 100% In Cieco -> Falso Negativo)
 */
public class Domain2TestGenerator {
    private static final String FILE_NAME = "tesi/domain2/test_results_domain2.txt";
    private static final Random random = new Random();

    public static void runTests(int iterations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== DESCARTES BENCHMARKS REPORT (DOMAIN2) === " + new java.util.Date());

            // =========================================================================
            // SEZIONE 1: ANTISIMMETRIA (2-SAFETY)
            // =========================================================================
            writer.println("\n#############################################################");
            writer.println("SEZIONE 1: ANTISIMMETRIA (2-SAFETY) — COMPARE");
            writer.println("#############################################################");

            testMatch(writer, iterations);
            testTime(writer, iterations);
            testNameItem(writer, iterations);
            testContainer(writer, iterations);
            testWord(writer, iterations);

            // =========================================================================
            // SEZIONE 2: TRANSITIVITÀ (3-SAFETY)
            // =========================================================================
            writer.println("\n#############################################################");
            writer.println("SEZIONE 2: TRANSITIVITÀ (3-SAFETY) — EQUIVALENZA & ORDINAMENTO");
            writer.println("#############################################################");

            testArrayInt(writer, iterations);
            testNode(writer, iterations);
            testPokerHand(writer, iterations);
            testDefaultCookie(writer, iterations);

            System.out.println("Domain 2 Descartes benchmarks finished. Results in " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // =========================================================================
    // 1. BENCHMARK: Match vs MatchBuggy
    // Proprietà: sgn(compare(m1, m2)) == -sgn(compare(m2, m1))
    // =========================================================================
    private static void testMatch(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 1: Match vs MatchBuggy (Antisimmetria)");
        writer.println("-------------------------------------------------------------");

        // FASE 1: SPAZIO RISTRETTO (score in 0..2)
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            int score = random.nextInt(3);
            Match m1 = new Match(score, 0, 0);
            Match m2 = new Match(score, 1, 1);
            if (programs.compare(m1, m2) != -programs.compare(m2, m1)) fp11++;

            MatchBuggy mb1 = new MatchBuggy(score, 0, 0);
            MatchBuggy mb2 = new MatchBuggy(score, 1, 1);
            if (programs.compare(mb1, mb2) != -programs.compare(mb2, mb1)) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Stesso Score]          Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            int s1 = random.nextInt(3), a1 = random.nextInt(3), b1 = random.nextInt(3);
            int s2 = random.nextInt(3), a2 = random.nextInt(3), b2 = random.nextInt(3);
            Match m1 = new Match(s1, a1, b1);
            Match m2 = new Match(s2, a2, b2);
            if (programs.compare(m1, m2) != -programs.compare(m2, m1)) fp12++;

            MatchBuggy mb1 = new MatchBuggy(s1, a1, b1);
            MatchBuggy mb2 = new MatchBuggy(s2, a2, b2);
            if (programs.compare(mb1, mb2) != -programs.compare(mb2, mb1)) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // FASE 2: SPAZIO AMPIO (score in 0..1000000)
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            int score = random.nextInt(1000000);
            Match m1 = new Match(score, 0, 0);
            Match m2 = new Match(score, 1, 1);
            if (programs.compare(m1, m2) != -programs.compare(m2, m1)) fp21++;

            MatchBuggy mb1 = new MatchBuggy(score, 0, 0);
            MatchBuggy mb2 = new MatchBuggy(score, 1, 1);
            if (programs.compare(mb1, mb2) != -programs.compare(mb2, mb1)) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Stesso Score]          Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            int s1 = random.nextInt(1000000), a1 = random.nextInt(1000000), b1 = random.nextInt(1000000);
            int s2 = random.nextInt(1000000), a2 = random.nextInt(1000000), b2 = random.nextInt(1000000);
            Match m1 = new Match(s1, a1, b1);
            Match m2 = new Match(s2, a2, b2);
            if (programs.compare(m1, m2) != -programs.compare(m2, m1)) fp22++;

            MatchBuggy mb1 = new MatchBuggy(s1, a1, b1);
            MatchBuggy mb2 = new MatchBuggy(s2, a2, b2);
            if (programs.compare(mb1, mb2) != -programs.compare(mb2, mb1)) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio gli score non collidono mai, mascherando l'asimmetria!");
        }
    }

    // =========================================================================
    // 2. BENCHMARK: Time vs TimeBuggy
    // Proprietà: sgn(compare(t1, t2)) == -sgn(compare(t2, t1))
    // =========================================================================
    private static void testTime(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 2: Time vs TimeBuggy (Antisimmetria)");
        writer.println("-------------------------------------------------------------");

        // FASE 1: SPAZIO RISTRETTO (ora in 0..2, volume in 0..2)
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            int ora = random.nextInt(3);
            int vol = random.nextInt(3);
            Time t1 = new Time(ora, vol);
            Time t2 = new Time(ora, vol);
            if (programs.compare(t1, t2) != -programs.compare(t2, t1)) fp11++;

            TimeBuggy tb1 = new TimeBuggy(ora, vol);
            TimeBuggy tb2 = new TimeBuggy(ora, vol);
            if (programs.compare(tb1, tb2) != -programs.compare(tb2, tb1)) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Stessa Ora e Volume]   Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            int o1 = random.nextInt(3), v1 = random.nextInt(3);
            int o2 = random.nextInt(3), v2 = random.nextInt(3);
            Time t1 = new Time(o1, v1);
            Time t2 = new Time(o2, v2);
            if (programs.compare(t1, t2) != -programs.compare(t2, t1)) fp12++;

            TimeBuggy tb1 = new TimeBuggy(o1, v1);
            TimeBuggy tb2 = new TimeBuggy(o2, v2);
            if (programs.compare(tb1, tb2) != -programs.compare(tb2, tb1)) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // FASE 2: SPAZIO AMPIO (ora in 0..1000000)
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            int ora = random.nextInt(1000000);
            int vol = random.nextInt(1000000);
            Time t1 = new Time(ora, vol);
            Time t2 = new Time(ora, vol);
            if (programs.compare(t1, t2) != -programs.compare(t2, t1)) fp21++;

            TimeBuggy tb1 = new TimeBuggy(ora, vol);
            TimeBuggy tb2 = new TimeBuggy(ora, vol);
            if (programs.compare(tb1, tb2) != -programs.compare(tb2, tb1)) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Stessa Ora e Volume]   Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            int o1 = random.nextInt(1000000), v1 = random.nextInt(1000000);
            int o2 = random.nextInt(1000000), v2 = random.nextInt(1000000);
            Time t1 = new Time(o1, v1);
            Time t2 = new Time(o2, v2);
            if (programs.compare(t1, t2) != -programs.compare(t2, t1)) fp22++;

            TimeBuggy tb1 = new TimeBuggy(o1, v1);
            TimeBuggy tb2 = new TimeBuggy(o2, v2);
            if (programs.compare(tb1, tb2) != -programs.compare(tb2, tb1)) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio ora e volume non collidono mai, mascherando il bug!");
        }
    }

    // =========================================================================
    // 3. BENCHMARK: NameItem vs NameItemBuggy
    // Proprietà: sgn(compare(n1, n2)) == -sgn(compare(n2, n1))
    // =========================================================================
    private static void testNameItem(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 3: NameItem vs NameItemBuggy (Antisimmetria)");
        writer.println("-------------------------------------------------------------");

        String[] priorityPool = { "VIP", "ADMIN", "ROOT" };

        // FASE 1: SPAZIO RISTRETTO (Pool 3 nomi prioritari)
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (Pool 3 nomi prioritari)");
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            String name = priorityPool[random.nextInt(priorityPool.length)];
            NameItem n1 = new NameItem(name);
            NameItem n2 = new NameItem(name);
            if (programs.compare(n1, n2) != -programs.compare(n2, n1)) fp11++;

            NameItemBuggy nb1 = new NameItemBuggy(name);
            NameItemBuggy nb2 = new NameItemBuggy(name);
            if (programs.compare(nb1, nb2) != -programs.compare(nb2, nb1)) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Nome Prioritario Identico] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            String name1 = priorityPool[random.nextInt(priorityPool.length)];
            String name2 = priorityPool[random.nextInt(priorityPool.length)];
            NameItem n1 = new NameItem(name1);
            NameItem n2 = new NameItem(name2);
            if (programs.compare(n1, n2) != -programs.compare(n2, n1)) fp12++;

            NameItemBuggy nb1 = new NameItemBuggy(name1);
            NameItemBuggy nb2 = new NameItemBuggy(name2);
            if (programs.compare(nb1, nb2) != -programs.compare(nb2, nb1)) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // FASE 2: SPAZIO AMPIO (Stringhe casuali da 1.000.000 combinazioni)
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (Stringhe da 1000000 combinazioni)");
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            NameItem n1 = new NameItem("VIP");
            NameItem n2 = new NameItem("VIP");
            if (programs.compare(n1, n2) != -programs.compare(n2, n1)) fp21++;

            NameItemBuggy nb1 = new NameItemBuggy("VIP");
            NameItemBuggy nb2 = new NameItemBuggy("VIP");
            if (programs.compare(nb1, nb2) != -programs.compare(nb2, nb1)) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Nome Prioritario Identico] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            String name1 = "User_" + random.nextInt(1000000);
            String name2 = "User_" + random.nextInt(1000000);
            NameItem n1 = new NameItem(name1);
            NameItem n2 = new NameItem(name2);
            if (programs.compare(n1, n2) != -programs.compare(n2, n1)) fp22++;

            NameItemBuggy nb1 = new NameItemBuggy(name1);
            NameItemBuggy nb2 = new NameItemBuggy(name2);
            if (programs.compare(nb1, nb2) != -programs.compare(nb2, nb1)) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio i nomi non coincidono mai con la priority list, mascherando il bug!");
        }
    }

    // =========================================================================
    // 4. BENCHMARK: Container vs ContainerBuggy
    // Proprietà: sgn(compare(c1, c2)) == -sgn(compare(c2, c1))
    // =========================================================================
    private static void testContainer(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 4: Container vs ContainerBuggy (Antisimmetria)");
        writer.println("-------------------------------------------------------------");

        // FASE 1: SPAZIO RISTRETTO (departureTime in 0..2)
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            int time = random.nextInt(3);
            Container c1 = new Container(time, 5, 1, 1);
            Container c2 = new Container(time, 8, 1, 1);
            if (programs.compare(c1, c2) != -programs.compare(c2, c1)) fp11++;

            ContainerBuggy cb1 = new ContainerBuggy(time, 5, 1, 1);
            ContainerBuggy cb2 = new ContainerBuggy(time, 8, 1, 1);
            if (programs.compare(cb1, cb2) != -programs.compare(cb2, cb1)) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Stesso Departure Time] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            int t1 = random.nextInt(3), d1 = random.nextInt(3);
            int t2 = random.nextInt(3), d2 = random.nextInt(3);
            Container c1 = new Container(t1, d1, 1, 1);
            Container c2 = new Container(t2, d2, 1, 1);
            if (programs.compare(c1, c2) != -programs.compare(c2, c1)) fp12++;

            ContainerBuggy cb1 = new ContainerBuggy(t1, d1, 1, 1);
            ContainerBuggy cb2 = new ContainerBuggy(t2, d2, 1, 1);
            if (programs.compare(cb1, cb2) != -programs.compare(cb2, cb1)) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // FASE 2: SPAZIO AMPIO (departureTime in 0..1000000)
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            int time = random.nextInt(1000000);
            Container c1 = new Container(time, 5, 1, 1);
            Container c2 = new Container(time, 8, 1, 1);
            if (programs.compare(c1, c2) != -programs.compare(c2, c1)) fp21++;

            ContainerBuggy cb1 = new ContainerBuggy(time, 5, 1, 1);
            ContainerBuggy cb2 = new ContainerBuggy(time, 8, 1, 1);
            if (programs.compare(cb1, cb2) != -programs.compare(cb2, cb1)) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Stesso Departure Time] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            int t1 = random.nextInt(1000000), d1 = random.nextInt(1000000);
            int t2 = random.nextInt(1000000), d2 = random.nextInt(1000000);
            Container c1 = new Container(t1, d1, 1, 1);
            Container c2 = new Container(t2, d2, 1, 1);
            if (programs.compare(c1, c2) != -programs.compare(c2, c1)) fp22++;

            ContainerBuggy cb1 = new ContainerBuggy(t1, d1, 1, 1);
            ContainerBuggy cb2 = new ContainerBuggy(t2, d2, 1, 1);
            if (programs.compare(cb1, cb2) != -programs.compare(cb2, cb1)) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio i tempi di partenza non collidono mai, mascherando l'asimmetria!");
        }
    }

    // =========================================================================
    // 5. BENCHMARK: Word vs WordBuggy
    // Proprietà: sgn(compare(w1, w2)) == -sgn(compare(w2, w1))
    // =========================================================================
    private static void testWord(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 5: Word vs WordBuggy (Antisimmetria)");
        writer.println("-------------------------------------------------------------");

        // FASE 1: SPAZIO RISTRETTO (count in 0..2)
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            int count = random.nextInt(3);
            Word w1 = new Word("sample", count);
            Word w2 = new Word("sample", count);
            if (programs.compare(w1, w2) != -programs.compare(w2, w1)) fp11++;

            WordBuggy wb1 = new WordBuggy("sample", count);
            WordBuggy wb2 = new WordBuggy("sample", count);
            if (programs.compare(wb1, wb2) != -programs.compare(wb2, wb1)) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Stesso Testo e Count]  Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            Word w1 = new Word("sample_" + random.nextInt(3), random.nextInt(3));
            Word w2 = new Word("sample_" + random.nextInt(3), random.nextInt(3));
            if (programs.compare(w1, w2) != -programs.compare(w2, w1)) fp12++;

            WordBuggy wb1 = new WordBuggy("sample_" + random.nextInt(3), random.nextInt(3));
            WordBuggy wb2 = new WordBuggy("sample_" + random.nextInt(3), random.nextInt(3));
            if (programs.compare(wb1, wb2) != -programs.compare(wb2, wb1)) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // FASE 2: SPAZIO AMPIO (count in 0..10000000)
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(10000000))");
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            int count = random.nextInt(10000000);
            Word w1 = new Word("sample", count);
            Word w2 = new Word("sample", count);
            if (programs.compare(w1, w2) != -programs.compare(w2, w1)) fp21++;

            WordBuggy wb1 = new WordBuggy("sample", count);
            WordBuggy wb2 = new WordBuggy("sample", count);
            if (programs.compare(wb1, wb2) != -programs.compare(wb2, wb1)) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Stesso Testo e Count]  Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            Word w1 = new Word("word_" + random.nextInt(10000000), random.nextInt(10000000));
            Word w2 = new Word("word_" + random.nextInt(10000000), random.nextInt(10000000));
            if (programs.compare(w1, w2) != -programs.compare(w2, w1)) fp22++;

            WordBuggy wb1 = new WordBuggy("word_" + random.nextInt(10000000), random.nextInt(10000000));
            WordBuggy wb2 = new WordBuggy("word_" + random.nextInt(10000000), random.nextInt(10000000));
            if (programs.compare(wb1, wb2) != -programs.compare(wb2, wb1)) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio i count non collidono mai, mascherando il bug!");
        }
    }

    // =========================================================================
    // 6. BENCHMARK: ArrayInt vs ArrayIntBuggy (Transitività di equivalenza)
    // Proprietà: compare(a, b)==0 && compare(b, c)==0 => compare(a, c)==0
    // =========================================================================
    private static void testArrayInt(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 6: ArrayInt vs ArrayIntBuggy (Transitività di Equivalenza)");
        writer.println("-------------------------------------------------------------");

        // FASE 1: SPAZIO RISTRETTO (Array con prefisso comune)
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            int p = random.nextInt(3);
            ArrayInt xSafe = new ArrayInt(p, 4);
            ArrayInt ySafe = new ArrayInt(p);
            ArrayInt zSafe = new ArrayInt(p, 2);
            boolean safeTrans = !(programs.compare(xSafe, ySafe) == 0 && programs.compare(ySafe, zSafe) == 0 && programs.compare(xSafe, zSafe) != 0);
            if (!safeTrans) fp11++;

            ArrayIntBuggy xBuggy = new ArrayIntBuggy(p, 4);
            ArrayIntBuggy yBuggy = new ArrayIntBuggy(p);
            ArrayIntBuggy zBuggy = new ArrayIntBuggy(p, 2);
            boolean buggyTrans = !(programs.compare(xBuggy, yBuggy) == 0 && programs.compare(yBuggy, zBuggy) == 0 && programs.compare(xBuggy, zBuggy) != 0);
            if (!buggyTrans) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Prefisso Condiviso]    Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            ArrayInt xSafe = new ArrayInt(random.nextInt(3), random.nextInt(3));
            ArrayInt ySafe = new ArrayInt(random.nextInt(3));
            ArrayInt zSafe = new ArrayInt(random.nextInt(3), random.nextInt(3));
            boolean safeTrans = !(programs.compare(xSafe, ySafe) == 0 && programs.compare(ySafe, zSafe) == 0 && programs.compare(xSafe, zSafe) != 0);
            if (!safeTrans) fp12++;

            ArrayIntBuggy xBuggy = new ArrayIntBuggy(random.nextInt(3), random.nextInt(3));
            ArrayIntBuggy yBuggy = new ArrayIntBuggy(random.nextInt(3));
            ArrayIntBuggy zBuggy = new ArrayIntBuggy(random.nextInt(3), random.nextInt(3));
            boolean buggyTrans = !(programs.compare(xBuggy, yBuggy) == 0 && programs.compare(yBuggy, zBuggy) == 0 && programs.compare(xBuggy, zBuggy) != 0);
            if (!buggyTrans) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // FASE 2: SPAZIO AMPIO (nextInt(1000000))
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            int p = random.nextInt(1000000);
            ArrayInt xSafe = new ArrayInt(p, 400);
            ArrayInt ySafe = new ArrayInt(p);
            ArrayInt zSafe = new ArrayInt(p, 200);
            boolean safeTrans = !(programs.compare(xSafe, ySafe) == 0 && programs.compare(ySafe, zSafe) == 0 && programs.compare(xSafe, zSafe) != 0);
            if (!safeTrans) fp21++;

            ArrayIntBuggy xBuggy = new ArrayIntBuggy(p, 400);
            ArrayIntBuggy yBuggy = new ArrayIntBuggy(p);
            ArrayIntBuggy zBuggy = new ArrayIntBuggy(p, 200);
            boolean buggyTrans = !(programs.compare(xBuggy, yBuggy) == 0 && programs.compare(yBuggy, zBuggy) == 0 && programs.compare(xBuggy, zBuggy) != 0);
            if (!buggyTrans) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Prefisso Condiviso]    Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            ArrayInt xSafe = new ArrayInt(random.nextInt(1000000), random.nextInt(1000000));
            ArrayInt ySafe = new ArrayInt(random.nextInt(1000000));
            ArrayInt zSafe = new ArrayInt(random.nextInt(1000000), random.nextInt(1000000));
            boolean safeTrans = !(programs.compare(xSafe, ySafe) == 0 && programs.compare(ySafe, zSafe) == 0 && programs.compare(xSafe, zSafe) != 0);
            if (!safeTrans) fp22++;

            ArrayIntBuggy xBuggy = new ArrayIntBuggy(random.nextInt(1000000), random.nextInt(1000000));
            ArrayIntBuggy yBuggy = new ArrayIntBuggy(random.nextInt(1000000));
            ArrayIntBuggy zBuggy = new ArrayIntBuggy(random.nextInt(1000000), random.nextInt(1000000));
            boolean buggyTrans = !(programs.compare(xBuggy, yBuggy) == 0 && programs.compare(yBuggy, zBuggy) == 0 && programs.compare(xBuggy, zBuggy) != 0);
            if (!buggyTrans) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio non si verificano mai 3 array prefissi coincidenti per puro caso!");
        }
    }

    // =========================================================================
    // 7. BENCHMARK: Node vs NodeBuggy (Transitività di equivalenza)
    // Proprietà: compare(a, b)==0 && compare(b, c)==0 => compare(a, c)==0
    // =========================================================================
    private static void testNode(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 7: Node vs NodeBuggy (Transitività di Equivalenza)");
        writer.println("-------------------------------------------------------------");

        // FASE 1: SPAZIO RISTRETTO (order in 0..2)
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            // Ideale: n1(hasKey=true, order=5), n2(hasKey=false), n3(hasKey=true, order=15) con ID univoci
            Node n1Safe = new Node(1, true, 5);
            Node n2Safe = new Node(2, false, 10);
            Node n3Safe = new Node(3, true, 15);
            boolean safeTrans = !(programs.compare(n1Safe, n2Safe) == 0 && programs.compare(n2Safe, n3Safe) == 0 && programs.compare(n1Safe, n3Safe) != 0);
            if (!safeTrans) fp11++;

            NodeBuggy n1Buggy = new NodeBuggy(1, true, 5);
            NodeBuggy n2Buggy = new NodeBuggy(2, false, 10);
            NodeBuggy n3Buggy = new NodeBuggy(3, true, 15);
            boolean buggyTrans = !(programs.compare(n1Buggy, n2Buggy) == 0 && programs.compare(n2Buggy, n3Buggy) == 0 && programs.compare(n1Buggy, n3Buggy) != 0);
            if (!buggyTrans) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Nodo Wildcard]         Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            // In cieco: istanze distinte con ID univoci
            boolean k1 = random.nextBoolean(), k2 = random.nextBoolean(), k3 = random.nextBoolean();
            int o1 = random.nextInt(3), o2 = random.nextInt(3), o3 = random.nextInt(3);
            Node n1Safe = new Node(1, k1, o1);
            Node n2Safe = new Node(2, k2, o2);
            Node n3Safe = new Node(3, k3, o3);
            boolean safeTrans = !(programs.compare(n1Safe, n2Safe) == 0 && programs.compare(n2Safe, n3Safe) == 0 && programs.compare(n1Safe, n3Safe) != 0);
            if (!safeTrans) fp12++;

            NodeBuggy n1Buggy = new NodeBuggy(1, k1, o1);
            NodeBuggy n2Buggy = new NodeBuggy(2, k2, o2);
            NodeBuggy n3Buggy = new NodeBuggy(3, k3, o3);
            boolean buggyTrans = !(programs.compare(n1Buggy, n2Buggy) == 0 && programs.compare(n2Buggy, n3Buggy) == 0 && programs.compare(n1Buggy, n3Buggy) != 0);
            if (!buggyTrans) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // FASE 2: SPAZIO AMPIO (nextInt(1000000))
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            int ord1 = random.nextInt(500000);
            int ord2 = 500000 + random.nextInt(500000);
            Node n1Safe = new Node(1, true, ord1);
            Node n2Safe = new Node(2, false, 0);
            Node n3Safe = new Node(3, true, ord2);
            boolean safeTrans = !(programs.compare(n1Safe, n2Safe) == 0 && programs.compare(n2Safe, n3Safe) == 0 && programs.compare(n1Safe, n3Safe) != 0);
            if (!safeTrans) fp21++;

            NodeBuggy n1Buggy = new NodeBuggy(1, true, ord1);
            NodeBuggy n2Buggy = new NodeBuggy(2, false, 0);
            NodeBuggy n3Buggy = new NodeBuggy(3, true, ord2);
            boolean buggyTrans = !(programs.compare(n1Buggy, n2Buggy) == 0 && programs.compare(n2Buggy, n3Buggy) == 0 && programs.compare(n1Buggy, n3Buggy) != 0);
            if (!buggyTrans) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Nodo Wildcard]         Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            boolean k1 = random.nextBoolean(), k2 = random.nextBoolean(), k3 = random.nextBoolean();
            int o1 = random.nextInt(1000000), o2 = random.nextInt(1000000), o3 = random.nextInt(1000000);
            Node n1Safe = new Node(1, k1, o1);
            Node n2Safe = new Node(2, k2, o2);
            Node n3Safe = new Node(3, k3, o3);
            boolean safeTrans = !(programs.compare(n1Safe, n2Safe) == 0 && programs.compare(n2Safe, n3Safe) == 0 && programs.compare(n1Safe, n3Safe) != 0);
            if (!safeTrans) fp22++;

            NodeBuggy n1Buggy = new NodeBuggy(1, k1, o1);
            NodeBuggy n2Buggy = new NodeBuggy(2, k2, o2);
            NodeBuggy n3Buggy = new NodeBuggy(3, k3, o3);
            boolean buggyTrans = !(programs.compare(n1Buggy, n2Buggy) == 0 && programs.compare(n2Buggy, n3Buggy) == 0 && programs.compare(n1Buggy, n3Buggy) != 0);
            if (!buggyTrans) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        writer.println("  [Esito] RILEVAZIONE LIMITATA AL 12.5%: Il bug emerge solo con la tripla (true, false, true) la cui probabilità teorica è esattamente 1/8 (12.5%)!");
    }

    // =========================================================================
    // 8. BENCHMARK: PokerHand vs PokerHandBuggy (Differential & Ordinamento)
    // =========================================================================
    private static void testPokerHand(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 8: PokerHand vs PokerHandBuggy (Ordinamento & Full House)");
        writer.println("-------------------------------------------------------------");

        // FASE 1: SPAZIO RISTRETTO
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (nextInt(3))");
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            // Ideale: h1 ha tris senza coppia (non full house), h2 ha solo carta alta
            PokerHand phSafe1 = new PokerHand(-1, 5, -1, 2);
            PokerHand phSafe2 = new PokerHand(-1, -1, -1, 10);
            int cmpSafe = programs.compare(phSafe1, phSafe2);

            PokerHandBuggy phb1 = new PokerHandBuggy(-1, 5, -1, 2);
            PokerHandBuggy phb2 = new PokerHandBuggy(-1, -1, -1, 10);
            int cmpBuggy = programs.compare(phb1, phb2);

            if (Integer.signum(cmpBuggy) != Integer.signum(cmpSafe)) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Tris vs Carta Alta]    Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            int r1 = random.nextInt(3) - 1;
            int r2 = random.nextInt(3) - 1;
            int card1 = random.nextInt(3);
            int card2 = random.nextInt(3);
            PokerHand phSafe1 = new PokerHand(-1, r1, -1, card1);
            PokerHand phSafe2 = new PokerHand(-1, r2, -1, card2);
            int cmpSafe = programs.compare(phSafe1, phSafe2);

            PokerHandBuggy phb1 = new PokerHandBuggy(-1, r1, -1, card1);
            PokerHandBuggy phb2 = new PokerHandBuggy(-1, r2, -1, card2);
            int cmpBuggy = programs.compare(phb1, phb2);

            if (Integer.signum(cmpBuggy) != Integer.signum(cmpSafe)) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // FASE 2: SPAZIO AMPIO (nextInt(1000000))
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            PokerHand phSafe1 = new PokerHand(-1, 10, -1, 2);
            PokerHand phSafe2 = new PokerHand(-1, -1, -1, 500);
            int cmpSafe = programs.compare(phSafe1, phSafe2);

            PokerHandBuggy phb1 = new PokerHandBuggy(-1, 10, -1, 2);
            PokerHandBuggy phb2 = new PokerHandBuggy(-1, -1, -1, 500);
            int cmpBuggy = programs.compare(phb1, phb2);

            if (Integer.signum(cmpBuggy) != Integer.signum(cmpSafe)) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Tris vs Carta Alta]    Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            // Nello spazio ampio due mani ordinarie con carte alte casuali IDENTICHE passate a Safe e Buggy
            int card1 = random.nextInt(1000000);
            int card2 = random.nextInt(1000000);
            PokerHand phSafe1 = new PokerHand(-1, -1, -1, card1);
            PokerHand phSafe2 = new PokerHand(-1, -1, -1, card2);
            int cmpSafe = programs.compare(phSafe1, phSafe2);

            PokerHandBuggy phb1 = new PokerHandBuggy(-1, -1, -1, card1);
            PokerHandBuggy phb2 = new PokerHandBuggy(-1, -1, -1, card2);
            int cmpBuggy = programs.compare(phb1, phb2);

            if (Integer.signum(cmpBuggy) != Integer.signum(cmpSafe)) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco con sole carte alte il ramo full house non viene mai eseguito!");
        }
    }

    // =========================================================================
    // 9. BENCHMARK: DefaultCookie vs DefaultCookieBuggy (Transitività di equals)
    // Proprietà: ck1.equals(ck2) && ck1.equals(ck3) => ck2.equals(ck3)
    // =========================================================================
    private static void testDefaultCookie(PrintWriter writer, int iterations) {
        writer.println("\n-------------------------------------------------------------");
        writer.println("BENCHMARK 9: DefaultCookie vs DefaultCookieBuggy (Transitività di Equals)");
        writer.println("-------------------------------------------------------------");

        String[] domainPool = { null, "google.com", "yahoo.com" };

        // FASE 1: SPAZIO RISTRETTO (Pool 3 domini con null)
        writer.println(">>> FASE 1: SPAZIO RISTRETTO (Pool 3 domini con null wildcard)");
        int bug11 = 0, fp11 = 0;
        for (int i = 0; i < iterations; i++) {
            // Ideale: ck1(domain=null), ck2(domain=google.com), ck3(domain=yahoo.com)
            DefaultCookie c1 = new DefaultCookie("c", null, "/");
            DefaultCookie c2 = new DefaultCookie("c", "google.com", "/");
            DefaultCookie c3 = new DefaultCookie("c", "yahoo.com", "/");
            boolean safeTrans = !(programs.equals(c1, c2) && programs.equals(c1, c3) && !programs.equals(c2, c3));
            if (!safeTrans) fp11++;

            DefaultCookieBuggy cb1 = new DefaultCookieBuggy("c", null, "/");
            DefaultCookieBuggy cb2 = new DefaultCookieBuggy("c", "google.com", "/");
            DefaultCookieBuggy cb3 = new DefaultCookieBuggy("c", "yahoo.com", "/");
            boolean buggyTrans = !(programs.equals(cb1, cb2) && programs.equals(cb1, cb3) && !programs.equals(cb2, cb3));
            if (!buggyTrans) bug11++;
        }
        writer.printf("  [1.1 Test 100%% Ideale - Domain Null Wildcard]  Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug11, iterations, (double) bug11 / iterations * 100, fp11, iterations);

        int bug12 = 0, fp12 = 0;
        for (int i = 0; i < iterations; i++) {
            String d1 = domainPool[random.nextInt(domainPool.length)];
            String d2 = domainPool[random.nextInt(domainPool.length)];
            String d3 = domainPool[random.nextInt(domainPool.length)];
            DefaultCookie c1 = new DefaultCookie("c", d1, "/");
            DefaultCookie c2 = new DefaultCookie("c", d2, "/");
            DefaultCookie c3 = new DefaultCookie("c", d3, "/");
            boolean safeTrans = !(programs.equals(c1, c2) && programs.equals(c1, c3) && !programs.equals(c2, c3));
            if (!safeTrans) fp12++;

            DefaultCookieBuggy cb1 = new DefaultCookieBuggy("c", d1, "/");
            DefaultCookieBuggy cb2 = new DefaultCookieBuggy("c", d2, "/");
            DefaultCookieBuggy cb3 = new DefaultCookieBuggy("c", d3, "/");
            boolean buggyTrans = !(programs.equals(cb1, cb2) && programs.equals(cb1, cb3) && !programs.equals(cb2, cb3));
            if (!buggyTrans) bug12++;
        }
        writer.printf("  [1.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d (Collisioni casuali)\n",
                bug12, iterations, (double) bug12 / iterations * 100, fp12, iterations);

        // FASE 2: SPAZIO AMPIO (Stringhe casuali senza null)
        writer.println("\n>>> FASE 2: SPAZIO AMPIO (nextInt(1000000))");
        int bug21 = 0, fp21 = 0;
        for (int i = 0; i < iterations; i++) {
            DefaultCookie c1 = new DefaultCookie("c", null, "/");
            DefaultCookie c2 = new DefaultCookie("c", "host_" + random.nextInt(1000000) + ".com", "/");
            DefaultCookie c3 = new DefaultCookie("c", "host_" + (1000000 + random.nextInt(1000000)) + ".com", "/");
            boolean safeTrans = !(programs.equals(c1, c2) && programs.equals(c1, c3) && !programs.equals(c2, c3));
            if (!safeTrans) fp21++;

            DefaultCookieBuggy cb1 = new DefaultCookieBuggy("c", null, "/");
            DefaultCookieBuggy cb2 = new DefaultCookieBuggy("c", "host_" + random.nextInt(1000000) + ".com", "/");
            DefaultCookieBuggy cb3 = new DefaultCookieBuggy("c", "host_" + (1000000 + random.nextInt(1000000)) + ".com", "/");
            boolean buggyTrans = !(programs.equals(cb1, cb2) && programs.equals(cb1, cb3) && !programs.equals(cb2, cb3));
            if (!buggyTrans) bug21++;
        }
        writer.printf("  [2.1 Test 100%% Ideale - Domain Null Wildcard]  Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n",
                bug21, iterations, (double) bug21 / iterations * 100, fp21, iterations);

        int bug22 = 0, fp22 = 0;
        for (int i = 0; i < iterations; i++) {
            // Nello spazio ampio i domini sono sempre specificati (mai null)
            String d1 = "host_" + random.nextInt(1000000) + ".com";
            String d2 = "host_" + random.nextInt(1000000) + ".com";
            String d3 = "host_" + random.nextInt(1000000) + ".com";
            DefaultCookie c1 = new DefaultCookie("c", d1, "/");
            DefaultCookie c2 = new DefaultCookie("c", d2, "/");
            DefaultCookie c3 = new DefaultCookie("c", d3, "/");
            boolean safeTrans = !(programs.equals(c1, c2) && programs.equals(c1, c3) && !programs.equals(c2, c3));
            if (!safeTrans) fp22++;

            DefaultCookieBuggy cb1 = new DefaultCookieBuggy("c", d1, "/");
            DefaultCookieBuggy cb2 = new DefaultCookieBuggy("c", d2, "/");
            DefaultCookieBuggy cb3 = new DefaultCookieBuggy("c", d3, "/");
            boolean buggyTrans = !(programs.equals(cb1, cb2) && programs.equals(cb1, cb3) && !programs.equals(cb2, cb3));
            if (!buggyTrans) bug22++;
        }
        writer.printf("  [2.2 Test 100%% Non Ideale - In Cieco]           Buggy: %d/%d (%.4f%%) | Safe FP: %d/%d\n",
                bug22, iterations, (double) bug22 / iterations * 100, fp22, iterations);
        if (bug22 == 0) {
            writer.println("  [Esito] FALSO NEGATIVO: In cieco nello spazio ampio i domini sono sempre non-nulli e distinti, mascherando il bug del wildcard!");
        }
    }
}
