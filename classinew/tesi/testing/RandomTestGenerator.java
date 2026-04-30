package it.univr.tesi.testing;

import it.univr.tesi.programs.programs;
import it.univr.tesi.domain.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Random;

public class RandomTestGenerator {
    private static final Random random = new Random();
    private static final String FILE_NAME = "test_results.txt";

    public static void runTests(int iterations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== TEST RESULTS BY CATEGORY: " + new java.util.Date() + " ===");

            writer.println("\n>>> ROUND 1: CORRECT CLASSES (Task, SignedDocument, OrderTrackingId)");
            for (int i = 0; i < iterations; i++) {
                testTask(new Task(random.nextInt(50), true),
                        new Task(random.nextInt(50, 100), false), writer, "Correct Task");
            }
            writer.println("\n");
            for (int i = 0; i < iterations; i++) {
                testDocument(new Document("Content_" + random.nextInt(10)),
                        new SignedDocument("Content_" + random.nextInt(10), "SIG_OK"), writer, "Correct SignedDoc");
            }
            writer.println("\n");
            for (int i = 0; i < iterations; i++) {
                testOrderTrackingId(new OrderTrackingId("ID_101", "STORE_A"),
                        new OrderTrackingId("ID_101", "STORE_A"), writer,
                        "Correct Order");
            }

            writer.println("\n>>> ROUND 2: BUGGY CLASSES (Taskbuggy, SignedDocumentbuggy, OrderTrackingIdbuggy)");
            for (int i = 0; i < iterations; i++) {
                testTaskbuggy(new Taskbuggy(random.nextInt(50), true),
                        new Taskbuggy(random.nextInt(50, 100), false), writer, "Buggy Task");
            }
            writer.println("\n");
            for (int i = 0; i < iterations; i++) {
                testDocumentBuggy(new Document("Content_" + random.nextInt(10)),
                        new SignedDocumentbuggy("Content_" + random.nextInt(10), "SIG_ERR"), writer, "Buggy SignedDoc");
            }
            writer.println("\n");
            for (int i = 0; i < iterations; i++) {
                testOrderTrackingIdBuggy(new OrderTrackingIdbuggy("ID_101", "STORE_A"),
                        new OrderTrackingIdbuggy("ID_101", "STORE_A"), writer, "Buggy Order");
            }

            writer.println("\n=== END OF REPORT ===");
            System.out.println("Tests finished. Results in " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // queste dice gemini violano la consistenza equivalenza dei programmi equivale
    // a dire la relazione totale ??
    private static void testTask(Task t1, Task t2, PrintWriter writer, String label) {
        int r1 = programs.compare(t1, t2);
        int r2 = programs.compare(t2, t1);
        boolean consistent = (r1 == 0 && r2 == 0) || (r1 > 0 && r2 < 0) || (r1 < 0 && r2 > 0);
        writer.println("[" + label + "] T1: " + t1 + ", T2: " + t2);
        writer.println(
                "  res1: " + r1 + ", res2: " + r2 + " -> "
                        + (consistent ? "[PASS]" : "[FAIL] total relation not satisfied!"));
    }

    private static void testTaskbuggy(Taskbuggy t1, Taskbuggy t2, PrintWriter writer, String label) {
        int r1 = programs.compare(t1, t2);
        int r2 = programs.compare(t2, t1);
        boolean consistent = (r1 == 0 && r2 == 0) || (r1 > 0 && r2 < 0) || (r1 < 0 && r2 > 0);
        writer.println("[" + label + "] T1: " + t1 + ", T2: " + t2);
        writer.println(
                "  res1: " + r1 + ", res2: " + r2 + " -> "
                        + (consistent ? "[PASS]" : "[FAIL] total relation not satisfied!"));
    }

    // violazione simmetria e asimmetria casi opposti quindi o uno o l'altro
    // un esempio basta per entrambi i casi
    private static void testDocument(Document d, SignedDocument sd, PrintWriter writer, String label) {
        SignedDocument sdSame = new SignedDocument(d.content, sd.signature);
        boolean r1 = programs.equals(d, sdSame);
        boolean r2 = programs.equals(sdSame, d);
        writer.println("[" + label + "] Content: " + d.content);
        writer.println("  d.equals(sd): " + r1 + ", sd.equals(d): " + r2 + " -> "
                + (r1 == r2 ? "[PASS] Symmetric" : "[FAIL] Asymmetric!"));
    }

    private static void testDocumentBuggy(Document d, SignedDocumentbuggy sdb, PrintWriter writer, String label) {
        SignedDocumentbuggy sdbSame = new SignedDocumentbuggy(d.content, sdb.signature);
        boolean r1 = programs.equals(d, sdbSame);
        boolean r2 = programs.equals(sdbSame, d);
        writer.println("[" + label + "] Content: " + d.content);
        writer.println("  d.equals(sdb): " + r1 + ", sdb.equals(d): " + r2 + " -> "
                + (r1 == r2 ? "[PASS] simmetria" : "[FAIL] non simmetria"));
    }

    // test funzione hashcode in realta perche il risultato in o1 e o2 e un hashcode
    // posso parlare di inettivita essa viene rispettata mentre
    // deterministicita e rotta perche in o1 e o2 potrebbero esserci due id
    // differenti quindi si vedo determinismo potrei farlo anche per iniettivita

    private static void testOrderTrackingId(OrderTrackingId o1, OrderTrackingId o2, PrintWriter writer, String label) {
        boolean r1 = programs.equals(programs.hashcode(o1), programs.hashcode(o2));
        boolean r2 = programs.equals(programs.hashcode(o2), programs.hashcode(o1));
        writer.println("[" + label + "] " + o1 + " vs " + o2);
        writer.println("  o1.equals(o2): " + r1 + ", o2.equals(o1): " + r2 + " -> "
                + (r1 == r2 && r1 == true ? "[PASS] deterministic" : "[FAIL] non deterministic!"));
    }

    private static void testOrderTrackingIdBuggy(OrderTrackingIdbuggy o1, OrderTrackingIdbuggy o2, PrintWriter writer,
            String label) {
        boolean r1 = programs.equals(programs.hashcode(o1), programs.hashcode(o2));
        boolean r2 = programs.equals(programs.hashcode(o2), programs.hashcode(o1));
        writer.println("[" + label + "] " + o1 + " vs " + o2);
        writer.println("  o1.equals(o2): " + r1 + ", o2.equals(o1): " + r2 + " -> "
                + (r1 == r2 && r1 == true ? "[PASS] deterministic" : "[FAIL] non deterministic!"));
    }
}
