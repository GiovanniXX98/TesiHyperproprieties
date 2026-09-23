package it.univr.tesi.testing;

import it.univr.tesi.programs.programs;
import it.univr.tesi.domain.antisimmetria.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Random;

public class AntisymmetryTestGenerator {
    private static final String FILE_NAME = "tesi/domain/test_results_antisymmetry.txt";
    private static final Random random = new Random();

    public static void runTests(int iterations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            writer.println("=== ANTISYMMETRY TEST REPORT === " + new java.util.Date());

            // --- TEST 1: SPAZIO RISTRETTO ---
            writer.println("\n>>> TEST 1: SPAZIO RISTRETTO (random.nextInt(5))");
            int bugTrovatiStretto = 0;
            int falsiPositiviStretto = 0;
            for (int i = 0; i < iterations; i++) {
                int id1 = random.nextInt(5);
                int id2 = random.nextInt(5);
                boolean e1 = random.nextBoolean();
                boolean e2 = random.nextBoolean();

                // Oracolo (Classe Safe)
                Task tSafe1 = new Task(id1, e1);
                Task tSafe2 = new Task(id2, e2);
                int rSafe1 = programs.compare(tSafe1, tSafe2);
                int rSafe2 = programs.compare(tSafe2, tSafe1);

                // Target (Classe Buggy)
                Taskbuggy tb1 = new Taskbuggy(id1, e1);
                Taskbuggy tb2 = new Taskbuggy(id2, e2);
                int rBuggy1 = programs.compare(tb1, tb2);
                int rBuggy2 = programs.compare(tb2, tb1);

                // Controllo 1: Antisimmetria violata intrinsecamente?
                boolean consistentBuggy = (rBuggy1 == 0 && rBuggy2 == 0) || (rBuggy1 > 0 && rBuggy2 < 0)
                        || (rBuggy1 < 0 && rBuggy2 > 0);

                // Controllo 2: Comportamento divergente rispetto alla classe sicura (Differential Testing)
                boolean matchesOracle = (Integer.signum(rSafe1) == Integer.signum(rBuggy1));

                if (!consistentBuggy || !matchesOracle) {
                    bugTrovatiStretto++;
                }

                // Test Safe (Non deve MAI fallire)
                boolean consistentSafe = (rSafe1 == 0 && rSafe2 == 0) || (rSafe1 > 0 && rSafe2 < 0)
                        || (rSafe1 < 0 && rSafe2 > 0);
                if (!consistentSafe) {
                    falsiPositiviStretto++;
                }

                // Print solo del primo per brevità
                if (i == 0) {
                    writer.println("  [Esempio Buggy] res1: " + rBuggy1 + ", res2: " + rBuggy2);
                    writer.println("  [Esempio Safe]  res1: " + rSafe1 + ", res2: " + rSafe2);
                }
            }
            writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati (True Positive).\n", bugTrovatiStretto,
                    iterations, (double) bugTrovatiStretto / iterations * 100);
            writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                    falsiPositiviStretto, iterations);

            // --- TEST 2: SPAZIO AMPIO ---
            writer.println("\n>>> TEST 2: SPAZIO AMPIO (random.nextInt(10000))");
            int bugTrovatiAmpio = 0;
            int falsiPositiviAmpio = 0;
            for (int i = 0; i < iterations; i++) {
                int id1 = random.nextInt(10000);
                int id2 = random.nextInt(10000);
                boolean e1 = random.nextBoolean();
                boolean e2 = random.nextBoolean();

                // Oracolo (Classe Safe)
                Task tSafe1 = new Task(id1, e1);
                Task tSafe2 = new Task(id2, e2);
                int rSafe1 = programs.compare(tSafe1, tSafe2);
                int rSafe2 = programs.compare(tSafe2, tSafe1);

                // Target (Classe Buggy)
                Taskbuggy tb1 = new Taskbuggy(id1, e1);
                Taskbuggy tb2 = new Taskbuggy(id2, e2);
                int rBuggy1 = programs.compare(tb1, tb2);
                int rBuggy2 = programs.compare(tb2, tb1);

                boolean consistentBuggy = (rBuggy1 == 0 && rBuggy2 == 0) || (rBuggy1 > 0 && rBuggy2 < 0) || (rBuggy1 < 0 && rBuggy2 > 0);
                boolean matchesOracle = (Integer.signum(rSafe1) == Integer.signum(rBuggy1));

                if (!consistentBuggy || !matchesOracle) {
                    bugTrovatiAmpio++;
                }

                // Test Safe (Non deve MAI fallire)
                boolean consistentSafe = (rSafe1 == 0 && rSafe2 == 0) || (rSafe1 > 0 && rSafe2 < 0) || (rSafe1 < 0 && rSafe2 > 0);
                if (!consistentSafe) {
                    falsiPositiviAmpio++;
                }
            }
            writer.printf("  [Risultato Buggy] %d / %d (%.4f%%) bug trovati.\n", bugTrovatiAmpio, iterations,
                    (double) bugTrovatiAmpio / iterations * 100);
            writer.printf("  [Risultato Safe]  %d / %d falsi positivi rilevati sulla classe corretta.\n",
                    falsiPositiviAmpio, iterations);
            if (bugTrovatiAmpio == 0) {
                writer.println(
                        "  [Esito] FALSO NEGATIVO: Il test randomico ha mancato completamente il bug per via dello spazio degli stati troppo grande!");
            }

            System.out.println("Antisymmetry tests finished. Results in " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
