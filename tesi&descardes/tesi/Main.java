package it.univr.tesi;

import it.univr.tesi.testing.AntisymmetryTestGenerator;
import it.univr.tesi.testing.DeterminismTestGenerator;
import it.univr.tesi.testing.IdempotenceTestGenerator;
import it.univr.tesi.testing.Domain2TestGenerator;
import it.univr.tesi.testing.MonotonicityTestGenerator;
import it.univr.tesi.testing.SymmetryTestGenerator;
import it.univr.tesi.testing.Domain3TestGenerator;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting random testing suite...");

        int iterations = 100000;

        SymmetryTestGenerator.runTests(iterations);
        AntisymmetryTestGenerator.runTests(iterations);
        MonotonicityTestGenerator.runTests(iterations);
        DeterminismTestGenerator.runTests(iterations);
        IdempotenceTestGenerator.runTests(iterations);
        
        System.out.println("\n--- RUNNING DESCARTES BENCHMARKS (DOMAIN2) ---");
        Domain2TestGenerator.runTests(iterations);

        System.out.println("\n--- RUNNING DESCARTES BENCHMARKS (DOMAIN3) ---");
        Domain3TestGenerator.runTests(iterations);

        System.out.println("\nAll testing complete.");
    }
}
