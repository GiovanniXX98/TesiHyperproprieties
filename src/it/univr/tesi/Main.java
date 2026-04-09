package it.univr.tesi;

import it.univr.tesi.models.*;
import it.univr.tesi.domain.*;
import it.univr.tesi.correct.*;
import it.univr.tesi.buggy.*;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        

        runCorrectTests();
        runBuggyTests();
    }

    static void runCorrectTests() {
        System.out.println("--- TEST CLASSI CORRETTE (BASELINE) ---");
        
        // 1. Monotonia
        testMonotonicity(new CorrectShippingService(), 
            new ShippingPackage(10, 100), new ShippingPackage(60, 100));

        // 2. Consistenza
        testConsistency(new ConsistentSessionHasher(), new UserSession("user1", 123456L));

        // 3. Iniettività
        testInjectivity(new InjectiveOrderTracker(), 
            new EcommerceOrder(1, "STORE_A"), new EcommerceOrder(1, "STORE_B"));

        // 4. Simmetria
        Document d = new Document("Hello");
        SignedDocument sd = new SignedDocument("Hello", "SIG_123");
        testSymmetry(new SymmetricDocumentComparator(), d, sd);

        // 5. Asimmetria
        testAsymmetry(new StrictTaskScheduler(), new Task(1, true), new Task(2, true));
        System.out.println();
    }

    static void runBuggyTests() {
        System.out.println("--- TEST CLASSI BUGGATE (RILEVAMENTO) ---");

        // 1. Monotonia: Fallisce quando il pacco supera 50kg
        testMonotonicity(new BuggyShippingService(), 
            new ShippingPackage(49.9, 100), new ShippingPackage(50.0, 100));

        // 2. Consistenza: Fallisce se cambia lo stato globale
        BuggySessionManager bsm = new BuggySessionManager();
        UserSession s = new UserSession("user1", 123456L);
        System.out.print(bsm.getName() + ": ");
        Object r1 = bsm.apply(s);
        BuggySessionManager.isUnderMaintenance = true;
        Object r2 = bsm.apply(s);
        if (!r1.equals(r2)) {
            System.out.println("[FAIL] Inconsistenza per lo stesso oggetto " + s + ": " + r1 + " != " + r2);
        } else {
            System.out.println("[PASS]");
        }

        // 3. Iniettività: Fallisce per ordini in store diversi ma stesso ID
        testInjectivity(new BuggyOrderHasher(), 
            new EcommerceOrder(101, "STORE_A"), new EcommerceOrder(101, "STORE_B"));

        // 4. Simmetria: Fallisce tra Document e SignedDocument
        Document d = new Document("Test");
        SignedDocument sd = new SignedDocument("Test", "SIG");
        testSymmetry(new BuggySymmetryDocs(), d, sd);

        // 5. Asimmetria: Fallisce tra due Task "Emergency"
        testAsymmetry(new BuggyTaskPriority(), new Task(1, true), new Task(2, true));
    }

    // --- ORACLE METHODS ---

    static void testMonotonicity(Funzione f, Object pLow, Object pHigh) {
        System.out.print(f.getName() + ": ");
        // x1 < x2 => f(x1) <= f(x2)
        long valLow = (Long)f.apply(pLow);
        long valHigh = (Long)f.apply(pHigh);
        if (valLow > valHigh) {
            System.out.println("[FAIL] Violazione Monotonia: " + pLow + " -> " + valLow + " è più caro di " + pHigh + " -> " + valHigh);
        } else {
            System.out.println("[PASS]");
        }
    }

    static void testConsistency(Funzione f, Object input) {
        System.out.print(f.getName() + ": ");
        Object r1 = f.apply(input);
        Object r2 = f.apply(input);
        if (!r1.equals(r2)) {
            System.out.println("[FAIL] Inconsistenza per " + input);
        } else {
            System.out.println("[PASS]");
        }
    }

    static void testInjectivity(Funzione f, Object i1, Object i2) {
        System.out.print(f.getName() + ": ");
        Object r1 = f.apply(i1);
        Object r2 = f.apply(i2);
        if (r1.equals(r2) && !i1.equals(i2)) {
            System.out.println("[FAIL] Collisione Iniettività: " + i1 + " e " + i2 + " producono entrambi " + r1);
        } else {
            System.out.println("[PASS]");
        }
    }

    static void testSymmetry(Relation rel, Object a, Object b) {
        System.out.print(rel.getName() + ": ");
        boolean r1 = rel.test(a, b);
        boolean r2 = rel.test(b, a);
        if (r1 != r2) {
            System.out.println("[FAIL] Simmetria violata tra " + a.getClass().getSimpleName() + " e " + b.getClass().getSimpleName() + ": R(A,B)=" + r1 + ", R(B,A)=" + r2);
        } else {
            System.out.println("[PASS]");
        }
    }

    static void testAsymmetry(Relation rel, Object a, Object b) {
        System.out.print(rel.getName() + ": ");
        if (!a.equals(b) && rel.test(a, b) && rel.test(b, a)) {
            System.out.println("[FAIL] Asimmetria violata tra " + a + " e " + b + ": entrambi hanno priorità sull'altro.");
        } else {
            System.out.println("[PASS]");
        }
    }
}
