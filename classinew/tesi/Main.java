package it.univr.tesi;

import it.univr.tesi.testing.RandomTestGenerator;
import it.univr.tesi.testing.RandomTestGenerator2;
import it.univr.tesi.testing.RandomTestGenerator3;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting test rounds...");
        
        // Round 1: Standard Tests (Symmetry, Consistency, etc.)
        RandomTestGenerator.runTests(10);
        
        // Round 2: Monotonicity Tests
        RandomTestGenerator2.runTests(10);
        
        // Round 3: Distance Strict Monotonicity Tests
        RandomTestGenerator3.runTests(10);
        
        System.out.println("All tests completed.");
    }
}
