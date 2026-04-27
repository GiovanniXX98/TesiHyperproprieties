package it.univr.tesi.testing;

import it.univr.tesi.models.*;
import it.univr.tesi.domain.*;
import it.univr.tesi.next.correct.*;
import it.univr.tesi.next.buggy.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Random;

/**
 * Generatore Random di Casi di Test per le nuove Hyperproperties.
 */
public class RandomTestGenerator2 {
    private static final Random random = new Random();

    public static void main(String[] args) {
        String nomeFile = "risultati_tesi_new.txt";
        System.out.println("=== GENERATORE RANDOM 2 (NUOVE HYPERPROPERTIES) ===\n");

        try (PrintWriter writer = new PrintWriter(new FileWriter(nomeFile, true))) {
            writer.println("\n--- NUOVA SESSIONE DI TEST (RTG2): " + new java.util.Date() + " ---");

            Object[] targets = {
                new CorrectMonotonicScaler(), new BuggyMonotonicScaler(),
                new CorrectDeterministicHasher(), new BuggyDeterministicHasher(),
                new CorrectInjectiveEncoder(), new BuggyInjectiveEncoder(),
                new CorrectSymmetricDistance(), new BuggySymmetricDistance(),
                new CorrectAntiSymmetricOrder(), new BuggyAntiSymmetricOrder(),
                new CorrectAsymmetricPrecedence(), new BuggyAsymmetricPrecedence(),
                new CorrectTransitiveDependency(), new BuggyTransitiveDependency(),
                new CorrectTotalComparison(), new BuggyTotalComparison(),
                new CorrectAssociativeMerger(), new BuggyAssociativeMerger(),
                new CorrectHomomorphicFunction(), new BuggyHomomorphicFunction(),
                new CorrectIdempotentCleaner(), new BuggyIdempotentCleaner()
            };

            for (Object target : targets) {
                // Eseguiamo più iterazioni per i casi randomici/sottili
                for (int i = 0; i < 20; i++) {
                    runTest(target, writer);
                }
            }
        } catch (IOException e) {
            System.err.println("Errore scrittura file: " + e.getMessage());
        }
    }

    private static void runTest(Object target, PrintWriter writer) {
        String name = "";
        try {
            name = (String) target.getClass().getMethod("getName").invoke(target);
        } catch (Exception e) {
            name = target.getClass().getSimpleName();
        }

        System.out.println("Testing: " + name);
        writer.println("Testing: " + name);

        if (target instanceof Funzione) {
            testFunzione((Funzione) target, writer);
        } else if (target instanceof Relation) {
            testRelation((Relation) target, writer);
        } else if (target instanceof BiFunzione) {
            testBiFunzione((BiFunzione) target, writer);
        }
        System.out.println();
    }

    private static void testFunzione(Funzione f, PrintWriter writer) {
        String name = f.getName();
        if (name.contains("Monotonic")) {
            double w1 = 49.9;
            double w2 = 50.1;
            ShippingPackage p1 = new ShippingPackage(w1, 10);
            ShippingPackage p2 = new ShippingPackage(w2, 10);
            double v1 = (Double) f.apply(p1);
            double v2 = (Double) f.apply(p2);
            log(writer, "  w1=" + w1 + "->v1=" + v1 + ", w2=" + w2 + "->v2=" + v2);
            if (v1 > v2) log(writer, "  [FAIL] Monotonicity violated!");
            else log(writer, "  [PASS] Monotonicity ok.");
        } else if (name.contains("Deterministic")) {
            UserSession s = new UserSession("u1", 123456L);
            Object r1 = f.apply(s);
            Object r2 = f.apply(s);
            log(writer, "  r1=" + r1 + ", r2=" + r2);
            if (!r1.equals(r2)) log(writer, "  [FAIL] Determinism violated!");
            else log(writer, "  [PASS] Determinism ok.");
        } else if (name.contains("Injective")) {
            EcommerceOrder o1 = new EcommerceOrder(1, "A");
            EcommerceOrder o2 = new EcommerceOrder(11, "B"); // Will collide in Buggy (mod 10)
            Object r1 = f.apply(o1);
            Object r2 = f.apply(o2);
            log(writer, "  o1->r1=" + r1 + ", o2->r2=" + r2);
            if (r1.equals(r2)) log(writer, "  [FAIL] Injectivity violated (Collision)!");
            else log(writer, "  [PASS] Injectivity ok.");
        } else if (name.contains("Homomorphic")) {
            ShippingPackage p1 = new ShippingPackage(2.0, 1);
            ShippingPackage p2 = new ShippingPackage(3.0, 1);
            ShippingPackage pProd = new ShippingPackage(p1.weight * p2.weight, 1);
            double r1 = (Double) f.apply(p1);
            double r2 = (Double) f.apply(p2);
            double rProd = (Double) f.apply(pProd);
            log(writer, "  f(x)=" + r1 + ", f(y)=" + r2 + ", f(x*y)=" + rProd);
            if (Math.abs(rProd - (r1 * r2)) > 0.001) log(writer, "  [FAIL] Homomorphism violated!");
            else log(writer, "  [PASS] Homomorphism ok.");
        } else if (name.contains("Idempotent")) {
            Document d = new Document("  hello  ");
            Object r1 = f.apply(d);
            Object r2 = f.apply(r1);
            log(writer, "  f(d)=" + r1 + ", f(f(d))=" + r2);
            if (!r1.equals(r2)) log(writer, "  [FAIL] Idempotence violated!");
            else log(writer, "  [PASS] Idempotence ok.");
        }
    }

    private static void testRelation(Relation rel, PrintWriter writer) {
        String name = rel.getName();
        if (name.equals("CorrectSymmetricDistance") || name.equals("BuggySymmetricDistance")) {
            Document d1 = new Document("short");
            Document d2 = new Document("a bit longer");
            boolean r1 = rel.test(d1, d2);
            boolean r2 = rel.test(d2, d1);
            log(writer, "  R(1,2)=" + r1 + ", R(2,1)=" + r2);
            if (r1 != r2) log(writer, "  [FAIL] Symmetry violated!");
            else log(writer, "  [PASS] Symmetry ok.");
        } else if (name.contains("AntiSymmetric")) {
            PriorityTask t1 = new PriorityTask(1, TaskPriority.HIGH);
            PriorityTask t2 = new PriorityTask(2, TaskPriority.HIGH);
            boolean r1 = rel.test(t1, t2);
            boolean r2 = rel.test(t2, t1);
            log(writer, "  R(1,2)=" + r1 + ", R(2,1)=" + r2);
            if (r1 && r2 && t1.id != t2.id) log(writer, "  [FAIL] Anti-symmetry violated!");
            else log(writer, "  [PASS] Anti-symmetry ok.");
        } else if (name.contains("Asymmetric")) {
            PriorityTask t1 = new PriorityTask(1, TaskPriority.LOW);
            boolean r = rel.test(t1, t1);
            log(writer, "  R(1,1)=" + r);
            if (r) log(writer, "  [FAIL] Asymmetry violated (R(a,a) is true)!");
            else log(writer, "  [PASS] Asymmetry ok.");
        } else if (name.contains("Transitive")) {
            PriorityTask t1 = new PriorityTask(1, TaskPriority.LOW);
            PriorityTask t2 = new PriorityTask(2, TaskPriority.LOW);
            PriorityTask t3 = t1; // Per testare R(1,2) e R(2,1) => R(1,1)
            boolean r12 = rel.test(t1, t2);
            boolean r23 = rel.test(t2, t3);
            boolean r13 = rel.test(t1, t3);
            log(writer, "  R(1,2)=" + r12 + ", R(2,1)=" + r23 + ", R(1,1)=" + r13);
            if (r12 && r23 && !r13) log(writer, "  [FAIL] Transitivity violated!");
            else log(writer, "  [PASS] Transitivity ok.");
        } else if (name.contains("Total")) {
            ShippingPackage p = new ShippingPackage(10.0, 1);
            boolean r1 = rel.test(p, p);
            log(writer, "  R(p,p)=" + r1);
            if (!r1) log(writer, "  [FAIL] Totality violated (R(a,a) is false)!");
            else log(writer, "  [PASS] Totality ok.");
        }
    }

    private static void testBiFunzione(BiFunzione f, PrintWriter writer) {
        if (f.getName().contains("Associative")) {
            Document d1 = new Document("AAAAAA"); // Len 6
            Document d2 = new Document("B");
            Document d3 = new Document("C");
            Object r12_3 = f.apply(f.apply(d1, d2), d3);
            Object r1_23 = f.apply(d1, f.apply(d2, d3));
            log(writer, "  (A+B)+C=" + r12_3 + ", A+(B+C)=" + r1_23);
            if (!r12_3.equals(r1_23)) log(writer, "  [FAIL] Associativity violated!");
            else log(writer, "  [PASS] Associativity ok.");
        }
    }

    private static void log(PrintWriter writer, String msg) {
        System.out.println(msg);
        writer.println(msg);
    }
}
