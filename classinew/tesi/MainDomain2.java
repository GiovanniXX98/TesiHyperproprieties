package it.univr.tesi;

import it.univr.tesi.testing.Domain2TestGenerator;

public class MainDomain2 {
    public static void main(String[] args) {
        System.out.println("Starting random testing suite for DOMAIN 2 (Descartes benchmarks)...");
        int iterations = 100000;
        Domain2TestGenerator.runTests(iterations);
        System.out.println("\nAll domain2 testing complete.");
    }
}
