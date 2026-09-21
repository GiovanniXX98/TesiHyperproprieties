package it.univr.tesi;

import it.univr.tesi.testing.AntisymmetryTestGenerator;
import it.univr.tesi.testing.IdempotenceTestGenerator;
import it.univr.tesi.testing.DeterminismTestGenerator;
import it.univr.tesi.testing.MonotonicityTestGenerator;
import it.univr.tesi.testing.SymmetryTestGenerator;

public class MainDomain {
    public static void main(String[] args) {
        System.out.println("Starting random testing suite for DOMAIN...");
        int iterations = 100000;
        SymmetryTestGenerator.runTests(iterations);
        AntisymmetryTestGenerator.runTests(iterations);
        MonotonicityTestGenerator.runTests(iterations);
        IdempotenceTestGenerator.runTests(iterations);
        DeterminismTestGenerator.runTests(iterations);
        System.out.println("\nAll domain testing complete.");
    }
}
