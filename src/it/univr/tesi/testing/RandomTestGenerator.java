package it.univr.tesi.testing;

import it.univr.tesi.models.*;
import it.univr.tesi.domain.*;
import it.univr.tesi.correct.*;
import it.univr.tesi.buggy.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Random;

/**
 * Generatore Random di Casi di Test tramite Reflection.
 * Esegue test casuali su classi che implementano Function o Relation.
 */
public class RandomTestGenerator {
    private static final Random random = new Random();

    public static void main(String[] args) {
        String nomeFile = "risultati_tesi.txt";
        System.out.println("=== GENERATORE RANDOM DI CASI DI TEST (REFLECTION) ===\n");

        try (PrintWriter writer = new PrintWriter(new FileWriter(nomeFile, true))) {
            writer.println("\n--- NUOVA SESSIONE DI TEST: " + new java.util.Date() + " ---");

            Object[] targets = {
                    new CorrectShippingService(), new BuggyShippingService(),
                    new ConsistentSessionHasher(), new BuggySessionManager(),
                    new InjectiveOrderTracker(), new BuggyOrderHasher(),
                    new SymmetricDocumentComparator(), new BuggySymmetryDocs(),
                    new StrictTaskScheduler(), new BuggyTaskPriority()
            };

            for (Object target : targets) {
                // PASSO IL WRITER AL METODO SUCCESSIVO
                runRandomTest(target, writer);
            }
        } catch (IOException e) {
            System.err.println("Errore durante la scrittura del file: " + e.getMessage());
        }
    }

    private static void runRandomTest(Object target, PrintWriter writer) {
        String name = "Unknown";
        // utilizzo della reflection cheidere e capire , vado a prendere un method
        // prendo il get name della target in questione
        // dopodiche in name invoco il metodo preso sull oggetto target ottenendo una
        // stringa associata per classe
        // nell'execption vado a
        try {
            Method getName = target.getClass().getMethod("getName");
            name = (String) getName.invoke(target);
        } catch (Exception e) {
            name = target.getClass().getSimpleName();
        }

        System.out.println("Testing: " + name);

        try {
            if (target instanceof Funzione) {
                executeRandomFunctionTest((Funzione) target, writer);
            } else if (target instanceof Relation) {
                executeRandomRelationTest((Relation) target, writer);
            }
        } catch (Exception e) {
            System.out.println("  [ERROR] Durante l'esecuzione del test: " + e.getMessage());
        }
        System.out.println();
    }

    private static void executeRandomFunctionTest(Funzione f, PrintWriter writer) {
        // Generazione random di input basata sul tipo di dominio atteso
        if (f.getName().contains("Shipping")) {
            // Test Monotonia Random
            double w1 = 10 + random.nextDouble() * 8;
            double w2 = w1 + random.nextDouble() * 2; // w2 >= w1
            ShippingPackage p1 = new ShippingPackage(w1, 100);
            ShippingPackage p2 = new ShippingPackage(w2, 100);

            long v1 = (Long) f.apply(p1);
            long v2 = (Long) f.apply(p2);

            System.out.println("  Input 1: " + p1 + " -> " + v1);
            System.out.println("  Input 2: " + p2 + " -> " + v2);
            if (v1 > v2)
                System.out.println("  [FAIL] Violazione Monotonia rilevata randomicamente!");
            else
                System.out.println("  [PASS] Proprietà rispettata in questo caso.");

            writer.println("  Input 1: " + p1 + " -> " + v1);
            writer.println("  Input 2: " + p2 + " -> " + v2);
            if (v1 > v2)
                writer.println("  [FAIL] Violazione Monotonia rilevata!");
            else
                writer.println("  [PASS] Proprietà rispettata.");

        } else if (f.getName().contains("Session")) {
            // Test Consistenza Random
            UserSession s = new UserSession("user_" + random.nextInt(1000), System.currentTimeMillis());
            Object r1 = f.apply(s);
            // Simula cambio stato per i buggati
            if (f instanceof BuggySessionManager)
                BuggySessionManager.isUnderMaintenance = random.nextBoolean();
            Object r2 = f.apply(s);

            System.out.println("  Input: " + s);
            if (!r1.equals(r2))
                System.out.println("  [FAIL] Inconsistenza rilevata! " + r1 + " != " + r2);
            else
                System.out.println("  [PASS] Consistenza mantenuta.");
            writer.println("  Input: " + s);
            if (!r1.equals(r2))
                writer.println("  [FAIL] Inconsistenza! " + r1 + " != " + r2);
            else
                writer.println("  [PASS] Consistenza ok.");

        } else if (f.getName().contains("Order")) {
            // Test Iniettività Random
            int id = random.nextInt(100);
            EcommerceOrder o1 = new EcommerceOrder(id, "STORE_A");
            EcommerceOrder o2 = new EcommerceOrder(id, "STORE_B");
            Object r1 = f.apply(o1);
            Object r2 = f.apply(o2);

            System.out.println("  Input 1: " + o1 + " -> " + r1);
            System.out.println("  Input 2: " + o2 + " -> " + r2);
            if (r1.equals(r2))
                System.out.println("  [FAIL] Collisione rilevata!");
            else
                System.out.println("  [PASS] Output distinti.");
            writer.println("  Input 1: " + o1 + " -> " + r1);
            writer.println("  Input 2: " + o2 + " -> " + r2);
            if (r1.equals(r2))
                writer.println("  [FAIL] Collisione rilevata!");
            else
                writer.println("  [PASS] Output distinti.");
        }
        writer.flush();
    }

    private static void executeRandomRelationTest(Relation rel, PrintWriter writer) {
        if (rel.getName().contains("Doc") || rel.getName().contains("Symmetry")) {
            // Test Simmetria Random
            Document d = new Document("Content_" + random.nextInt(100));
            SignedDocument sd = new SignedDocument(d.content, "SIG_" + random.nextInt(1000));

            boolean r1 = rel.test(d, sd);
            boolean r2 = rel.test(sd, d);
            System.out.println("  A: Document, B: SignedDocument");
            System.out.println("  R(A,B): " + r1 + ", R(B,A): " + r2);
            if (r1 != r2)
                System.out.println("  [FAIL] Asimmetria rilevata in relazione simmetrica!");
            else
                System.out.println("  [PASS] Simmetria ok.");
            writer.println("  A: Document, B: SignedDocument");
            writer.println("  R(A,B): " + r1 + ", R(B,A): " + r2);
            if (r1 != r2)
                writer.println("  [FAIL] Asimmetria rilevata!");
            else
                writer.println("  [PASS] Simmetria ok.");

        } else if (rel.getName().contains("Scheduler") || rel.getName().contains("Priority")) {
            // Test Asimmetria Random
            Task t1 = new Task(random.nextInt(50), random.nextBoolean());
            Task t2 = new Task(random.nextInt(50) + 51, random.nextBoolean());

            boolean r1 = rel.test(t1, t2);
            boolean r2 = rel.test(t2, t1);
            System.out.println("  T1: " + t1 + ", T2: " + t2);
            System.out.println("  R(1,2): " + r1 + ", R(2,1): " + r2);
            if (r1 && r2)
                System.out.println("  [FAIL] Violazione Asimmetria (Doppia precedenza)!");
            else
                System.out.println("  [PASS] Asimmetria ok.");
            writer.println("  T1: " + t1 + ", T2: " + t2);
            writer.println("  R(1,2): " + r1 + ", R(2,1): " + r2);
            if (r1 && r2)
                writer.println("  [FAIL] Violazione Asimmetria!");
            else
                writer.println("  [PASS] Asimmetria ok.");
        }
        writer.flush();
    }
}
