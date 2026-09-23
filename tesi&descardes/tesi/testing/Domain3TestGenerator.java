package it.univr.tesi.testing;

import it.univr.tesi.programs.programs;

// Import degli originali
import it.univr.tesi.domain.simmetria.*;
import it.univr.tesi.domain2.antisimmetria.*;
import it.univr.tesi.domain2.transitivita.*;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Random;

public class Domain3TestGenerator {
    private static final String FILE_NAME = "tesi/domain3/test_results_domain3.txt";
    private static final Random random = new Random();

    public static void runTests(int iterations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== DESCARTES BENCHMARKS REPORT (DOMAIN3 - ORIGINALI) === " + new java.util.Date());

            // SIMMETRIA (domain/simmetria)
            writer.println("\n#############################################################");
            writer.println("SEZIONE 1: SIMMETRIA (EQUALS)");
            writer.println("#############################################################");
            testCaseInsensitiveString(writer, iterations);
            testColorPoint(writer, iterations);
            testDateTimestamp(writer, iterations);

            // ANTISIMMETRIA (domain2/antisimmetria)
            writer.println("\n#############################################################");
            writer.println("SEZIONE 2: ANTISIMMETRIA (COMPARE)");
            writer.println("#############################################################");
            testContainer(writer, iterations);
            testMatch(writer, iterations);
            testNameItem(writer, iterations);
            testTime(writer, iterations);
            testWord(writer, iterations);

            // TRANSITIVITA (domain2/transitivita)
            writer.println("\n#############################################################");
            writer.println("SEZIONE 3: TRANSITIVITA (COMPARE & EQUALS)");
            writer.println("#############################################################");
            testArrayInt(writer, iterations);
            testDefaultCookie(writer, iterations);
            testNode(writer, iterations);
            testPokerHand(writer, iterations);

            System.out.println("Domain 3 (Originali) benchmarks finished. Results in " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // =========================================================================
    // SIMMETRIA
    // =========================================================================
    private static void testCaseInsensitiveString(PrintWriter writer, int iterations) {
        writer.println("\n--- CaseInsensitiveString ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            String s1 = "Test" + random.nextInt(10);
            String s2 = "test" + random.nextInt(10);
            CaseInsensitiveString o1 = new CaseInsensitiveString(s1);
            if (programs.equals(o1, s2) != programs.equals(s2, o1)) fp1++;

            CaseInsensitiveStringBuggy b1 = new CaseInsensitiveStringBuggy(s1);
            if (programs.equals(b1, s2) != programs.equals(s2, b1)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    private static void testColorPoint(PrintWriter writer, int iterations) {
        writer.println("\n--- ColorPoint ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            int x = random.nextInt(3), y = random.nextInt(3);
            Point o1 = new Point(x, y);
            ColorPoint o2 = new ColorPoint(x, y, "Red");
            if (programs.equals(o1, o2) != programs.equals(o2, o1)) fp1++;

            Point b1 = new Point(x, y);
            ColorPointBuggy b2 = new ColorPointBuggy(x, y, "Blue");
            if (programs.equals(b1, b2) != programs.equals(b2, b1)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    private static void testDateTimestamp(PrintWriter writer, int iterations) {
        writer.println("\n--- DateTimestamp ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            long t = random.nextInt(5);
            DateTimestamp o1 = new DateTimestamp(t);
            DateTimestamp o2 = new DateTimestamp(t);
            if (programs.equals(o1, o2) != programs.equals(o2, o1)) fp1++;

            DateTimestamp b1 = new DateTimestamp(t);
            DateTimestampBuggy b2 = new DateTimestampBuggy(t, random.nextInt(5));
            if (programs.equals(b1, b2) != programs.equals(b2, b1)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    // =========================================================================
    // ANTISIMMETRIA
    // =========================================================================
    private static void testContainer(PrintWriter writer, int iterations) {
        writer.println("\n--- Container ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            int t1 = random.nextInt(3), d1 = random.nextInt(3);
            int t2 = random.nextInt(3), d2 = random.nextInt(3);
            Container c1 = new Container(t1, d1, 1, 1);
            Container c2 = new Container(t2, d2, 1, 1);
            if (programs.compare(c1, c2) != -programs.compare(c2, c1)) fp1++;

            ContainerBuggy cb1 = new ContainerBuggy(t1, d1, 1, 1);
            ContainerBuggy cb2 = new ContainerBuggy(t2, d2, 1, 1);
            if (programs.compare(cb1, cb2) != -programs.compare(cb2, cb1)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    private static void testMatch(PrintWriter writer, int iterations) {
        writer.println("\n--- Match ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            Match m1 = new Match(random.nextInt(3), random.nextInt(3), random.nextInt(3));
            Match m2 = new Match(random.nextInt(3), random.nextInt(3), random.nextInt(3));
            if (programs.compare(m1, m2) != -programs.compare(m2, m1)) fp1++;

            MatchBuggy mb1 = new MatchBuggy(random.nextInt(3), random.nextInt(3), random.nextInt(3));
            MatchBuggy mb2 = new MatchBuggy(random.nextInt(3), random.nextInt(3), random.nextInt(3));
            if (programs.compare(mb1, mb2) != -programs.compare(mb2, mb1)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    private static void testNameItem(PrintWriter writer, int iterations) {
        writer.println("\n--- NameItem ---");
        String[] pool = { "VIP", "ADMIN", "ROOT" };
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            String name1 = pool[random.nextInt(pool.length)];
            String name2 = pool[random.nextInt(pool.length)];
            NameItem n1 = new NameItem(name1);
            NameItem n2 = new NameItem(name2);
            if (programs.compare(n1, n2) != -programs.compare(n2, n1)) fp1++;

            NameItemBuggy nb1 = new NameItemBuggy(name1);
            NameItemBuggy nb2 = new NameItemBuggy(name2);
            if (programs.compare(nb1, nb2) != -programs.compare(nb2, nb1)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    private static void testTime(PrintWriter writer, int iterations) {
        writer.println("\n--- Time ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            Time t1 = new Time(random.nextInt(3), random.nextInt(3));
            Time t2 = new Time(random.nextInt(3), random.nextInt(3));
            if (programs.compare(t1, t2) != -programs.compare(t2, t1)) fp1++;

            TimeBuggy tb1 = new TimeBuggy(random.nextInt(3), random.nextInt(3));
            TimeBuggy tb2 = new TimeBuggy(random.nextInt(3), random.nextInt(3));
            if (programs.compare(tb1, tb2) != -programs.compare(tb2, tb1)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    private static void testWord(PrintWriter writer, int iterations) {
        writer.println("\n--- Word ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            Word w1 = new Word("sample_" + random.nextInt(3), random.nextInt(3));
            Word w2 = new Word("sample_" + random.nextInt(3), random.nextInt(3));
            if (programs.compare(w1, w2) != -programs.compare(w2, w1)) fp1++;

            WordBuggy wb1 = new WordBuggy("sample_" + random.nextInt(3), random.nextInt(3));
            WordBuggy wb2 = new WordBuggy("sample_" + random.nextInt(3), random.nextInt(3));
            if (programs.compare(wb1, wb2) != -programs.compare(wb2, wb1)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    // =========================================================================
    // TRANSITIVITA
    // =========================================================================
    private static void testArrayInt(PrintWriter writer, int iterations) {
        writer.println("\n--- ArrayInt ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            ArrayInt xSafe = new ArrayInt(random.nextInt(3), random.nextInt(3));
            ArrayInt ySafe = new ArrayInt(random.nextInt(3));
            ArrayInt zSafe = new ArrayInt(random.nextInt(3), random.nextInt(3));
            int c12S = programs.compare(xSafe, ySafe);
            int c23S = programs.compare(ySafe, zSafe);
            int c13S = programs.compare(xSafe, zSafe);
            if ((c12S > 0 && c23S > 0 && c13S <= 0) || (c12S < 0 && c23S < 0 && c13S >= 0) || (c12S == 0 && c23S == 0 && c13S != 0)) fp1++;

            ArrayIntBuggy xBuggy = new ArrayIntBuggy(random.nextInt(3), random.nextInt(3));
            ArrayIntBuggy yBuggy = new ArrayIntBuggy(random.nextInt(3));
            ArrayIntBuggy zBuggy = new ArrayIntBuggy(random.nextInt(3), random.nextInt(3));
            int c12B = programs.compare(xBuggy, yBuggy);
            int c23B = programs.compare(yBuggy, zBuggy);
            int c13B = programs.compare(xBuggy, zBuggy);
            if ((c12B > 0 && c23B > 0 && c13B <= 0) || (c12B < 0 && c23B < 0 && c13B >= 0) || (c12B == 0 && c23B == 0 && c13B != 0)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    private static void testDefaultCookie(PrintWriter writer, int iterations) {
        writer.println("\n--- DefaultCookie ---");
        String[] dom = { null, "google.com", "yahoo.com" };
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            DefaultCookie c1 = new DefaultCookie("c", dom[random.nextInt(dom.length)], "/");
            DefaultCookie c2 = new DefaultCookie("c", dom[random.nextInt(dom.length)], "/");
            DefaultCookie c3 = new DefaultCookie("c", dom[random.nextInt(dom.length)], "/");
            if (programs.equals(c1, c2) && programs.equals(c2, c3) && !programs.equals(c1, c3)) fp1++;

            DefaultCookieBuggy cb1 = new DefaultCookieBuggy("c", dom[random.nextInt(dom.length)], "/");
            DefaultCookieBuggy cb2 = new DefaultCookieBuggy("c", dom[random.nextInt(dom.length)], "/");
            DefaultCookieBuggy cb3 = new DefaultCookieBuggy("c", dom[random.nextInt(dom.length)], "/");
            if (programs.equals(cb1, cb2) && programs.equals(cb2, cb3) && !programs.equals(cb1, cb3)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    private static void testNode(PrintWriter writer, int iterations) {
        writer.println("\n--- Node ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            Node n1 = new Node(1, random.nextBoolean(), random.nextInt(3));
            Node n2 = new Node(2, random.nextBoolean(), random.nextInt(3));
            Node n3 = new Node(3, random.nextBoolean(), random.nextInt(3));
            int c12S = programs.compare(n1, n2);
            int c23S = programs.compare(n2, n3);
            int c13S = programs.compare(n1, n3);
            if ((c12S > 0 && c23S > 0 && c13S <= 0) || (c12S < 0 && c23S < 0 && c13S >= 0) || (c12S == 0 && c23S == 0 && c13S != 0)) fp1++;

            NodeBuggy nb1 = new NodeBuggy(1, random.nextBoolean(), random.nextInt(3));
            NodeBuggy nb2 = new NodeBuggy(2, random.nextBoolean(), random.nextInt(3));
            NodeBuggy nb3 = new NodeBuggy(3, random.nextBoolean(), random.nextInt(3));
            int c12B = programs.compare(nb1, nb2);
            int c23B = programs.compare(nb2, nb3);
            int c13B = programs.compare(nb1, nb3);
            if ((c12B > 0 && c23B > 0 && c13B <= 0) || (c12B < 0 && c23B < 0 && c13B >= 0) || (c12B == 0 && c23B == 0 && c13B != 0)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }

    private static void testPokerHand(PrintWriter writer, int iterations) {
        writer.println("\n--- PokerHand ---");
        int bug1 = 0, fp1 = 0;
        for (int i = 0; i < iterations; i++) {
            PokerHand ph1 = new PokerHand(-1, random.nextInt(3)-1, -1, random.nextInt(3));
            PokerHand ph2 = new PokerHand(-1, random.nextInt(3)-1, -1, random.nextInt(3));
            PokerHand ph3 = new PokerHand(-1, random.nextInt(3)-1, -1, random.nextInt(3));
            int c12S = programs.compare(ph1, ph2);
            int c23S = programs.compare(ph2, ph3);
            int c13S = programs.compare(ph1, ph3);
            if ((c12S > 0 && c23S > 0 && c13S <= 0) || (c12S < 0 && c23S < 0 && c13S >= 0) || (c12S == 0 && c23S == 0 && c13S != 0)) fp1++;

            PokerHandBuggy phb1 = new PokerHandBuggy(-1, random.nextInt(3)-1, -1, random.nextInt(3));
            PokerHandBuggy phb2 = new PokerHandBuggy(-1, random.nextInt(3)-1, -1, random.nextInt(3));
            PokerHandBuggy phb3 = new PokerHandBuggy(-1, random.nextInt(3)-1, -1, random.nextInt(3));
            int c12B = programs.compare(phb1, phb2);
            int c23B = programs.compare(phb2, phb3);
            int c13B = programs.compare(phb1, phb3);
            if ((c12B > 0 && c23B > 0 && c13B <= 0) || (c12B < 0 && c23B < 0 && c13B >= 0) || (c12B == 0 && c23B == 0 && c13B != 0)) bug1++;
        }
        writer.printf("  [Spazio Ristretto] Buggy: %d/%d (%.2f%%) | Safe FP: %d/%d\n", bug1, iterations, (double) bug1 / iterations * 100, fp1, iterations);
    }
}
